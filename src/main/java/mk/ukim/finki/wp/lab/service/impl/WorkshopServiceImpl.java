
package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final InstructorRepository instructorRepository;

    public WorkshopServiceImpl(
            WorkshopRepository workshopRepository,
            InstructorRepository instructorRepository) {
        this.workshopRepository = workshopRepository;
        this.instructorRepository = instructorRepository;
    }

    @Override
    public List<Workshop> listAll() {
        return workshopRepository.findAll();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        return workshopRepository.findAll().stream()
                .filter(workshop ->
                        text == null || text.isBlank()
                                || workshop.getTitle().toLowerCase().contains(text.toLowerCase())
                                || workshop.getCategory().toLowerCase().contains(text.toLowerCase()))
                .filter(workshop ->
                        maxPrice == null || workshop.getPrice() <= maxPrice)
                .toList();
    }

    @Override
    public Optional<Workshop> findById(Long id) {
        return workshopRepository.findById(id);
    }

    @Override
    public List<Workshop> findAllByInstructor(Long instructorId) {
        return workshopRepository.findAllByInstructor_Id(instructorId);
    }

    @Override
    public Workshop create(String title, String category, Double price,
                           Integer capacity, Long instructorId) {

        validate(title, category, price, capacity);

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("InstructorNotFound"));

        Workshop workshop = new Workshop(
                title, category, price, capacity, instructor
        );

        return workshopRepository.save(workshop);
    }

    @Override
    public Workshop update(Long id, String title, String category,
                           Double price, Integer capacity, Long instructorId) {

        validate(title, category, price, capacity);

        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("WorkshopNotFound"));

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("InstructorNotFound"));

        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);
        workshop.setInstructor(instructor);

        return workshopRepository.save(workshop);
    }

    @Override
    public void deleteById(Long id) {
        workshopRepository.deleteById(id);
    }

    private void validate(String title, String category,
                          Double price, Integer capacity) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Invalid title");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Invalid category");
        }

        if (price == null || price < 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        if (capacity == null || capacity < 0) {
            throw new IllegalArgumentException("Invalid capacity");
        }
    }
    @Override
    public boolean canEdit(Long workshopId, String username, boolean isAdmin) {
        return isAdmin || workshopRepository.findById(workshopId)
                .map(w -> w.getInstructor() != null
                        && username != null
                        && username.equals(w.getInstructor().getUsername()))
                .orElse(false);
    }
    @Override
    public List<Workshop> findAllByInstructorUsername(String username) {
        return workshopRepository.findAllByInstructor_Username(username);
    }
}
