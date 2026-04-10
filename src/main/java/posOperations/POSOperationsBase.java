package posOperations;

import static org.testng.Assert.assertTrue;

import java.util.Properties;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;

/**
 * Unified class to control both Front Counter and Drive Through operations.
 */
public class POSOperationsBase {
	McdPage page;
	Properties prop;
	private final CommonUtils commonUtils;

	/**
	 * Constructor that initializes the property file
	 * 
	 * @param prop Property object
	 */
	public POSOperationsBase(Properties prop) {
		this.page = PlaywrightManager.getInstance().getPage();
		this.prop = prop;
		this.commonUtils = new CommonUtils(prop);
	}

	/**
	 * Goes to manager menu from the POS main screen and enters manager credentials.
	 */
	public void gotoManagerMenu() {
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerButton"))),
				"Manager Menu Button");
		managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
	}

	/**
	 * Performs manager authentication.5 Verifies that manager login prompts are
	 * visible and enters the manager user and password.
	 */
    public void managerAuthentication(String idMsg, String pwdMsg) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthNumpad3"))),
                "User ID Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "User ID Enter");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthNumpad3"))),
                "Password Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Password Enter");
        LoggerHelper.info("Clicked on 'Enter' button");
    }

	/**
	 * login method for different cashier types.
	 *
	 * @param loginTypeProperty Property key for the login type (optional, can be ""
	 *                          (Empty String) for Front Counter)
	 * @param isFrontCounter    true if Front Counter, false if Drive Through
	 */
	public void loginCashier(String loginTypeProperty, boolean isFrontCounter) {
		ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierBtn"))),
				"Log In Cashier Button", 3000);
		LoggerHelper.info("Clicked on 'Log In Cashier' button");
		if (!isFrontCounter && loginTypeProperty.length() > 0) {
			ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("sesameUX.registerPopUpMsg"))),
					"Register type selection popup not visible");
			ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(loginTypeProperty))),
					"Register Type Selection");
		} else {
			LoggerHelper.info("Cashier Login Prompt Not Visible");
		}
		LoggerHelper.info("Enter Employee Time card Number");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numpad3"))), "Numpad 3 Button");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(returnID("enter"))), "Enter Button");
		LoggerHelper.info("Clicked on 'Enter' button");
		if (isFrontCounter || ("cs.loginType".equals(loginTypeProperty) && loginTypeProperty.length() > 0)) {
			ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMenuNumpadEnter"))),
					"Numpad Enter");
			LoggerHelper.info("Clicked on 'Numpad Enter' button");
		}
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierConfirmYes"))),
				"Yes Button");
		LoggerHelper.info("Clicked on 'Yes' button");
		// TSEError Popup is not coming for DE market in latest October Package
		// handleTSEErrorPopUp();
		if (!isFrontCounter) {
			ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.backButton"))),
					"Back Button");
			LoggerHelper.info("Clicked on 'Back' button");
		}
	}

	/**
	 * Logs out the front counter cashier. Clicks on the cashier drawer change
	 * button and verifies the logout confirmation popup.
	 */
	public void logoutFrontCounterCashier() {
		LoggerHelper.info("Logout Front Counter Cashier");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierDrawerChange"))),
				"Cashier Drawer Change");
		assertTrue(page.getByText("Confirm logout for cashier:").isVisible(),
				"Cashier Logout Confirmation Popup Not Visible");
	}

	/**
	 * Selects a product with a drink and takeout option. Clicks on the product
	 * button, drink button, and takeout button.
	 */
	public void selectProductWithDrink() {
		LoggerHelper.info("Selecting product with drink");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.product"))), "Product Button");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.drink"))), "Drink Button");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.takeout"))), "Takeout Button");

	}

	/**
	 * Selects takeout without a bag. Clicks on the no bag button to select takeout
	 * without a bag.
	 */
	public void selectTakeOutWithOutBag() {
		LoggerHelper.info("Selecting takeout without bag");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.noBag"))), "No Bag Button");
	}

	/**
	 * Selects checkout with exact change. Clicks on the check-out exact amount
	 * button and confirms the pop-up.
	 */
	public void selectCheckOutWithExactChange() {
		LoggerHelper.info("Checking out with exact change");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.checkOutExactAmount"))),
				"Check Out Exact Amount");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.popWindowOkButon"))),
				"Pop Window OK Button");
	}

	/**
	 * Selects an item by its name. This method can be extended to implement dynamic
	 * selection logic based on the item name.
	 * 
	 * @param itemName The name of the item to select.
	 */
	public void selectItem(String itemName) {
		LoggerHelper.info("Selecting item: " + itemName);
		// You may implement logic here to dynamically select an item.
	}

	/**
	 * Returns the ID from the input string. This method uses CommonUtils to extract
	 * the ID from the input.
	 * 
	 * @param input The input string containing the ID.
	 * @return The extracted ID.
	 */
	public String returnID(String input) {
		return commonUtils.returnID(input);
	}

	/**
	 * Initializes the refund process. Navigates to special functions, selects
	 * refund, authenticates manager access, and validates the Smart Reminder
	 * message.
	 */
	public void initializeRefund() {
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))),
				"Special Function Button");
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.refund"))), "Refund Button");
		managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
		ActionHelper.waitAndAssertEquals(new McdLocator(page.getByText(prop.getProperty("pos.refundSmartReminder"))),
				prop.getProperty("pos.refundMsg"), "Refund Smart Reminder message not displayed correctly.");
		ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.refundSmartReminder"))),
				prop.getProperty("pos.refundMsg"), "Refund Smart Reminder message not displayed correctly.");
	}

	/**
	 * Tenders the refund using the specified refund type. Validates the presence of
	 * the refund tender popup before proceeding.
	 * 
	 * @param refundType The type of refund tender (e.g., "cash", "cancel")
	 */
	public void tenderRefund(String refundType) {
		ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.refundTenderMsg"))),
				"Refund tender Pop-Up was not displayed");
		if (refundType.equalsIgnoreCase("cash")) {
			ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.tenderRefund"))),
					refundType + " Button");
		} else if (refundType.equalsIgnoreCase("cancel")) {
			ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.cancelRefundPopUpBtn"))),
					refundType + " Button");
		} else {
			// TODO: Implement refund handling for non-cash (cashless) transactions
		}
	}

	/**
	 * Validate HILO pop up - when quantity is more than quantity limit. Checks if
	 * the high quantity limit message is visible. If visible, performs manager
	 * authentication. Logs the validation process.
	 */
    public void validateHILO(String msg) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(
                        commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", msg))),
                "HILO pop up was displayed : " +msg, true, 2000);
        // reportAssert(true,"HILO pop up was displayed", page.screenshot());
        managerAuthentication("sesameUX.mngIdMsg", "sesameUX.managerPwdMsg");
        LoggerHelper.info("HILO was validated");
        // reportAssert(true,"HILO was validated", page.screenshot());
    }

	/**
	 * Validate HALO pop up - when amount is more than amount limit. Checks if the
	 * high amount limit message is visible. If visible, performs manager
	 * authentication. Logs the validation process.
	 */
    public void validateHALO(String msg) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(
                        commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", msg))),
                "HILO pop up was displayed" +msg, true, 3000);
        // reportAssert(true,"HALO pop up was displayed", page.screenshot());
        managerAuthentication("sesameUX.mngIdMsg", "sesameUX.managerPwdMsg");
        LoggerHelper.info("HALO was validated");

        // reportAssert(true,"HALO was validated", page.screenshot());
    }

	/**
	 * Handle receiptPopUp - Base implementation. Delegates to market-specific
	 * implementation if applicable.
	 */
	public void receiptPopUp(String receiptType) {
		// reportAssert(true,"Functionality is not applicable for current market.",
		// null);
	}

	/**
	 * Handle TSE error - Base implementation. Delegates to market-specific
	 * implementation if applicable.
	 */
	public void handleTSEErrorPopUp() {
		// reportAssert(true,"Functionality is not applicable for current market.",
		// null);
	}

	/**
	 * Clicks on the "Manager Report" button in the POS interface. Uses a locator
	 * defined in the properties file and waits for the element to be clickable.
	 */
	public void clickManagerReports() {
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.managerReportButton"))),
				"Manager Report Button");
		LoggerHelper.info("Clicked on Manager Report button");
		// reportAssert(true, "Clicked on Manager Report button", page.screenshot());
	}

	/**
	 * Clicks on the "Accumulated Cash Report" button in the POS interface. Uses a
	 * locator defined in the properties file and waits for the element to be
	 * clickable.
	 */
	public void clickAccumulatedCashReports() {
		ActionHelper.waitAndClick(
				new McdLocator(page.getByLocator(prop.getProperty("pos.accumulatedCashReportButton"))),
				"Accumulated Cash Report Button");
		LoggerHelper.info("Clicked on Accumulated Cash Report button");
		// reportAssert(true, "Clicked on Accumulated Cash Report button",
		// page.screenshot());
	}

	/**
	 * Validates that a specific UI element is visible on the page. The locator is
	 * retrieved from the properties file using the provided key.
	 *
	 * @param locatorNameInProp the key in the properties file for the element's
	 *                          locator
	 * @param description       a human-readable description of the element for
	 *                          logging and reporting
	 */
	public void validateElementVisible(String locatorNameInProp, String description) {
		ActionHelper.waitForVisibleInternal(new McdLocator(page.getByLocator(prop.getProperty(locatorNameInProp))),
				15000);
		ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty(locatorNameInProp))),
				description);
		LoggerHelper.info("Validated " + locatorNameInProp);
		// reportAssert(true, "Validated " + locatorNameInProp + " visibility",
		// page.screenshot());
	}

	/**
	 * Clicks the "Enter" button on the numpad interface. Uses a locator defined in
	 * the properties file and waits for the element to be clickable.
	 */
	public void clickNumPadEnterButton() {
		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMenuNumpadEnter"))),
				"Numpad Enter clicked");
		LoggerHelper.info("Numpad enter clicked");
		// reportAssert(true, "Numpad enter clicked", page.screenshot());
	}
}
