package kiosk_library.NavigationAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Page;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;

import java.util.Properties;


import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import helperMethods.ActionHelper;



/**
 * Base class for Kiosk navigation operations.
 * Handles navigation between different Kiosk screens.
 */
public class KioskNavigationBase {
    protected McdPage page;
    protected Properties prop;
    private final CommonUtils commonUtils;

    public KioskNavigationBase(Properties prop) {
        LoggerHelper.info("Initializing KioskNavigationBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Navigates to the Kiosk home/welcome screen.
     */
    public void navigateToHome() {
        String kioskUrl = prop.getProperty("kiosk.url");
        LoggerHelper.info("Navigating to Kiosk home: " + kioskUrl);
        page.navigate(kioskUrl);
        // Set browser viewport to Kiosk portrait layout (1080x1920)
        Page playwrightPage = page.getByLocator("html").page();
        playwrightPage.setViewportSize(700, 900);
        LoggerHelper.info("Browser viewport set to 700x900 for Kiosk portrait layout");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kiosk.startOrderButton"))), "Confirm Start Order Button is visible", true, 0);
       }

    /**
     * Clicks the "Start Order" button on the Kiosk welcome screen.
     */
    public void clickStartOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("kiosk.startOrderButton"))), "Clicked on Start Order button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kiosk.skipLoginButton"))), "Confirm Skip Log In Button is visible", true, 0);
    }

    /**
     * Clicks the "Skip Log In" button to bypass customer login.
     */
    public void clickSkipLogin() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("kiosk.skipLoginButton"))), "Clicked on Skip Log In button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kiosk.mcdMenuImage"))), "Confirm MCD Menu Image is visible", true, 0);
    }

    /**
     * Asserts that the user is back on the Start Order page after completing an order.
     * Validates the Start Order button is visible.
     */
    public void validateStartOrderPageDisplayed() {
        LoggerHelper.info("Asserting Start Order page is displayed");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kiosk.startOrderButton"))), "Start Order button is visible - user is back on Start Order page", true, 0);
        LoggerHelper.info("Validation PASSED: Start Order page is displayed");
    }
}
