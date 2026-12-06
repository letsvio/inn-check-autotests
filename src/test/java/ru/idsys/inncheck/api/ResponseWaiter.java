package ru.idsys.inncheck.api;

import io.qameta.allure.Step;
import org.awaitility.Awaitility;
import ru.idsys.inncheck.config.Settings;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;

public class ResponseWaiter {
    private static final Logger LOG=Logger.getLogger(ResponseWaiter.class.getName());
    @Step("Дождаться финального статуса SOAP-запроса {queryId}")
    public SoapResult awaitFinal(String queryId) {
        AtomicReference<SoapResult> latest=new AtomicReference<>();
        LOG.info("Polling request " + queryId + " up to " + Settings.pollTimeout().toSeconds() + " seconds");
        Awaitility.await("final response for query " + queryId)
                .pollDelay(java.time.Duration.ZERO).pollInterval(Settings.pollInterval()).atMost(Settings.pollTimeout())
                .until(() -> {
                    SoapResult result=new SoapClient().poll(queryId);
                    latest.set(result);
                    String status=normalizeStatus(result.attribute("INNMatchResults","objectStatus"));
                    String statusName=result.attribute("INNMatchResults","statusName").trim();
                    LOG.info("Request " + queryId + " status=" + status + ", statusName=" + statusName);
                    return result.getHttpStatus() < 500 && isFinalStatus(status) &&
                            !statusName.isEmpty() && !statusName.toLowerCase(java.util.Locale.ROOT).contains("очеред");
                });
        return latest.get();
    }
    public static boolean isPositive(SoapResult result) {
        String statusName = result.attribute("INNMatchResults","statusName").trim().toLowerCase(java.util.Locale.ROOT);
        return "OK".equals(normalizeStatus(result.attribute("INNMatchResults","objectStatus")))
                && !statusName.isEmpty() && !statusName.contains("очеред") && !statusName.contains("ошиб");
    }
    public static boolean isFinal(SoapResult result) {
        String statusName = result.attribute("INNMatchResults","statusName").trim();
        return isFinalStatus(normalizeStatus(result.attribute("INNMatchResults","objectStatus")))
                && !statusName.isEmpty() && !statusName.toLowerCase(java.util.Locale.ROOT).contains("очеред");
    }
    private static boolean isFinalStatus(String status) {
        return "OK".equals(status) || "ERROR".equals(status) || "INVALID".equals(status);
    }
    private static String normalizeStatus(String status) {
        return status.trim().toUpperCase(java.util.Locale.ROOT)
                .replace('\u041E', 'O').replace('\u041A', 'K');
    }
}
