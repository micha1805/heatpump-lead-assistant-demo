package be.warmtewerk.demo.web;

import java.util.UUID;

import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import be.warmtewerk.demo.service.LeadService;
import jakarta.validation.Valid;

@Controller
public class SiteController {

    private final LeadService leads;

    public SiteController(LeadService leads) {
        this.leads = leads;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/offerte")
    public String form(Model model) {
        if (!model.containsAttribute("form")) {
            QuoteForm form = new QuoteForm();
            if ("fr".equals(LocaleContextHolder.getLocale().getLanguage())) {
                form.setPreferredLanguage("fr");
            }
            model.addAttribute("form", form);
        }
        return "quote-form";
    }

    @PostMapping("/offerte")
    public String submit(@Valid @ModelAttribute("form") QuoteForm form, BindingResult errors) {
        if (errors.hasErrors()) {
            return "quote-form";
        }
        return "redirect:/offerte/" + leads.submit(form).getId();
    }

    @GetMapping("/offerte/{id}")
    public String result(@PathVariable UUID id, Model model) {
        model.addAttribute("lead", leads.get(id));
        return "quote-result";
    }
}
