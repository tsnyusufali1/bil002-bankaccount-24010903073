package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String yeniHesapOlustur(String owner, String type, double balance) throws Exception {
        String body = "{\"ownerName\":\"" + owner + "\",\"accountType\":\"" + type
                + "\",\"initialBalance\":" + balance + "}";
        MvcResult result = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").exists())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accountNumber").asText();
    }

    @Tag("hata")
    @Test
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        // R-10.2: Mevcut olmayan hesapta 404 dönmeli; 200 OK (null) dönüyor. Hata: H-11
        mockMvc.perform(get("/api/accounts/9999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        yeniHesapOlustur("Yusuf", "STANDARD", 500.0);
    }

    @Test
    void createAccount_gecersizTur_400Donmeli() throws Exception {
        String body = "{\"ownerName\":\"Yusuf\",\"accountType\":\"VIP\",\"initialBalance\":100}";
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        String no = yeniHesapOlustur("Yusuf", "STANDARD", 100.0);
        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":250.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(350.0));
    }

    @Test
    void deposit_limitAsimi_422Donmeli() throws Exception {
        String no = yeniHesapOlustur("Yusuf", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":15000.0}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void withdraw_yetersizBakiye_422Donmeli() throws Exception {
        String no = yeniHesapOlustur("Yusuf", "STANDARD", 100.0);
        mockMvc.perform(post("/api/accounts/" + no + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":200.0}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void freezeVeUnfreeze_gecerliVeHatali_dogruKodlar() throws Exception {
        String no = yeniHesapOlustur("Yusuf", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts/" + no + "/freeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));
        mockMvc.perform(post("/api/accounts/" + no + "/unfreeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        mockMvc.perform(post("/api/accounts/" + no + "/unfreeze"))
                .andExpect(status().isConflict());
    }

    @Test
    void transfer_veIslemGecmisi_200Donmeli() throws Exception {
        String kaynak = yeniHesapOlustur("Kaynak", "STANDARD", 1000.0);
        String hedef = yeniHesapOlustur("Hedef", "STANDARD", 100.0);
        String body = "{\"fromAccount\":\"" + kaynak + "\",\"toAccount\":\"" + hedef + "\",\"amount\":200.0}";
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transfer başarılı"));
        mockMvc.perform(get("/api/transactions/" + kaynak))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("TRANSFER"));
    }

    @Test
    void searchByOwner_tddEndpoint_200Donmeli() throws Exception {
        yeniHesapOlustur("BenzersizSahip987", "STANDARD", 50.0);
        mockMvc.perform(get("/api/accounts").param("owner", "BenzersizSahip987"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ownerName").value("BenzersizSahip987"));
    }
}
