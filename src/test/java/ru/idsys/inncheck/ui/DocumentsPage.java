package ru.idsys.inncheck.ui;

import com.codeborne.selenide.SelenideElement;
import ru.idsys.inncheck.model.Customer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

/** Локаторы формы, проверенные на демо-стенде bank_client. */
public class DocumentsPage extends BasePage {
    public static final String CREATE_BUTTON = "[id^='BTN-FRAME-INSERT']";
    public static final String FILTER_INN = "[id='[LIKE]PERSON_INN']";
    public static final String FILTER_DOCUMENT_NUMBER = "[id='[LIKE]DUL_NUMBER']";
    public static final String TABLE = ".fns-inn-person-test-query-grid";
    private static final String REQUEST_MENU_CAPTION = "Запрос проверки ИНН ФЛ";
    private static final String SEND_ACTION_CAPTION = "Отправить";
    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public DocumentsPage shouldBeOpened() {
        $("body").shouldBe(visible);
        if (!$(TABLE).exists()) {
            SelenideElement requestItem = $x("//*[@role='treeitem'][.//span[normalize-space(.)="
                    + xpathSafe(REQUEST_MENU_CAPTION) + "]]");
            if (!requestItem.exists() || !requestItem.isDisplayed()) {
                $x("//div[contains(@class,'vn-menu')]//div[contains(@class,'subtitle') and normalize-space(.)='ФНС']"
                        + "/ancestor::div[contains(@class,'header')]//span[contains(@class,'v-icon')]")
                        .shouldBe(visible).click();
            }
            requestItem.shouldBe(visible).click();
        }
        $(TABLE).shouldBe(visible);
        return this;
    }

    public DocumentFormPage createDocument() {
        $(CREATE_BUTTON).shouldBe(visible).click();
        return new DocumentFormPage();
    }

    public DocumentsPage filterBy(String value) {
        $(FILTER_INN).shouldBe(visible).setValue(value);
        applyFilter();
        return this;
    }

    public DocumentsPage filterByDocumentNumber(String value) {
        $(FILTER_DOCUMENT_NUMBER).shouldBe(visible).setValue(value);
        applyFilter();
        return this;
    }

    private void applyFilter() {
        button("Применить").shouldBe(visible).click();
        $(TABLE).shouldBe(visible);
    }

    public void refreshList() { applyFilter(); }

    public boolean hasRow(Customer customer) { return row(customer).shouldBe(visible).exists(); }

    public boolean rowMatches(Customer customer) {
        SelenideElement row = row(customer);
        return cell(row, 4).equals(customer.getInn())
                && cell(row, 5).equals(customer.getSurname())
                && cell(row, 6).equals(customer.getFirstName())
                && cell(row, 7).equals(customer.getPatronymic())
                && cell(row, 8).equals(uiDocumentType(customer.getDocumentType()))
                && cell(row, 9).equals(customer.getSeries())
                && cell(row, 10).equals(customer.getNumber())
                && (empty(customer.getIssuer()) || cell(row, 11).equals(customer.getIssuer()))
                && cell(row, 12).equals(customer.getDepartmentCode())
                && cell(row, 13).equals(uiDate(customer.getIssued()));
    }

    public String statusCodeOf(Customer customer) { return cell(row(customer), 2); }
    public String statusTextOf(Customer customer) { return cell(row(customer), 3); }

    public DocumentsPage sendRow(Customer customer) {
        row(customer).$x("./td[3]").shouldBe(visible).contextClick();
        $x("//div[contains(@class,'v-context-menu-item-basic')][.//div[contains(@class,'v-context-menu-item-basic-text') and normalize-space(.)="
                + xpathSafe(SEND_ACTION_CAPTION) + "]]").shouldBe(visible).click();
        return this;
    }

    public String rowText(Customer customer) { return row(customer).shouldBe(visible).getText().trim(); }

    private SelenideElement row(Customer customer) {
        String expression = ".//tr[td[4][normalize-space(.)=" + xpathSafe(customer.getInn())
                + "] and td[10][normalize-space(.)=" + xpathSafe(customer.getNumber()) + "]]";
        return $(TABLE).$x(expression);
    }

    private String cell(SelenideElement row, int column) {
        return row.$x("./td[" + column + "]").shouldBe(visible).getText().trim();
    }

    private String uiDocumentType(String type) {
        return "21".equals(type) ? "ПасРФ" : type;
    }

    private String uiDate(String date) {
        return empty(date) ? "" : LocalDate.parse(date).format(UI_DATE);
    }

    private boolean empty(String value) { return value == null || value.trim().isEmpty(); }
}
