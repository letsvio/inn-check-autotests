package ru.idsys.inncheck.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

/** Приоритет конфигурации: переменные окружения -> свойства JVM -> файл config.properties. */
public final class Settings {
    private static final Properties FILE = new Properties();
    static {
        try (InputStream input = Settings.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) FILE.load(input);
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }
    private Settings() { }

    private static String value(String env, String property, String fallback) {
        String fromEnv = System.getenv(env);
        if (fromEnv != null && !fromEnv.trim().isEmpty()) return fromEnv.trim();
        String fromJvm = System.getProperty(property);
        if (fromJvm != null && !fromJvm.trim().isEmpty()) return fromJvm.trim();
        String fromFile = FILE.getProperty(property);
        if (fromFile != null && !fromFile.trim().isEmpty()) return fromFile.trim();
        if (fallback != null) return fallback.trim();
        throw new IllegalStateException("Missing configuration: set " + env + " or -D" + property
                + " or add " + property + " to config.properties");
    }
    public static String appUrl() { return value("APP_BASE_URL", "app.base.url", null); }
    public static String soapEndpoint() { return value("SOAP_ENDPOINT", "soap.endpoint", null); }
    public static String uiUsername() { return value("UI_USERNAME", "ui.username", ""); }
    public static String uiPassword() { return value("UI_PASSWORD", "ui.password", ""); }
    public static String wsUsername() { return value("WS_USERNAME", "ws.username", ""); }
    public static String wsPassword() { return value("WS_PASSWORD", "ws.password", ""); }
    public static String invalidWsUsername() { return value("INVALID_WS_USERNAME", "ws.invalid.username", "invalid-user"); }
    public static String invalidWsPassword() { return value("INVALID_WS_PASSWORD", "ws.invalid.password", "invalid-password"); }
    public static Duration pollTimeout() { return Duration.ofSeconds(Long.parseLong(value("POLL_TIMEOUT_SECONDS", "poll.timeout.seconds", "600"))); }
    public static Duration pollInterval() { return Duration.ofSeconds(Long.parseLong(value("POLL_INTERVAL_SECONDS", "poll.interval.seconds", "10"))); }
    public static Duration uiActionTimeout() { return Duration.ofSeconds(Long.parseLong(value("UI_ACTION_TIMEOUT_SECONDS", "ui.action.timeout.seconds", "30"))); }
    public static Duration uiPollInterval() { return Duration.ofSeconds(Long.parseLong(value("UI_POLL_INTERVAL_SECONDS", "ui.poll.interval.seconds", "1"))); }
    public static int selenideTimeoutMs() { return Math.toIntExact(Duration.ofSeconds(Long.parseLong(value("SELENIDE_TIMEOUT_SECONDS", "selenide.timeout.seconds", "15"))).toMillis()); }
    public static int httpTimeoutMs() { return Integer.parseInt(value("HTTP_TIMEOUT_SECONDS", "http.timeout.seconds", "30")) * 1000; }
    public static boolean headless() { return Boolean.parseBoolean(value("HEADLESS", "headless", "false")); }
}
