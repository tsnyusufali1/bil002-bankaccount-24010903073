package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

public class ParaCekmeAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception yakalananHata;

    @Given("çekim için aktif bir hesap bakiyesi {int} TL")
    public void cekimIcinAktifHesap(int bakiye) {
        hesap = accountService.createAccount("Çekim Test", "STANDARD", (double) bakiye);
        yakalananHata = null;
    }

    @When("hesaptan {int} TL çekilir")
    public void hesaptanParaCekilir(int tutar) {
        accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
    }

    @When("hesaptan {int} TL çekilmeye çalışılır")
    public void hesaptanParaCekilmeyeCalisilir(int tutar) {
        try {
            accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("çekim sonrası bakiye {int} TL olmalı")
    public void cekimSonrasiBakiye(int beklenen) {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.001);
    }

    @Then("çekim işlemi reddedilmeli")
    public void cekimReddedilmeli() {
        assertNotNull(yakalananHata);
    }
}
