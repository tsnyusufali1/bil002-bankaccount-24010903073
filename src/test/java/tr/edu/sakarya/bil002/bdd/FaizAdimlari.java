package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

public class FaizAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception yakalananHata;

    @Given("faiz için {word} tipinde {int} TL bakiyeli hesap mevcut")
    public void faizHesabi(String tur, int bakiye) {
        hesap = accountService.createAccount("Faiz Test", tur, (double) bakiye);
        yakalananHata = null;
    }

    @Given("faiz için dondurulmuş bir hesap mevcut")
    public void dondurulmusFaizHesabi() {
        hesap = accountService.createAccount("Faiz Donuk", "STANDARD", 1000.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        yakalananHata = null;
    }

    @When("aylık faiz uygulanır")
    public void aylikFaizUygulanir() {
        hesap = accountService.calculateInterest(hesap.getAccountNumber());
    }

    @When("aylık faiz uygulanmaya çalışılır")
    public void aylikFaizUygulanmayaCalisilir() {
        try {
            accountService.calculateInterest(hesap.getAccountNumber());
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("faiz sonrası bakiye {double} olmalı")
    public void faizSonrasiBakiye(double beklenen) {
        assertEquals(beklenen, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Then("faiz işlemi reddedilmeli")
    public void faizIslemiReddedilmeli() {
        assertNotNull(yakalananHata);
    }
}
