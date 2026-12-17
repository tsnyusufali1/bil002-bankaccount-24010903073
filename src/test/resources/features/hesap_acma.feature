Feature: Yeni Hesap Açma
  Sistem geçerli bilgilerle yeni banka hesabı açmalı

  Scenario Outline: Geçerli türlerle hesap açma başarılı olur
    Given yeni hesap sahibi "Test Müşteri" ve türü "<tur>"
    When başlangıç bakiyesi <bakiye> TL ile hesap açılır
    Then açılan hesap ACTIVE durumda olmalı

    Examples:
      | tur      | bakiye |
      | STANDARD | 0      |
      | PREMIUM  | 500    |

  @hata
  Scenario: Negatif başlangıç bakiyesi ile hesap açılamamalı
    Given yeni hesap sahibi "Negatif Test" ve türü "STANDARD"
    When başlangıç bakiyesi -100 TL ile hesap açılmaya çalışılır
    Then hesap açma işlemi reddedilmeli
