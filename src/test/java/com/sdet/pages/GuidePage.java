package com.sdet.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Page Object for https://jsonplaceholder.typicode.com/guide/
 */
public class GuidePage extends BasePage {

    private static final String URL = "https://jsonplaceholder.typicode.com/guide/";

    private final By heading = By.cssSelector("h1");
    private final By codeBlocks = By.cssSelector("pre code, code");
    private final By httpMethodMentions = By.tagName("body");

    public GuidePage(WebDriver driver) {
        super(driver);
    }

    public GuidePage open() {
        driver.get(URL);
        waitVisible(heading);
        return this;
    }

    public String getHeadingText() {
        return waitVisible(heading).getText();
    }

    public List<String> getCodeBlockTexts() {
        return waitVisibleAll(codeBlocks).stream().map(e -> e.getText().trim()).filter(s -> !s.isEmpty()).toList();
    }

    public boolean bodyContainsHttpMethod(String method) {
        return driver.findElement(httpMethodMentions).getText().toUpperCase().contains(method.toUpperCase());
    }
}
