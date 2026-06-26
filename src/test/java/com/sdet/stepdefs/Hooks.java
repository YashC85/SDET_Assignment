package com.sdet.stepdefs;

import com.sdet.utils.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    @Before
    public void setUp() {
        // Driver is lazily created on first getDriver() call by step defs.
    }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed()) {
            String path = DriverFactory.captureScreenshot(scenario.getName());
            System.out.println("Scenario failed. Screenshot saved to: " + path);

            // Attach screenshot bytes to the Cucumber report itself too.
            byte[] screenshot = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", scenario.getName());
        }
        DriverFactory.quitDriver();
    }
}
