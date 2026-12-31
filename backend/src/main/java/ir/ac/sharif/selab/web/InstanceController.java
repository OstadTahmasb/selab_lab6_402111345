package ir.ac.sharif.selab.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class InstanceController {
    private final String instanceId;
    private final String version;

    public InstanceController(@Value("${HOSTNAME:local}") String instanceId,
                              @Value("${app.version:local}") String version) {
        this.instanceId = instanceId;
        this.version = version;
    }

    @GetMapping("/api/whoami")
    public Map<String, String> whoami(@RequestParam(defaultValue = "0") int delayMs)
            throws InterruptedException {
        if (delayMs < -1 || delayMs > 5000) {
            throw new BadRequestException("زمان تأخیر باید بین صفر و ۵۰۰۰ میلی‌ثانیه باشد");
        }
        if (delayMs > 0) {
            Thread.sleep(delayMs);
        }
        return Map.of("instanceId", instanceId, "version", version);
    }
}
