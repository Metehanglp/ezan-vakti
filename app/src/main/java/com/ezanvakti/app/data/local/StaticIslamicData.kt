package com.ezanvakti.app.data.local

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val source: String
)

data class HadithItem(
    val id: String,
    val title: String,
    val arabic: String,
    val turkish: String,
    val source: String
)

data class DailyVerseItem(
    val surahName: String,
    val ayahNumber: Int,
    val arabic: String,
    val turkish: String
)

data class CityOption(
    val cityName: String,
    val districtName: String,
    val latitude: Double,
    val longitude: Double
)

object StaticIslamicData {

    val duaCategories = listOf(
        "Sabah Duaları",
        "Akşam Duaları",
        "Namaz Duaları",
        "Yemek Duaları",
        "Yolculuk Duaları",
        "Uyku Duaları",
        "Şifa Duaları",
        "İstiğfar",
        "Tesbihat",
        "Günlük Dualar"
    )

    val duas: List<DuaItem> = listOf(
        DuaItem(
            "sabah_1", "Sabah Duaları", "Sabah Zikri ve Şükür Duası",
            "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ",
            "Asbahnâ ve asbahal mülkü lillâhi velhamdü lillâh.",
            "Biz de mülk de Allah'a ait olarak sabahladık. Hamd Allah'a mahsustur.",
            "Müslim, Zikir, 75"
        ),
        DuaItem(
            "sabah_2", "Sabah Duaları", "Hayırlı İlim, Rızık ve Amel Duası",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا",
            "Allâhümme innî es'elüke ilmen nâfi'an ve rızkan tayyiben ve amelen mütekabbelâ.",
            "Allah'ım! Senden faydalı ilim, temiz rızık ve kabul edilmiş amel dilerim.",
            "İbn Mâce, İkâme, 32"
        ),
        DuaItem(
            "aksam_1", "Akşam Duaları", "Akşam Korunma Duası",
            "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ",
            "Emseynâ ve emsel mülkü lillâhi velhamdü lillâh.",
            "Biz de mülk de Allah'a ait olarak akşamladık. Hamd Allah'a mahsustur.",
            "Müslim, Zikir, 75"
        ),
        DuaItem(
            "aksam_2", "Akşam Duaları", "Sığınma Duası",
            "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            "Eûzü bi-kelimâtillâhit-tâmmâti min şerri mâ halak.",
            "Yarattığı şeylerin şerrinden Allah'ın eksiksiz kelimelerine sığınırım.",
            "Müslim, Zikir, 54"
        ),
        DuaItem(
            "namaz_1", "Namaz Duaları", "Sübhâneke Duası",
            "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَى جَدُّكَ وَلَا إِلَهَ غَيْرُكَ",
            "Sübhânekellâhümme ve bi-hamdik ve tebârakesmük ve teâlâ ceddük ve lâ ilâhe gayrük.",
            "Allah'ım! Sen eksik sıfatlardan uzaksın, seni hamdinle tesbih ederim. İsmin mübarektir, şanın yücedir, senden başka ilah yoktur.",
            "Ebû Dâvûd, Salât, 121; Tirmizî, Salât, 179"
        ),
        DuaItem(
            "namaz_2", "Namaz Duaları", "Rabbenâ Âtinâ Duası",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Rabbenâ âtinâ fid-dünyâ haseneten ve fil-âhireti haseneten ve kınâ azâben-nâr.",
            "Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru.",
            "Bakara Suresi, 201"
        ),
        DuaItem(
            "yemek_1", "Yemek Duaları", "Yemekten Sonra Şükür Duası",
            "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            "Elhamdülillâhillezî et'amenâ ve sekânâ ve cealenâ müslimîn.",
            "Bizi yediren, içiren ve Müslümanlardan kılan Allah'a hamd olsun.",
            "Ebû Dâvûd, Et'ime, 52; Tirmizî, Daavât, 56"
        ),
        DuaItem(
            "yolculuk_1", "Yolculuk Duaları", "Sefer ve Yolculuk Duası",
            "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            "Sübhânellezî sehhara lenâ hâzâ ve mâ künnâ lehû mukrinîn ve innâ ilâ rabbinâ lemünkalibûn.",
            "Bunu bizim hizmetimize veren Allah'ın şanı yücedir; yoksa biz buna güç yetiremezdik. Şüphesiz biz Rabbimize döneceğiz.",
            "Zuhruf Suresi, 13-14; Müslim, Hac, 425"
        ),
        DuaItem(
            "uyku_1", "Uyku Duaları", "Uyku Öncesi Duası",
            "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            "Bismikellâhümme emûtü ve ahyâ.",
            "Allah'ım! Senin isminle ölür (uyur) ve senin isminle dirilirim (uyanırım).",
            "Buhârî, Daavât, 7"
        ),
        DuaItem(
            "sifa_1", "Şifa Duaları", "Şifa ve Afiyet Duası",
            "أَذْهِبِ الْبَأْسَ رَبَّ النَّاسِ وَاشْفِ أَنْتَ الشَّافِي لَا شِفَاءَ إِلَّا شِفَاؤُكَ شِفَاءً لَا يُغَادِرُ سَقَمًا",
            "Ezhibil-be'se rabben-nâs, veşfi enteş-şâfî, lâ şifâe illâ şifâük, şifâen lâ yuğâdiru sekamâ.",
            "Ey insanların Rabbi! Hastalığı gider, şifa ver. Şifa veren ancak sensin. Senin şifandan başka şifa yoktur; hiçbir hastalık bırakmayan şifa ver.",
            "Buhârî, Merdâ, 20; Müslim, Selâm, 46"
        ),
        DuaItem(
            "istigfar_1", "İstiğfar", "Seyyidü'l-İstiğfar",
            "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ خَلَقْتَنِي وَأَنَا عَبْدُكَ",
            "Allâhümme ente rabbî lâ ilâhe illâ ente halaktenî ve ene abdüke...",
            "Allah'ım! Sen benim Rabbimsin, senden başka ilah yoktur. Beni sen yarattın, ben senin kulunum. Gücüm yettiğince sana verdiğim söz ve ahdim üzereyim. Günahlarımı bağışla.",
            "Buhârî, Daavât, 2"
        ),
        DuaItem(
            "tesbihat_1", "Tesbihat", "Namaz Sonrası Tesbihat",
            "سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَاللَّهُ أَكْبَرُ",
            "Sübhânallâhi velhamdülillâhi vallâhu ekber.",
            "Allah noksanlıklardan münezzehtir, hamd Allah'adır ve Allah en büyüktür (33'er kez).",
            "Müslim, Mesâcid, 146"
        ),
        DuaItem(
            "gunluk_1", "Günlük Dualar", "Sıkıntı ve Huzur Duası",
            "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
            "Rabbişrah lî sadrî ve yessir lî emrî.",
            "Rabbim! Göğsüme genişlik ver ve işimi kolaylaştır.",
            "Tâhâ Suresi, 25-26"
        ),
        DuaItem(
            "gunluk_2", "Günlük Dualar", "İftar Duası",
            "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            "Zehebez-zameu vebtelletil-urûku ve sebetel-ecru inşâallâh.",
            "Susuzluk gitti, damarlar ıslandı ve inşallah ecir sabit oldu.",
            "Ebû Dâvûd, Savm, 22"
        )
    )

