package com.sdet.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for https://jsonplaceholder.typicode.com/
 */
public class HomePage extends BasePage {

    private static final String URL = "https://jsonplaceholder.typicode.com/";

    private final By navLinks = By.cssSelector("nav ul li a");
    private final By heading = By.cssSelector("h1");
    private final By announcementBanner = By.cssSelector("div.bg-blue-500");
    private final By codeBlock = By.cssSelector("pre code");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(URL);
        waitVisible(heading);
        return this;
    }

    public List<WebElement> getNavLinks() {
        return waitVisibleAll(navLinks);
    }

    public List<String> getNavLinkTexts() {
        return getNavLinks().stream().map(WebElement::getText).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public boolean isAnnouncementBannerDisplayed() {
        try {
            return waitVisible(announcementBanner).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getHeadingText() {
        return waitVisible(heading).getText();
    }

    /** Clicks the nav link whose visible text matches (e.g. "Guide", "GitHub"). */
    public void clickNavLinkByText(String linkText) {
        for (WebElement link : getNavLinks()) {
            if (link.getText().trim().equalsIgnoreCase(linkText)) {
                link.click();
                return;
            }
        }
        throw new IllegalArgumentException("No nav link found with text: " + linkText);
    }

    public boolean isCodeSampleVisible() {
        try {
            return waitVisible(codeBlock).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
