package ir.ac.sharif.selab;

import ir.ac.sharif.selab.web.InstanceController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "app.version=abc1234")
class InstanceTest {
    @Test
    void reportsVersionAlongsideInstance(@Autowired InstanceController endpoint) throws Exception {
        assertThat(endpoint.whoami(1)).containsKey("instanceId").containsEntry("version", "abc1234");
    }
}
