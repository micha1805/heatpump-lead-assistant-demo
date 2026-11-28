package be.warmtewerk.demo.web;

import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import be.warmtewerk.demo.service.LeadService;

@Controller
public class DashboardController {

    private final LeadService leads;

    public DashboardController(LeadService leads) {
        this.leads = leads;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("leads", leads.all());
        return "dashboard";
    }

    @GetMapping("/dashboard/{id}")
    public String lead(@PathVariable UUID id, Model model) {
        model.addAttribute("lead", leads.get(id));
        return "lead";
    }

    @PostMapping("/dashboard/{id}/follow-up")
    public String followUp(@PathVariable UUID id) {
        leads.draftFollowUp(id);
        return "redirect:/dashboard/" + id;
    }
}
