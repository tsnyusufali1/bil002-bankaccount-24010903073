package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    @Autowired
    private AccountService accountService;

    @Test
    void createAccount_nullInitialBalance_sifirAtanir() {
        Account hesap = accountService.createAccount("Can", "STANDARD", null);
        assertEquals(0.0, hesap.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, hesap.getStatus());
    }

    @Test
    void createAccount_nullOwnerName_istisnaFirlatir() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(null, "STANDARD", 0.0));
    }

    @Test
    void createAccount_premiumTur_basarili() {
        Account hesap = accountService.createAccount("Ece", "PREMIUM", 1_000.0);
        assertEquals("PREMIUM", hesap.getAccountType());
    }

    @Test
    void findAndGetAccount_daliTestleri() {
        assertTrue(accountService.findAccount("0000000000").isEmpty());
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount("0000000000"));
        Account hesap = accountService.createAccount("Mert", "STANDARD", 10.0);
        assertTrue(accountService.findAccount(hesap.getAccountNumber()).isPresent());
        assertFalse(accountService.getAllAccounts().isEmpty());
    }

    @Test
    void deposit_nullMiktar_istisnaFirlatir() {
        Account hesap = accountService.createAccount("Can", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), null));
    }

    @Test
    void deposit_premiumLimitAsimi_istisnaFirlatir() {
        Account hesap = accountService.createAccount("Can", "PREMIUM", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 50_000.01));
    }

    @Test
    void deposit_premiumLimitDahil_basarili() {
        Account hesap = accountService.createAccount("Can", "PREMIUM", 0.0);
        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 50_000.0);
        assertEquals(50_000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void withdraw_nullVeNegatifMiktar_istisnaFirlatir() {
        Account hesap = accountService.createAccount("Can", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), -10.0));
    }

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesaptan_reddedilmeli() {
        // R-3.3: FROZEN hesaptan çekim reddedilmelidir. Hata: H-03
        Account hesap = accountService.createAccount("Can", "STANDARD", 500.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 100.0));
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        Account hesap = accountService.createAccount("Can", "STANDARD", 10_000.0);
        accountService.withdraw(hesap.getAccountNumber(), 3_000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 2_500.0));
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        Account hesap = accountService.createAccount("Can", "PREMIUM", 30_000.0);
        accountService.withdraw(hesap.getAccountNumber(), 10_000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 11_000.0));
    }

    @Test
    void transfer_gecersizTutarVeYetersizBakiye_istisnaFirlatir() {
        Account kaynak = accountService.createAccount("A", "STANDARD", 100.0);
        Account hedef = accountService.createAccount("B", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), null));
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 500.0));
    }

    @Test
    void freezeVeClose_kapaliHesap_istisnaFirlatir() {
        Account hesap = accountService.createAccount("K", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(hesap.getAccountNumber()));
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(hesap.getAccountNumber()));
    }

    @Tag("hata")
    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        // R-8.3: 1000 * 0.03 / 12 = 2.50 TL olmalı; tam sayı bölmesi 2.0 veriyor. Hata: H-10
        Account hesap = accountService.createAccount("Faiz", "STANDARD", 1_000.0);
        Account sonuc = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(1_002.50, sonuc.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        // R-8.3: 1000 * 0.05 / 12 = 4.17 TL olmalı; tam sayı bölmesi 4.0 veriyor. Hata: H-10
        Account hesap = accountService.createAccount("FaizP", "PREMIUM", 1_000.0);
        Account sonuc = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(1_004.17, sonuc.getBalance(), 0.001);
    }

    @Test
    void calculateInterest_dondurulmusHesap_istisnaFirlatir() {
        Account hesap = accountService.createAccount("FaizD", "STANDARD", 1_000.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(hesap.getAccountNumber()));
    }

    @Test
    void getTransactionHistory_bosVeDolu_siraliDonmeli() {
        Account hesap = accountService.createAccount("Gecmis", "STANDARD", 0.0);
        assertTrue(accountService.getTransactionHistory(hesap.getAccountNumber()).isEmpty());
        accountService.deposit(hesap.getAccountNumber(), 100.0);
        List<Transaction> liste = accountService.getTransactionHistory(hesap.getAccountNumber());
        assertEquals(1, liste.size());
        assertEquals(TransactionType.DEPOSIT, liste.get(0).getType());
    }

    @Tag("hata")
    @Test
    void deposit_reddedilenDenemedeFailedKayitOlusmali() {
        // R-2.7: Reddedilen yatırma işleminde FAILED kaydı oluşmalıdır. Hata: H-12
        Account hesap = accountService.createAccount("FailLog", "STANDARD", 100.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 50.0));
        boolean hasFailed = accountService.getTransactionHistory(hesap.getAccountNumber()).stream()
                .anyMatch(t -> t.getStatus() == TransactionStatus.FAILED);
        assertTrue(hasFailed);
    }

    @Test
    void searchAccountsByOwner_tddOzelligi() {
        String benzersiz = "TDDAramaTestKullanici";
        accountService.createAccount(benzersiz, "STANDARD", 10.0);
        assertFalse(accountService.searchAccountsByOwner(benzersiz).isEmpty());
        assertFalse(accountService.searchAccountsByOwner("").isEmpty());
        assertFalse(accountService.searchAccountsByOwner(null).isEmpty());
        assertTrue(accountService.searchAccountsByOwner("OlmayanKullaniciXYZ123").isEmpty());
    }
}
