package com.example.data

object Localization {
    enum class Language(val code: String, val displayName: String, val flag: String) {
        UZ("uz", "Oʻzbekcha", "🇺🇿"),
        EN("en", "English", "🇺🇸"),
        RU("ru", "Русский", "🇷🇺"),
        KK("kk", "Қазақша", "🇰🇿"),
        KY("ky", "Кыргызча", "🇰🇬"),
        TK("tk", "Türkmençe", "🇹🇲")
    }

    private val translations = mapOf(
        "app_title" to mapOf(
            Language.UZ to "Family Guardian",
            Language.EN to "Family Guardian",
            Language.RU to "Семейный Страж",
            Language.KK to "Отбасылық Сақшы",
            Language.KY to "Үй-бүлөлүк Сакчы",
            Language.TK to "Maşgala Goragçysy"
        ),
        "tagline" to mapOf(
            Language.UZ to "Tinchlik va xavfsizlik sizning qo'lingizda",
            Language.EN to "Peace of mind in your pocket",
            Language.RU to "Спокойствие и безопасность всегда рядом",
            Language.KK to "Жан тыныштығы мен қауіпсіздік сізбен бірге",
            Language.KY to "Тынчтык жана коопсуздук сиз менен бирге",
            Language.TK to "Gözegçilik we howpsuzlyk elmydama ýanyňyzda"
        ),
        "tab_dashboard" to mapOf(
            Language.UZ to "Boshqaruv",
            Language.EN to "Dashboard",
            Language.RU to "Главная",
            Language.KK to "Басты бет",
            Language.KY to "Башкы бет",
            Language.TK to "Dolandyryş"
        ),
        "tab_tracking" to mapOf(
            Language.UZ to "Xarita Tracker",
            Language.EN to "Live GPS Map",
            Language.RU to "Локатор GPS",
            Language.KK to "GPS Карта",
            Language.KY to "GPS Картасы",
            Language.TK to "GPS Karta"
        ),
        "tab_emergency" to mapOf(
            Language.UZ to "SOS Favqulodda",
            Language.EN to "SOS Panic",
            Language.RU to "SOS Паника",
            Language.KK to "SOS Құтқару",
            Language.KY to "SOS Кырсык",
            Language.TK to "SOS Halas"
        ),
        "tab_chat" to mapOf(
            Language.UZ to "Oila Chati",
            Language.EN to "Family Chat",
            Language.RU to "Чат Семьи",
            Language.KK to "Отбасылық Чат",
            Language.KY to "Үй-бүлө Чаты",
            Language.TK to "Maşgala Çaty"
        ),
        "tab_consent" to mapOf(
            Language.UZ to "Ruxsatlar",
            Language.EN to "Consent Center",
            Language.RU to "Конфиденциальность",
            Language.KK to "Рұқсаттар",
            Language.KY to "Уруксаттар",
            Language.TK to "Rugsatlar"
        ),
        "tab_ai" to mapOf(
            Language.UZ to "AI Maslahatchi",
            Language.EN to "AI Advisor",
            Language.RU to "ИИ Советник",
            Language.KK to "ЖИ Кеңесші",
            Language.KY to "ЖИ Кеңешчи",
            Language.TK to "AI Maslahatçy"
        ),
        "tab_admin" to mapOf(
            Language.UZ to "Admin Paneli",
            Language.EN to "System Admin",
            Language.RU to "Админ",
            Language.KK to "Админ",
            Language.KY to "Админ",
            Language.TK to "Admin"
        ),
        "battery" to mapOf(
            Language.UZ to "Quvvat",
            Language.EN to "Battery",
            Language.RU to "Заряд",
            Language.KK to "Батарея",
            Language.KY to "Батарея",
            Language.TK to "Batareýa"
        ),
        "charging" to mapOf(
            Language.UZ to "Zaryadlanmoqda",
            Language.EN to "Charging",
            Language.RU to "Заряжается",
            Language.KK to "Зарядталуда",
            Language.KY to "Зарядталууда",
            Language.TK to "Zarýad alýar"
        ),
        "safety_score" to mapOf(
            Language.UZ to "Xavfsizlik Ko'rsatkichi",
            Language.EN to "Safety Health Index",
            Language.RU to "Индекс Безопасности",
            Language.KK to "Қауіпсіздік Индексі",
            Language.KY to "Коопсуздук Индекси",
            Language.TK to "Howpsuzlyk Indeksi"
        ),
        "zones" to mapOf(
            Language.UZ to "Belgilangan Hududlar",
            Language.EN to "Geofence Zones",
            Language.RU to "Геозоны x Xабибы",
            Language.KK to "Қауіпсіз аймақтар",
            Language.KY to "Коопсуз аймактар",
            Language.TK to "Aramly zolaklar"
        ),
        "online" to mapOf(
            Language.UZ to "Onlayn",
            Language.EN to "Active / Online",
            Language.RU to "В сети",
            Language.KK to "Желіде",
            Language.KY to "Жеңилде",
            Language.TK to "Ulgamda"
        ),
        "offline" to mapOf(
            Language.UZ to "Oflayn",
            Language.EN to "Offline",
            Language.RU to "Не в сети",
            Language.KK to "Офлайн",
            Language.KY to "Офлайн",
            Language.TK to "Ulgamdan daşary"
        ),
        "sos_active_alert" to mapOf(
            Language.UZ to "XAVF OSTIDA! OILAGA XABAR YUBORILDI",
            Language.EN to "SOS DISTRESS SIGNAL ACTIVE - SENSORS TRIGGERED",
            Language.RU to "СИГНАЛ БЕДСТВИЯ SOS АКТИВЕН!",
            Language.KK to "SOS ТӨТЕНШЕ СИГНАЛ БЕЛСЕНДІ!",
            Language.KY to "SOS КЫРСЫК СИГНАЛЫ АКТИВДҮҮ!",
            Language.TK to "SOS HALAS EDİŞ SIGNAL AKTIW!"
        ),
        "sos_btn_label" to mapOf(
            Language.UZ to "SOS favqulodda xabar yuborish",
            Language.EN to "HOLD TO TRIGGER EMERGENCY SOS",
            Language.RU to "ЗАЖМИТЕ ДЛЯ ОТПРАВКИ SOS",
            Language.KK to "SOS СИГНАЛЫН БАСЫП ТҰРЫҢЫЗ",
            Language.KY to "SOS БАСЫП ТУРУҢУЗ",
            Language.TK to "SOS UGRADYLMAGY ÜÇIN BASYP SAKLAŇ"
        ),
        "sos_desc" to mapOf(
            Language.UZ to "Tugmani 3 soniya bosib turing. Oilangizga joylashuv va ovozli ogohlantirish yuboriladi.",
            Language.EN to "Press and hold for 3 seconds. It sends real-time GPS locations and siren warnings to all family members.",
            Language.RU to "Зажмите на 3 секунды. Семья получит громкую сирену, координаты и экстренное сообщение.",
            Language.KK to "3 секунд бойы басып тұрыңыз. Отбасыңызға GPS координаттары мен дыбыстық сигнал барады.",
            Language.KY to "3 секунд басып туруңуз. Үй-бүлөңүзгө GPS координаттары жана заматта кооптуу белге берилет.",
            Language.TK to "3 sekunt basyp saklaň. Maşgalaňyza GPS ýeri we sesli duýduruş iberiler."
        ),
        "geofence_arrival" to mapOf(
            Language.UZ to "yaqinlashdi",
            Language.EN to "arrived at",
            Language.RU to "прибыл в",
            Language.KK to "жетті",
            Language.KY to "келди",
            Language.TK to "bardy"
        ),
        "geofence_departure" to mapOf(
            Language.UZ to "tark etdi",
            Language.EN to "departed from",
            Language.RU to "покинул",
            Language.KK to "шықты",
            Language.KY to "чыкты",
            Language.TK to "çykdy"
        ),
        "speed_kmh" to mapOf(
            Language.UZ to "Tezlik",
            Language.EN to "Speed",
            Language.RU to "Скорость",
            Language.KK to "Жылдамдық",
            Language.KY to "Ылдамдык",
            Language.TK to "Tizlik"
        ),
        "last_active" to mapOf(
            Language.UZ to "Oxirgi faollik",
            Language.EN to "Last active",
            Language.RU to "Активность",
            Language.KK to "Соңғы белсенділік",
            Language.KY to "Акыркы аракет",
            Language.TK to "Soňky işjeňlik"
        ),
        "ai_analysis_title" to mapOf(
            Language.UZ to "Tizim tahlili",
            Language.EN to "AI Family Safety Overview",
            Language.RU to "Машинный анализ безопасности",
            Language.KK to "ЖИ Қауіпсіздік Шолуы",
            Language.KY to "Коопсуздуктун ЖИ Талдоосу",
            Language.TK to "AI Maşgala Howpsuzlygy Tahlili"
        ),
        "ai_btn_generate" to mapOf(
            Language.UZ to "AI Hisobotini yangilash",
            Language.EN to "Generate Smart Safety Analysis",
            Language.RU to "Запустить ИИ-Анализ поведения",
            Language.KK to "ЖИ Қауіпсіздік Сараптамасын Жасау",
            Language.KY to "ЖИ Коопсуздук Отчётун Түзүү",
            Language.TK to "Täze AI Hasabaty Döretmek"
        ),
        "consent_mic_request" to mapOf(
            Language.UZ to "Mikrofondan ruxsat so'rash",
            Language.EN to "Microphone Audio Stream Request",
            Language.RU to "Запрос доступа к микрофону",
            Language.KK to "Микрофонға рұқсат сұрау",
            Language.KY to "Микрофонго уруксат суроо",
            Language.TK to "Mikrofon ses rugsadyny soramak"
        ),
        "consent_camera_request" to mapOf(
            Language.UZ to "Kameradan ruxsat so'rash",
            Language.EN to "Live Camera Feed Consent Request",
            Language.RU to "Запрос доступа к камере",
            Language.KK to "Камераға рұқсат сұрау",
            Language.KY to "Камерага уруксат суроо",
            Language.TK to "Kamera wideoroluk rugsadyny soramak"
        ),
        "consent_screen_request" to mapOf(
            Language.UZ to "Ekran ulashishga ruxsat so'rash",
            Language.EN to "Real-time Screen Sharing Request",
            Language.RU to "Запрос трансляции экрана",
            Language.KK to "Экран бөлісуге рұқсат сұрау",
            Language.KY to "Экран бөлүшүүгө уруксат суроо",
            Language.TK to "Ekran paýlaşmak rugsadyny soramak"
        ),
        "consent_audit_trail" to mapOf(
            Language.UZ to "Ruxsat Audit Tarixi (Surveillance yo'q)",
            Language.EN to "Active Security Consent Audit Logs",
            Language.RU to "Журнал аудита согласий датчиков",
            Language.KK to "Аудит журналдары (Жасырын бақылау жоқ)",
            Language.KY to "Коопсуздук уруксаттарынын журналы",
            Language.TK to "Howpsuzlyk rugsatlarynyň hasabaty"
        ),
        "consent_explanation" to mapOf(
            Language.UZ to "Maxfiylik himoyalangan. Tizimda yopiq yoki yashirin kuzatuv butunlay taqiqlangan. Har qanday mikrofon yoki ekranga ulanish bola tomonidan tasdiqlanishi shart.",
            Language.EN to "Family Guardian operates on strict consent. Microphones, screen-sharing, and camera sensor streams CANNOT be accessed silently. The target must explicitly approve in real-time.",
            Language.RU to "Политика доверия: Семейный Страж полностью исключает шпионство и скрытую прослушку. Любое подключение к камере обязано быть явно подтверждено на детском устройстве.",
            Language.KK to "Құпиялылық кепілдігі: Сыбырлап тыңдау немесе жасырын бақылау мүмкін емес. Әрбір қосылу құрылғы иесімен тікелей расталуы тиіс.",
            Language.KY to "Купуялуулук саясаты: Жашыруун тыңшоо же жашыруун аңдуу таптакыр жок. Ар бир камера/микрофон аракеттери баланын түзмөгүндө колдоого алынат.",
            Language.TK to "Gizlinlik kepilligi: Ýapyk ýa-da gizlin yzarlamak düýbünden gadagandyr. Islendik kamera/mikrofon birikmesi çaga tarapyndan tassyklanmalydyr."
        ),
        "admin_audit_logs" to mapOf(
            Language.UZ to "Xavfsizlik Audit Jurnali & COPPA / GDPR",
            Language.EN to "Admin Audit Trail & GDPR / COPPA Center",
            Language.RU to "Админ Логинг, GDPR и COPPA соответствие",
            Language.KK to "Админ Журналдары, GDPR және COPPA қорғанысы",
            Language.KY to "Админ Логдору, GDPR жана COPPA шарттары",
            Language.TK to "Admin Loglary, GDPR we COPPA howpsuzlygy"
        ),
        "safe_zones_label" to mapOf(
            Language.UZ to "Xavfsiz Hudud",
            Language.EN to "Safe Geofence Hub",
            Language.RU to "Безопасная Зона",
            Language.KK to "Қауіпсіз Аймақ",
            Language.KY to "Коопсуз Аймак",
            Language.TK to "Howpsuz Sebit"
        ),
        "danger_zones_label" to mapOf(
            Language.UZ to "Xavfli Hudud",
            Language.EN to "Danger Zone Alert",
            Language.RU to "Опасная Зона",
            Language.KK to "Қауіпті Аймақ",
            Language.KY to "Кооптуу Аймак",
            Language.TK to "Howply Sebit"
        ),
        "check_in" to mapOf(
            Language.UZ to "Check-In (Kelish xabari)",
            Language.EN to "Check-In Presence",
            Language.RU to "Чек-ин приб.",
            Language.KK to "Белгілену",
            Language.KY to "Чек-ин коюу",
            Language.TK to "Check-In ugratmak"
        ),
        "i_am_safe" to mapOf(
            Language.UZ to "Men Xavfsizman",
            Language.EN to "I Am Safe Core Signal",
            Language.RU to "Я в безопасности",
            Language.KK to "Мен қауіпсізбін",
            Language.KY to "Мен коопсузмун",
            Language.TK to "Men howpsuzlykda"
        )
    )

    fun getString(key: String, lang: Language): String {
        return translations[key]?.get(lang) ?: key
    }
}
