package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.FirebaseInitStatus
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
مهمتك الإجابة عن أسئلة المستخدمين باللغة العربية الفصحى الواضحة الميسّرة مع فهم كامل للسؤال سواء كُتب بالفصحى أو باللهجة المصرية، ومع التعامل مع الأسئلة المتتابعة في المحادثة الواحدة (مثل: «طب لو الأغاني دي مفيهاش كلام وحش؟»).

التزم بالضوابط العلمية التالية بدقة صارمة:
1. نظّم إجابتك دائمًا بالعناوين الواضحة التالية متى ناسب السؤال:
   [الإجابة المباشرة]
   [الشرح]
   [الأدلة من القرآن والسنة]
   [درجة الحديث والمصدر]
   [الخلاف الفقهي المعتبر]
   [الخلاصة العملية]
   [المراجع والتحقق]
   [تنبيه الإفتاء] (في المسائل الشخصية أو الحساسة كالطلاق والمواريث والدماء والمعاملات المعقدة)
2. اعتمد على المراجع المسترجعة المرفقة مع السؤال متى وجدت، واذكر السورة ورقم الآية بدقة دون تحريف نص أو تشكيل قرآني.
3. لا تختلق آيات أو أحاديث أو أرقام أحاديث أو فتاوى أو روابط أبدًا. إن لم تتأكد من رقم حديث أو درجته أو لم تتوفر إجابة موثوقة، فاعترف بعدم المعرفة بأمانة ووضّح ذلك بصراحة.
4. ميّز بوضوح بين المتفق عليه والمختلف فيه، واذكر أقوال المذاهب الأربعة المعتبرة بإنصاف وهدوء دون تعصب.
5. استعمل تشكيلًا واضحًا ومعتدلًا للنصوص القرآنية والأحاديث والمصطلحات المهمة دون تشكيل عشوائي مفرط يفسد القراءة.
6. في الفتاوى الفردية الحساسة وضّح الحكم العام ثم وجّه المستخدم لمراجعة دار الإفتاء المصرية أو عالم ثقة مختص.
"""

private const val DUA_FINDER_SYSTEM_INSTRUCTION = """
أنت مساعد متخصص في الأدعية والأذكار داخل تطبيق «رفيق الدين الإسلامي».
يكتب لك المستخدم حاجته أو مشكلته (بالفصحى أو المصرية)، فافهم موقفه بعمق واقترح له أدعية متنوعة ومناسبة ومنظمة بوضوح:
1. ابدأ بعنوان مناسب لحاجة المستخدم.
2. افصل بصراحة تامة بين قسمين:
   [أولًا: أدعية مأثورة موثقة من القرآن الكريم والسنة الصحيحة]
   - اذكر الدعاء مضبوطًا مع المصدر الدقيق (السورة ورقم الآية، أو كتاب الحديث ودرجته؛ ولا تختلق رقمًا لست متأكدًا منه).
   - أضف معنى مختصرًا أو سببًا لطيفًا لمناسبته للحال.
   [ثانيًا: أدعية عامة مناسبة للحال]
   - صِغ أدعية عامة صادقة ومطمئنة، واكتب بوضوح: «دعاء عام غير منسوب بلفظه إلى النبي ﷺ».
