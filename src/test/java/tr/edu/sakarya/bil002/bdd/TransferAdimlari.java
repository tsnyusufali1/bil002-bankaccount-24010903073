package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

public class TransferAdimlari {

    @Autowired
    private AccountService accountService;

    private Account kaynak;
    private Account hedef;
    private Exception yakalananHata;

    @Given("kaynak hesap {int} TL ve hedef hesap {int} TL bakiyeli")
    public void ikiAktifHesap(int kaynakBakiye, int hedefBakiye) {
        kaynak = accountService.createAccount("Kaynak", "STANDARD", (double) kaynakBakiye);
        hedef = accountService.createAccount("Hedef", "STANDARD", (double) hedefBakiye);
        yakalananHata = null;
    }

    @Given("kaynak hesap aktif {int} TL ve hedef hesap dondurulmuş")
    public void hedefDondurulmus(int kaynakBakiye) {
        kaynak = accountService.createAccount("Kaynak", "STANDARD", (double) kaynakBakiye);
        hedef = accountService.createAccount("Hedef", "STANDARD", 100.0);
        accountService.freezeAccount(hedef.getAccountNumber());
        yakalananHata = null;
    }

    @Given("transfer için tek bir aktif hesap {int} TL bakiyeli")
    public void tekAktifHesap(int bakiye) {
        kaynak = accountService.createAccount("Tek", "STANDARD", (double) bakiye);
        hedef = kaynak;
        yakalananHata = null;
    }

    @When("{int} TL transfer edilir")
    public void transferEdilir(int tutar) {
        accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), (double) tutar);
    }

    @When("{int} TL transfer edilmeye çalışılır")
    public void transferEdilmeyeCalisilir(int tutar) {
        try {
            accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @When("kendi hesabına {int} TL transfer edilmeye çalışılır")
    public void kendiHesabinaTransfer(int tutar) {
        try {
            accountService.transfer(kaynak.getAccountNumber(), kaynak.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("kaynak bakiye {int} TL ve hedef bakiye {int} TL olmalı")
    public void bakiyeKontrol(int kBeklenen, int hBeklenen) {
        assertEquals(kBeklenen, accountService.getAccount(kaynak.getAccountNumber()).getBalance(), 0.001);
        assertEquals(hBeklenen, accountService.getAccount(hedef.getAccountNumber()).getBalance(), 0.001);
    }

    @Then("transfer işlemi reddedilmeli")
    public void transferReddedilmeli() {
        assertNotNull(yakalananHata);
    }
}
