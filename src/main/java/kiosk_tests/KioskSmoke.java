package kiosk_tests;
import helperMethods.LoggerHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Kiosk Smoke Tests.
 * Basic sanity tests to verify the Kiosk application launches and is accessible.
 */
public class KioskSmoke extends KioskBaseTest {

    @Override
    protected String getReportName() {
        return "Kiosk Smoke Automation";
    }

    @Override
    protected String getReportFileName() {
        return "Kiosk-Smoke-Auto";
    }

    @Test(timeOut = 300000, groups = { "smoke" })
    public void shouldCompleteBurgerMealOrderAsGuest() {
        LoggerHelper.setTestName("Guest user should be able to place an order for a burger meal and complete checkout successfully");
        kioskNavigation.navigateToHome();
        kioskNavigation.clickStartOrder();
        kioskNavigation.clickSkipLogin();
        kioskOrder.selectMenu("Burgers");
        kioskOrder.selectProduct("Big Mac");
        kioskOrder.selectMealOption("Big Mac® Large Meal");
        kioskOrder.selectDrink("Large Coke®");
        kioskOrder.addToOrder();
        kioskOrder.viewOrder();
        kioskOrder.selectDineOption("To Go");
        kioskOrder.validateOrderSummary("$10.51", "View Details, Big Mac® Large");
        kioskOrder.completeOrder();
        kioskOrder.selectPaymentMethod("Right here");
        kioskOrder.validatePaymentInstructionsDisplayed();
        kioskOrder.validateOrderNumberHeaderDisplayed();
        kioskOrder.validateThankYouDisplayed();
        kioskNavigation.validateStartOrderPageDisplayed();
    }

    @Test(timeOut = 300000, groups = { "smoke" })
    public void shouldCompleteBurgerMealOrderAsDineIn() {
        LoggerHelper.setTestName("Guest user should be able to place a Dine In order for a burger meal and complete checkout successfully");
        kioskNavigation.navigateToHome();
        kioskNavigation.clickStartOrder();
        kioskNavigation.clickSkipLogin();
        kioskOrder.selectMenu("Burgers");
        kioskOrder.selectProduct("Big Mac");
        kioskOrder.selectMealOption("Big Mac® Large Meal");
        kioskOrder.selectDrink("Large Coke®");
        kioskOrder.addToOrder();
        kioskOrder.viewOrder();
        kioskOrder.selectDineOption("Here");
        kioskOrder.validateOrderSummary("$10.51", "View Details, Big Mac® Large");
        kioskOrder.completeOrder();
        kioskOrder.selectPaymentMethod("Right here");
        kioskOrder.enterTableNumber("10");
        kioskOrder.validatePaymentInstructionsDisplayed();
        kioskOrder.validateOrderNumberHeaderDisplayed();
        kioskOrder.validateThankYouDisplayed();
        kioskNavigation.validateStartOrderPageDisplayed();
    }

    @Test(timeOut = 300000, groups = { "smoke" })
    public void shouldCompleteSingleItemOrderAsDineIn() {
        LoggerHelper.setTestName("Guest user should be able to place a Dine In order for a single item (no meal) and complete checkout successfully");
        kioskNavigation.navigateToHome();
        kioskNavigation.clickStartOrder();
        kioskNavigation.clickSkipLogin();
        kioskOrder.selectMenu("Burgers");
        kioskOrder.selectProduct("Big Mac");
        kioskOrder.selectMealOption("No, Item Only");
        kioskOrder.addToOrder();
        kioskOrder.viewOrder();
        kioskOrder.selectDineOption("Here");
        kioskOrder.validateOrderSummary("$6.52", "View Details, Big Mac®");
        kioskOrder.completeOrder();
        kioskOrder.selectPaymentMethod("Right here");
        kioskOrder.enterTableNumber("10");
        kioskOrder.validatePaymentInstructionsDisplayed();
        kioskOrder.validateOrderNumberHeaderDisplayed();
        kioskOrder.validateThankYouDisplayed();
        kioskNavigation.validateStartOrderPageDisplayed();
    }

    @Test(timeOut = 300000, groups = { "smoke" })
    public void shouldCompleteSingleItemOrderAsToGo() {
        LoggerHelper.setTestName("Guest user should be able to place a To Go order for a single item (no meal) and complete checkout successfully");
        kioskNavigation.navigateToHome();
        kioskNavigation.clickStartOrder();
        kioskNavigation.clickSkipLogin();
        kioskOrder.selectMenu("Burgers");
        kioskOrder.selectProduct("Big Mac");
        kioskOrder.selectMealOption("No, Item Only");
        kioskOrder.addToOrder();
        kioskOrder.viewOrder();
        kioskOrder.selectDineOption("To Go");
        kioskOrder.validateOrderSummary("$6.52", "View Details, Big Mac®");
        kioskOrder.completeOrder();
        kioskOrder.selectPaymentMethod("Right here");
        kioskOrder.validatePaymentInstructionsDisplayed();
        kioskOrder.validateOrderNumberHeaderDisplayed();
        kioskOrder.validateThankYouDisplayed();
        kioskNavigation.validateStartOrderPageDisplayed();
    }
}
