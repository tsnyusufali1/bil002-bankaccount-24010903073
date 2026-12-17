Feature: Hesap Durum Geçişleri
  Hesap dondurma, çözme ve kapatma kuralları uygulanmalı

  Scenario: Aktif hesap dondurulur ve tekrar aktifleştirilir
    Given durum testi için aktif hesap bakiyesi 200 TL
    When hesap dondurulur
    Then hesap durumu FROZEN olmalı
    When hesap tekrar aktifleştirilir
    Then hesap durumu ACTIVE olmalı

  @hata
  Scenario: Bakiyesi olan hesap kapatılamamalı
    Given durum testi için aktif hesap bakiyesi 150 TL
    When hesap kapatılmaya çalışılır
    Then durum işlemi reddedilmeli

  @hata
  Scenario: Zaten dondurulmuş hesap tekrar dondurulamamalı
    Given durum testi için aktif hesap bakiyesi 100 TL
    When hesap dondurulur
    And hesap tekrar dondurulmaya çalışılır
    Then durum işlemi reddedilmeli
