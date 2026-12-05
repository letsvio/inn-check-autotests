package ru.idsys.inncheck.steps;

import io.cucumber.java.ru.*;
import io.qameta.allure.Step;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Assumptions;
import ru.idsys.inncheck.api.ResponseWaiter;
import ru.idsys.inncheck.api.SoapClient;
import ru.idsys.inncheck.api.SoapResult;
import ru.idsys.inncheck.config.Settings;
import ru.idsys.inncheck.model.Customer;
import ru.idsys.inncheck.ui.*;
import ru.idsys.inncheck.utils.TestContext;
import java.time.Duration;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

public class UiSteps {
    private static final String[] FINAL_UI_STATUSES = {
            "Подготовлен ответ", "Получен ответ", "Ошибка", "Ошибка отправки"
    };

    private final TestContext context;
    private DocumentsPage documents;
    private DocumentFormPage form;

    public UiSteps(TestContext context) { this.context = context; }

    @Дано("пользователь вошел в систему")
    @Step("Войти в веб-интерфейс")
    public void login() {
        Assumptions.assumeTrue(!Settings.uiUsername().isEmpty() && !Settings.uiPassword().isEmpty(),
                "Укажите UI_USERNAME и UI_PASSWORD для запуска UI-сценариев");
        BrowserConfig.configure();
        documents = new LoginPage().open().login(Settings.uiUsername(), Settings.uiPassword()).shouldBeOpened();
    }

    @Когда("открывает веб-интерфейс для проверки")
    public void openUiForVerification() { login(); }

    @Когда("создает документ с данными, соответствующими тестовому сценарию")
    public void createValidDocument() {
        context.setCustomer(Customer.uniqueUiFixture());
        form = documents.createDocument();
        form.fill(context.getCustomer());
        assertTrue(form.containsEnteredValues(context.getCustomer()),
                "После ввода значения в форме должны совпадать с фикстурой");
    }

    @Когда("открывает пустую форму документа и отправляет ее")
    public void submitEmptyForm() {
        form = documents.createDocument();
        form.save();
    }

    @Когда("сохраняет документ")
    public void save() {
        documents = form.saveAndClose();
        Customer customer = context.getCustomer();
        documents.filterByDocumentNumber(customer.getNumber());
        assertTrue(documents.rowMatches(customer), "В сохраненной записи должны сохраниться введенные значения");
        assertEquals("Новый", documents.statusTextOf(customer),
                "Созданный документ должен получить начальный статус «Новый»");
    }

    @Тогда("документ появляется в списке со значениями из формы")
    public void verifyCreated() {
        assertTrue(documents.hasRow(context.getCustomer()), "В списке должен быть найден точный документ из формы");
        assertTrue(documents.rowMatches(context.getCustomer()), "Поля сохраненного документа должны совпадать с формой");
    }

    @Тогда("пустая форма остается доступной для заполнения")
    public void verifyRequired() {
        form.shouldShowRequiredValidationErrors();
        assertTrue(form.remainsEditable(), "После отправки пустой формы карточка должна остаться в режиме редактирования");
    }

    @Когда("создает документ и фильтрует список по его номеру документа")
    public void createAndFilter() {
        context.setCustomer(Customer.uniqueUiFixture());
        form = documents.createDocument();
        form.fill(context.getCustomer());
        assertTrue(form.containsEnteredValues(context.getCustomer()), "Поля формы должны содержать значения фикстуры");
        documents = form.saveAndClose().filterByDocumentNumber(context.getCustomer().getNumber());
    }

    @Тогда("в списке остается созданный документ")
    public void filteredDocument() {
        assertTrue(documents.hasRow(context.getCustomer()), "Фильтр по номеру ДУЛ должен найти созданную запись");
        assertTrue(documents.rowMatches(context.getCustomer()), "Фильтр должен оставить именно созданный документ");
    }

    @Когда("отправляет документ из контекстного меню")
    public void sendFromContextMenu() {
        Customer customer = context.getCustomer();
        documents.sendRow(customer);
        Awaitility.await("status becomes 820 / Отправлен after context action")
                .pollInSameThread().pollDelay(Duration.ZERO)
                .pollInterval(Settings.uiPollInterval()).atMost(Settings.uiActionTimeout())
                .until(() -> {
                    documents.refreshList();
                    return "820".equals(documents.statusCodeOf(customer))
                            && "Отправлен".equalsIgnoreCase(documents.statusTextOf(customer));
                });
    }

    @Тогда("документ получает финальный статус в интерфейсе")
    public void finalStatus() {
        Customer customer = context.getCustomer();
        AtomicReference<String> lastStatus = new AtomicReference<>("");
        Awaitility.await("external system final UI status for document " + customer.getNumber()
                        + " in " + Arrays.toString(FINAL_UI_STATUSES))
                .pollInSameThread().pollDelay(Duration.ZERO)
                .pollInterval(Settings.pollInterval()).atMost(Settings.pollTimeout())
                .until(() -> {
                    documents.refreshList();
                    String status = documents.statusTextOf(customer).trim();
                    lastStatus.set(status);
                    return isFinalUiStatus(status);
                });

        assertNotEquals("820", documents.statusCodeOf(customer),
                "После ответа ведомства статус уже не должен оставаться промежуточным 820");
        assertTrue(isFinalUiStatus(lastStatus.get()), "Неожиданный финальный статус: " + lastStatus.get());
    }

    @Когда("создает документ через SOAP и ожидает положительный ответ ведомства")
    public void createViaApiAndPoll() {
        context.setCustomer(Customer.matchingFixture());
        SoapResult submitted = new SoapClient().submit(context.getCustomer());
        assertEquals(200, submitted.getHttpStatus(), submitted.toString());
        assertFalse(submitted.isFault(), submitted.toString());
        context.setQueryId(requestId(submitted));
        assertFalse(context.getQueryId().isEmpty(), "Ответ SOAP должен содержать requestID");

        SoapResult finalResult = new ResponseWaiter().awaitFinal(context.getQueryId());
        assertTrue(ResponseWaiter.isPositive(finalResult), finalResult.toString());
        context.setStatus(finalResult.attribute("INNMatchResults", "statusName").trim());
        assertFalse(context.getStatus().isEmpty(), "Финальный SOAP-ответ должен содержать statusName");
    }

    @Тогда("документ виден в UI с ожидаемым статусом")
    public void verifyE2e() {
        Customer customer = context.getCustomer();
        documents.filterBy(customer.getInn()).filterByDocumentNumber(customer.getNumber());
        assertTrue(documents.hasRow(customer),
                "В UI должна быть найдена запись для SOAP requestID=" + context.getQueryId()
                        + " с ИНН и номером ДУЛ из запроса");
        String row = documents.rowText(customer);
        String expectedStatus = context.getStatus();
        assertTrue(row.toLowerCase(Locale.ROOT).contains(expectedStatus.toLowerCase(Locale.ROOT)),
                "Ожидался SOAP-статус '" + expectedStatus + "' в строке UI: " + row);
    }

    private String requestId(SoapResult response) {
        String id = response.attribute("INNMatchResults", "requestID");
        return id.isEmpty() ? response.value("requestID") : id;
    }

    private boolean isFinalUiStatus(String value) {
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(FINAL_UI_STATUSES)
                .anyMatch(status -> status.toLowerCase(Locale.ROOT).equals(normalized));
    }
}
