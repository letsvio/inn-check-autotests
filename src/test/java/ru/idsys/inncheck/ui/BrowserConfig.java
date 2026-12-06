package ru.idsys.inncheck.ui;

import com.codeborne.selenide.Configuration;
import io.qameta.allure.selenide.AllureSelenide;
import org.openqa.selenium.chrome.ChromeOptions;
import ru.idsys.inncheck.config.Settings;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static com.codeborne.selenide.logevents.SelenideLogger.addListener;

public final class BrowserConfig {
    private BrowserConfig() { }
    public static void configure() {
        Configuration.baseUrl=Settings.appUrl();
        Configuration.browser="chrome";
        Configuration.headless=Settings.headless();
        Configuration.browserSize="1366x768";
        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.addArguments("--disable-features=HttpsUpgrades");
        Map<String, Object> profilePreferences = new HashMap<>();
        profilePreferences.put("https_upgrades.policy.http_allowlist", Collections.singletonList("demo.id-sys.ru"));
        chromeOptions.setExperimentalOption("prefs", profilePreferences);
        chromeOptions.setAcceptInsecureCerts(true);
        Configuration.browserCapabilities = chromeOptions;
        Configuration.timeout=Settings.selenideTimeoutMs();
        // Hooks прикрепляет артефакты при падении теста уже после скрытия чувствительных полей логина/пароля.
        Configuration.screenshots=false;
        Configuration.savePageSource=false;
        addListener("AllureSelenide",new AllureSelenide().screenshots(false).savePageSource(false));
    }
}
