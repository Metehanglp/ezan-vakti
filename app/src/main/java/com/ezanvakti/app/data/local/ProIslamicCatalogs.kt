package com.ezanvakti.app.data.local

data class OfflineQaEntry(
    val keywords: List<String>,
    val category: String,
    val title: String,
    val answer: String,
    val source: String,
    val mezhepNote: String = ""
)

data class QuizQuestion(
    val id: String,
    val category: String,
    val difficulty: String, // Kolay, Orta, Zor
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val source: String
)

data class HistoryEntry(
    val id: String,
    val category: String, // Peygamberler, Sahabeler, Olaylar, Medeniyet
    val period: String,
    val title: String,
    val summary: String,
    val detail: String,
    val certaintyLabel: String, // "Kur'an ve Sahih Kaynak", "Tarihsel Rivayet"
    val source: String
)

data class WordByWordItem(
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val root: String = ""
)

data class WordByWordAyah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val fullTurkish: String,
    val words: List<WordByWordItem>
)

object ProIslamicCatalogs {

    val qaKnowledgeBase: List<OfflineQaEntry> = listOf(
        OfflineQaEntry(
            keywords = listOf("abdest", "farz", "farzları", "abdest nasıl"),
            category = "Abdest",
            title = "Abdestin Farzları",
            answer = "Kur'an-ı Kerim'de abdestin dört temel farzı bildirilir: 1) Yüzü yıkamak, 2) Elleri dirseklerle beraber yıkamak, 3) Başın bir kısmını meshetmek, 4) Ayakları topuklarla beraber yıkamak.",
            source = "Mâide Suresi, 6",
            mezhepNote = "Hanefî mezhebinde başın dörtte birini meshetmek farzdır. Şâfiî mezhebinde niyet ve tertip (sıraya uymak) de farzdır. Mâlikî ve Hanbelî mezheplerinde başın tamamının meshedilmesi gerekir."
        ),
        OfflineQaEntry(
            keywords = listOf("gusül", "boy abdesti", "gusul", "cünüp"),
            category = "Gusül",
            title = "Guslün Farzları",
            answer = "Gusül (boy abdesti) Hanefî mezhebine göre üç farzdan oluşur: 1) Ağza su verip çalkalamak (mazmaza), 2) Burna su çekip temizlemek (istinşak), 3) Bütün vücudu kuru yer kalmayacak şekilde yıkamak.",
            source = "Mâide Suresi, 6; Buhârî, Gusül, 1",
            mezhepNote = "Şâfiî mezhebinde ağız ve burun yıkamak sünnet olup niyet etmek ve bütün vücudu yıkamak farzdır."
        ),
        OfflineQaEntry(
            keywords = listOf("namaz", "vakit", "rekât", "rekat", "kaç rekat"),
            category = "Namaz",
            title = "Beş Vakit Namazın Rekât Sayıları",
            answer = "Sabah: 2 sünnet + 2 farz (4). Öğle: 4 ilk sünnet + 4 farz + 2 son sünnet (10). İkindi: 4 sünnet + 4 farz (8). Akşam: 3 farz + 2 sünnet (5). Yatsı: 4 ilk sünnet + 4 farz + 2 son sünnet + 3 vitir (13).",
            source = "İsra Suresi, 78; Buhârî, Mevâkît, 1",
            mezhepNote = "Vitir namazı Hanefî mezhebine göre vâcip, Şâfiî, Mâlikî ve Hanbelî mezheplerine göre müekked sünnettir."
        ),
        OfflineQaEntry(
            keywords = listOf("kaza", "kılmadığım", "borç", "kaza namazı"),
            category = "Namaz",
            title = "Kaza Namazı",
            answer = "Vaktinde kılınamayan farz namazların ve Hanefî mezhebine göre vitir namazının daha sonra kılınması gerekir. Sünnet namazların (sabah namazının aynı gün zevalden önce kılınan sünneti hariç) kazası yapılmaz. Kaza borcu olan kimse kıldığı her kaza namazında hangi vaktin kazasına niyet ettiğini kalben belirlemelidir.",
            source = "Buhârî, Mevâkît, 37; Müslim, Mesâcid, 314",
            mezhepNote = "Şâfiî mezhebinde özürsüz terk edilen namazların vakit kaybetmeden kaza edilmesi gerekir."
        ),
        OfflineQaEntry(
            keywords = listOf("oruç", "bozan", "bozar", "ramazan", "fidye", "kefaret"),
            category = "Oruç",
            title = "Orucun Temel Hükümleri",
            answer = "İmsak vaktinden gün batımına kadar yeme, içme ve cinsel ilişkiden uzak durmak orucun temelidir. Unutarak yemek veya içmek orucu bozmaz; hatırlandığı anda bırakılıp oruca devam edilir. Hastalık veya yolculuk sebebiyle tutulamayan oruçlar gününe gün kaza edilir; iyileşme ümidi olmayan hastalar ve çok yaşlılar her gün için fidye verir.",
            source = "Bakara Suresi, 183-185; Buhârî, Savm, 26",
            mezhepNote = "Mâlikî mezhebinde unutarak yemek orucu bozsa da kefaret gerekmez, kaza edilir."
        ),
        OfflineQaEntry(
            keywords = listOf("zekat", "zekât", "nisap", "oran", "kırkta bir"),
            category = "Zekât",
            title = "Zekât Kimlere Farzdır ve Oranı Nedir?",
            answer = "Zekât; Müslüman, akıl bâliğ, hür ve temel ihtiyaçları ile borçları dışında nisap miktarı (80,18 gr altın veya eşdeğeri) artıcı mala sahip olup üzerinden bir kamerî yıl geçen kişiye farzdır. Oranı %2,5 (1/40) olup Tevbe Suresi 60. ayette belirtilen sekiz sınıfa verilir.",
            source = "Tevbe Suresi, 60; Bakara Suresi, 43",
            mezhepNote = "Şâfiî mezhebinde kadınların kullandığı makul miktardaki ziynet altınları zekâta tabi değildir; Hanefî mezhebinde nisaba ulaşıyorsa tabidir."
        ),
        OfflineQaEntry(
            keywords = listOf("dua", "kabul", "nasıl dua", "zikir"),
            category = "Dua",
            title = "Duanın Âdâbı",
            answer = "Dua ederken Allah'a hamd ve Peygamber Efendimize (s.a.v.) salât ü selam ile başlamak, ihlaslı olmak, haramdan sakınmak ve kabul edileceğine inanarak ısrarla istemek tavsiye edilir. 'Bana dua edin, size icabet edeyim.' buyurulmuştur.",
            source = "Mü'min Suresi, 60; Ebû Dâvûd, Vitir, 23"
        ),
        OfflineQaEntry(
            keywords = listOf("kuran", "kur'an", "sure", "ayet", "cüz", "tecvid"),
            category = "Kur'an",
            title = "Kur'an-ı Kerim Hakkında Temel Bilgiler",
            answer = "Kur'an-ı Kerim 114 sure, 30 cüz ve yaygın kabule (Kûfe sayımına) göre 6.236 ayetten oluşur. İlk indirilen ayetler Alak Suresi'nin ilk beş ayetidir. Peygamber Efendimize (s.a.v.) yaklaşık 23 yıllık sürede vahyedilmiştir.",
            source = "Alak Suresi, 1-5; Hicr Suresi, 9"
        ),
        OfflineQaEntry(
            keywords = listOf("hicret", "tarih", "bedir", "uhud", "hendek", "mekke", "medine"),
            category = "İslam Tarihi",
            title = "Hicret ve İlk Dönem",
            answer = "Hicret, 622 yılında Hz. Muhammed (s.a.v.) ve Müslümanların Mekke'den Medine'ye göçüdür ve Hicrî takvimin başlangıcı kabul edilir. Medine döneminde Mescid-i Nebevî inşa edilmiş, Muhacir ve Ensar kardeşliği kurulmuş ve Medine Sözleşmesi hazırlanmıştır.",
            source = "Tevbe Suresi, 40; İbn Hişâm, es-Sîre"
        ),
        OfflineQaEntry(
            keywords = listOf("iman", "şart", "şartları", "islamın şartı", "beş şart"),
            category = "Temel Bilgiler",
            title = "İmanın ve İslam'ın Şartları",
            answer = "İslam'ın 5 şartı: Kelime-i şehadet getirmek, namaz kılmak, zekât vermek, oruç tutmak ve gücü yetenler için hacca gitmektir. İmanın 6 şartı: Allah'a, meleklerine, kitaplarına, peygamberlerine, ahiret gününe, kaza ve kadere iman etmektir.",
            source = "Buhârî, Îmân, 1-2; Müslim, Îmân, 1"
        )
    )

