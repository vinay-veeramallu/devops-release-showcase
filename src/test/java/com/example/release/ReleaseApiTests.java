package com.example.release;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
                properties = "release.revision=test-build")
class ReleaseApiTests {
    private final RestClient client;

    @Autowired
    ReleaseApiTests(@LocalServerPort int port) {
        client = RestClient.create("http://127.0.0.1:" + port);
    }

    @Test
    void exposesTheExpectedBuildRevision() {
        var response = client.get().uri("/api/release").retrieve().body(ReleaseResponse.class);
        assertThat(response).isEqualTo(new ReleaseResponse("release-api", "test-build"));
    }

    @Test
    void healthEndpointReportsUp() {
        var response = client.get().uri("/actuator/health").retrieve().body(HealthResponse.class);
        assertThat(response).isEqualTo(new HealthResponse("UP"));
    }

    record ReleaseResponse(String service, String revision) {}
    record HealthResponse(String status) {}
}
