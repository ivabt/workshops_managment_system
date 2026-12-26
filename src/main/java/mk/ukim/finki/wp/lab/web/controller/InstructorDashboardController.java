package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/my-workshops")
public class InstructorDashboardController {

    private final WorkshopService workshopService;
    private final RegistrationService registrationService;

    public InstructorDashboardController(WorkshopService workshopService,
                                         RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.registrationService = registrationService;
    }

    @GetMapping
    public String dashboard(Principal principal, Model model) {
        List<Workshop> workshops =
                workshopService.findAllByInstructorUsername(principal.getName());

        Map<Long, Integer> counts = new HashMap<>();
        Map<Long, Integer> seats = new HashMap<>();

        for (Workshop w : workshops) {
            List<Registration> list =
                    registrationService.findAllByWorkshop(w.getId());
            counts.put(w.getId(), list.size());
            seats.put(w.getId(), list.stream()
                    .mapToInt(Registration::getNumberOfSeats)
                    .sum());
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("counts", counts);
        model.addAttribute("seats", seats);
        return "myWorkshops";
    }

    @GetMapping("/{id}/participants")
    public String participants(@PathVariable Long id,
                               Principal principal, Model model) {
        if (!workshopService.canEdit(id, principal.getName(), false)) {
            throw new AccessDeniedException("Not your workshop");
        }
        model.addAttribute("registrations",
                registrationService.findAllByWorkshop(id));
        return "participants";
    }
}