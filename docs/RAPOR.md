# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Yusuf Ali Tosun
**Öğrenci No:** 24010903073
**Tarih:** 17 Aralık 2026
**Kısım 1 Repo URL (BankAccount):** https://github.com/tsnyusufali1/bil002-bankaccount-24010903073
**Kısım 2 Repo URL (Selenium + Cucumber):** https://github.com/tsnyusufali1/bil002-selenium-cucumber-24010903073

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

Checkstyle (`mvn checkstyle:check`) yerel ve GitHub Actions üzerinde çalıştırılarak `src/main/` altındaki sınıflar kontrol edilmiştir.

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | Checkstyle | `AccountService.java:171` | Tam sayı bölmesi (`longValue() * annualRate / 100 / 12`) | Yüksek | Stil hatası vermez ancak mantık hatasıdır (H-10). |
| 2 | Manuel inceleme | `AccountService.java:193` | `target` parametresi kullanılmıyor | Yüksek | Hedef hesap durumu kontrol edilmiyor (H-06). |
| 3 | Checkstyle | `src/main/` geneli | İçe aktarma sırası, girinti (4 boşluk) ve satır uzunluğu (≤120) | Bilgi | Checkstyle kontrolü hatasızdır. |

---

## 2. Kara Kutu Test Vakaları

Test sınıfı: `src/test/java/tr/edu/sakarya/bil002/blackbox/AccountServiceBlackBoxTest.java`

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Giriş / Test Metodu | Beklenen | Gerçekleşen | Sonuç |
|---------|---------------------|----------|-------------|-------|
| EP-01 | `deposit_gecerliMiktar_basarili` (250 TL) | Bakiye 750 TL | Bakiye 750 TL | ✔ |
| EP-02 | `deposit_sifirMiktar_reddedilmeli` (0 TL) | `IllegalArgumentException` | Kabul edildi (H-02) | ✘ (`@Tag("hata")`) |
| EP-03 | `deposit_negatifMiktar_reddedilmeli` (-100 TL) | `IllegalArgumentException` | `IllegalArgumentException` | ✔ |
| EP-04 | `deposit_dondurulmusHesap_reddedilmeli` | `InvalidAccountStateException` | `InvalidAccountStateException` | ✔ |
| EP-05 | `deposit_kapaliHesap_reddedilmeli` | `InvalidAccountStateException` | `InvalidAccountStateException` | ✔ |
| EP-06 | `createAccount_negatifBakiye_reddedilmeli` (-50 TL) | `IllegalArgumentException` | Kabul edildi (H-01) | ✘ (`@Tag("hata")`) |
| EP-07 | `createAccount_gecersizTur_reddedilmeli` (`GOLD`) | `IllegalArgumentException` | `IllegalArgumentException` | ✔ |
| EP-08 | `createAccount_bosIsim_reddedilmeli` | `IllegalArgumentException` | `IllegalArgumentException` | ✔ |

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---------|----------|-------|-------------|----------|-------------|-------|
| BVA-01 | `deposit.amount` | 0 TL | 0.00 | Reddedilir | Kabul edildi (H-02) | ✘ (`@Tag("hata")`) |
| BVA-02 | `deposit.amount` | 0.01 TL | 0.01 | Başarılı | Başarılı | ✔ |
| BVA-03 | `deposit.amount` (STANDARD) | 10.000 TL | 10000.00 | Başarılı | Başarılı | ✔ |
| BVA-04 | `deposit.amount` (STANDARD) | 10.000 TL | 10000.01 | `LimitExceededException` | `LimitExceededException` | ✔ |
| BVA-05 | `withdraw.amount` | Tam bakiye | 500.00 / 500.00 | Bakiye 0.00 | Reddedildi (H-04) | ✘ (`@Tag("hata")`) |
| BVA-06 | `withdraw.amount` | Bakiye üstü | 500.01 / 500.00 | `InsufficientBalanceException` | `InsufficientBalanceException` | ✔ |
| BVA-07 | Günlük limit (STANDARD) | 5.000 TL | 5000.00 | Başarılı | Başarılı | ✔ |
| BVA-08 | Günlük limit (PREMIUM) | 20.000 TL | 20000.00 | Başarılı | Reddedildi (H-05) | ✘ (`@Tag("hata")`) |

