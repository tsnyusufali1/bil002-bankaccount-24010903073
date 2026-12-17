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

public class HesapAcmaAdimlari {

    @Autowired
    private AccountService accountService;

    private String sahip;
    private String tur;
    private Account acilanHesap;
    private Exception yakalananHata;

    @Given("yeni hesap sahibi {string} ve türü {string}")
    public void yeniHesapBilgileri(String owner, String accountType) {
        sahip = owner;
        tur = accountType;
        acilanHesap = null;
        yakalananHata = null;
    }

    @When("başlangıç bakiyesi {int} TL ile hesap açılır")
    public void hesapAcilir(int bakiye) {
        acilanHesap = accountService.createAccount(sahip, tur, (double) bakiye);
    }

    @When("başlangıç bakiyesi {int} TL ile hesap açılmaya çalışılır")
    public void hesapAcilmayaCalisilir(int bakiye) {
        try {
            acilanHesap = accountService.createAccount(sahip, tur, (double) bakiye);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("açılan hesap ACTIVE durumda olmalı")
    public void acilanHesapAktif() {
        assertNotNull(acilanHesap);
        assertEquals(AccountStatus.ACTIVE, acilanHesap.getStatus());
    }

    @Then("hesap açma işlemi reddedilmeli")
    public void hesapAcmaReddedilmeli() {
        assertNotNull(yakalananHata);
    }
}
