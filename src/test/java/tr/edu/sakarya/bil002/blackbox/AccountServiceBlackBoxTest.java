package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    void deposit_gecerliMiktar_basarili() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 500.0);
        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 250.0);
        assertEquals(750.0, sonuc.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        // R-2.2: amount <= 0 reddedilmelidir. Hata: H-02
        Account hesap = accountService.createAccount("Ali", "STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), -100.0));
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 500.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 100.0));
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBakiye_reddedilmeli() {
        // R-1.4: initialBalance negatif ise reddedilmelidir. Hata: H-01
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Veli", "STANDARD", -50.0));
    }

    @Test
    void createAccount_gecersizTur_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Veli", "GOLD", 100.0));
    }

    @Test
    void createAccount_bosIsim_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("   ", "STANDARD", 0.0));
    }

    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    @Tag("hata")
    @Test
    void deposit_sifirTL_sinirDegeri() {
        // R-2.2: 0 TL sınır değeri reddedilmelidir. Hata: H-02
        Account hesap = accountService.createAccount("Ayşe", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        Account hesap = accountService.createAccount("Ayşe", "STANDARD", 0.0);
        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 0.01);
        assertEquals(0.01, sonuc.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        Account hesap = accountService.createAccount("Ayşe", "STANDARD", 0.0);
        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 10_000.0);
        assertEquals(10_000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimumuAsan_10000Kurus01TL() {
        Account hesap = accountService.createAccount("Ayşe", "STANDARD", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 10_000.01));
    }

    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        // R-3.4: Bakiyenin tamamı çekilebilmelidir. Hata: H-04
        Account hesap = accountService.createAccount("Mehmet", "STANDARD", 500.0);
        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 500.0);
        assertEquals(0.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        Account hesap = accountService.createAccount("Mehmet", "STANDARD", 500.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 500.01));
    }

    @Test
    void withdraw_standartGunlukLimitTam_5000TL() {
        Account hesap = accountService.createAccount("Mehmet", "STANDARD", 6_000.0);
        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 5_000.0);
        assertEquals(1_000.0, sonuc.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_premiumGunlukLimitTam_20000TL() {
        // Bölüm 3 / R-3.5: PREMIUM için tam 20.000 TL çekilebilmelidir. Hata: H-05
        Account hesap = accountService.createAccount("Zeynep", "PREMIUM", 25_000.0);
        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 20_000.0);
        assertEquals(5_000.0, sonuc.getBalance(), 0.001);
    }

    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 200.0);
        Account sonuc = accountService.freezeAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.FROZEN, sonuc.getStatus());
        assertEquals(200.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void hesap_aktiftenCozme_reddedilmeli() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 200.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_donduruldutanAktife() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 200.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        Account sonuc = accountService.unfreezeAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusTekrarDondurulamaz() {
        // R-5.1: Zaten FROZEN olan hesap tekrar dondurulamaz. Hata: H-08
        Account hesap = accountService.createAccount("Ali", "STANDARD", 200.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_aktiftenKapali() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 0.0);
        Account sonuc = accountService.closeAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, sonuc.getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_bakiyeliHesapKapatilamaz() {
        // R-7.2: Bakiye 0 değilse hesap kapatılamaz. Hata: H-09
        Account hesap = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 0.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        Account sonuc = accountService.closeAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, sonuc.getStatus());
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 1_000.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 300.0);
        assertEquals(700.0, accountService.getAccount(kaynak.getAccountNumber()).getBalance(), 0.001);
        assertEquals(500.0, accountService.getAccount(hedef.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 1_000.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.freezeAccount(kaynak.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // R-4.3: Hedef hesap FROZEN ise transfer reddedilmelidir. Hata: H-06
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 1_000.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.freezeAccount(hedef.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // R-4.4: Aynı hesaba transfer reddedilmelidir. Hata: H-07
        Account hesap = accountService.createAccount("Ali", "STANDARD", 1_000.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(hesap.getAccountNumber(), hesap.getAccountNumber(), 100.0));
    }

    @Test
    void createAccount_hesapNumarasiOnHaneliVeRakam() {
        Account hesap = accountService.createAccount("Deneme", "STANDARD", 0.0);
        assertTrue(hesap.getAccountNumber().matches("^[1-9][0-9]{9}$"));
    }
}
