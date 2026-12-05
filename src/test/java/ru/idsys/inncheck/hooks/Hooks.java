package ru.idsys.inncheck.hooks;

import com.codeborne.selenide.Selenide;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import java.util.logging.Logger;

public class Hooks {
    private static final Logger LOG=Logger.getLogger(Hooks.class.getName());
    @Before public void before(Scenario scenario){LOG.info("Starting scenario: "+scenario.getName());}
    @After public void after(Scenario scenario){
        LOG.info("Finished scenario: "+scenario.getName()+" status="+scenario.getStatus());
        if(scenario.isFailed()) {
            redactSensitiveFields();
            attachScreenshot();
            attachPageSource();
        }
        try { Selenide.closeWebDriver(); } catch(Exception ignored) { }
    }

    private void redactSensitiveFields() {
        try {
            Selenide.executeJavaScript("document.querySelectorAll('#LOGIN-USERNAME, #LOGIN-PASSWORD, input[type=password]')"
                    + ".forEach(function(input) { input.value='***'; input.setAttribute('value','***'); });");
        } catch(Exception ignored) { }
    }

    @Attachment(value="UI failure screenshot",type="image/png")
    public byte[] attachScreenshot(){try{return Selenide.screenshot(OutputType.BYTES);}catch(Exception e){return new byte[0];}}

    @Attachment(value="UI failure page source (redacted)",type="text/html")
    public String attachPageSource() {
        try {
            return Selenide.executeJavaScript("return document.documentElement.outerHTML;");
        } catch(Exception e) {
            return "Page source unavailable: " + e.getClass().getSimpleName();
        }
    }
}
