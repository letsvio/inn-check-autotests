package ru.idsys.inncheck.ui;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import org.openqa.selenium.By;
import ru.idsys.inncheck.config.Settings;

/** Локаторы формы, проверенные на демо-стенде bank_client. */
public class LoginPage extends BasePage {
    public static final String USERNAME = "#LOGIN-USERNAME";
    public static final String PASSWORD = "#LOGIN-PASSWORD";
    public static final String LOGIN_BUTTON = "#BTN-OK";

    public LoginPage open() { Selenide.open(Settings.appUrl()); return this; }

    public DocumentsPage login(String username, String password) {
        // Вводим данные напрямую через WebDriver, чтобы секреты не попадали в отчет Allure как шаги setValue.
        $(USERNAME).shouldBe(visible);
        WebDriverRunner.getWebDriver().findElement(By.cssSelector(USERNAME)).sendKeys(username);
        $(PASSWORD).shouldBe(visible);
        WebDriverRunner.getWebDriver().findElement(By.cssSelector(PASSWORD)).sendKeys(password);
        $(LOGIN_BUTTON).shouldBe(visible).click();
        return new DocumentsPage();
    }
}
