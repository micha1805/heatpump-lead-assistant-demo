package be.warmtewerk.demo.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = "app.llm.api-key=")
@AutoConfigureMockMvc
class DemoWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void dutchAndFrenchHomePages() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Warmtepompen en isolatie, rond Gent")))
                .andExpect(content().string(containsString("Installateursbord")))
                .andExpect(content().string(containsString("lang=\"nl\"")));

        mockMvc.perform(get("/").param("lang", "fr"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pompes à chaleur et isolation, autour de Gand")))
                .andExpect(content().string(containsString("Espace installateur")))
                .andExpect(content().string(containsString("lang=\"fr\"")));
    }

    @Test
    void dashboardShowsFictionalSeedLeads() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nora Niemand")))
                .andExpect(content().string(containsString("Camille Fictif")))
                .andExpect(content().string(containsString("Piet Proef")))
                .andExpect(content().string(containsString("voorbeeld")));
    }

    @Test
    void frenchValidationMessage() throws Exception {
        mockMvc.perform(post("/offerte").param("lang", "fr").param("preferredLanguage", "fr"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Indiquez votre nom.")));
    }

    @Test
    void offlineSubmitShowsReplyAndFollowUpOnScreen() throws Exception {
        MvcResult created = mockMvc.perform(post("/offerte")
                        .param("name", "Test Persoon")
                        .param("email", "test.persoon@example.test")
                        .param("postcode", "9000")
                        .param("municipality", "Gent")
                        .param("message", "Ik wil een warmtepomp, maar ik weet nog niet welk type woning.")
                        .param("preferredLanguage", "nl"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/offerte/*"))
                .andReturn();

        String location = created.getResponse().getRedirectedUrl();
        String id = location.substring(location.lastIndexOf('/') + 1);

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Beste Test Persoon")))
                .andExpect(content().string(containsString("Offlinemodus")));

        mockMvc.perform(post("/dashboard/" + id + "/follow-up"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/dashboard/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Opvolgbericht (niet verstuurd)")))
                .andExpect(content().string(containsString("09:30")))
                .andExpect(content().string(containsString("https://www.vlaanderen.be/mijn-verbouwpremie")))
                .andExpect(content().string(containsString("Indicatief, niet-bindend")));
    }
}
