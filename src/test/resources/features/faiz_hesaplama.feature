Feature: Aylık Faiz Hesaplama
  Aktif hesaplara hesap türüne göre aylık faiz uygulanmalı

  Scenario Outline: Hesap türüne göre aylık faiz doğru hesaplanmalı
    Given faiz için <tur> tipinde 1000 TL bakiyeli hesap mevcut
    When aylık faiz uygulanır
    Then faiz sonrası bakiye <beklenen> olmalı

    @hata
    Examples:
      | tur      | beklenen |
      | STANDARD | 1002.50  |
      | PREMIUM  | 1004.17  |

  Scenario: Dondurulmuş hesaba faiz uygulanmaz
    Given faiz için dondurulmuş bir hesap mevcut
    When aylık faiz uygulanmaya çalışılır
    Then faiz işlemi reddedilmeli