    fun answerQuestion(question: String): Pair<String, String> {
        val normalized = question.lowercase()
        val match = qaKnowledgeBase.maxByOrNull { entry ->
            entry.keywords.count { kw -> normalized.contains(kw) }
        }
        val score = match?.keywords?.count { kw -> normalized.contains(kw) } ?: 0
        return if (match != null && score > 0) {
            val mezhepPart = if (match.mezhepNote.isNotBlank()) "\n\nMezhep Farklılıkları: ${match.mezhepNote}" else ""
            "${match.title}\n\n${match.answer}$mezhepPart" to "Kaynak: ${match.source}"
        } else {
            "Bu soru çevrimdışı doğrulanmış bilgi kütüphanesinde doğrudan eşleşmedi. Güvenilir olmayan veya uydurma bilgi üretmemek için kesin bir hüküm vermiyorum.\n\nDeneyebileceğiniz konular: abdest, gusül, namaz rekâtları, kaza namazı, oruç, zekât, dua, Kur'an, hicret, iman ve İslam'ın şartları. Karmaşık fıkhî meseleler için Diyanet İşleri Başkanlığı Din İşleri Yüksek Kurulu fetva hattına (ALO 190) başvurabilirsiniz." to "Doğrulanmış çevrimdışı mod (harici ücretli AI API anahtarı içermez)"
        }
    }

