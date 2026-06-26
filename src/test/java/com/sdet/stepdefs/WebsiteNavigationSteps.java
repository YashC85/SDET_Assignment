package com.sdet.stepdefs;

import com.sdet.pages.GuidePage;
import com.sdet.pages.HomePage;
import com.sdet.utils.DriverFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class WebsiteNavigationSteps {

    private final HomePage homePage = new HomePage(DriverFactory.getDriver());
    private GuidePage guidePage;

    @Given("I am on the JSONPlaceholder home page")
    public void i_am_on_the_home_page() {
        homePage.open();
    }

    @Then("the page title should contain {string}")
    public void the_page_title_should_contain(String expected) {
        Assert.assertTrue(homePage.getPageTitle().contains(expected),
                "Expected title to contain '" + expected + "' but was: " + homePage.getPageTitle());
    }

    @Then("the announcement banner should be visible")
    public void the_announcement_banner_should_be_visible() {
        Assert.assertTrue(homePage.isAnnouncementBannerDisplayed(), "Announcement banner was not visible");
    }

    @Then("the navigation bar should contain the link {string}")
    public void the_navigation_bar_should_contain_the_link(String linkText) {
        Assert.assertTrue(
                homePage.getNavLinkTexts().stream().anyMatch(t -> t.equalsIgnoreCase(linkText)),
                "Nav bar links were " + homePage.getNavLinkTexts() + ", expected to find: " + linkText
        );
    }

    @Then("a code sample block should be visible on the page")
    public void a_code_sample_block_should_be_visible() {
        Assert.assertTrue(homePage.isCodeSampleVisible(), "Expected a visible code sample block on the home page");
    }

    @When("I click the {string} link in the navigation bar")
    public void i_click_the_link_in_the_navigation_bar(String linkText) {
        homePage.clickNavLinkByText(linkText);
        guidePage = new GuidePage(DriverFactory.getDriver());
    }

    @Then("I should be navigated to the guide page")
    public void i_should_be_navigated_to_the_guide_page() {
        Assert.assertTrue(homePage.getCurrentUrl().contains("/guide"),
                "Expected URL to contain /guide but was: " + homePage.getCurrentUrl());
    }

    @Then("the guide page should mention the HTTP method {string}")
    public void the_guide_page_should_mention_the_http_method(String method) {
        Assert.assertTrue(guidePage.bodyContainsHttpMethod(method),
                "Expected guide page body to mention HTTP method: " + method);
    }

    @Then("the guide page should display at least {int} code blocks")
    public void the_guide_page_should_display_at_least_n_code_blocks(int minCount) {
        int actual = guidePage.getCodeBlockTexts().size();
        Assert.assertTrue(actual >= minCount,
                "Expected at least " + minCount + " code blocks, found " + actual);
    }
}
