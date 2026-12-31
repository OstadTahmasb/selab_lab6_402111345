package ir.ac.sharif.selab;

import java.io.File;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("browser")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CourseBrowserIT {
    @Test
    void editDraft(@Value("${local.server.port}") int port,
                   @Value("${spring.datasource.url}") String url) throws Exception {
        assertThat(url).startsWith("jdbc:postgresql:");
        var runner = new ProcessBuilder("node_modules/.bin/playwright", "test", "tests/course.spec.js")
                .directory(new File("..")).redirectErrorStream(true);
        runner.environment().put("SITE", "http://127.0.0.1:" + port);
        var process = runner.start();
        process.getInputStream().transferTo(System.out);
        assertThat(process.waitFor()).isZero();
    }
}
