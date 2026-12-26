package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class WorkshopController {

    private final WorkshopService workshopService;
    private final InstructorService instructorService;

    public WorkshopController(WorkshopService workshopService,
                              InstructorService instructorService) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
    }

    // Redirect од почетната страна
    @GetMapping("/")
    public String redirectToWorkshops() {
        return "redirect:/workshops";
    }

    // 1. Прикажување и пребарување работилници
    @GetMapping("/workshops")
    public String getWorkshopsPage(
            @RequestParam(required = false) String text,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long instructorId,
            @RequestParam(required = false) String errorMessage,
            HttpServletRequest request,
            Model model) {

        if (text != null && text.isBlank()) {
            text = null;
        }

        if (instructorId != null) {
            model.addAttribute("workshops",
                    workshopService.findAllByInstructor(instructorId));
        } else if (text != null || maxPrice != null) {
            model.addAttribute("workshops",
                    workshopService.search(text, maxPrice));
        } else {
            model.addAttribute("workshops",
                    workshopService.listAll());
        }

        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("instructorId", instructorId);
        model.addAttribute("text", text);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("currentUsername", request.getRemoteUser());
        model.addAttribute("registrationAction", "/registration");

        return "listWorkshops";
    }

    // 2. Додавање нова работилница
    @PostMapping("/workshops/add")
    public String saveWorkshop(
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam Integer capacity,
            @RequestParam(required = false) Long instructorId,
            HttpServletRequest request) {

        if (request.isUserInRole("INSTRUCTOR")) {
            instructorId = currentInstructor(request).getId();
        }

        try {
            workshopService.create(title, category, price,
                    capacity, instructorId);
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            return redirectWithError(e.getMessage());
        }
    }

    // 3. Ажурирање работилница
    @PostMapping("/workshops/edit/{workshopId}")
    public String editWorkshop(
            @PathVariable Long workshopId,
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam Integer capacity,
            @RequestParam(required = false) Long instructorId,
            HttpServletRequest request) {

        checkCanEdit(workshopId, request);

        if (request.isUserInRole("INSTRUCTOR")) {
            instructorId = currentInstructor(request).getId();
        }

        try {
            workshopService.update(workshopId, title, category,
                    price, capacity, instructorId);
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            return redirectWithError(e.getMessage());
        }
    }

    // 4. Бришење работилница
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/workshops/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {
        workshopService.deleteById(id);
        return "redirect:/workshops";
    }

    // 5. Прикажување форма за додавање
    @GetMapping("/workshops/workshop-form")
    public String getAddWorkshopPage(HttpServletRequest request, Model model) {
        addCurrentInstructor(request, model);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("workshop", null);
        return "workshop-form";
    }

    // 6. Прикажување форма за уредување
    @GetMapping("/workshops/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id,
                                      HttpServletRequest request,
                                      Model model) {
        checkCanEdit(id, request);

        Workshop workshop = workshopService.findById(id).orElse(null);
        if (workshop == null) {
            return redirectWithError("WorkshopNotFound");
        }

        addCurrentInstructor(request, model);
        model.addAttribute("workshop", workshop);
        model.addAttribute("instructors", instructorService.findAll());
        return "workshop-form";
    }

    private void checkCanEdit(Long id, HttpServletRequest request) {
        if (!workshopService.canEdit(id, request.getRemoteUser(),
                request.isUserInRole("ADMIN"))) {
            throw new AccessDeniedException("Not your workshop");
        }
    }

    private Instructor currentInstructor(HttpServletRequest request) {
        return instructorService.findByUsername(request.getRemoteUser())
                .orElseThrow(() -> new AccessDeniedException("Instructor not found"));
    }

    private void addCurrentInstructor(HttpServletRequest request, Model model) {
        if (request.isUserInRole("INSTRUCTOR")) {
            model.addAttribute("currentInstructor", currentInstructor(request));
        }
    }

    private String redirectWithError(String message) {
        return "redirect:/workshops?errorMessage="
                + URLEncoder.encode(message, StandardCharsets.UTF_8);
    }
}