
package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@WebServlet(name = "registrationServlet", urlPatterns = "/servlet/registration")
public class RegistrationServlet extends HttpServlet {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        super.init();
        SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String workshopTitle = req.getParameter("workshopTitle");
        String participantName = req.getParameter("participantName");
        String participantEmail = req.getParameter("participantEmail");
        String numSeatsParam = req.getParameter("numSeats");

        int numSeats;

        try {
            numSeats = Integer.parseInt(numSeatsParam);
        } catch (NumberFormatException e) {
            redirectWithError(req, resp, "Invalid number of seats");
            return;
        }

        Registration registration;

        try {
            registration = registrationService.register(
                    workshopTitle,
                    participantName,
                    participantEmail,
                    numSeats,
                    req.getRemoteUser()
            );
        } catch (IllegalArgumentException e) {
            redirectWithError(req, resp, e.getMessage());
            return;
        }

        resp.setContentType("text/html; charset=UTF-8");

        Context context = new Context(Locale.getDefault());
        context.setVariable("registration", registration);
        context.setVariable("clientIp", req.getRemoteAddr());
        context.setVariable("userAgent", req.getHeader("User-Agent"));

        templateEngine.process(
                "registrationConfirmation",
                context,
                resp.getWriter()
        );
    }

    private void redirectWithError(HttpServletRequest req,
                                   HttpServletResponse resp,
                                   String message) throws IOException {

        String encodedMessage = URLEncoder.encode(
                message == null ? "Registration failed" : message,
                StandardCharsets.UTF_8
        );

        resp.sendRedirect(
                req.getContextPath() + "/workshops?errorMessage=" + encodedMessage
        );
    }
}
