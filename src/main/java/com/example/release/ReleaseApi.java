package com.example.release;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class ReleaseApi {
    public static void main(String[] args) {
        SpringApplication.run(ReleaseApi.class, args);
    }
}

@RestController
class ReleaseController {
    private final String revision;

    ReleaseController(@Value("${release.revision:local}") String revision) {
        this.revision = revision;
    }

    @GetMapping("/api/release")
    ReleaseDetails release() {
        return new ReleaseDetails("release-api", revision);
    }

    record ReleaseDetails(String service, String revision) {}
}
