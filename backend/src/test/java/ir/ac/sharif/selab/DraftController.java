package ir.ac.sharif.selab;

import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.repository.CourseRepository;
import ir.ac.sharif.selab.service.CourseService;
import ir.ac.sharif.selab.service.DemoUserResolver;
import ir.ac.sharif.selab.web.BadRequestException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@Profile("browser")
@RestController
@RequestMapping("/api/drafts/{id}")
@Transactional
class DraftController {
    private final CourseService courses;
    private final DemoUserResolver users;
    private final CourseRepository repository;
    private final JdbcTemplate db;

    DraftController(CourseService courses, DemoUserResolver users, CourseRepository repository,
                    JdbcTemplate db) {
        this.courses = courses;
        this.users = users;
        this.repository = repository;
        this.db = db;
    }

    private void checkDraft(Long id, Long user) {
        var course = courses.findCourse(id);
        users.requireOwner(course.getInstructor(), users.requireInstructor(user).getId());
        if (course.getStatus() != CourseStatus.DRAFT) {
            throw new BadRequestException("درس منتشر شده است");
        }
    }

    record Rename(@NotBlank @Size(max = 200) String title) {}

    @PatchMapping
    public void rename(@PathVariable Long id, @RequestHeader("X-Demo-User-Id") Long user,
                       @Valid @RequestBody Rename request) {
        checkDraft(id, user);
        db.update("update courses set title = ? where id = ?", request.title().trim(), id);
    }

    @DeleteMapping
    public void remove(@PathVariable Long id, @RequestHeader("X-Demo-User-Id") Long user) {
        checkDraft(id, user);
        repository.deleteById(id);
    }
}