    val quizCategories = listOf(
        "Tümü", "Kur'an-ı Kerim", "Peygamberler Tarihi", "İslam Tarihi",
        "Sahabeler", "İbadetler", "Hadisler", "Temel Bilgiler"
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion("q1", "Kur'an-ı Kerim", "Kolay", "Kur'an-ı Kerim'de toplam kaç sure vardır?", listOf("112", "114", "116", "120"), 1, "Kur'an-ı Kerim Fâtiha ile başlayıp Nâs ile biten 114 sureden oluşur.", "Kur'an-ı Kerim"),
        QuizQuestion("q2", "Kur'an-ı Kerim", "Kolay", "İlk indirilen ayetler hangi sureye aittir?", listOf("Fâtiha", "Müddessir", "Alak", "Bakara"), 2, "Hira mağarasında ilk inen vahiy Alak Suresi'nin ilk beş ayetidir.", "Buhârî, Bed'ü'l-Vahy, 3"),
        QuizQuestion("q3", "Kur'an-ı Kerim", "Orta", "Kur'an-ı Kerim'in en uzun suresi hangisidir?", listOf("Âl-i İmrân", "Nisâ", "Bakara", "En'âm"), 2, "Bakara Suresi 286 ayet ile Kur'an'ın en uzun suresidir.", "Kur'an-ı Kerim"),
        QuizQuestion("q4", "Kur'an-ı Kerim", "Zor", "Hangi sure besmele ile başlamaz?", listOf("Enfâl", "Tevbe", "Yûnus", "Hûd"), 1, "Kur'an'da başında besmele bulunmayan tek sure Tevbe Suresi'dir.", "Kur'an-ı Kerim"),
        QuizQuestion("q5", "Peygamberler Tarihi", "Kolay", "İnsanlığın ilk atası ve ilk peygamber kimdir?", listOf("Hz. Nûh", "Hz. Âdem", "Hz. İdrîs", "Hz. İbrâhîm"), 1, "İlk insan ve ilk peygamber Hz. Âdem'dir (a.s.).", "Bakara Suresi, 30-37"),
        QuizQuestion("q6", "Peygamberler Tarihi", "Orta", "Kur'an'da 'Halîlullah' (Allah'ın dostu) olarak anılan peygamber kimdir?", listOf("Hz. Mûsâ", "Hz. İbrâhîm", "Hz. Îsâ", "Hz. Dâvûd"), 1, "Nisâ Suresi 125. ayette Allah'ın Hz. İbrâhîm'i dost edindiği bildirilir.", "Nisâ Suresi, 125"),
        QuizQuestion("q7", "Peygamberler Tarihi", "Zor", "Zebûr adlı ilahi kitap hangi peygambere indirilmiştir?", listOf("Hz. Mûsâ", "Hz. Îsâ", "Hz. Dâvûd", "Hz. Süleymân"), 2, "Zebûr, Hz. Dâvûd'a (a.s.) indirilmiştir.", "İsrâ Suresi, 55"),
        QuizQuestion("q8", "İslam Tarihi", "Kolay", "Hicrî takvimin başlangıcı hangi olaydır?", listOf("Mekke'nin Fethi", "Hicret (622)", "Bedir Savaşı", "Veda Hutbesi"), 1, "Hz. Ömer döneminde 622 Hicret olayı takvim başlangıcı kabul edilmiştir.", "İslam Tarihi"),
        QuizQuestion("q9", "İslam Tarihi", "Orta", "Müslümanların ilk büyük askerî zaferi hangisidir?", listOf("Uhud", "Hendek", "Bedir", "Hayber"), 2, "Bedir Savaşı (624), Müslümanların ilk büyük zaferidir.", "Âl-i İmrân Suresi, 123"),
        QuizQuestion("q10", "İslam Tarihi", "Zor", "Hudeybiye Antlaşması hangi yılda yapılmıştır?", listOf("624", "626", "628", "630"), 2, "Hudeybiye Antlaşması Hicret'in 6. yılında (628) imzalanmıştır.", "Buhârî, Şurût, 15"),
        QuizQuestion("q11", "Sahabeler", "Kolay", "İlk halife olan sahabe kimdir?", listOf("Hz. Ömer", "Hz. Ebû Bekir", "Hz. Osman", "Hz. Ali"), 1, "Hz. Muhammed'in (s.a.v.) vefatından sonra ilk halife Hz. Ebû Bekir (r.a.) olmuştur.", "İslam Tarihi"),
        QuizQuestion("q12", "Sahabeler", "Orta", "Adaletiyle tanınan ve 'Fârûk' lakabıyla anılan halife kimdir?", listOf("Hz. Ömer", "Hz. Osman", "Hz. Ali", "Hz. Ebû Bekir"), 0, "Hak ile batılı ayıran anlamındaki 'el-Fârûk' lakabı Hz. Ömer'e verilmiştir.", "İslam Tarihi"),
        QuizQuestion("q13", "İbadetler", "Kolay", "Zekât oranı altın ve nakit parada yüzde kaçtır?", listOf("%1", "%2,5", "%5", "%10"), 1, "Zekât oranı kırkta bir, yani %2,5'tir.", "Tevbe Suresi, 60; Fıkıh"),
        QuizQuestion("q14", "İbadetler", "Orta", "Hanefî mezhebine göre abdestte başın ne kadarını meshetmek farzdır?", listOf("Tamamını", "Yarısını", "Dörtte birini", "Üçte birini"), 2, "Hanefî mezhebinde başın dörtte birini meshetmek farzdır.", "Mâide Suresi, 6; Fıkıh"),
        QuizQuestion("q15", "Hadisler", "Kolay", "'Ameller ancak niyetlere göredir' hadisi hangi temel kaynakta yer alır?", listOf("Buhârî ve Müslim", "Sadece Nesâî", "Sadece İbn Mâce", "Muvatta"), 0, "Bu meşhur hadis Kütüb-i Sitte'nin başında, Buhârî ve Müslim'de yer alır.", "Buhârî, Bed'ü'l-Vahy, 1"),
        QuizQuestion("q16", "Hadisler", "Orta", "'Kolaylaştırınız, zorlaştırmayınız...' hadisinde devamındaki ifade nedir?", listOf("Susunuz", "Müjdeleyiniz, nefret ettirmeyiniz", "Acele ediniz", "Geri durunuz"), 1, "Hadisin devamı 'müjdeleyiniz, nefret ettirmeyiniz' şeklindedir.", "Buhârî, İlim, 11"),
        QuizQuestion("q17", "Temel Bilgiler", "Kolay", "İslam'ın şartları kaç tanedir?", listOf("4", "5", "6", "7"), 1, "İslam'ın şartı 5, imanın şartı 6 tanedir.", "Müslim, Îmân, 1"),
        QuizQuestion("q18", "Temel Bilgiler", "Orta", "Aşağıdakilerden hangisi 'Kadir Gecesi'nin önemini anlatan suredir?", listOf("Kadir Suresi", "İhlâs Suresi", "Asr Suresi", "Fîl Suresi"), 0, "Kadir Suresi, bu gecenin bin aydan hayırlı olduğunu bildirir.", "Kadir Suresi, 1-5")
    )

