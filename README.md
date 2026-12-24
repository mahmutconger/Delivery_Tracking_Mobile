# Delivery Tracking Mobile

Kuryeler için Android teslimat takip uygulaması. Kurye günlük rotalarını görür, durakları haritada takip eder ve teslimatı fotoğraflı kanıtla tamamlar.

Yönetim paneli ayrı bir projedir: [Delivery Ops Console](https://github.com/mahmutconger/Delivery_Tracking_Web).

## Özellikler

- **Günlük rotalar:** Rotalar ve duraklar Firestore'dan canlı izlenir.
- **Teslimat kanıtı:** CameraX ile çekilen fotoğraf sıkıştırılır ve Firebase Storage'a yüklenir.
- **Çevrimdışı çalışma:** Firestore verisi cihazda önbelleğe alınır. Bekleyen fotoğraflar DataStore'da tutulur, bağlantı gelince WorkManager ile yüklenir.
- **Rota optimizasyonu:** Bekleyen duraklar tahmini süreye göre sıralanır. 12 durağa kadar kesin çözüm (Held-Karp), fazlasında en yakın komşu ve 2-opt kullanılır. Hesap cihazda, kuş uçuşu mesafeye dayalı tahminle yapılır ve bağlantı gerektirmez.
- **Navigasyon:** Önerilen sıra Google Maps bağlantısı olarak açılır, uzun rotalar parçalara bölünür.
- **Harita:** Duraklar Mapbox haritasında gösterilir, rota bölgesi çevrimdışı kullanım için indirilebilir.
- **Konum takibi:** Foreground Service yaklaşık 30 saniyede bir konum ister ve Firestore'a yazar.
- **Hesap:** Firebase Authentication ile kayıt, giriş ve profil.

## Mimari

Proje çok modüllü Clean Architecture ve MVVM ile düzenlenmiştir. Gezinme Fragment tabanlıdır. Rota detayı ve teslimat ekranları Jetpack Compose, diğer ekranlar XML ve ViewBinding kullanır.

| Modül | Görevi |
|---|---|
| `app` | Uygulama girişi, bağımlılık kurulumu ve gezinme |
| `core:common` | Ortak sonuç tipi ve coroutine dispatcher'ları |
| `core:ui` | Tema, ortak bileşenler ve temel ViewModel |
| `domain` | Modeller, repository arayüzleri, use case'ler ve rota optimizasyonu |
| `data` | Firebase, Mapbox ve yerel veri kaynakları |
| `feature:auth` | Giriş ve kayıt |
| `feature:route` | Rota listesi, rota detayı ve profil |
| `feature:tracking` | Konum izni ve konum servisi |
| `feature:delivery` | Teslimat tamamlama ve fotoğraf yükleme |

**Teknolojiler:** Kotlin, Jetpack Compose, XML/ViewBinding, Coroutines, Hilt, Firebase (Auth, Firestore, Storage), WorkManager, DataStore, CameraX, Mapbox

## Kurulum

Gereksinimler: JDK 17, Android SDK 36 ve Android 9 (API 28) veya üzeri bir cihaz.

1. Depoyu klonla.
2. Kendi Firebase projeni kullanacaksan `app/google-services.json` dosyasını değiştir.
3. Mapbox herkese açık anahtarını proje kökündeki `local.properties` dosyasına ekle:

   ```properties
   MAPBOX_PUBLIC_TOKEN=pk.ornek
   ```

4. Uygulamayı derle:

   ```bash
   ./gradlew :app:assembleDebug
   ```

Firestore ve Storage güvenlik kuralları `firestore.rules` ile `storage.rules` dosyalarındadır.

## Testler

```bash
./gradlew test
```

Birim testleri rota optimizasyonunu, kimlik doğrulama use case'lerini ve giriş ile teslimat ViewModel'lerini kapsar.
