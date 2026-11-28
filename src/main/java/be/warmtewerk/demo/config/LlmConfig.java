package be.warmtewerk.demo.config;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestClient;

import be.warmtewerk.demo.service.LlmQuoteAssistant;
import be.warmtewerk.demo.service.LlmStatus;
import be.warmtewerk.demo.service.QuoteAssistant;
import be.warmtewerk.demo.service.StubQuoteAssistant;

@Configuration
@EnableConfigurationProperties(LlmProperties.class)
public class LlmConfig {

    private static final Logger log = LoggerFactory.getLogger(LlmConfig.class);

    @Bean
    QuoteAssistant quoteAssistant(LlmProperties properties) {
        LlmStatus status = new LlmStatus(
                properties.enabled(), properties.resolvedModel(), properties.resolvedBaseUrl());
        StubQuoteAssistant stub = new StubQuoteAssistant(status.offlineCopy());
        if (!properties.enabled()) {
            log.info("LLM_API_KEY is not set. Offline demo mode: canned replies, no model call.");
            return stub;
        }
        log.info("LLM enabled. model={} baseUrl={}", status.model(), status.baseUrl());
        return new LlmQuoteAssistant(chatClient(properties), stub, status);
    }

    private static ChatClient chatClient(LlmProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(40));

        OpenAiApi api = OpenAiApi.builder()
                .baseUrl(properties.resolvedBaseUrl())
                .apiKey(properties.apiKey().trim())
                .restClientBuilder(RestClient.builder().requestFactory(factory))
                .build();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(properties.resolvedModel())
                .build();

        RetryTemplate retry = new RetryTemplate();
        retry.setRetryPolicy(new SimpleRetryPolicy(1));

        OpenAiChatModel model = OpenAiChatModel.builder()
                .openAiApi(api)
                .defaultOptions(options)
                .retryTemplate(retry)
                .build();

        return ChatClient.builder(model).build();
    }
}
