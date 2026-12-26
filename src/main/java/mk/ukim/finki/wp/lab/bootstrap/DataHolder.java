package mk.ukim.finki.wp.lab.bootstrap;
import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DataHolder {

    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;

    public DataHolder(InstructorRepository instructorRepository,
                      WorkshopRepository workshopRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
    }

    @PostConstruct
    public void init() {

        // 1. Save instructors if the table is empty
        if (instructorRepository.count() == 0) {

            List<Instructor> instructors = List.of(
                    new Instructor("Petar", "Petrovski", "petar@gmail.com", "Java Programming"),
                    new Instructor("Ana", "Angelevska", "ana@gmail.com", "Web Development"),
                    new Instructor("Marko", "Markovski", "marko@gmail.com", "Data Science")
            );

            instructorRepository.saveAll(instructors);
        }

        Map<String, String> usernames = Map.of(
                "petar@gmail.com", "petar.petrovski",
                "ana@gmail.com", "ana.angelevska",
                "marko@gmail.com", "marko.markovski");

        instructorRepository.findAll().forEach(instructor -> {
            String username = usernames.get(instructor.getEmail());
            if (username != null && instructor.getUsername() == null) {
                instructor.setUsername(username);
                instructorRepository.save(instructor);
            }
        });

        // 2. Save workshops if the table is empty
        if (workshopRepository.count() == 0) {

            List<Instructor> instructors = instructorRepository.findAll();

            Instructor petar = findInstructor(instructors, "petar@gmail.com");
            Instructor ana = findInstructor(instructors, "ana@gmail.com");
            Instructor marko = findInstructor(instructors, "marko@gmail.com");

            List<Workshop> workshops = List.of(
                    new Workshop("Java Basics", "Programming", 1200, 0, petar),
                    new Workshop("Spring Boot", "Programming", 1800, 15, petar),
                    new Workshop("Web Design", "Design", 1000, 12, ana),
                    new Workshop("Python for Beginners", "Programming", 900, 25, marko),
                    new Workshop("Database Fundamentals", "Databases", 1300, 10, petar),
                    new Workshop("Machine Learning", "AI", 2500, 8, marko),
                    new Workshop("UI/UX Design", "Design", 1500, 14, ana),
                    new Workshop("Cybersecurity", "Security", 2000, 0, petar),
                    new Workshop("Data Science", "Data", 2200, 9, marko),
                    new Workshop("Mobile App Development", "Development", 1700, 11, ana)
            );

            workshopRepository.saveAll(workshops);
        }
    }

    private Instructor findInstructor(List<Instructor> instructors,
                                      String email) {
        return instructors.stream()
                .filter(i -> i.getEmail().equals(email))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Instructor not found: " + email));
    }
}