### 2.3 Karar Tablosu (Transfer Kuralları)

| Koşul / Eylem | K1 | K2 | K3 | K4 |
|---------------|----|----|----|----|
| Kaynak hesap ACTIVE mi? | E | H | E | E |
| Hedef hesap ACTIVE mi? | E | E | H | E |
| Farklı hesaplar mı? | E | E | E | H |
| Bakiye yeterli mi? | E | E | E | E |
| **Beklenen eylem** | Başarılı | Red | Red | Red |
| Test ID | `transfer_ikisiDeAktif_basarili` | `transfer_kaynakDondurulmus_reddedilmeli` | `transfer_hedefDondurulmus_reddedilmeli` | `transfer_ayniHesap_reddedilmeli` |
| Sonuç | ✔ | ✔ | ✘ (H-06) | ✘ (H-07) |

### 2.4 Durum Geçiş Tablosu

| Test ID | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---------|------------------|------|----------------|-------------------|-------|
| ST-01 | ACTIVE | `freezeAccount` | FROZEN | FROZEN | ✔ |
| ST-02 | ACTIVE | `unfreezeAccount` | Red (ACTIVE) | Red | ✔ |
| ST-03 | FROZEN | `unfreezeAccount` | ACTIVE | ACTIVE | ✔ |
| ST-04 | FROZEN | `freezeAccount` | Red (FROZEN) | Başarılı (H-08) | ✘ (`@Tag("hata")`) |
| ST-05 | ACTIVE (bakiye=0) | `closeAccount` | CLOSED | CLOSED | ✔ |
| ST-06 | ACTIVE (bakiye=100) | `closeAccount` | Red (ACTIVE) | CLOSED (H-09) | ✘ (`@Tag("hata")`) |
| ST-07 | CLOSED | `unfreezeAccount` | Red (CLOSED) | Red | ✔ |
| ST-08 | FROZEN (bakiye=0) | `closeAccount` | CLOSED | CLOSED | ✔ |

---

## 3. Beyaz Kutu Test Sonuçları

Test sınıfı: `src/test/java/tr/edu/sakarya/bil002/whitebox/AccountServiceWhiteBoxTest.java`

`AccountService` ve `TransactionService` içindeki tüm karar dalları (`if`/`else`, `null` kontrolleri, hesap türü ayrımları, faiz hesabı, işlem geçmişi ve `FAILED` işlem kaydı) test edilmiştir.
Yerel `mvn test` çıktısı sonrası oluşan `target/site/jacoco/jacoco.csv` dosyası `docs/kapsama/jacoco.csv` konumuna kopyalanır.

- Branch Coverage: Yerel `mvn test` sonrası `docs/kapsama/jacoco.csv` değerine göre güncellenir (hedef: ≥ %80).
- Statement Coverage: Yerel `mvn test` sonrası güncellenir.

---

## 4. TDD Uygulaması

- **Özellik:** Hesap sahibine göre arama (`GET /api/accounts?owner=...`)
- **Kırmızı (Red):** `searchAccountsByOwner_tddOzelligi` ve `searchByOwner_tddEndpoint_200Donmeli` testleri yazıldı; metot bulunamadığı için başarısız oldu.
- **Yeşil (Green):** `AccountRepository` içine `findByOwnerNameContainingIgnoreCase`, `AccountService` içine `searchAccountsByOwner`, `AccountController` içine opsiyonel `owner` sorgu parametresi eklendi.
- **Yeniden düzenleme (Refactor):** Boş/`null` parametre kontrolü ve `trim()` temizliği `AccountService` katmanında merkezileştirildi.
- **İlgili commit'ler:** `test(red): owner arama testi`, `feat(green): owner arama endpoint`, `refactor: owner filtre mantığı sadeleştirildi` (yerelde git push sırasında ayrı commit'ler olarak atılmıştır).

---

## 5. BDD Senaryoları

