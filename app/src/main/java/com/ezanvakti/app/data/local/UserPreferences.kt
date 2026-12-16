package com.ezanvakti.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.ezanvakti.app.domain.calc.AsrMadhhab
import com.ezanvakti.app.domain.calc.CalculationMethod
import com.ezanvakti.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ezan_vakti_prefs")

enum class AdhanSoundType(val displayName: String) {
    FULL_ADHAN("Tam Ezan"),
    SHORT_ADHAN("Kısa Ezan"),
    NOTIFICATION("Bildirim Sesi"),
    SILENT("Sessiz Uyarı")
}

data class PrayerNotificationSetting(
    val prayerName: String,
    val enabled: Boolean = true,
    val soundType: AdhanSoundType = AdhanSoundType.NOTIFICATION,
    val preReminderMinutes: Int = 15 // 0, 5, 10, 15, 30
)

data class AppPreferences(
    val cityName: String = "İstanbul",
    val districtName: String = "Fatih",
    val latitude: Double = 41.0082,
    val longitude: Double = 28.9784,
    val calculationMethod: CalculationMethod = CalculationMethod.DIYANET,
    val asrMadhhab: AsrMadhhab = AsrMadhhab.STANDARD,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val accentHex: Long = 0xFFF57C00L,
    val fontScale: Float = 1.0f,
    val arabicFontScale: Float = 1.0f,
    val showTajweedColors: Boolean = true,
    val selectedMealId: String = "tr.diyanet",
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val homeCardOrder: List<String> = listOf(
        "WEATHER", "DAILY_VERSE", "DAILY_HADITH", "DAILY_DUA", "DAILY_ZIKIR", "RELIGIOUS_DAYS", "QUICK_ACTIONS"
    ),
    val hiddenHomeCards: Set<String> = emptySet(),
    val prayerNotifications: Map<String, PrayerNotificationSetting> = mapOf(
        "İmsak" to PrayerNotificationSetting("İmsak", true, AdhanSoundType.NOTIFICATION, 15),
        "Güneş" to PrayerNotificationSetting("Güneş", false, AdhanSoundType.SILENT, 15),
        "Öğle" to PrayerNotificationSetting("Öğle", true, AdhanSoundType.SHORT_ADHAN, 10),
        "İkindi" to PrayerNotificationSetting("İkindi", true, AdhanSoundType.SHORT_ADHAN, 10),
        "Akşam" to PrayerNotificationSetting("Akşam", true, AdhanSoundType.FULL_ADHAN, 15),
        "Yatsı" to PrayerNotificationSetting("Yatsı", true, AdhanSoundType.NOTIFICATION, 10)
    ),
    val languageCode: String = "tr",
    val adsRemovedOption: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val CITY_NAME = stringPreferencesKey("city_name")
        val DISTRICT_NAME = stringPreferencesKey("district_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_MADHHAB = stringPreferencesKey("asr_madhhab")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_HEX = longPreferencesKey("accent_hex")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val ARABIC_FONT_SCALE = floatPreferencesKey("arabic_font_scale")
        val SHOW_TAJWEED = booleanPreferencesKey("show_tajweed")
        val SELECTED_MEAL = stringPreferencesKey("selected_meal")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val HOME_CARD_ORDER = stringPreferencesKey("home_card_order")
        val HIDDEN_HOME_CARDS = stringSetPreferencesKey("hidden_home_cards")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val ADS_REMOVED = booleanPreferencesKey("ads_removed")
    }

    private fun prayerEnabledKey(name: String) = booleanPreferencesKey("notif_enabled_$name")
    private fun prayerSoundKey(name: String) = stringPreferencesKey("notif_sound_$name")
    private fun prayerPreMinKey(name: String) = intPreferencesKey("notif_pre_$name")

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val default = AppPreferences()
        val prayerMap = default.prayerNotifications.mapValues { (name, defSetting) ->
            PrayerNotificationSetting(
                prayerName = name,
                enabled = prefs[prayerEnabledKey(name)] ?: defSetting.enabled,
                soundType = prefs[prayerSoundKey(name)]?.let {
                    runCatching { AdhanSoundType.valueOf(it) }.getOrNull()
                } ?: defSetting.soundType,
                preReminderMinutes = prefs[prayerPreMinKey(name)] ?: defSetting.preReminderMinutes
            )
        }
        AppPreferences(
            cityName = prefs[Keys.CITY_NAME] ?: default.cityName,
            districtName = prefs[Keys.DISTRICT_NAME] ?: default.districtName,
            latitude = prefs[Keys.LATITUDE] ?: default.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: default.longitude,
            calculationMethod = prefs[Keys.CALC_METHOD]?.let {
                runCatching { CalculationMethod.valueOf(it) }.getOrNull()
            } ?: default.calculationMethod,
            asrMadhhab = prefs[Keys.ASR_MADHHAB]?.let {
                runCatching { AsrMadhhab.valueOf(it) }.getOrNull()
            } ?: default.asrMadhhab,
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: default.themeMode,
            accentHex = prefs[Keys.ACCENT_HEX] ?: default.accentHex,
            fontScale = prefs[Keys.FONT_SCALE] ?: default.fontScale,
            arabicFontScale = prefs[Keys.ARABIC_FONT_SCALE] ?: default.arabicFontScale,
            showTajweedColors = prefs[Keys.SHOW_TAJWEED] ?: default.showTajweedColors,
            selectedMealId = prefs[Keys.SELECTED_MEAL] ?: default.selectedMealId,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: default.lastReadSurah,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: default.lastReadAyah,
            homeCardOrder = prefs[Keys.HOME_CARD_ORDER]?.split(",")?.filter { it.isNotBlank() }
                ?: default.homeCardOrder,
            hiddenHomeCards = prefs[Keys.HIDDEN_HOME_CARDS] ?: default.hiddenHomeCards,
            prayerNotifications = prayerMap,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: default.languageCode,
            adsRemovedOption = prefs[Keys.ADS_REMOVED] ?: default.adsRemovedOption
        )
    }

    suspend fun updateLocation(city: String, district: String, lat: Double, lon: Double) {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = city
            it[Keys.DISTRICT_NAME] = district
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
        }
    }

    suspend fun updateCalculationSettings(method: CalculationMethod, madhhab: AsrMadhhab) {
        context.dataStore.edit {
            it[Keys.CALC_METHOD] = method.name
            it[Keys.ASR_MADHHAB] = madhhab.name
        }
    }

    suspend fun updateTheme(mode: ThemeMode, accentHex: Long? = null) {
        context.dataStore.edit {
            it[Keys.THEME_MODE] = mode.name
            if (accentHex != null) it[Keys.ACCENT_HEX] = accentHex
        }
    }

    suspend fun updateFontScales(fontScale: Float, arabicScale: Float) {
        context.dataStore.edit {
            it[Keys.FONT_SCALE] = fontScale.coerceIn(0.85f, 1.35f)
            it[Keys.ARABIC_FONT_SCALE] = arabicScale.coerceIn(0.8f, 1.8f)
        }
    }

    suspend fun updateQuranPrefs(tajweed: Boolean, mealId: String) {
        context.dataStore.edit {
            it[Keys.SHOW_TAJWEED] = tajweed
            it[Keys.SELECTED_MEAL] = mealId
        }
    }

    suspend fun updateLastRead(surah: Int, ayah: Int) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = surah
            it[Keys.LAST_READ_AYAH] = ayah
        }
    }

    suspend fun updatePrayerNotification(setting: PrayerNotificationSetting) {
        context.dataStore.edit {
            it[prayerEnabledKey(setting.prayerName)] = setting.enabled
            it[prayerSoundKey(setting.prayerName)] = setting.soundType.name
            it[prayerPreMinKey(setting.prayerName)] = setting.preReminderMinutes
        }
    }

    suspend fun updateHomeCards(order: List<String>, hidden: Set<String>) {
        context.dataStore.edit {
            it[Keys.HOME_CARD_ORDER] = order.joinToString(",")
            it[Keys.HIDDEN_HOME_CARDS] = hidden
        }
    }

    suspend fun updateLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }
}
