package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

public class HesapDurumuAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception yakalananHata;

    @Given("durum testi için aktif hesap bakiyesi {int} TL")
    public void durumTestiHesabi(int bakiye) {
        hesap = accountService.createAccount("Durum Test", "STANDARD", (double) bakiye);
        yakalananHata = null;
    }

    @When("hesap dondurulur")
    public void hesapDondurulur() {
        hesap = accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesap tekrar dondurulmaya çalışılır")
    public void hesapTekrarDondurulur() {
        try {
            accountService.freezeAccount(hesap.getAccountNumber());
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @When("hesap tekrar aktifleştirilir")
    public void hesapAktiflestirilir() {
        hesap = accountService.unfreezeAccount(hesap.getAccountNumber());
    }

    @When("hesap kapatılmaya çalışılır")
    public void hesapKapatilmayaCalisilir() {
        try {
            accountService.closeAccount(hesap.getAccountNumber());
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("hesap durumu {word} olmalı")
    public void hesapDurumuOlmali(String durum) {
        assertEquals(AccountStatus.valueOf(durum), accountService.getAccount(hesap.getAccountNumber()).getStatus());
    }

    @Then("durum işlemi reddedilmeli")
    public void durumIslemiReddedilmeli() {
        assertNotNull(yakalananHata);
    }
}
