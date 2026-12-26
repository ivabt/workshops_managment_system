package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/my-registrations")
public class MyRegistrationsController {

    private final RegistrationService registrationService;

    public MyRegistrationsController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String list(Principal principal, Model model) {
        model.addAttribute("registrations",
                registrationService.findAllByUsername(principal.getName()));
        return "myRegistrations";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal) {
        registrationService.cancel(id, principal.getName());
        return "redirect:/my-registrations";
    }
}