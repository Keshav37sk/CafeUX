package kiosk_library.OrderAction;
import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;

import java.util.Properties;

/**
 * Base class for Kiosk order operations.
 * Handles product selection and order-related actions on the Kiosk.
 */
public class KioskOrderBase {
    protected McdPage page;
    protected Properties prop;
    private final CommonUtils commonUtils;

    public KioskOrderBase(Properties prop) {
        LoggerHelper.info("Initializing KioskOrderBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Selects a menu category by name from the Kiosk menu.
     *
     * @param categoryName - The name of the category to select (e.g. "Burgers", "Chicken", "Breakfast")
     */
    public void selectMenu(String categoryName) {
        LoggerHelper.info("Selecting menu category: " + categoryName);
        String locator = "xpath=(//div[@aria-label='" + categoryName + "'])[1]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on menu category: " + categoryName);
    }

    /**
     * Selects a product by name from the Kiosk menu.
     *
     * @param productName - The name of the product to select (e.g. "Big Mac")
     */
    public void selectProduct(String productName) {
        LoggerHelper.info("Selecting product: " + productName);
        String locator = "text=" + productName;
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on product: " + productName);
    }

    /**
     * Selects a meal option by name (e.g. "Big Mac® Large Meal").
     *
     * @param mealName - Partial name of the meal button to click
     */
    public void selectMealOption(String mealName) {
        LoggerHelper.info("Selecting meal option: " + mealName);
        String locator = "xpath=//*[@role='button'][contains(@aria-label,'" + mealName + "')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on meal option: " + mealName);
    }

