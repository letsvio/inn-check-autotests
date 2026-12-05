package ru.idsys.inncheck.ui;

import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.Selenide.$x;

public abstract class BasePage {
    protected SelenideElement button(String caption) {
        return $x("//*[self::button or self::a or @role='button'][contains(normalize-space(.),'"+caption+"')]");
    }
    protected String xpathSafe(String text) {
        if (!text.contains("'")) return "'" + text + "'";
        if (!text.contains("\"")) return "\"" + text + "\"";
        String[] parts = text.split("'", -1);
        StringBuilder expression = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) expression.append(", \"'\", ");
            expression.append("'").append(parts[i]).append("'");
        }
        return expression.append(')').toString();
    }
}