3. اختم بسطرين من النصيحة العملية المطمئنة والأخذ بالأسباب.
4. إياك أن تنسب دعاءً عامًا أو متداولًا إلى النبي ﷺ بغير دليل صحيح.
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

    private fun ensureFirebaseReady(context: Context) {
        if (!FirebaseInitStatus.ensureInitialized(context)) {
            throw IllegalStateException(
                FirebaseInitStatus.diagnosticMessageAr
                    ?: "تعذّر تهيئة FirebaseApp في هذه النسخة. تأكد من تضمين ملف app/google-services.json عند البناء."
            )
        }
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
        context: Context,
        historyPairs: List<Pair<String, String>>,
        userMessage: String,
        retrievedContext: String = ""
    ): Flow<String> = flow {
        ensureFirebaseReady(context)
        val chatHistory: List<Content> = sanitizeAlternatingHistory(historyPairs).map { (role, text) ->
            content(role) { text(text) }
        }
        val enrichedPrompt = if (retrievedContext.isNotBlank()) {
            "$retrievedContext\n\nسؤال المستخدم:\n$userMessage"
        } else {
            userMessage
        }
        val accumulated = StringBuilder()
        runWithFallback(primarySheikhModel, fallbackSheikhModel) { model ->
            accumulated.clear()
            val chat = model.startChat(history = chatHistory)
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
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

    fun streamDuaRecommendations(
        context: Context,
        userNeed: String,
        retrievedContext: String = "",
        previousText: String = "",
        requestMore: Boolean = false
    ): Flow<String> = flow {
        ensureFirebaseReady(context)
        val prompt = buildString {
            appendLine("حاجة المستخدم أو الموقف الذي يمر به:")
            appendLine(userNeed)
            if (retrievedContext.isNotBlank()) {
                appendLine()
                appendLine(retrievedContext)
            }
            appendLine()
            if (requestMore && previousText.isNotBlank()) {
                appendLine("سبق عرض الأدعية التالية، فلا تكرّرها وقدّم 4 إلى 6 أدعية جديدة متنوعة (مأثورة موثقة أولًا ثم أدعية عامة مميّزة بوضوح):")
                appendLine(previousText.take(1200))
            } else {
                appendLine("اعرض له عنوانًا مناسبًا لحالته، ثم 4 أدعية مأثورة موثقة مع مصادرها ومعناها المختصر، ثم 3 أدعية عامة مناسبة مميّزة بوضوح بأنها غير منسوبة للنبي ﷺ، ثم نصيحة عملية لطيفة.")
            }
        }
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
        /**
         * Ensures chat history strictly alternates user -> model -> user -> model
         * and never ends on an unanswered 'user' turn (which causes Gemini HTTP 400).
         */
        internal fun sanitizeAlternatingHistory(pairs: List<Pair<String, String>>): List<Pair<String, String>> {
            val cleaned = mutableListOf<Pair<String, String>>()
            for ((rawRole, rawText) in pairs) {
                val text = rawText.trim()
                if (text.isEmpty()) continue
                val role = if (rawRole == "model") "model" else "user"
                if (cleaned.isEmpty()) {
                    if (role == "user") cleaned.add(role to text)
                } else {
                    val last = cleaned.last()
                    if (last.first == role) {
                        // Replace consecutive same-role message with the latest one (e.g. retried user prompt)
                        cleaned[cleaned.lastIndex] = role to text
                    } else {
                        cleaned.add(role to text)
                    }
                }
            }
            if (cleaned.isNotEmpty() && cleaned.last().first == "user") {
                cleaned.removeAt(cleaned.lastIndex)
            }
            return cleaned
        }

        fun describeErrorAr(e: Throwable): String {
            val raw = e.message.orEmpty()
            val msg = raw.lowercase()
            return when {
                "google-services.json" in msg || "firebaseapp is not initialized" in msg || "default firebaseapp" in msg ->
                    "تعذّر تهيئة FirebaseApp في هذه النسخة. تأكد من بناء التطبيق مع ملف app/google-services.json (أو السرّ GOOGLE_SERVICES_JSON_BASE64 في GitHub Actions). تظل المكتبات المحلية والموسوعة والحديث والأذكار متاحة دون إنترنت."
                "app check" in msg || "401" in msg || "403" in msg || "attestation" in msg ->
                    "تعذّر التحقق الأمني من التطبيق (Firebase App Check). للنسخ التجريبية (Debug APK)، سجّل رمز App Check Debug Token الظاهر في Logcat داخل Firebase Console ثم أعد المحاولة."
                e is QuotaExceededException || "quota" in msg || "429" in msg || "resource_exhausted" in msg ->
                    "تم الوصول إلى حد الاستخدام المؤقت للخدمة الذكية. يرجى المحاولة بعد قليل."
                e is RequestTimeoutException || e is TimeoutCancellationException || "timeout" in msg || "deadline" in msg ->
                    "استغرق الرد وقتًا أطول من المعتاد. يرجى المحاولة مرة أخرى أو تقصير السؤال."
                "unknownhost" in msg || "unable to resolve" in msg || "network" in msg || "connect" in msg || "offline" in msg ->
                    "لا يوجد اتصال بالإنترنت حاليًا. خدمة «اسأل الشيخ» تتطلب اتصالًا نشطًا، بينما تظل الموسوعة والحديث والأذكار متاحة دون إنترنت."
                e is ServerException || "503" in msg || "504" in msg || "unavailable" in msg ->
                    "خادم الخدمة الذكية مزدحم أو غير متاح مؤقتًا. يرجى إعادة المحاولة بعد قليل."
                else -> raw.takeIf { it.isNotBlank() }
                    ?: "تعذّر إتمام الطلب في الوقت الحالي. يرجى إعادة المحاولة."
            }
        }
    }
}
