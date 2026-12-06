package ru.idsys.inncheck.tests;

import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import ru.idsys.inncheck.api.ResponseWaiter;
import ru.idsys.inncheck.api.SoapClient;
import ru.idsys.inncheck.api.SoapResult;
import ru.idsys.inncheck.config.Settings;
import ru.idsys.inncheck.model.Customer;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Проверка соответствия ИНН ФЛ")
@Feature("Проверка соответствия ИНН ФЛ установочным данным ФЛ")
@TestMethodOrder(MethodOrderer.DisplayName.class)
class ApiTests {
    private final SoapClient client = new SoapClient();

    @Test
    @Tag("smoke")
    @DisplayName("API-1: отправка документа и начальный статус")
    @Story("INN_MATCH: постановка запроса в очередь")
    @Severity(SeverityLevel.CRITICAL)
    void submitDocumentAndCheckInitialStatus() {
        SoapResult submitted = client.submit(Customer.matchingFixture());
        assertEquals(200, submitted.getHttpStatus(), submitted.toString());
        assertFalse(submitted.isFault(), "Сервис не должен вернуть SOAP Fault: " + submitted);
        assertEquals("OK", submitted.attribute("CustomerData", "objectStatus").trim().toUpperCase(Locale.ROOT),
                "CustomerData должен подтвердить успешный приём запроса: " + submitted);
        assertFalse(requestId(submitted).isEmpty(), "Сервис должен вернуть requestID для polling");

        String initialStatus = submitted.attribute("INNMatchResults", "statusName").trim();
        assertTrue(initialStatus.isEmpty() || initialStatus.toLowerCase(Locale.ROOT).contains("очеред"),
                "Если сервис вернул подпись начального статуса, ожидается очередь; фактически: " + initialStatus);
    }

    @Test
    @Tag("async")
    @DisplayName("API-2: ожидание финального ответа ведомства")
    @Story("INN_MATCH: асинхронный ответ")
    @Severity(SeverityLevel.CRITICAL)
    void waitForExternalResponse() {
        SoapResult submitted = client.submit(Customer.matchingFixture());
        assertEquals(200, submitted.getHttpStatus(), submitted.toString());
        assertFalse(submitted.isFault(), submitted.toString());
        String queryId = requestId(submitted);
        assertFalse(queryId.isEmpty(), "Сервис должен вернуть requestID для polling");

        SoapResult result = new ResponseWaiter().awaitFinal(queryId);
        assertTrue(ResponseWaiter.isFinal(result),
                "Ожидался финальный статус «Подготовлен ответ» или «Ошибка», получен: " + result);
    }

    @Test
    @Tag("smoke")
    @DisplayName("API-3: ошибка валидации некорректного запроса")
    @Story("Ошибки реквизитов")
    void invalidDocumentReturnsError() {
        Customer invalid = Customer.matchingFixture().withSurname("").withInn("12").withDepartmentCode("1");
        SoapResult response = client.submit(invalid);
        assertTrue(response.getHttpStatus() >= 200 && response.getHttpStatus() < 500, response.toString());
        String status = response.attribute("CustomerData", "objectStatus");
        assertTrue(response.isFault() || response.hasApplicationError()
                        || "ERROR".equalsIgnoreCase(status) || "INVALID".equalsIgnoreCase(status),
                "Ожидался SOAP Fault или структура Errors/Error/code: " + response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("API-4: WS-Security отклоняет неверные учетные данные")
    @Story("Авторизация WS-Security")
    @Severity(SeverityLevel.CRITICAL)
    void invalidWsSecurityCredentialsAreRejected() {
        SoapResult response = client.submitWithCredentials(Customer.matchingFixture(),
                Settings.invalidWsUsername(), Settings.invalidWsPassword());
        assertTrue(response.getHttpStatus() == 401 || response.getHttpStatus() == 403 || isAuthenticationFault(response),
                "Ожидался HTTP 401/403 или SOAP Fault об ошибке WS-Security: " + response);
    }

    private String requestId(SoapResult response) {
        String id = response.attribute("INNMatchResults", "requestID");
        return id.isEmpty() ? response.value("requestID") : id;
    }

    private boolean isAuthenticationFault(SoapResult response) {
        String body = response.getBody().toLowerCase(Locale.ROOT);
        boolean authenticationFailure = body.contains("failedauthentication")
                || body.contains("failed authentication") || body.contains("authentication failed")
                || body.contains("security token") || body.contains("invalid username")
                || body.contains("invalid password") || body.contains("not authorized")
                || body.contains("unauthorized");
        // При неверных кредах WS-Security демо-стенд возвращает ровно эту ошибку авторизации Firebird.
        boolean rejectedDatabaseLogin = body.contains("your user name and password are not defined")
                && body.contains("sqlstate:28000");
        return response.isFault() && (authenticationFailure || rejectedDatabaseLogin);
    }
}
