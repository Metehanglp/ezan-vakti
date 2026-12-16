package com.ezanvakti.app.ui.navigation

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Ana Sayfa")
    data object PrayerTimes : Screen("prayer_times", "Namaz")
    data object Quran : Screen("quran", "Kur'an")
    data object Qibla : Screen("qibla", "Kıble")
    data object Profile : Screen("profile", "Profil")

    data object Zikirmatik : Screen("zikirmatik", "Zikirmatik")
    data object DuasHadiths : Screen("duas_hadiths", "Dualar ve Hadisler")
    data object Esma : Screen("esma", "Esmâü'l Hüsnâ")
    data object CalendarRamadan : Screen("calendar_ramadan", "Hicri Takvim ve Ramazan")
    data object Weather : Screen("weather", "Hava Durumu")
    data object Zakat : Screen("zakat", "Zekât Hesaplayıcı")
    data object NearbyMosques : Screen("nearby_mosques", "Yakın Camiler")
    data object KaabaLive : Screen("kaaba_live", "Kâbe Canlı")
    data object AmelDefteri : Screen("amel_defteri", "Amel Defteri")
    data object Reminders : Screen("reminders", "Hatırlatıcılar")
    data object CommunityFeatures : Screen("community_features", "Dua Kardeşliği ve Hatim")
    data object GlobalSearch : Screen("global_search", "Arama")
}
