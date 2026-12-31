package ir.ac.sharif.selab;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DelayValidationTest {
    @Test
    void rejectsNegativeDelay(@Value("${local.server.port}") int port) throws Exception {
        var url = URI.create("http://127.0.0.1:" + port + "/api/whoami?delayMs=-1");
        var request = HttpRequest.newBuilder(url).GET().build();
        var result = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(result.statusCode()).isEqualTo(400);
    }
}