    val hadiths: List<HadithItem> = listOf(
        HadithItem(
            "h1", "Niyet ve Amel",
            "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
            "Ameller ancak niyetlere göre değer kazanır. Herkes için ancak niyet ettiği şey vardır.",
            "Buhârî, Bed'ü'l-Vahy, 1; Müslim, İmâre, 155"
        ),
        HadithItem(
            "h2", "Müslümanın Güzel Ahlakı",
            "الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            "Müslüman, diğer Müslümanların elinden ve dilinden güvende olduğu kimsedir.",
            "Buhârî, Îmân, 4; Müslim, Îmân, 64"
        ),
        HadithItem(
            "h3", "Kolaylaştırmak ve Müjdelemek",
            "يَسِّرُوا وَلَا تُعَسِّرُوا وَبَشِّرُوا وَلَا تُنَفِّرُوا",
            "Kolaylaştırınız, zorlaştırmayınız; müjdeleyiniz, nefret ettirmeyiniz.",
            "Buhârî, İlim, 11; Müslim, Cihâd, 6"
        ),
        HadithItem(
            "h4", "Güler Yüz ve Sadaka",
            "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            "Kardeşinin yüzüne tebessüm etmen senin için bir sadakadır.",
            "Tirmizî, Birr, 36"
        ),
        HadithItem(
            "h5", "Merhamet",
            "مَنْ لَا يَرْحَمُ لَا يُرْحَمُ",
            "Merhamet etmeyene merhamet olunmaz.",
            "Buhârî, Edeb, 18; Müslim, Fedâil, 65"
        ),
        HadithItem(
            "h6", "İyilikte Devamlılık",
            "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            "Allah katında amellerin en sevimli olanı, az da olsa devamlı yapılanıdır.",
            "Buhârî, Rikâk, 18; Müslim, Müsâfirîn, 218"
        ),
        HadithItem(
            "h7", "Komşu Hakkı",
            "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيُكْرِمْ جَارَهُ",
            "Allah'a ve ahiret gününe iman eden kimse komşusuna ikramda bulunsun.",
            "Buhârî, Edeb, 31; Müslim, Îmân, 74"
        )
    )