    val historyEntries: List<HistoryEntry> = listOf(
        HistoryEntry("h_adam", "Peygamberler", "İlk Dönem", "Hz. Âdem (a.s.)", "İlk insan ve ilk peygamber.", "Allah'ın yeryüzünde halife olarak yarattığı ilk insan ve peygamberdir. Kur'an'da tövbesinin kabul edildiği ve insanlığa hidayet verildiği anlatılır.", "Kur'an ve Sahih Kaynak", "Bakara, 30-37"),
        HistoryEntry("h_nuh", "Peygamberler", "İlk Dönem", "Hz. Nûh (a.s.)", "Tufan ve tevhid mücadelesi.", "Kavmini uzun yıllar boyunca tevhide davet etmiş, inkâr edenlerin tufanda helak olması sırasında iman edenlerle gemide kurtulmuştur.", "Kur'an ve Sahih Kaynak", "Hûd, 25-48; Nûh Suresi"),
        HistoryEntry("h_ibrahim", "Peygamberler", "İlk Dönem", "Hz. İbrâhîm (a.s.)", "Tevhidin öncüsü ve Kâbe'nin inşası.", "Oğlu Hz. İsmâil ile birlikte Mekke'de Kâbe'nin temellerini yükseltmiş, putperestliğe karşı mücadele etmiştir.", "Kur'an ve Sahih Kaynak", "Bakara, 127; Enbiyâ, 51-70"),
        HistoryEntry("h_musa", "Peygamberler", "İsrâiloğulları Dönemi", "Hz. Mûsâ (a.s.)", "Tevrat'ın verildiği peygamber.", "Firavun'un zulmüne karşı durmuş, İsrâiloğulları'nı Mısır'dan çıkarmış ve Tûr dağında vahye muhatap olmuştur.", "Kur'an ve Sahih Kaynak", "Tâhâ, 9-98; Kasas Suresi"),
        HistoryEntry("h_isa", "Peygamberler", "İncil Dönemi", "Hz. Îsâ (a.s.)", "İncil'in verildiği peygamber.", "Hz. Meryem'den mucizevî şekilde dünyaya gelmiş, Allah'ın izniyle çeşitli mucizeler göstermiştir.", "Kur'an ve Sahih Kaynak", "Meryem, 16-36; Âl-i İmrân, 45-55"),
        HistoryEntry("h_muhammed", "Peygamberler", "571 – 632", "Hz. Muhammed (s.a.v.)", "Son peygamber ve rahmet elçisi.", "571'de Mekke'de doğmuş, 610'da ilk vahyi almış, 622'de Medine'ye hicret etmiş ve 632'de Veda Hutbesi'nin ardından vefat etmiştir.", "Kur'an ve Sahih Kaynak", "Ahzâb, 40; Enbiyâ, 107"),
        HistoryEntry("s_ebubekir", "Sahabeler", "573 – 634", "Hz. Ebû Bekir (r.a.)", "Sıddîk ve ilk halife.", "İslam'ı ilk kabul eden yetişkin erkeklerden olup hicrette Peygamberimize yol arkadaşlığı yapmış, hilafeti döneminde Kur'an'ın cem'ini başlatmıştır.", "Kur'an ve Sahih Kaynak", "Tevbe, 40; Buhârî"),
        HistoryEntry("s_omer", "Sahabeler", "584 – 644", "Hz. Ömer (r.a.)", "Adaletiyle tanınan ikinci halife.", "Hilafeti döneminde adalet teşkilatı, divan sistemi ve Hicrî takvim uygulaması başlatılmıştır.", "Tarihsel Rivayet", "İbn Kesîr, el-Bidâye"),
        HistoryEntry("e_hicret", "Olaylar", "622", "Medine'ye Hicret", "İslam devletinin ve takvimin başlangıcı.", "Mekkeli müşriklerin baskılarından sonra Müslümanların Medine'ye göçü; Mescid-i Nebevî'nin inşası ve Ensar-Muhacir kardeşliği.", "Kur'an ve Sahih Kaynak", "Tevbe, 40; Siyer"),
        HistoryEntry("e_bedir", "Olaylar", "624", "Bedir Savaşı", "İlk büyük askerî karşılaşma.", "Ramazan ayında gerçekleşen Bedir Savaşı'nda Müslümanlar sayıca az olmalarına rağmen zafer kazanmıştır.", "Kur'an ve Sahih Kaynak", "Enfâl Suresi; Âl-i İmrân, 123"),
        HistoryEntry("e_fetih", "Olaylar", "630", "Mekke'nin Fethi", "Kansız fetih ve genel af.", "Hz. Muhammed (s.a.v.) Mekke'ye girerek Kâbe'yi putlardan temizlemiş ve Mekke halkına genel af ilan etmiştir.", "Tarihsel Rivayet", "Fetih Suresi; İbn Hişâm"),
        HistoryEntry("m_beytulhikme", "Medeniyet", "9. Yüzyıl", "Beytü'l-Hikme ve İlim Çağı", "Bağdat'ta tercüme ve bilim merkezi.", "Abbâsî halifesi Me'mûn döneminde matematik, astronomi, tıp ve felsefe eserlerinin tercüme edilip geliştirildiği ilim merkezi.", "Tarihsel Rivayet", "İslam Bilim Tarihi")
    )

