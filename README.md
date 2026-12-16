# Ezan Vakti — Android İslami Yaşam Uygulaması

Modern, hızlı, çevrimdışı destekli ve tamamen Türkçe **Kotlin + Jetpack Compose + Material 3** Android uygulaması.

## Teknik Mimari
- **Dil & UI:** Kotlin 2.0.21, Jetpack Compose (BOM 2024.12.01), Material 3
- **SDK:** `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36` (Android 16 uyumlu)
- **Mimari:** MVVM + Repository + Manuel DI (`AppContainer`)
- **Yerel Depolama:** Room (`ezan_vakti.db`) + DataStore Preferences
- **Arka Plan & Ses:** AlarmManager (Kesin zamanlı alarmlar + BootCompletedReceiver), Media3 ExoPlayer (Kur'an kıraat + çevrimdışı indirme)
- **Ağ & API'ler (API Anahtarı Gerektirmez):**
  - Namaz Vakitleri: Aladhan API (Diyanet Method 13) + Çevrimdışı Astronomik Hesaplama (`PrayerTimeCalculator`)
  - Kur'an-ı Kerim: AlQuran.cloud API (114 sure, 6236 ayet, Türkçe mealler) + İslamic Network CDN ses dosyaları
  - Hava Durumu: Open-Meteo API
  - Yakın Camiler: OpenStreetMap Overpass API

## Android Studio'da Açma ve APK Üretme
1. Android Studio (Ladybug / Meerkat veya üzeri) ile `EzanVakti` klasörünü açın.
2. Gradle Sync işleminin tamamlanmasını bekleyin (SDK 36 yüklü değilse SDK Manager'dan Android 16 SDK'sını yükleyin).
3. Hızlı test APK'sı için: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Yayınlanabilir imzalı APK için: **Build > Generate Signed Bundle / APK > APK**, yeni bir `.jks` keystore oluşturup `release` derlemesini alın.

## Sunucu Gerektiren Modüller
- **Dua Kardeşliği** ve **Online Hatim** modülleri gerçek zamanlı çok kullanıcılı senkronizasyon gerektirdiği için sahte yerel demo yerine açıkça **"Sunucu Altyapısı Gerekli (Devre Dışı)"** durumunda bırakılmıştır.
