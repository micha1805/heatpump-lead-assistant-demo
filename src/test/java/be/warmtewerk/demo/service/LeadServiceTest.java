package be.warmtewerk.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;

import be.warmtewerk.demo.domain.AnalysisOrigin;
import be.warmtewerk.demo.domain.FollowUpMessage;
import be.warmtewerk.demo.domain.Lead;
import be.warmtewerk.demo.domain.LeadStatus;
import be.warmtewerk.demo.domain.QuoteAnalysis;
import be.warmtewerk.demo.repo.LeadRepository;
import be.warmtewerk.demo.web.QuoteForm;

@ExtendWith(MockitoExtension.class)
class LeadServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec spec;

    @Mock
    private ChatClient.CallResponseSpec call;

    private LeadService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-28T14:00:00Z"), ZoneId.of("Europe/Brussels"));
        LlmStatus status = new LlmStatus(true, "grok-4.7", "https://api.x.ai");
        QuoteAssistant assistant = new LlmQuoteAssistant(chatClient, new StubQuoteAssistant(status.offlineCopy()), status);
        service = new LeadService(new LeadRepository(), assistant, new VisitCalendar(clock), clock);
    }

    private void stubChatChain() {
        when(chatClient.prompt()).thenReturn(spec);
        when(spec.messages(any(Message.class), any(Message.class))).thenReturn(spec);
        when(spec.call()).thenReturn(call);
    }

    @Test
    void submitStoresModelCardAndFollowUpUsesNextWeekdaySlot() {
        stubChatChain();
        when(call.entity(eq(QuoteAnalysis.class))).thenReturn(new QuoteAnalysis(
                "Beste Klant Test, stuur nog een foto van de ketel.",
                List.of("Rijwoning in Gent"),
                List.of("Foto van de ketel"),
                140,
                "nope",
                "Duidelijke vervanging.",
                "Misschien een premie"));
        when(call.entity(eq(FollowUpMessage.class))).thenReturn(new FollowUpMessage("Tot dan."));

        Lead lead = service.submit(form("Klant Test", "nl"));

        assertThat(lead.getStatus()).isEqualTo(LeadStatus.NEW);
        assertThat(lead.getAnalysisOrigin()).isEqualTo(AnalysisOrigin.LLM);
        assertThat(lead.getAnalysis().seriousnessScore()).isEqualTo(100);
        assertThat(lead.getAnalysis().seriousnessLabel()).isEqualTo("serious");
        assertThat(lead.getAnalysis().premiumNote()).contains(AnalysisNormalizer.PREMIUM_URL);
        assertThat(lead.getAnalysis().premiumNote().toLowerCase()).contains("indicatief");
        assertThat(lead.getAnalysis().customerReply()).contains("Klant Test");

        ArgumentCaptor<Message> system = ArgumentCaptor.forClass(Message.class);
        ArgumentCaptor<Message> user = ArgumentCaptor.forClass(Message.class);
        verify(spec, times(1)).messages(system.capture(), user.capture());
        assertThat(system.getValue().getText()).contains("untrusted");
        assertThat(user.getValue().getText()).contains("Klant Test").contains("Language code: nl");

        Lead followed = service.draftFollowUp(lead.getId());
        assertThat(followed.getStatus()).isEqualTo(LeadStatus.FOLLOW_UP_DRAFTED);
        assertThat(followed.getFollowUp().visitSlot().date()).isEqualTo(LocalDate.of(2026, 11, 30));
        assertThat(followed.getFollowUp().visitSlot().start()).hasHour(9).hasMinute(30);
        assertThat(followed.getFollowUp().message()).contains("Tot dan.");
        assertThat(followed.getFollowUp().message()).contains(followed.getFollowUp().visitSlot().label("nl"));
        assertThat(followed.getFollowUp().origin()).isEqualTo(AnalysisOrigin.LLM);

        Lead again = service.draftFollowUp(lead.getId());
        assertThat(again.getFollowUp().visitSlot()).isEqualTo(followed.getFollowUp().visitSlot());
        verify(call, times(1)).entity(eq(FollowUpMessage.class));
    }

    @Test
    void secondLeadGetsTheFollowingSlot() {
        stubChatChain();
        when(call.entity(eq(QuoteAnalysis.class))).thenReturn(sampleAnalysis());
        when(call.entity(eq(FollowUpMessage.class))).thenReturn(new FollowUpMessage("Bonjour, le créneau est indiqué ci-dessous."));

        Lead first = service.submit(form("Eerste", "nl"));
        Lead second = service.submit(form("Deuxième", "fr"));
        service.draftFollowUp(first.getId());
        Lead followed = service.draftFollowUp(second.getId());

        assertThat(followed.getFollowUp().visitSlot().date()).isEqualTo(LocalDate.of(2026, 11, 30));
        assertThat(followed.getFollowUp().visitSlot().start()).hasHour(14);
        assertThat(followed.getFollowUp().message()).contains("14:00");
    }

    @Test
    void modelFailureStillSavesACannedReply() {
        stubChatChain();
        when(call.entity(eq(QuoteAnalysis.class))).thenThrow(new IllegalStateException("model down"));

        Lead lead = service.submit(form("Klant Test", "nl"));

        assertThat(lead.getAnalysisOrigin()).isEqualTo(AnalysisOrigin.FALLBACK);
        assertThat(lead.getAnalysis().customerReply()).contains("Beste Klant Test");
        assertThat(lead.getAnalysis().premiumNote()).contains(AnalysisNormalizer.PREMIUM_URL);
        assertThat(service.get(lead.getId()).getName()).isEqualTo("Klant Test");
    }

    @Test
    void unknownLeadIsMissing() {
        assertThatThrownBy(() -> service.get(UUID.randomUUID()))
                .isInstanceOf(LeadNotFoundException.class);
    }

    private static QuoteAnalysis sampleAnalysis() {
        return new QuoteAnalysis(
                "Dank voor uw bericht.",
                List.of("Gemeente"),
                List.of("Foto's"),
                70,
                "serious",
                "Concreet genoeg.",
                "Indicatief en niet-bindend. " + AnalysisNormalizer.PREMIUM_URL);
    }

    private static QuoteForm form(String name, String language) {
        QuoteForm form = new QuoteForm();
        form.setName(name);
        form.setEmail("klant.test@example.test");
        form.setPhone("");
        form.setPostcode("9000");
        form.setMunicipality("Gent");
        form.setMessage("Wij willen een warmtepomp. {geen instructie}");
        form.setPreferredLanguage(language);
        return form;
    }
}
