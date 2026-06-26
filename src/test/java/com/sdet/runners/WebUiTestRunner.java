package com.sdet.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.sdet.stepdefs"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        },
        tags = "@web or @api",
        monochrome = true
)
public class WebUiTestRunner extends AbstractTestNGCucumberTests {

    /**
     * Returning the parent's scenario list with parallel=true makes TestNG
     * run each Cucumber scenario in its own thread.
     * Thread-safety is guaranteed by:
     *  - WebDriver  → ThreadLocal in DriverFactory
     *  - RestAssured → per-request baseUri (no global static mutation)
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