    val dailyVerses: List<DailyVerseItem> = listOf(
        DailyVerseItem(
            "İnşirâh", 6,
            "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            "Şüphesiz güçlükle beraber bir kolaylık vardır."
        ),
        DailyVerseItem(
            "Bakara", 286,
            "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            "Allah hiçbir kimseye gücünün yeteceğinden fazlasını yüklemez."
        ),
        DailyVerseItem(
            "Ra'd", 28,
            "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            "Bilesiniz ki kalpler ancak Allah'ı anmakla huzur bulur."
        ),
        DailyVerseItem(
            "Bakara", 152,
            "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            "Öyleyse siz beni anın ki ben de sizi anayım; bana şükredin, nankörlük etmeyin."
        ),
        DailyVerseItem(
            "İbrâhîm", 7,
            "لَئِنْ شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            "Eğer şükrederseniz elbette size nimetimi artırırım."
        )
    )

    val defaultZikirs: List<ZikirItemEntity> = listOf(
        ZikirItemEntity(title = "Sübhanallah", arabicText = "سُبْحَانَ اللَّهِ", meaning = "Allah her türlü noksanlıktan münezzehtir.", defaultTarget = 33),
        ZikirItemEntity(title = "Elhamdülillah", arabicText = "الْحَمْدُ لِلَّهِ", meaning = "Hamd yalnızca Allah'a mahsustur.", defaultTarget = 33),
        ZikirItemEntity(title = "Allahu Ekber", arabicText = "اللَّهُ أَكْبَرُ", meaning = "Allah en büyüktür.", defaultTarget = 33),
        ZikirItemEntity(title = "Estağfirullah", arabicText = "أَسْتَغْفِرُ اللَّهَ", meaning = "Allah'tan bağışlanma dilerim.", defaultTarget = 99),
        ZikirItemEntity(title = "Salavat-ı Şerife", arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", meaning = "Allah'ım, Efendimiz Muhammed'e salât eyle.", defaultTarget = 99),
        ZikirItemEntity(title = "Lâ ilâhe illallah", arabicText = "لَا إِلَهَ إِلَّا اللَّهُ", meaning = "Allah'tan başka ilah yoktur.", defaultTarget = 99)
    )

    val defaultReminders: List<ReminderEntity> = listOf(
        ReminderEntity(title = "Cuma Namazı Hazırlığı", category = "Cuma", hour = 11, minute = 45, daysMask = "5", enabled = true),
        ReminderEntity(title = "Sabah Zikri", category = "Sabah Zikri", hour = 7, minute = 30, daysMask = "1,2,3,4,5,6,7", enabled = false),
        ReminderEntity(title = "Akşam Zikri", category = "Akşam Zikri", hour = 18, minute = 30, daysMask = "1,2,3,4,5,6,7", enabled = false),
        ReminderEntity(title = "Teheccüd Vakti", category = "Teheccüd", hour = 4, minute = 0, daysMask = "1,2,3,4,5,6,7", enabled = false),
        ReminderEntity(title = "Sahur Hatırlatıcısı", category = "Sahur", hour = 4, minute = 15, daysMask = "1,2,3,4,5,6,7", enabled = false)
    )

    val turkeyCities: List<CityOption> = listOf(
        CityOption("İstanbul", "Fatih", 41.0082, 28.9784),
        CityOption("İstanbul", "Üsküdar", 41.0235, 29.0152),
        CityOption("Ankara", "Çankaya", 39.9208, 32.8541),
        CityOption("İzmir", "Konak", 38.4192, 27.1287),
        CityOption("Bursa", "Osmangazi", 40.1885, 29.0610),
        CityOption("Antalya", "Muratpaşa", 36.8969, 30.7133),
        CityOption("Konya", "Selçuklu", 37.8746, 32.4932),
        CityOption("Adana", "Seyhan", 37.0000, 35.3213),
        CityOption("Şanlıurfa", "Haliliye", 37.1674, 38.7955),
        CityOption("Gaziantep", "Şahinbey", 37.0662, 37.3833),
        CityOption("Kayseri", "Melikgazi", 38.7312, 35.4787),
        CityOption("Trabzon", "Ortahisar", 41.0027, 39.7168),
        CityOption("Samsun", "İlkadım", 41.2867, 36.3300),
        CityOption("Tokat", "Turhal", 40.3864, 36.0825),
        CityOption("Tokat", "Merkez", 40.3167, 36.5500),
        CityOption("Erzurum", "Yakutiye", 39.9043, 41.2679),
        CityOption("Diyarbakır", "Sur", 37.9144, 40.2306),
        CityOption("Eskişehir", "Odunpazarı", 39.7767, 30.5206),
        CityOption("Mersin", "Yenişehir", 36.8000, 34.6333),
        CityOption("Kocaeli", "İzmit", 40.7654, 29.9408),
        CityOption("Sakarya", "Adapazarı", 40.7569, 30.3781),
        CityOption("Denizli", "Pamukkale", 37.7765, 29.0864),
        CityOption("Malatya", "Battalgazi", 38.3552, 38.3095),
        CityOption("Van", "İpekyolu", 38.4942, 43.3800),
        CityOption("Sivas", "Merkez", 39.7477, 37.0179),
        CityOption("Manisa", "Şehzadeler", 38.6191, 27.4289),
        CityOption("Balıkesir", "Karesi", 39.6484, 27.8826),
        CityOption("Kahramanmaraş", "Onikişubat", 37.5858, 36.9371),
        CityOption("Hatay", "Antakya", 36.2023, 36.1613),
        CityOption("Mardin", "Artuklu", 37.3122, 40.7351),
        CityOption("Edirne", "Merkez", 41.6771, 26.5557),
        CityOption("Çanakkale", "Merkez", 40.1553, 26.4142),
        CityOption("Rize", "Merkez", 41.0201, 40.5234),
        CityOption("Mekke", "Mescid-i Haram", 21.4225, 39.8262),
        CityOption("Medine", "Mescid-i Nebevî", 24.4672, 39.6112),
        CityOption("Kudüs", "Mescid-i Aksâ", 31.7761, 35.2358)
    )

    fun offlineFallbackVerses(surahNumber: Int): List<QuranVerseCacheEntity> = when (surahNumber) {
        1 -> listOf(
            QuranVerseCacheEntity(1, 1, "tr.diyanet", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Rahmân ve Rahîm olan Allah'ın adıyla.", 1, 1),
            QuranVerseCacheEntity(1, 2, "tr.diyanet", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Hamd, âlemlerin Rabbi Allah'a mahsustur.", 1, 1),
            QuranVerseCacheEntity(1, 3, "tr.diyanet", "الرَّحْمَٰنِ الرَّحِيمِ", "O, Rahmân'dır ve Rahîm'dir.", 1, 1),
            QuranVerseCacheEntity(1, 4, "tr.diyanet", "مَالِكِ يَوْمِ الدِّينِ", "Din (hesap) gününün tek sahibidir.", 1, 1),
            QuranVerseCacheEntity(1, 5, "tr.diyanet", "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "(Rabbimiz!) Yalnız sana ibadet eder ve yalnız senden yardım dileriz.", 1, 1),
            QuranVerseCacheEntity(1, 6, "tr.diyanet", "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Bizi dosdoğru yola ilet;", 1, 1),
            QuranVerseCacheEntity(1, 7, "tr.diyanet", "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "Kendilerine nimet verdiklerinin yoluna; gazaba uğrayanların ve sapkınların yoluna değil.", 1, 1)
        )
        112 -> listOf(
            QuranVerseCacheEntity(112, 1, "tr.diyanet", "قُلْ هُوَ اللَّهُ أَحَدٌ", "De ki: O, Allah'tır, bir tektir.", 30, 604),
            QuranVerseCacheEntity(112, 2, "tr.diyanet", "اللَّهُ الصَّمَدُ", "Allah Samed'dir (her şey O'na muhtaçtır, O hiçbir şeye muhtaç değildir).", 30, 604),
            QuranVerseCacheEntity(112, 3, "tr.diyanet", "لَمْ يَلِدْ وَلَمْ يُولَدْ", "O doğurmamış ve doğmamıştır.", 30, 604),
            QuranVerseCacheEntity(112, 4, "tr.diyanet", "وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ", "Hiçbir şey O'na denk ve benzer değildir.", 30, 604)
        )
        103 -> listOf(
            QuranVerseCacheEntity(103, 1, "tr.diyanet", "وَالْعَصْرِ", "Asra yemin olsun ki,", 30, 601),
            QuranVerseCacheEntity(103, 2, "tr.diyanet", "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "İnsan gerçekten ziyan içindedir.", 30, 601),
            QuranVerseCacheEntity(103, 3, "tr.diyanet", "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Bundan ancak iman edip salih amel işleyenler, birbirlerine hakkı ve sabrı tavsiye edenler müstesnadır.", 30, 601)
        )
        108 -> listOf(
            QuranVerseCacheEntity(108, 1, "tr.diyanet", "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Şüphesiz biz sana Kevser'i verdik.", 30, 602),
            QuranVerseCacheEntity(108, 2, "tr.diyanet", "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Öyleyse Rabbin için namaz kıl ve kurban kes.", 30, 602),
            QuranVerseCacheEntity(108, 3, "tr.diyanet", "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Doğrusu sana buğzeden, soyu kesik olanın ta kendisidir.", 30, 602)
        )
        113 -> listOf(
            QuranVerseCacheEntity(113, 1, "tr.diyanet", "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "De ki: Sabahın Rabbine sığınırım;", 30, 604),
            QuranVerseCacheEntity(113, 2, "tr.diyanet", "مِن شَرِّ مَا خَلَقَ", "Yarattığı şeylerin şerrinden,", 30, 604),
            QuranVerseCacheEntity(113, 3, "tr.diyanet", "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Karanlığı çöktüğü zaman gecenin şerrinden,", 30, 604),
            QuranVerseCacheEntity(113, 4, "tr.diyanet", "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Düğümlere üfleyenlerin şerrinden,", 30, 604),
            QuranVerseCacheEntity(113, 5, "tr.diyanet", "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Ve haset ettiği zaman hasetçinin şerrinden.", 30, 604)
        )
        114 -> listOf(
            QuranVerseCacheEntity(114, 1, "tr.diyanet", "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "De ki: İnsanların Rabbine sığınırım;", 30, 604),
            QuranVerseCacheEntity(114, 2, "tr.diyanet", "مَلِكِ النَّاسِ", "İnsanların hükümdarına,", 30, 604),
            QuranVerseCacheEntity(114, 3, "tr.diyanet", "إِلَٰهِ النَّاسِ", "İnsanların ilahına;", 30, 604),
            QuranVerseCacheEntity(114, 4, "tr.diyanet", "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Sinsi vesvesecinin şerrinden;", 30, 604),
            QuranVerseCacheEntity(114, 5, "tr.diyanet", "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "O ki insanların göğüslerine vesvese verir;", 30, 604),
            QuranVerseCacheEntity(114, 6, "tr.diyanet", "مِنَ الْجِنَّةِ وَالنَّاسِ", "Gerek cinlerden, gerek insanlardan.", 30, 604)
        )
        else -> emptyList()
    }
}
