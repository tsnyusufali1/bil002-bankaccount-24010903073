Feature: Hesaplar Arası Transfer
  Müşteri iki aktif hesap arasında para transferi yapabilmeli

  Scenario: İki aktif hesap arasında başarılı transfer
    Given kaynak hesap 1000 TL ve hedef hesap 200 TL bakiyeli
    When 300 TL transfer edilir
    Then kaynak bakiye 700 TL ve hedef bakiye 500 TL olmalı

  @hata
  Scenario: Dondurulmuş hedef hesaba transfer reddedilmeli
    Given kaynak hesap aktif 1000 TL ve hedef hesap dondurulmuş
    When 100 TL transfer edilmeye çalışılır
    Then transfer işlemi reddedilmeli

  @hata
  Scenario: Aynı hesaba transfer reddedilmeli
    Given transfer için tek bir aktif hesap 1000 TL bakiyeli
    When kendi hesabına 100 TL transfer edilmeye çalışılır
    Then transfer işlemi reddedilmeli