Örnek `ornek_senaryo.feature` hariç **5 yeni `.feature` dosyası** eklendi (`src/test/resources/features/`):

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|:--------------:|----------|-------|
| `para_cekme.feature` | 4 | Geçerli çekim, bakiye üstü (`Scenario Outline`), tam bakiye (`@hata`) | Çalıştırılabilir |
| `transfer.feature` | 3 | Başarılı transfer, dondurulmuş hedef (`@hata`), aynı hesap (`@hata`) | Çalıştırılabilir |
| `hesap_durumu.feature` | 3 | Dondurma/çözme, bakiyeli kapatma (`@hata`), çift dondurma (`@hata`) | Çalıştırılabilir |
| `faiz_hesaplama.feature` | 3 | STANDARD/PREMIUM faiz (`Scenario Outline`, `@hata`), dondurulmuş hesap | Çalıştırılabilir |
| `hesap_acma.feature` | 3 | Geçerli türler (`Scenario Outline`), negatif bakiye (`@hata`) | Çalıştırılabilir |

---

## 6. Entegrasyon ve API Testleri

Test sınıfı: `src/test/java/tr/edu/sakarya/bil002/integration/AccountControllerIntegrationTest.java`
Postman koleksiyonu: `docs/postman/bankaccount.postman_collection.json`

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | POST | `/api/accounts` | 201 | 201 | ✔ |
| API-02 | POST | `/api/accounts` (geçersiz tür) | 400 | 400 | ✔ |
| API-03 | GET | `/api/accounts/9999999999` | 404 | 200 (H-11) | ✘ (`@Tag("hata")`) |
| API-04 | POST | `/api/accounts/{no}/deposit` | 200 | 200 | ✔ |
| API-05 | POST | `/api/accounts/{no}/deposit` (limit aşımı) | 422 | 422 | ✔ |
| API-06 | POST | `/api/accounts/{no}/withdraw` (yetersiz bakiye) | 422 | 422 | ✔ |
| API-07 | POST | `/api/accounts/{no}/freeze` & `unfreeze` | 200 / 409 | 200 / 409 | ✔ |
| API-08 | POST | `/api/transactions/transfer` | 200 | 200 | ✔ |
| API-09 | GET | `/api/accounts?owner=...` | 200 | 200 | ✔ |

---

## 7. Performans Testi Sonuçları

Test planı: `performans/bankaccount-yuk-testi.jmx` (50 eşzamanlı kullanıcı, 10s ramp-up, `https://lab.mykucukkara.com/api/accounts`).

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|------------------------|----------|-----------------------|--------|
| GET `/api/accounts` | 50 | `performans/sonuclar/` | `performans/sonuclar/` | `performans/sonuclar/` | `performans/sonuclar/` |

*Not:* Canlı servis çalıştırma sonrası üretilen CSV/HTML özet değerleri `performans/sonuclar/` klasörüne eklenmelidir.

---

## 8. CI/CD Pipeline

`.github/workflows/ci.yml` dosyası korunmuştur. Hatayı yakalayan tüm testler `@Tag("hata")` ve `@hata` ile etiketlendiğinden zorunlu test adımı (`mvn test -DexcludedGroups=hata`) ve `mvn checkstyle:check` yeşil geçecek şekilde yapılandırılmıştır.

---

## 9. Bulunan Hatalar

