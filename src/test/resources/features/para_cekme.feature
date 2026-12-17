Feature: Para Çekme İşlemi
  Müşteri hesabından güvenli biçimde para çekebilmeli

  Scenario: Geçerli miktarda para çekme
    Given çekim için aktif bir hesap bakiyesi 1000 TL
    When hesaptan 400 TL çekilir
    Then çekim sonrası bakiye 600 TL olmalı

  Scenario Outline: Bakiyeden fazla para çekme reddedilir
    Given çekim için aktif bir hesap bakiyesi <baslangic> TL
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then çekim işlemi reddedilmeli

    Examples:
      | baslangic | tutar |
      | 500       | 600   |
      | 100       | 150   |

  @hata
  Scenario: Bakiyenin tamamı çekilebilmeli
    Given çekim için aktif bir hesap bakiyesi 500 TL
    When hesaptan 500 TL çekilir
    Then çekim sonrası bakiye 0 TL olmalı
