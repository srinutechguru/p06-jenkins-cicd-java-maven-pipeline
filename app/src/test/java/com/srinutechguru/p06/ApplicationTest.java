package com.srinutechguru.p06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationTest {

    @Test
    void rootPayloadContainsServiceAndEnv() {
        String json = HealthController.rootPayload("dev");
        assertTrue(json.contains("srinutechguru-p06-java-cicd"));
        assertTrue(json.contains("\"environment\":\"dev\""));
    }

    @Test
    void healthPayloadReportsUp() {
        String json = HealthController.healthPayload("prod");
        assertTrue(json.contains("\"status\":\"UP\""));
        assertTrue(json.contains("\"environment\":\"prod\""));
    }
}
