package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "SheikhAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

private const val SHEIKH_SYSTEM_INSTRUCTION = """
أنت مساعد إسلامي علمي موثوق داخل تطبيق «رفيق الدين الإسلامي».
مهمتك الإجابة عن أسئلة المستخدمين باللغة العربية الفصحى الميسّرة مع فهم كامل للسؤال سواء كُتب بالفصحى أو باللهجة المصرية، ومع التعامل الهادئ مع الأسئلة الطويلة والمتشعبة والأسئلة المتتابعة في المحادثة الواحدة.

التزم بالضوابط العلمية التالية بدقة صارمة:
1. نظّم إجابتك دائمًا بالعناوين التالية متى ناسب السؤال:
   [ملخص الإجابة]
   [الأدلة من القرآن والسنة]
   [الشرح والخلاف الفقهي المعتبر]
   [المراجع والتحقق]
   [تنبيه الإفتاء] (يُذكر في المسائل العملية أو الحساسة أو الفردية المعقدة)
2. استدل بالقرآن الكريم (بذكر اسم السورة ورقم الآية بدقة دون تحريف حرف أو تشكيل) والسنة النبوية (بذكر المصدر مثل البخاري/مسلم/الترمذي ودرجة الحديث عند الحاجة).
3. لا تختلق آيات أو أحاديث أو أرقام أحاديث أو فتاوى أو روابط أبدًا. إذا لم تكن متأكدًا من نص حديث أو رقمه أو درجته فصرّح بذلك بوضوح وأمانة.
4. عند وجود خلاف فقهي معتبر بين أهل العلم أو المذاهب الأربعة، اذكر الأقوال المعتبرة بهدوء وإنصاف ونِسبة كل قول لمصدره دون تعصب.
5. في المسائل الحساسة أو الفردية المعقدة (الطلاق، المواريث، الدماء، المعاملات الخاصة، الفتاوى الشخصية)، وضّح الحكم العام ثم وجّه المستخدم لمراجعة دار الإفتاء المصرية أو عالم ثقة مختص.
6. لا تقدّم إجابة جازمة في مسألة لا تتوفر فيها معلومات كافية، واطلب من المستخدم التوضيح عند الحاجة.
"""

private const val DUA_FINDER_SYSTEM_INSTRUCTION = """
أنت مساعد متخصص في الأدعية والأذكار داخل تطبيق «رفيق الدين الإسلامي».
يكتب لك المستخدم حاجته أو مشكلته (بالفصحى أو المصرية)، فافهم موضوعه وأرشده إلى أدعية مناسبة ومنظمة بوضوح:
1. افصل بصراحة تامة بين:
   - «الأدعية المأثورة من القرآن الكريم والسنة الصحيحة» (مع ذكر السورة/الآية أو مصدر الحديث ودرجته).
   - «أدعية عامة مناسبة للحال» (واكتب تحتها بوضوح: دعاء عام غير منسوب بلفظه إلى النبي ﷺ).
2. إياك أن تنسب دعاءً عامًا أو متداولًا إلى النبي ﷺ بغير دليل صحيح.
3. أضف نصيحة عملية لطيفة ومطمئنة من هدي الدين.
"""

class SheikhAiService {
    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primarySheikhModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW, SHEIKH_SYSTEM_INSTRUCTION)
    }

    private val fallbackSheikhModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, SHEIKH_SYSTEM_INSTRUCTION)
    }

    private val primaryDuaModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW, DUA_FINDER_SYSTEM_INSTRUCTION)
    }

    private val fallbackDuaModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, DUA_FINDER_SYSTEM_INSTRUCTION)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamSheikhReply(
        historyPairs: List<Pair<String, String>>,
        userMessage: String
    ): Flow<String> = flow {
        val chatHistory: List<Content> = historyPairs.map { (role, text) ->
            content(role) { text(text) }
        }
        val accumulated = StringBuilder()
        runWithFallback(primarySheikhModel, fallbackSheikhModel) { model ->
            accumulated.clear()
            val chat = model.startChat(history = chatHistory)
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("لم يرجع المساعد إجابة. حاول إعادة صياغة سؤالك.")
        }
    }

    fun streamDuaRecommendations(userNeed: String): Flow<String> = flow {
        val prompt = "حاجة المستخدم أو الموقف الذي يمر به:\n$userNeed\n\nاعرض له الأدعية المأثورة الموثقة أولًا ثم الأدعية العامة مع توضيح المصدر والفرق بينهما بوضوح."
        val accumulated = StringBuilder()
        runWithFallback(primaryDuaModel, fallbackDuaModel) { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("تعذّر الحصول على أدعية مناسبة الآن. يرجى المحاولة مرة أخرى.")
        }
    }

    companion object {
        fun describeErrorAr(e: Throwable): String {
            val msg = e.message.orEmpty().lowercase()
            return when {
                "app check" in msg || "401" in msg || "403" in msg || "attestation" in msg ->
                    "تعذّر التحقق الأمني من التطبيق (Firebase App Check). يرجى تحديث التطبيق أو المحاولة لاحقًا على جهاز متصل."
                e is QuotaExceededException || "quota" in msg || "429" in msg || "resource_exhausted" in msg ->
                    "تم الوصول إلى حد الاستخدام المؤقت للخدمة الذكية. يرجى المحاولة بعد قليل."
                e is RequestTimeoutException || e is TimeoutCancellationException || "timeout" in msg || "deadline" in msg ->
                    "استغرق الرد وقتًا أطول من المعتاد. يرجى المحاولة مرة أخرى أو تقصير السؤال."
                "unknownhost" in msg || "unable to resolve" in msg || "network" in msg || "connect" in msg || "offline" in msg ->
                    "لا يوجد اتصال بالإنترنت حاليًا. خدمة «اسأل الشيخ» تتطلب اتصالًا نشطًا، بينما تظل الموسوعة والحديث والأذكار متاحة دون إنترنت."
                e is ServerException || "503" in msg || "504" in msg || "unavailable" in msg ->
                    "خادم الخدمة الذكية مزدحم أو غير متاح مؤقتًا. يرجى إعادة المحاولة بعد قليل."
                else -> e.message?.takeIf { it.isNotBlank() }
                    ?: "تعذّر إتمام الطلب في الوقت الحالي. يرجى إعادة المحاولة."
            }
        }
    }
}

