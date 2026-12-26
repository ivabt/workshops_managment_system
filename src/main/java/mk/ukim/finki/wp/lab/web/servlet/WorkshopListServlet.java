
package mk.ukim.finki.wp.lab.web.servlet;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import mk.ukim.finki.wp.lab.service.InstructorService;

import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.WorkshopService;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@WebServlet(name = "workshopListServlet", urlPatterns = "/servlet/workshops")
public class WorkshopListServlet extends HttpServlet {

    @Autowired
    private InstructorService instructorService;

    @Autowired
    private WorkshopService workshopService;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        super.init();
        SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this);
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html; charset=UTF-8");

        String text = req.getParameter("text");
        String maxPriceParam = req.getParameter("maxPrice");
        String errorMessage = req.getParameter("errorMessage");

        if (text != null && text.isBlank()) {
            text = null;
        }

        if (maxPriceParam != null && maxPriceParam.isBlank()) {
            maxPriceParam = null;
        }

        Double maxPrice = null;

        if (maxPriceParam != null && !maxPriceParam.isBlank()) {
            try {
                maxPrice = Double.parseDouble(maxPriceParam);
                if (maxPrice < 0) {
                    errorMessage = "Maximum price cannot be negative";
                    maxPrice = null;
                }
            } catch (NumberFormatException e) {
                errorMessage = "Invalid maximum price";
                maxPriceParam = null;
            }
        }

        List<Workshop> workshops;

        if (text != null || maxPrice != null) {
            workshops = workshopService.search(text, maxPrice);
        } else {
            workshops = workshopService.listAll();
        }

        JakartaServletWebApplication application =
                JakartaServletWebApplication.buildApplication(
                        getServletContext()
                );

        WebContext context = new WebContext(
                application.buildExchange(req, resp),
                Locale.getDefault()
        );
        context.setVariable("workshops", workshops);
        context.setVariable("currentUsername", req.getRemoteUser());
        context.setVariable("instructors", instructorService.findAll());
        context.setVariable("text", text);
        context.setVariable("maxPrice", maxPriceParam);
        context.setVariable("errorMessage", errorMessage);
        context.setVariable("registrationAction", "/servlet/registration");
        templateEngine.process(
                "listWorkshops",
                context,
                resp.getWriter()
        );

    }
}
