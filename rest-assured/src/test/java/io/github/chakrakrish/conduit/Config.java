package io.github.chakrakrish.conduit;

/** Run settings from system properties or environment variables, so CI and local runs share one path. */
public final class Config {
    public static final String API_URL = value("conduit.apiUrl", "CONDUIT_API_URL", "https://api.realworld.show/api");
    public static final String PASSWORD = value("conduit.password", "CONDUIT_TEST_PASSWORD", "Pw-for-tests-123");

    private Config() {}

    private static String value(String property, String env, String fallback) {
        String fromProperty = System.getProperty(property);
        if (fromProperty != null && !fromProperty.isBlank()) return fromProperty;
        String fromEnv = System.getenv(env);
        return fromEnv != null && !fromEnv.isBlank() ? fromEnv : fallback;
    }
}