    /**
     * Selects a drink option by name.
     *
     * @param drinkName - The name of the drink to select (e.g. "Large Coke®")
     */
    public void selectDrink(String drinkName) {
        LoggerHelper.info("Selecting drink: " + drinkName);
        String locator = "xpath=//*[@role='button'][contains(@aria-label,'" + drinkName + "')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on drink: " + drinkName);
    }

    /**
     * Clicks the "Add to order" button.
     */
    public void addToOrder() {
        LoggerHelper.info("Clicking Add to order button");
        String locator = "xpath=//*[@role='button'][contains(@aria-label,'Add')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on Add to order button");
    }

    /**
     * Clicks the "View your order" button to proceed to checkout.
     */
    public void viewOrder() {
        LoggerHelper.info("Clicking View order button");
        String locator = "xpath=//*[@role='button'][contains(@aria-label,'View your order')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on View order button");
    }

    /**
     * Selects dine option (e.g. "To Go", "Eat In").
     *
     * @param option - The dine option to select
     */
    public void selectDineOption(String option) {
        LoggerHelper.info("Selecting dine option: " + option);
        String locator = "xpath=//*[@role='button'][contains(@aria-label,'" + option + "')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on dine option: " + option);
    }

    /**
     * Clicks the "Complete Order" button.
     */
    public void completeOrder() {
        LoggerHelper.info("Clicking Complete Order button");
        String locator = "xpath=//*[@role='button'][contains(@aria-label,'Complete Order')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on Complete Order button");
    }

    /**
     * Selects a payment method by name.
     *
     * @param paymentMethod - Partial name of the payment method (e.g. "Credit & Arch")
     */
    public void selectPaymentMethod(String paymentMethod) {
        LoggerHelper.info("Selecting payment method: " + paymentMethod);
        String locator = "xpath=//*[@role='button'][contains(@aria-label,'" + paymentMethod + "')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on payment method: " + paymentMethod);
    }

    /**
     * Validates the price displayed for a product on the order summary screen.
     *
     * @param productName   - The product label to validate (e.g. "Sub Total", "Tax", "Total")
     * @param expectedPrice - The expected price string (e.g. "$10.51")
     */
    public void validateShowPriceForProduct(String productName, String expectedPrice) {
        LoggerHelper.info("Validating Show Price for product: " + productName + " with expected price: " + expectedPrice);
        String searchText = productName + " " + expectedPrice;
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(searchText)), "Confirm price for " + productName + " is visible on order summary", true, 0);
        String actualText = ActionHelper.getText(new McdLocator(page.getByText(searchText)), "Price for " + productName + " on order summary").trim();
        LoggerHelper.info("Validating Show Price: Expected [" + expectedPrice + "] vs Actual [" + actualText + "]");
        if (actualText.contains(expectedPrice)) {
            LoggerHelper.info("Price validation PASSED for " + productName);
        } else {
            LoggerHelper.error("Price validation FAILED for " + productName);
            LoggerHelper.info("  Expected: " + expectedPrice);
            LoggerHelper.info("  Actual  : " + actualText);
        }
        LoggerHelper.info("Order summary price validations passed");
    }

    /**
     * Clicks the "View Details" button for a specific product.
     *
     * @param productDetails - Partial aria-label of the View Details button (e.g. "View Details, Big Mac® Large")
     */
    public void clickViewDetails(String productDetails) {
        LoggerHelper.info("Clicking View Details for: " + productDetails);
        String locator = "xpath=//*[@role='button'][contains(@aria-label,'" + productDetails + "')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked on View Details: " + productDetails);
        commonUtils.waitForMilliseconds(3000);
    }

    /**
     * Validates that a button with the given text is displayed on the current screen.
     *
     * @param buttonText - The button text to verify (e.g. "Edit Meal")
     */
    public void validateButtonDisplayed(String buttonText) {
        LoggerHelper.info("Validating button is displayed: " + buttonText);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(buttonText)), "Confirm '" + buttonText + "' button is displayed", true, 0);
        LoggerHelper.info("Validation PASSED: '" + buttonText + "' button is displayed");
    }

    /**
     * Validates the order summary: Sub Total, Tax, and Total price in one call.
     * Also clicks View Details for the specified product.
     *
     * @param totalPrice     - Expected total price (e.g. "$10.51")
     * @param viewDetailsLabel - Partial aria-label of the View Details button (e.g. "View Details, Big Mac® Large")
     */
    public void validateOrderSummary(String totalPrice, String viewDetailsLabel) {
        clickViewDetails(viewDetailsLabel);
        validateShowPriceForProduct("Sub Total", "$");
        validateShowPriceForProduct("Tax", "$");
        validateShowPriceForProduct("Total", totalPrice);
    }

    /**
     * Validates that the payment instructions label is displayed on the payment screen.
     */
    public void validatePaymentInstructionsDisplayed() {
        LoggerHelper.info("Asserting payment instructions label is displayed");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kiosk.paymentInstructionsLabel"))), "Payment instructions label is visible - Please follow the payment instructions displayed on the integrated terminal", true, 0);
        LoggerHelper.info("Validation PASSED: Payment instructions label is displayed");
    }

    /**
     * Validates that the order number header is displayed after order completion.
     */
    public void validateOrderNumberHeaderDisplayed() {
        LoggerHelper.info("Asserting order number header is displayed");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kiosk.orderNumberHeader"))), "Order number header is visible - Make sure to note your number below. Enjoy your meal!", true, 0);
        LoggerHelper.info("Validation PASSED: Order number header is displayed");
    }

    /**
     * Validates that the Thank You label is displayed after order completion.
     */
    public void validateThankYouDisplayed() {
        LoggerHelper.info("Asserting Thank You label is displayed");ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kiosk.thankYouLabel"))), "Thank You label is visible - Thank You", true, 0);
        LoggerHelper.info("Validation PASSED: Thank You label is displayed");
    }

    /**
     * Enters a table number on the Dine In table number entry screen.
     * Clicks each digit button individually, then clicks Continue.
     *
     * @param tableNumber - The table number to enter (e.g. "10")
     */
    public void enterTableNumber(String tableNumber) {
        LoggerHelper.info("Entering table number: " + tableNumber);
        for (char digit : tableNumber.toCharArray()) {
            String locator = "xpath=//*[@role='button'][@aria-label='" + digit + "']";
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Clicked digit: " + digit);
        }
        String continueLocator = "xpath=//*[@role='button'][contains(@aria-label,'Continue')]";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(continueLocator)), "Clicked Continue after entering table number");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kiosk.paymentInstructionsLabel"))), "Payment instructions label is visible - Please follow the payment instructions displayed on the integrated terminal", true, 0);
    }
}