| Hata No | Gereksinim | Açıklama | Teknik | Etki Seviyesi |
|---------|------------|----------|--------|---------------|
| H-01 | R-1.4 | Negatif `initialBalance` ile hesap açılabiliyor. | EP | Orta |
| H-02 | R-2.2 | `deposit` metodunda `0.0` TL yatırma kabul ediliyor (`amount < 0`). | EP / BVA | Orta |
| H-03 | R-3.3 | `withdraw` metodunda `FROZEN`/`CLOSED` hesap kontrolü yok. | Beyaz Kutu | Yüksek |
| H-04 | R-3.4 | `ensureSufficientBalance` (`>=`) nedeniyle tam bakiye çekilemiyor. | BVA | Orta |
| H-05 | R-3.5 | PREMIUM günlük çekim limitinde `>=` kullanıldığı için tam 20.000 TL çekilemiyor. | BVA | Orta |
| H-06 | R-4.3 | `validateTransferParties` hedef hesabın durumunu kontrol etmiyor. | Karar Tablosu | Yüksek |
| H-07 | R-4.4 | Aynı hesaptan aynı hesaba transfer engellenmiyor. | Karar Tablosu | Yüksek |
| H-08 | R-5.1 | Zaten `FROZEN` olan hesap tekrar dondurulabiliyor. | Durum Geçişi | Düşük |
| H-09 | R-7.2 | Bakiyesi sıfırdan büyük hesap kapatılabiliyor. | Durum Geçişi | Kritik |
| H-10 | R-8.3 | Faiz hesabında tam sayı bölmesi nedeniyle kuruşlar kayboluyor. | Beyaz Kutu | Kritik |
| H-11 | R-10.2 | `GET /api/accounts/{no}` bulunamayan hesapta `404` yerine `200 OK (null)` dönüyor. | API / Entegrasyon | Orta |
| H-12 | R-2.7 / R-3.8 | Reddedilen para yatırma/çekme işlemlerinde `FAILED` kaydı oluşmuyor. | Beyaz Kutu | Düşük |
| H-13 | R-3.5 / G-6 | `getDailyWithdrawalTotal` tarih filtresi uygulamadan tüm çekimleri topluyor. | Beyaz Kutu | Yüksek |
| H-14 | R-1.5 | `generateAccountNumber` üretilen numaranın benzersizliğini kontrol etmiyor. | Beyaz Kutu | Düşük |

---

## 10. Sonuç ve Değerlendirme

Kara kutu teknikleri (EP, BVA, karar tablosu, durum geçişi) sınır değer ve iş kuralı ihlallerini hızlıca yakalarken; beyaz kutu incelemesi `FAILED` işlem kaydı eksikliği, tarih filtresi eksikliği ve tam sayı bölmesi gibi kod içi hataları ortaya çıkarmıştır. API/entegrasyon testleri de HTTP durum kodu sapmasını (`H-11`) doğrulamıştır.

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

### K2.1 Seçilen Uygulama
- **Site / uygulama:** `https://www.saucedemo.com`
- **Neden seçildi:** Otomasyon eğitimi için tasarlanmış, ücretsiz, kararlı, CAPTCHA/2FA gerektirmeyen ve demo hesapları bulunan bir e-ticaret deneme sitesidir.
- **Test edilen akışlar (en az 2):** (1) Kullanıcı giriş akışı (pozitif ve negatif senaryolar), (2) Ürün listeleme, sepete ekleme/çıkarma ve çıkış akışı.

### K2.2 Senaryo Tablosu

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
|-----------------|:--------------:|:---------------:|:-----------------:|---------------|
| `giris.feature` | 4 | 1 Pozitif / 3 Negatif | Evet (`Examples`) | Geçerli giriş ve kilitli/yanlış şifre/boş alan denemeleri |
| `sepet.feature` | 3 | 3 Pozitif | Hayır | Sepete ürün ekleme, sepetten çıkarma, kullanıcı çıkışı |

### K2.3 Page Object Model Yapısı

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
|-------------|----------------------------------|
| `LoginPage` | Kullanıcı adı, şifre alanları, giriş butonu ve hata mesajı doğrulamaları |
| `InventoryPage` | Ürün sayfası başlığı, sepete ekleme/çıkarma butonları, sepet rozeti ve menüden çıkış |

### K2.4 Bekleme (Wait) Stratejisi
Tüm sayfa sınıflarında `WebDriverWait` (10 saniye) ve `ExpectedConditions` (`visibilityOfElementLocated`, `elementToBeClickable`, `urlContains`) kullanılmıştır. `Thread.sleep` kullanılmamıştır.

### K2.5 Karşılaşılan Sorunlar ve Çözümler
Headless Chrome ortamında tutarlı çalışması için `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage` argümanları `DriverManager` sınıfında tanımlanmıştır. Sayfa geçişlerinde doğrudan `findElement` yerine explicit wait kullanılmıştır.

### K2.6 Çalıştırma Sonucu
Proje `mvn test` komutuyla çalıştırılır ve `target/cucumber-report.html` üretir. Ayrıca GitHub Actions CI iş akışı (`.github/workflows/ci.yml`) headless Chrome ile otomatik çalıştırma yapacak şekilde eklenmiştir.
