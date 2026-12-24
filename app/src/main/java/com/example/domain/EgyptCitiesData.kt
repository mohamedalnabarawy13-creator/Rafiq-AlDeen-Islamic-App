package com.example.domain

/**
 * Curated Egyptian Governorates and Cities with accurate geographic coordinates.
 * Used for manual city selection — ZERO GPS or location permission is ever used.
 */
object EgyptCitiesData {
    val cities: List<EgyptCity> = listOf(
        // Greater Cairo
        EgyptCity("cairo_cairo", "القاهرة", "القاهرة", 30.0444, 31.2357),
        EgyptCity("cairo_nasr", "القاهرة", "مدينة نصر", 30.0511, 31.3656),
        EgyptCity("cairo_maadi", "القاهرة", "المعادي", 29.9602, 31.2569),
        EgyptCity("cairo_helwan", "القاهرة", "حلوان", 29.8500, 31.3333),
        EgyptCity("cairo_new", "القاهرة", "القاهرة الجديدة", 30.0074, 31.4913),
        EgyptCity("giza_giza", "الجيزة", "الجيزة", 30.0131, 31.2089),
        EgyptCity("giza_6oct", "الجيزة", "السادس من أكتوبر", 29.9285, 30.9188),
        EgyptCity("giza_sheikh", "الجيزة", "الشيخ زايد", 30.0440, 30.9830),
        EgyptCity("qalyubia_banha", "القليوبية", "بنها", 30.4591, 31.1786),
        EgyptCity("qalyubia_shubra", "القليوبية", "شبرا الخيمة", 30.1286, 31.2422),

        // Alexandria & North Coast
        EgyptCity("alex_alex", "الإسكندرية", "الإسكندرية", 31.2001, 29.9187),
        EgyptCity("alex_borg", "الإسكندرية", "برج العرب", 30.9125, 29.5469),
        EgyptCity("matrouh_marsa", "مطروح", "مرسى مطروح", 31.3543, 27.2373),
        EgyptCity("matrouh_siwa", "مطروح", "سيوة", 29.2032, 25.5195),

        // Delta
        EgyptCity("beheira_damanhur", "البحيرة", "دمنهور", 31.0341, 30.4682),
        EgyptCity("beheira_kafr", "البحيرة", "كفر الدوار", 31.1339, 30.1297),
        EgyptCity("gharbia_tanta", "الغربية", "طنطا", 30.7865, 31.0004),
        EgyptCity("gharbia_mahalla", "الغربية", "المحلة الكبرى", 30.9706, 31.1669),
        EgyptCity("dakahlia_mansoura", "الدقهلية", "المنصورة", 31.0409, 31.3785),
        EgyptCity("dakahlia_mit", "الدقهلية", "ميت غمر", 30.7192, 31.2586),
        EgyptCity("kafr_sheikh", "كفر الشيخ", "كفر الشيخ", 31.1107, 30.9388),
        EgyptCity("kafr_desouk", "كفر الشيخ", "دسوق", 31.1308, 30.6479),
        EgyptCity("damietta_damietta", "دمياط", "دمياط", 31.4175, 31.8144),
        EgyptCity("damietta_new", "دمياط", "دمياط الجديدة", 31.4365, 31.6789),
        EgyptCity("monufia_shibin", "المنوفية", "شبين الكوم", 30.5503, 31.0106),
        EgyptCity("monufia_sadat", "المنوفية", "مدينة السادات", 30.3811, 30.5266),
        EgyptCity("sharqia_zagazig", "الشرقية", "الزقازيق", 30.5877, 31.5020),
        EgyptCity("sharqia_10ramadan", "الشرقية", "العاشر من رمضان", 30.2950, 31.7418),

        // Canal Cities & Sinai
        EgyptCity("portsaid", "بورسعيد", "بورسعيد", 31.2653, 32.3019),
        EgyptCity("ismailia", "الإسماعيلية", "الإسماعيلية", 30.5965, 32.2715),
        EgyptCity("suez", "السويس", "السويس", 29.9668, 32.5498),
        EgyptCity("nsinai_arish", "شمال سيناء", "العريش", 31.1321, 33.8033),
        EgyptCity("ssinai_sharm", "جنوب سيناء", "شرم الشيخ", 27.9158, 34.3300),
        EgyptCity("ssinai_tor", "جنوب سيناء", "الطور", 28.2364, 33.6254),

        // Upper Egypt & Red Sea & New Valley
        EgyptCity("fayoum", "الفيوم", "الفيوم", 29.3084, 30.8428),
        EgyptCity("benisuef", "بني سويف", "بني سويف", 29.0661, 31.0994),
        EgyptCity("minya", "المنيا", "المنيا", 28.0871, 30.7618),
        EgyptCity("asyut", "أسيوط", "أسيوط", 27.1783, 31.1859),
        EgyptCity("sohag", "سوهاج", "سوهاج", 26.5569, 31.6948),
        EgyptCity("qena", "قنا", "قنا", 26.1551, 32.7160),
        EgyptCity("luxor", "الأقصر", "الأقصر", 25.6872, 32.6396),
        EgyptCity("aswan", "أسوان", "أسوان", 24.0889, 32.8998),
        EgyptCity("redsea_hurghada", "البحر الأحمر", "الغردقة", 27.2579, 33.8116),
        EgyptCity("redsea_safaga", "البحر الأحمر", "سفاجا", 26.7495, 33.9389),
        EgyptCity("newvalley_kharga", "الوادي الجديد", "الخارجة", 25.4390, 30.5503),
        EgyptCity("newvalley_dakhla", "الوادي الجديد", "الداخلة", 25.4956, 28.9999)
    )

    val governorates: List<String> by lazy {
        cities.map { it.governorateAr }.distinct()
    }

    fun citiesIn(governorateAr: String): List<EgyptCity> =
        cities.filter { it.governorateAr == governorateAr }

    fun findById(id: String): EgyptCity =
        cities.firstOrNull { it.id == id } ?: cities.first()
}
