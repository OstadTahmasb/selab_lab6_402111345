package ir.ac.sharif.selab;

import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.repository.AppUserRepository;
import ir.ac.sharif.selab.repository.CourseRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PostgresIT {
    @Test
    @Transactional
    void roundTripCourse(@Autowired JdbcTemplate db, @Autowired EntityManager manager,
                         @Autowired CourseRepository courses, @Autowired AppUserRepository users) {
        assertThat(db.queryForObject("select version()", String.class)).startsWith("PostgreSQL");
        var teacher = users.findAll().stream().filter(u -> u.getRole() == Role.INSTRUCTOR)
                .findFirst().orElseThrow();
        var id = courses.saveAndFlush(new Course("PG601", "پایگاه داده", teacher)).getId();
        manager.clear();
        assertThat(courses.findById(id).orElseThrow().getTitle()).isEqualTo("پایگاه داده");
    }
}
