package ru.idsys.inncheck.ui;

import com.codeborne.selenide.SelenideElement;
import ru.idsys.inncheck.model.Customer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

/** Локаторы формы, проверенные на демо-стенде bank_client. */
public class DocumentFormPage extends BasePage {
    public static final String INN = "#PERSON_INN";
    public static final String LAST_NAME = "#LAST_NAME";
    public static final String FIRST_NAME = "#FIRST_NAME";
    public static final String PATRONYMIC = "#SECOND_NAME";
    public static final String DOCUMENT_TYPE = "#DOC_NAME input";
    public static final String SERIES = "#DUL_SERIAL";
    public static final String NUMBER = "#DUL_NUMBER";
    public static final String ISSUER = "#DUL_EMITENT_NAME";
    public static final String DEPARTMENT_CODE = "#DUL_DEPT_CODE";
    public static final String ISSUE_DATE = "#DUL_DATE input";
    public static final String SAVE_BUTTON = "[id^='BTN-Form.Save']";
    public static final String CLOSE_BUTTON = "[id^='BTN-Form.Close']";
    public static final String EDIT_BUTTON = "[id^='BTN-Form.Edit']";
    private static final String[] REQUIRED_FIELDS = {INN, LAST_NAME, FIRST_NAME, NUMBER};
    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public DocumentFormPage fill(Customer c) {
        $(INN).shouldBe(visible).setValue(c.getInn());
        $(LAST_NAME).shouldBe(visible).setValue(c.getSurname());
        $(FIRST_NAME).shouldBe(visible).setValue(c.getFirstName());
        setRequiredIfValuePresent(PATRONYMIC, c.getPatronymic());
        setRequiredIfValuePresent(DOCUMENT_TYPE, uiDocumentType(c.getDocumentType()));
        setRequiredIfValuePresent(SERIES, c.getSeries());
        $(NUMBER).shouldBe(visible).setValue(c.getNumber());
        setIfPresent(ISSUER, c.getIssuer());
        setRequiredIfValuePresent(DEPARTMENT_CODE, c.getDepartmentCode());
        if (c.getIssued() != null && !c.getIssued().isEmpty()) {
            $(ISSUE_DATE).shouldBe(visible).setValue(LocalDate.parse(c.getIssued()).format(UI_DATE));
        }
        return this;
    }

    private void setRequiredIfValuePresent(String selector, String value) {
        if (value != null && !value.isEmpty()) $(selector).shouldBe(visible).setValue(value);
    }

    private void setIfPresent(String selector, String value) {
        if (value != null && !value.isEmpty() && $(selector).exists()) $(selector).setValue(value);
    }

    private String uiDocumentType(String type) {
        // В SOAP-запросе передается код 21; форма на демо-стенде отображает соответствующее название на русском языке.
        return "21".equals(type) ? "ПасРФ" : type;
    }

    public boolean containsEnteredValues(Customer c) {
        return equalsValue(INN, c.getInn()) && equalsValue(LAST_NAME, c.getSurname()) &&
                equalsValue(FIRST_NAME, c.getFirstName()) && equalsValue(PATRONYMIC, c.getPatronymic()) &&
                equalsValue(DOCUMENT_TYPE, uiDocumentType(c.getDocumentType())) &&
                equalsValue(SERIES, c.getSeries()) && equalsValue(NUMBER, c.getNumber()) &&
                (c.getIssuer() == null || c.getIssuer().isEmpty() || equalsValue(ISSUER, c.getIssuer())) &&
                equalsValue(DEPARTMENT_CODE, c.getDepartmentCode()) &&
                equalsValue(ISSUE_DATE, c.getIssued() == null || c.getIssued().isEmpty()
                        ? "" : LocalDate.parse(c.getIssued()).format(UI_DATE));
    }

    private boolean equalsValue(String selector, String expected) {
        SelenideElement element = $(selector);
        return element.exists() && (expected == null || expected.isEmpty() || expected.equals(element.getValue()));
    }

    public DocumentFormPage save() {
        $(SAVE_BUTTON).shouldBe(visible).click();
        return this;
    }

    public DocumentsPage saveAndClose() {
        save();
        // После успешного сохранения Vaadin-форма переходит в режим чтения, а кнопка Edit становится активной.
        $(EDIT_BUTTON).shouldBe(visible);
        return close();
    }

    public DocumentsPage close() {
        $(CLOSE_BUTTON).shouldBe(visible).click();
        $(DocumentsPage.TABLE).shouldBe(visible);
        return new DocumentsPage();
    }

    public boolean remainsEditable() {
        SelenideElement inn = $(INN);
        SelenideElement save = $(SAVE_BUTTON);
        if (!inn.exists() || !save.exists()) return false;

        String inputReadOnly = inn.getAttribute("readonly");
        String saveDisabled = save.getAttribute("aria-disabled");
        String saveClasses = save.getAttribute("class");
        return inputReadOnly == null && !"true".equals(saveDisabled)
                && (saveClasses == null || !saveClasses.contains("v-disabled"));
    }

    public void shouldShowRequiredValidationErrors() {
        for (String selector : REQUIRED_FIELDS) {
            $(selector).shouldBe(visible).shouldHave(attribute("aria-invalid", "true"));
        }
    }
}
