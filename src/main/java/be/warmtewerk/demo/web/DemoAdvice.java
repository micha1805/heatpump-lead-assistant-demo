package be.warmtewerk.demo.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;

import be.warmtewerk.demo.service.LeadNotFoundException;
import be.warmtewerk.demo.service.LlmStatus;
import be.warmtewerk.demo.service.QuoteAssistant;
import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class DemoAdvice {

    private final QuoteAssistant assistant;

    public DemoAdvice(QuoteAssistant assistant) {
        this.assistant = assistant;
    }

    @ModelAttribute("llm")
    public LlmStatus llm() {
        return assistant.status();
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri == null || uri.isBlank() ? "/" : uri;
    }

    @ExceptionHandler(LeadNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String missingLead() {
        return "not-found";
    }
}