    val wordByWordAyahs: List<WordByWordAyah> = listOf(
        WordByWordAyah(
            1, 1, "Rahmân ve Rahîm olan Allah'ın adıyla.",
            listOf(
                WordByWordItem("بِسْمِ", "Bismi", "Adıyla", "s-m-v"),
                WordByWordItem("اللَّهِ", "Allâhi", "Allah'ın", "e-l-h"),
                WordByWordItem("الرَّحْمَٰنِ", "Er-Rahmâni", "Rahmân olan", "r-h-m"),
                WordByWordItem("الرَّحِيمِ", "Er-Rahîmi", "Rahîm olan", "r-h-m")
            )
        ),
        WordByWordAyah(
            1, 2, "Hamd, âlemlerin Rabbi Allah'a mahsustur.",
            listOf(
                WordByWordItem("الْحَمْدُ", "El-Hamdu", "Hamd / Övgü", "h-m-d"),
                WordByWordItem("لِلَّهِ", "Lillâhi", "Allah'adır", "e-l-h"),
                WordByWordItem("رَبِّ", "Rabbi", "Rabbi", "r-b-b"),
                WordByWordItem("الْعَالَمِينَ", "El-Âlemîne", "Âlemlerin", "a-l-m")
            )
        ),
        WordByWordAyah(
            1, 3, "O, Rahmân'dır ve Rahîm'dir.",
            listOf(
                WordByWordItem("الرَّحْمَٰنِ", "Er-Rahmâni", "Rahmân", "r-h-m"),
                WordByWordItem("الرَّحِيمِ", "Er-Rahîmi", "Rahîm", "r-h-m")
            )
        ),
        WordByWordAyah(
            1, 4, "Din (hesap) gününün tek sahibidir.",
            listOf(
                WordByWordItem("مَالِكِ", "Mâliki", "Sahibi / Hâkimi", "m-l-k"),
                WordByWordItem("يَوْمِ", "Yevmi", "Günün", "y-v-m"),
                WordByWordItem("الدِّينِ", "Ed-Dîni", "Din / Hesap", "d-y-n")
            )
        ),
        WordByWordAyah(
            1, 5, "Yalnız sana ibadet eder ve yalnız senden yardım dileriz.",
            listOf(
                WordByWordItem("إِيَّاكَ", "İyyâke", "Yalnız sana", ""),
                WordByWordItem("نَعْبُدُ", "Na'budu", "İbadet ederiz", "a-b-d"),
                WordByWordItem("وَإِيَّاكَ", "Ve iyyâke", "Ve yalnız senden", ""),
                WordByWordItem("نَسْتَعِينُ", "Nestaînu", "Yardım dileriz", "a-v-n")
            )
        ),
        WordByWordAyah(
            112, 1, "De ki: O, Allah'tır, bir tektir.",
            listOf(
                WordByWordItem("قُلْ", "Kul", "De ki", "k-v-l"),
                WordByWordItem("هُوَ", "Hüve", "O", ""),
                WordByWordItem("اللَّهُ", "Allâhu", "Allah'tır", "e-l-h"),
                WordByWordItem("أَحَدٌ", "Ehadun", "Bir tektir", "v-h-d")
            )
        ),
        WordByWordAyah(
            112, 2, "Allah Samed'dir (her şey O'na muhtaçtır).",
            listOf(
                WordByWordItem("اللَّهُ", "Allâhu", "Allah", "e-l-h"),
                WordByWordItem("الصَّمَدُ", "Es-Samedu", "Samed'dir", "s-m-d")
            )
        ),
        WordByWordAyah(
            108, 1, "Şüphesiz biz sana Kevser'i verdik.",
            listOf(
                WordByWordItem("إِنَّا", "İnnâ", "Şüphesiz biz", ""),
                WordByWordItem("أَعْطَيْنَاكَ", "A'taynâke", "Sana verdik", "a-t-v"),
                WordByWordItem("الْكَوْثَرَ", "El-Kevsera", "Kevser'i", "k-s-r")
            )
        )
    )
}
