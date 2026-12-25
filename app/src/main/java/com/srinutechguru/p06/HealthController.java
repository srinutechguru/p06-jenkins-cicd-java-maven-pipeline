package com.srinutechguru.p06;

public final class HealthController {

    private HealthController() {
        // Utility class
    }

    public static String rootPayload(String env) {
        return String.format(
            "{\"service\":\"srinutechguru-p06-java-cicd\","
            + "\"author\":\"Srinivasulu Kothapeta (SrinuTechGuru)\","
            + "\"environment\":\"%s\","
            + "\"version\":\"1.0.0\","
            + "\"message\":\"Automated Jenkins Java/Maven CI/CD Pipeline is LIVE!\"}",
            env
        );
    }

    public static String healthPayload(String env) {
        return String.format("{\"status\":\"UP\",\"environment\":\"%s\"}", env);
    }
}
