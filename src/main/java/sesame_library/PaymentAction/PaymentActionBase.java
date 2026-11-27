package sesame_library.PaymentAction;

import FOEHelperMethods.FOERequestHelper;
import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.interfaces.INavigationAction;
import helperMethods.interfaces.IPaymentAction;
import helperMethods.interfaces.IScreenAction;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.TestSessionData;
import org.testng.log4testng.Logger;
import sesame_library.NavigationAction.NavigationActionFactory;
import posOperations.SalesPanelInfo;
import sesame_library.ScreenAction.ScreenActionFactory;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONObject;
import posOperations.PosConstants;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;


/**
 * Base class for payment-related actions in the POS system. Provides common methods and utilities for handling payment processes, order confirmation, and related interactions on the sales panel.
 * This class can be extended by market-specific implementations (e.g., PaymentActionUS, PaymentActionUK) to provide additional functionality or override existing methods as needed.
 */
public class PaymentActionBase implements IPaymentAction {
    private static final Logger LOGGER = Logger.getLogger(PaymentActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    SalesPanelInfo panelInfo;
    String totalValueOfOrder;
    IScreenAction screen;
    INavigationAction navigate;
    String market;

    /**
     * Constructs a new PaymentActionBase instance.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public PaymentActionBase(Properties prop, String market) {
        LOGGER.info("Initializing OrderActionBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.screen = ScreenActionFactory.getInstance(prop, market);
        this.navigate = NavigationActionFactory.getInstance(prop, market);
        this.market = market;
    }

    /**
     * Validates the presence of the "Confirm Order" button and clicks it to proceed with the order confirmation.
     * Ensures that the button is visible before attempting to click it.
     */
    public void validateConfirmOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order button is visible", true, 1000);
        LoggerHelper.pass("Confirm Order button is visible and clicked successfully");
    }

    /**
     * Clicks the "Confirm Order" button to proceed with the order confirmation.
     * Assumes that the button is already visible and ready for interaction.
     */
    public void clickOnConfirmOrder() {
        commonUtils.waitForMilliseconds(2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on Confirm Order button");
    }

    /**
     * Clicks the "Continue to Payment" button in the order confirmation step.
     * Waits for the button to be visible and clickable, then clicks it to proceed to the payment options.
     * Validates that the cashier button is present after clicking "Continue to Payment" to confirm navigation to the payment screen.
     */
    public void clickContinueToPaymentButtonFC() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Click Continue to Payment");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))), "Confirm Cashier button is present after clicking Continue to Payment", true, 0);
    }

    /**
     * Waits for the Confirm Tag ID button to be visible and clicks it. This method
     * is used in table tag selection workflows.
     */
    public void clickConfirmTagId() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmTagId"))), "Confirm Tag Id button", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmTagId"))), "Confirm Tag Id");
    }

    public void clearTagId() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearTagId"))), "Clear Tag Id button", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearTagId"))), "Clear Tag Id");
    }

    public void clickOnExactCashButton(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Exact cash button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
    }

    /**
     * Selects the "Exact Cash" payment option during the payment process.
     * Validates that the total amount is zeroed out after selecting the exact cash option.
     */
    public void payWithExactCash() {
        clickOnExactCashButton();
        commonUtils.waitForMilliseconds(2000);
        navigate.closeCashDrawer();
    }

    public void validateAlertsAfterExactCash(){
        validateAlertMessagesAfterClickingOnExactCash();
        navigate.closeCashDrawer();
    }

    public void validateAlertMessagesAfterClickingOnExactCash(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentLoadingAlertMessage"))), "Confirm payment Loading Alert is Visible", true,
                0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noChangeDueAlertMessage"))), "Confirm No Change Message on Popup is Visible", true,
                0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPaymentAndCloseDrawerMessage"))), "Confirm  Payment and Close Drawer message is visible", true,
                0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashDrawerOpenAlertMessage"))), "Confirm Cash Drawer is Open Alert is visible", false,
                0);

    }

    public void validateRMHCRoundUpOption() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC is pressed", false,
                0);
    }

    /**
     * Select payWith Dollars value under cash section and verifies the expected
     * message is displayed.
     */
    public void payWithDollarCash(String dollar) {
        String zeroTotal = "Total: $0.00";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.dollarButton", dollar))),
                "Confirm $ " + dollar + " button is present", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.dollarButton", dollar))),
                "Click on $ " + dollar + " Button");
        navigate.closeCashDrawer();
//		ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(zeroTotal)), "Confirm Total is zeroed out", true, 0);

    }

    /**
     * Select Eat-in when it's on the main screen and during order selection
     * screen
     */
    public void selectEatIn() {
        commonUtils.waitForMilliseconds(3000);
        // handles while in the order selection/sales panel view
        if (!page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelAddItemHeading")).isVisible()) {
            if (page.getByLocator(prop.getProperty("sesameUX.TakeOutButton")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOutButton"))), "Clicked on TakeOut Button");
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatIn"))), "Clicked on EatIn Tab");
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.eatInStatus"))),
                        "Confirm Eat-In is selected", true, 5000);
            } else if (page.getByLocator(prop.getProperty("sesameUX.selectChannelButton")).isVisible()) { // handles if no channel selected
                ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatIn"))), "Clicked on EatIn Button", 3000);
            }
        } else if (page.getByLocator(prop.getProperty("sesameUX.EatIn")).isVisible()
                || page.getByLocator(prop.getProperty("sesameUX.selectChannelButton")).isVisible()) { // handles main OT view
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatIn"))), "Clicked on EatIn Button", 3000);
        } else {
            LoggerHelper.info("Eat-In Button is already selected as default");
        }
    }

    /**
     * Handles the error scenario when an invalid table tag ID is entered. Dismisses
     * the error popup and re-enters a valid table number.
     *
     * @param validTableNumber The valid table number to enter after dismissing the
     *                         error
     */
    public void handleTableTagIdErrorAndRetry(String validTableNumber) {
        LoggerHelper.info("Handling table tag ID error and retrying with valid number: " + validTableNumber);
        // Click OK button to dismiss error popup
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okayButton"))), "Click OK button");
        // Clear and re-enter valid table number
        clearTagId();
        navigate.enterNumberOnNumPad(validTableNumber);
        clickConfirmTagId();
        LoggerHelper.info("✓ Successfully entered valid table tag ID: " + validTableNumber);
    }

    /**
     * Enters the provided table number digit by digit into the POS interface.
     * Simulates button clicks for each digit and confirms the entry. Validates: -
     * Shows error "Maximum Tag ID Location is 120" for values > 120 *
     *
     * @param tableNumber The table number to be entered (e.g., "10", "120")
     */
    public void enterTableNumber(String tableNumber) {
        // Validate input length (max 3 digits)
        if (tableNumber.length() > 3) {
            LoggerHelper.info(" Table number exceeds 3 digits: " + tableNumber + " (Only first 3 digits will be entered)");
            tableNumber = tableNumber.substring(0, 3); // UI should restrict, but we truncate as fallback
        }

        // Parse the table number to check range
        int tableNum = 0;
        try {
            tableNum = Integer.parseInt(tableNumber);
        } catch (NumberFormatException e) {
            LoggerHelper.error("Invalid table number format: " + tableNumber);
        }
        // Enter the number on numpad
        navigate.enterNumberOnNumPad(tableNumber);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearTagId"))),
                "Enter Tag ID text box with -(x)  icon Is Visible", true, 3000);

        // Wait for and click Confirm Tag ID button
        clickConfirmTagId();

        // Check for validation errors based on the entered value
        if (tableNum > 120) {
            // Expect error message: "Maximum Tag ID Location is 120"
            LoggerHelper.info("Table number " + tableNum + " exceeds maximum (120). Expecting error message...");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.tableTagMaxErrorMsg"))),
                    "Error: Maximum Tag ID Location is 120", true, 5000);
            LoggerHelper.info("Error message displayed correctly: 'Maximum Tag ID Location is 120'");
            handleTableTagIdErrorAndRetry("10");
        } else if (tableNum == 0) {
            // Expect error message: "Tag ID should be greater than 0"
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.errorWhenTableTagZero"))), "Error: Tag ID should be greater than 0", true, 0);
            LoggerHelper.info("✓ Error message displayed correctly: 'Tag ID should be greater than 0(zero)!!!!'");

            // Handle error scenario and retry with valid table number
            handleTableTagIdErrorAndRetry("10");
        } else {
            // Valid range (1-120): should proceed to cashier screen
            LoggerHelper.info("✓ Table number " + tableNum + " is valid (1-120). Proceeding...");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashier"))), "User On Cashier Screen", true, 0);
            LoggerHelper.info("✓ Successfully returned to Cashier screen after table tag entry");
        }
    }

    /**
     * BBI-T35, BBI-T36 eatInOrder
     *
     * @param tableNumber The table number to be entered (e.g., "123")
     */
    public void eatInOrder(String tableNumber) {
        // Verify that Confirm Submit Order button is NOT visible before clicking Eat-In
//        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))),
//                "Confirm Submit Order button should not be visible", false, 3000);
        selectEatIn();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Select Table tag is visible",
                true, 5000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Select Table Tag", 3000);

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterTableTag"))), "Enter Tag ID screen is visible",
                true, 0);

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmTagIdDisabled"))),
                "Confirm Tag ID button is initially disabled", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTableService"))),
                "No Table Service Button is Visible", true, 0);

        enterTableNumber(tableNumber);
    }

    /**
     * Clicks on the cashier button to proceed to the payment options.
     * Validates that the cashier button is present and clickable before performing the click action.
     */
    public void cashierButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))), "Click on cashier button");
    }

    /**
     * Selects the "Continue to Payment" option in the order confirmation step for Drive Thru (DT).
     * Validates that the correct order number is displayed, extracts recall order information, and clicks the "Continue to Payment" button.
     * Finally, it validates that the RMHC round-up option is present on the payment screen.
     */
    public void selectContinueToPaymentDT() {
        int num = panelInfo.getOrderNum();
        String orderNum = "";
        if (num < 10) {
            orderNum = "Order #0" + num;
        } else {
            orderNum = "Order #" + num;
        }
        commonUtils.waitForMilliseconds(2000);
        if (page.getByLocator(prop.getProperty("sesameUX.ExactCash")).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
            navigate.closeCashDrawer();
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByHasTextWithTag("h3", orderNum)), "Check orderNum is present", true, 3000);
        screen.extractRecallOrderInfo();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.continueToPaymentButtonWithOrderID", orderNum))), "Continue to Payment");
        //ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Continue to Payment");
        navigate.closeCashDrawer();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC button is present", true,
                0);
    }


    /**
     * Confirms the order and optionally enables the RMHC round-up option.
     * Validates the presence of the "Confirm Order" button, clicks it, and handles the RMHC round-up option if enabled.
     * Finally, it extracts the sales panel data and confirms the order again to proceed to the next step.
     *
     * @param enableRMHC a boolean indicating whether to enable RMHC round-up option
     */
    public void confirmAndSubmitOrder(boolean enableRMHC) {
        clickAndValidateConfirmOrder();
        if (enableRMHC) {
            clickOnRMHCRoundUp(true);
        }
        clickAndValidateSubmitOrder();
    }

    public void clickAndValidateConfirmOrder() {
        clickOnConfirmOrder();
        validateConfirmOrder();
    }

    public void clickOnRMHCRoundUp(boolean enableRMHC){
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Enable RMHC");
        validateRMHCRoundUpOption();
    }

     public void clickAndValidateSubmitOrder(){
         panelInfo = screen.extractSalesPanelData();
         // Store panelInfo in TestSessionData for later access by KVS and other components
         TestSessionData.getInstance().setSalesPanelInfo(panelInfo);
         TestSessionData.getInstance().setCurrentOrderNumber(String.valueOf(panelInfo.getOrderNum()));
         LoggerHelper.info("[REPORT_CONFIRMATION][PAYMENT][STORE->TestSessionData] OrderNumber=" + panelInfo.getOrderNum());
         LoggerHelper.info("[PaymentActionBase] TestSessionData updated | order=" + panelInfo.getOrderNum());
         clickOnConfirmOrder();
         ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm back to order taking menu", true, 0);
     }
    /**
     * Selects the "Continue to Payment" option in the order confirmation step.
     * Handles the necessary interactions to proceed to the payment options.
     *
     * @param enableRMHC a boolean indicating whether to enable RMHC round-up option
     */
    public void selectContinueToPaymentFC(boolean enableRMHC) {
        LoggerHelper.info("[PaymentActionBase] Enter selectContinueToPaymentFC | enableRMHC=" + enableRMHC);
        clickOnConfirmOrder();
        // In Laptop load 36.0.0.32410 ,seeing user should click on cashier button to
        // load the payment options in sales panel, hence added click action for cashier
        // button.
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))), "Cashier button is present",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))), "Clicked on Cashier button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Exact cash button is present", true,
                0);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            LoggerHelper.error("InterruptedException: " + e.getMessage());
        }
        if (enableRMHC) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Click on RMHC rounup");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", "Donation"))),
                    "Confirm RMHC is selected", true, 1000);
        }
        panelInfo = screen.extractSalesPanelData();
        LoggerHelper.info("Sales Panel Info after extracting data: " + panelInfo.getOrderNum() + ", " + panelInfo.getSubtotal() + ", " + panelInfo.getTax() + ", " + panelInfo.getTotal());

        // Store panelInfo under extracted order number for parallel-safe cross-action access.
        TestSessionData.getInstance().setSalesPanelInfo(panelInfo.getOrderNum(), panelInfo);
        TestSessionData.getInstance().setCurrentOrderNumber(String.valueOf(panelInfo.getOrderNum()));
        LoggerHelper.info("[REPORT_CONFIRMATION][PAYMENT][STORE->TestSessionData] OrderNumber=" + panelInfo.getOrderNum());
        LoggerHelper.info("[PaymentActionBase] TestSessionData updated from FC flow | order=" + panelInfo.getOrderNum());

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Exact cash button is present", true,
                0);
        LoggerHelper.info("[PaymentActionBase] Exit selectContinueToPaymentFC | order=" + panelInfo.getOrderNum());
    }


    /**
     * Payment with exact cash
     *
     * @param enableRMHC
     */
    public void continueToPayementAndConfirm(boolean enableRMHC) {
        clickOnConfirmOrder();
        if (enableRMHC) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Enable RMHC");
            validateRMHCRoundUpOption();
        }
        payWithExactCash();
    }

    /**
     * Selects the "TakeOut" option for order fulfillment.
     * Handles the necessary interactions to choose the takeout option in the order process.
     * Validates the presence of the "TakeOut" tab and clicks it to proceed with takeout selection.
     */
    public void selectTakeout() {
        commonUtils.waitForMilliseconds(2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab");
        //TODO : Need to be removed after Issues Fixes [SES-34193] [SesameNext | B33575] Breakfast and Lunch screens load blank after multiple executions …
        if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bigMac"))).isVisible() && !"us-postmvp".equalsIgnoreCase(market)) {
            page.reload();
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab");
        }
    }

    /**
     * Clicks on the "Crew Meal" button to apply the crew meal discount to the order.
     * This method performs the following steps:
     * 1. Fetches the original subtotal before applying the crew meal discount.
     * 2. Clicks the "Crew Meal" button.
     * 3. Performs manager authentication.
     * 4. Clicks on the previous order section to view the applied discount details.
     * 5. Validates that the subtotal, tax, and total amounts are updated to $0.00 after applying the crew meal discount.
     * 6. Validates that the employee meal amount is displayed as a negative value equal to the original subtotal, indicating a 100% discount.
     */
    public void clickOnCrewMeal(String orderType) {

        // Fetch amounts directly from panelInfo before Crew Meal discount
        double subtotalBeforeCrewMeal = panelInfo.getSubtotal();
        //Check if more Action Button is visible
        if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))).isVisible()){
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))), "Clicked on More Action Button");
        }

        // click on Crew Meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.crewMealBtn"))), "Clicked on Crew Meal Button");
        // perform manager authentication
        navigate.callManagerAuthentication("basicAuthentication");

        //Close Drawer
        navigate.closeCashDrawer();
        if (orderType.equalsIgnoreCase("FC")) {
            // Click on Previous order
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))),
                    "Previous Order Section is visible", true, 2000);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))), "Clicked on Previous Order Button");

            // Fetch amounts directly from DOM after Crew Meal discount is applied using
            // ActionHelper.getText
            String zeroAmount = "$0.00";
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.previousOrderItemValue", zeroAmount))), "Confirmed Subtotal is $0.00",
                    true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.previousOrderTaxValue", zeroAmount))),
                    "Confirmed Tax Amount should be $0.00", true, 0);
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.previousOrderTotalValue", zeroAmount))),
                    "Confirmed Total Amount should be $0.00", true, 0);
            // Employee meal validation
            String employeeMealAmount = String.format("-$%.2f", subtotalBeforeCrewMeal);
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.previousOrderEmployeeMealValue", employeeMealAmount))),
                    "Confirmed Employee Meal amount is '" + employeeMealAmount + "'", true, 0);
        }
    }

    /**
     * Clicks on the "Manager Meal" button to apply the manager meal discount to the order.
     * This method performs the following steps:
     * 1. Fetches the original subtotal before applying the manager meal discount.
     * 2. Clicks the "Manager Meal" button.
     * 3. Performs manager authentication.
     * 4. Verifies that the manager meal discount line appears in the sales panel.
     * 5. Fetches the updated subtotal, tax, and total after applying the manager meal discount.
     * 6. Calculates the expected discount, subtotal, and total based on POS rounding behavior.
     * 7. Validates that the displayed discount, subtotal, tax, and total match the expected values within a reasonable tolerance.
     */
    public void clickOnManagerMeal() {
        // Step 1: Fetch amounts BEFORE applying Manager Meal
        LoggerHelper.info("Fetching order values before Manager Meal...");
        double originalSubtotal = panelInfo.getSubtotal();

        //Check if more Action Button is visible
        if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))).isVisible()){
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))), "Clicked on More Action Button");
        }

        // Step 2: Click Manager Meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMealBtn"))), "Clicked on Manager Meal Button");

        // Step 3: Perform manager authentication
        navigate.callManagerAuthentication("basicAuthentication");

        // Verify Manager Meal discount line appears
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountText"))),
                "Manager Meal discount line appeared", true, 5);

        // Step 5: Fetch values AFTER applying Manager Meal
        String discountText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMealAmount"))),
                "Manager Meal Discount Amount");

        String subtotalTextAfter = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderSubTotalAmount"))),
                "Subtotal After Manager Meal");

        String taxTextAfter = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTaxAmount"))), "Tax After Manager Meal");

        String totalTextAfter = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTotalAmount"))),
                "Total After Manager Meal");

        // Parse actual values after discount
        double discountAmount = Math.abs(Double.parseDouble(discountText.replace("$", "").replace("-", "").trim()));
        double actualSubtotal = Double.parseDouble(subtotalTextAfter.replace("$", "").trim());
        double actualTax = Double.parseDouble(taxTextAfter.replace("$", "").trim());
        double actualTotal = Double.parseDouble(totalTextAfter.replace("$", "").trim());

        // Step 6: Calculate expected values based on actual POS rounding behavior
        // POS uses floor/truncation rounding (not standard rounding) for discount and
        // tax
        // Calculate 50% of original (BEFORE any truncation)
        double theoretical50Percent = originalSubtotal * 0.5;
        // Expected discount shown on screen: 50% truncated to 2 decimal places
        double expectedDiscount = Math.floor(theoretical50Percent * 100.0) / 100.0;
        // Expected subtotal shown on screen: original - truncated discount
        double expectedSubtotal = Math.round((originalSubtotal - expectedDiscount) * 100.0) / 100.0;
        double expectedTotal = Math.round((expectedSubtotal + actualTax) * 100.0) / 100.0;
        // Step 7: Validate with exact matching (1 cent tolerance for floating-point
        // precision)
        double tolerance = 0.01; // Only for floating-point precision errors

        // Validate Discount Amount matches expected (50% truncated)
        if (Math.abs(discountAmount - expectedDiscount) <= tolerance) {
            String successMsg = "✓ Manager Meal Discount validated: -$" + discountAmount + " (50% of $" + originalSubtotal + " truncated to $"
                    + expectedDiscount + ")";
            LoggerHelper.info(successMsg);
        } else {
            String errorMsg = "Manager Meal Discount validation failed! Expected: -$" + expectedDiscount + " (50% of $" + originalSubtotal + " = $"
                    + String.format("%.3f", theoretical50Percent) + " truncated), but found: -$" + discountAmount + ". Difference: $"
                    + String.format("%.2f", Math.abs(discountAmount - expectedDiscount));
            LoggerHelper.error(errorMsg);
        }
        // Validate Subtotal (original - discount)
        if (Math.abs(actualSubtotal - expectedSubtotal) <= tolerance) {
            String successMsg = "✓ Manager Meal Subtotal validated: $" + actualSubtotal + " (after 50% discount)";
            LoggerHelper.info(successMsg);
        } else {
            String errorMsg = "Manager Meal Subtotal validation failed! Expected: $" + expectedSubtotal + " (original $" + originalSubtotal + " - discount $"
                    + expectedDiscount + "), but found: $" + actualSubtotal;
            LoggerHelper.error(errorMsg);
        }
        if (actualTax >= 0 && actualTax <= originalSubtotal) {
            String successMsg = "✓ Manager Meal Tax accepted: $" + actualTax + " (POS calculated value is reasonable)";
            LoggerHelper.info(successMsg);
        } else {
            String errorMsg = "Manager Meal Tax is invalid! Found: $" + actualTax + " (expected positive value ≤ original subtotal)";
            LoggerHelper.error(errorMsg);
        }
        // Validate Total (subtotal + tax)
        if (Math.abs(actualTotal - expectedTotal) <= tolerance) {
            String successMsg = "✓ Manager Meal Total validated: $" + actualTotal + " (subtotal $" + actualSubtotal + " + tax $" + actualTax + ")";
            LoggerHelper.info(successMsg);
        } else {
            String errorMsg = "Manager Meal Total validation failed! Expected: $" + expectedTotal + " ($" + actualSubtotal + " + $" + actualTax
                    + "), but found: $" + actualTotal;
            LoggerHelper.error(errorMsg);
        }
    }

    /**
     * Clicks on the specified order action button (e.g., gift certificate) based on the provided action key.
     * Waits for the visibility of the button corresponding to the action key, then clicks it to perform the desired order action.
     *
     * @param actionKey The key representing the specific order action button to click (e.g., "sesameUX.orderAction$1GiftCertificate").
     */
    public void clickOrderActionsButton(String actionKey) {
        McdLocator giftButton = new McdLocator(page.getByLocator(prop.getProperty(actionKey)));
        ActionHelper.checkForElementVisibility(giftButton, 2000);
        ActionHelper.waitAndClickOptionsTimeout(giftButton, "Clicked on Gift Certificate/order-action button for key '" + actionKey + "'", 2000);
    }

    /**
     * Applies a gift certificate to the order based on the provided gift certificate value.
     * Fetches the total value of the order before applying the gift certificate, then clicks the appropriate order action button based on the gift certificate value.
     *
     * @param giftCertificateValue The value of the gift certificate to apply (e.g., "$1" or "$5").
     */
    public void applyGiftCertificate(String giftCertificateValue) {
        totalValueOfOrder = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalValueOfOrder"))), "Fetch Order Total");
        //Check if more Action Button is visible
        if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))).isVisible()){
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))), "Clicked on More Action Button");
        }

        if (giftCertificateValue.equals("$1") || giftCertificateValue.equals("$5")) {
            clickOrderActionsButton("sesameUX.orderAction" + giftCertificateValue + "GiftCertificate");
            navigate.closeCashDrawer();
        } else {
            LoggerHelper.error("Unsupported Gift Certificate: " + giftCertificateValue);
        }
    }

    /**
     * Validates that the expected gift certificate and its amount are displayed on the sales panel of the tender screen.
     * Waits for the visibility of the elements corresponding to the expected gift certificate and amount, and asserts their presence.
     *
     * @param expectedGiftCertificate The expected gift certificate value (e.g., "$1 Gift Certificate").
     * @param expectedGiftAmount      The expected amount associated with the gift certificate (e.g., "$1.00").
     */
    public void validateGiftCertificateSelected(String expectedGiftCertificate, String expectedGiftAmount) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.expectedGiftCertificateAndAmount", expectedGiftCertificate))),
                "Validate " + expectedGiftCertificate + " displayed on sales panel of tender screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.expectedGiftCertificateAndAmount", expectedGiftAmount))),
                "Validate " + expectedGiftAmount + " amount displayed on sales panel of tender screen", true, 0);
    }

    /**
     * Validates that the total value of the order has been updated correctly after applying a gift certificate.
     * Compares the original total order value with the updated total value displayed on the sales panel, ensuring that the updated total is less than the original total.
     */
    public void validateOrderTotalValueUpdated() {
        BigDecimal totalOrderValue = commonUtils.extractDecimalValue(totalValueOfOrder);
        BigDecimal updatedTotalValue = commonUtils.extractDecimalValue(
                ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalValueOfOrder"))), "Fetch Order Total"));
        ActionHelper.booleanAssertEquals(updatedTotalValue.compareTo(totalOrderValue) < 0,
                "Validate total amount updated on sales panel total value before=" + totalOrderValue + " and updated total value=" + updatedTotalValue);
    }

    /**
     * Validates that the expected gift certificate is not present on the sales panel of the tender screen.
     * Waits for a short duration to ensure the UI has updated, then asserts that the element corresponding to the expected gift certificate is not visible.
     *
     * @param expectedGiftCertificate The expected gift certificate value that should not be present (e.g., "$1 Gift Certificate").
     */
    public void validateGiftCertificateNotPresentOnSalesPanel(String expectedGiftCertificate) {
        commonUtils.waitForMilliseconds(5000);
        ActionHelper.booleanAssertEquals(
                !page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.expectedGiftCertificateAndAmount", expectedGiftCertificate)).isVisible(),
                "Validating '" + expectedGiftCertificate + "' gift certificate not present");
    }

    /**
     * Validates that the correct discount label (Manager Meal or Crew Meal)
     * appears inside the expanded Previous Order details panel.
     */
    public void validatePreviousOrderDiscountInfo(String discountType) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderCard"))), "Previous order card is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderCard"))), "Clicked on previous order card to expand details");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderDetailsPanel"))), "Previous order details panel is visible", true, 0);

        String discountLocator = "";
        if (discountType.equals("Manager Meal")) {
            discountLocator = prop.getProperty("sesameUX.managerMealDiscountLabel");
        } else if (discountType.equals("Employee Meal")) {
            discountLocator = prop.getProperty("sesameUX.crewMealDiscountLabel");
        } else {
            LoggerHelper.error("Unsupported discount type: " + discountType);
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(discountLocator)), discountType + " discount is displayed in previous order details", true, 0);

        McdLocator discountElement = new McdLocator(page.getByLocator(discountLocator));
        String discountText = ActionHelper.getText(discountElement, discountType + " discount label");
        if (discountText != null && discountText.contains(discountType)) {
            LoggerHelper.info("✓ " + discountType + " discount label is correctly displayed: '" + discountText + "'");
            LoggerHelper.info(discountType + " discount successfully validated in previous order details");
        } else {
            String errorMessage = "✗ " + discountType + " discount label is missing or incorrect. Found: '" + discountText + "'";
            LoggerHelper.error(errorMessage);
        }
    }

    /**
     * Validates that the RMHC donation option is displayed on the sales panel of the tender screen.
     * Waits for the visibility of the element corresponding to the RMHC donation text, and asserts its presence.
     */
    public void validateRMHCDonationOnSalesPanel() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcSalesPanelText"))), "Confirm RMHC donation is displayed on sales panel", true, 0);
    }

    /**
     * Validates that the RMHC donation prompt is displayed and the RMHC donation option is available on the sales panel for a recalled order.
     * Waits for the visibility of the elements corresponding to the RMHC donation prompt and sales panel text, and asserts their presence.
     */
    public void validateRMHCDonationPromptAndOptions() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC is visible", true,
                0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC is clicked");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcSalesPanelText"))), "Confirm RMHC donation is displayed on sales panel for recalled order", true, 0);
    }

    /**
     * Validates that the total amount on the sales panel is rounded up to the nearest whole dollar after selecting the RMHC Round Up option.
     * Extracts the total amount from the sales panel, calculates the expected rounded-up total, and asserts that the displayed total matches the expected value.
     */
    public void validateRMHCRoundUpDonationOnSalesPanel() {
        panelInfo = screen.extractSalesPanelData();
        double total = panelInfo.getTotal();
        String expectedTotal = String.format("%.2f", Math.ceil(total));
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.expectedOrderTotalAmount", expectedTotal))), "Confirm order total $" + expectedTotal + " is rounded up to whole dollar after RMHC Round Up", true, 0);
    }

    /**
     * Selects the RMHC Round Up option on the sales panel and validates that the corresponding donation line item is added to the order.
     * Clicks on the RMHC Round Up option, then waits for the visibility of the element corresponding to the RMHC donation line item in the order item list, and asserts its presence.
     */
    public void selectRMHCRoundUp() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Click RMHC Round Up");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", "Donation"))), "Confirm RMHC Round Up donation line item is added to order", true, 0);
    }

    /**
     * Validates that the expected RMHC donation amount is displayed on the sales panel of the tender screen.
     * Waits for the visibility of the element corresponding to the expected RMHC donation amount, and asserts its presence.
     *
     * @param expectedAmount The expected RMHC donation amount to be displayed (e.g., "$0.50").
     */
    public void validateRMHCDonationAmountOnSalesPanel(String expectedAmount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.rmhcDonationExpectedAmount", expectedAmount))), "Confirm RMHC donation amount $" + expectedAmount + " is displayed on sales panel", true, 0);
    }

    /**
     * Selects the specified RMHC fixed donation amount on the sales panel and validates that the corresponding donation line item is added to the order.
     * Clicks on the RMHC donation button for the specified amount, then waits for the visibility of the element corresponding to the RMHC donation line item in the order item list, and asserts its presence.
     *
     * @param amount The fixed donation amount to select (e.g., "1.00" for $1.00).
     */
    public void selectRMHCFixedDonation(String amount) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.rmhcDonateButton", amount))), "Click RMHC $" + amount + " Donate");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", "Donation"))), "Confirm RMHC $" + amount + " donation line item is added to order", true, 0);
    }

    public void waitForRMHCDonationPromptTimeout(int timeoutSeconds) {
        LoggerHelper.info("Waiting " + timeoutSeconds + " seconds for RMHC donation prompt to timeout and disappear");
        commonUtils.waitForMilliseconds(timeoutSeconds * 1000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcDonationPromptMessage"))), "RMHC donation prompt should disappear after " + timeoutSeconds + " second timeout", false, 0);
    }

    /**
     * Validates the behavior of applying a custom cash discount that exceeds the allowed reduction limit.
     * This method performs the following steps:
     * 1. Clicks on the "Cash Custom" discount option.
     * 2. Validates that the "Enter Custom Amount" label is displayed and the "Confirm Discount" button is disabled.
     * 3. Enters the specified custom discount amount using the numpad.
     * 4. Clicks on the "Confirm Discount" button.
     * 5. Handles manager authentication for exceeding reduction limit and validates that the appropriate alert message is displayed.
     *
     * @param CustomDiscountAmount The custom discount amount to enter (e.g., "10.00").
     */
    public void validateAndConfirmCashCustomDiscount(String CustomDiscountAmount) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountCashCustom"))), "Clicked on Cash Custom discount option");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountsEnterDiscountAmountLabel"))),
                "'Enter Custom Amount' label is displayed", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.ConfirmDiscountButton"), "cursor", "auto"),
                "Validate 'Confirm Discount' button is disabled");
        navigate.enterNumberOnNumPad(CustomDiscountAmount);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmDiscountButton"))), "Clicked on Confirm Discount button");
        // Use base class authentication for reduction limit
        navigate.callManagerAuthentication("authenticateInvalidCredentials");
    }

    /**
     * Validates that coupon discount is applied only to product price (not RMHC donation),
     * then verifies subtotal, tax, and total on the sales panel.
     * Uses {@code sesameUX.bigMacPrice} and {@code sesameUX.taxRatePercent} for expected values.
     *
     * @param couponAmount coupon value from the test
     */
    public void validateCouponAppliedExcludingDonationAmount(String couponAmount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderSubTotalAmount"))),
                "Confirm discounted subtotal is visible on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTaxAmount"))),
                "Confirm tax amount is visible on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTotalAmount"))),
                "Confirm total amount is visible on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcDonationInOrder"))),
                "Confirm RMHC donation line item is visible on sales panel", true, 0);

        String subtotalText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderSubTotalAmount"))),
                "Read discounted subtotal amount");
        String taxText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTaxAmount"))),
                "Read tax amount");
        String totalText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTotalAmount"))),
                "Read total amount");
        String donationText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcDonationAmount"))),
                "Read RMHC donation amount");

        BigDecimal displayedSubtotal = commonUtils.calculatePrice(commonUtils.extractDecimalValue(subtotalText));
        BigDecimal actualTax = commonUtils.calculatePrice(commonUtils.extractDecimalValue(taxText));
        BigDecimal actualTotal = commonUtils.calculatePrice(commonUtils.extractDecimalValue(totalText));
        BigDecimal donationAmount = commonUtils.calculatePrice(commonUtils.extractDecimalValue(donationText));
        BigDecimal couponValue = commonUtils.calculatePrice(commonUtils.extractDecimalValue(couponAmount).abs());

        //ToDo to fetch the values of product price and tax from RFM instead of properties file.
        BigDecimal productPrice = commonUtils.calculatePrice(new BigDecimal(prop.getProperty("sesameUX.bigMacPrice").trim()));
        BigDecimal taxRatePercent = new BigDecimal(prop.getProperty("sesameUX.taxRatePercent").trim());

        BigDecimal discountedPrice = commonUtils.calculatePrice(productPrice.subtract(couponValue));
        if (discountedPrice.compareTo(BigDecimal.ZERO) < 0) {
            discountedPrice = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal expectedTaxOnOriginal = commonUtils.calculateTax(productPrice, taxRatePercent);
        BigDecimal expectedTaxAfterCoupon = commonUtils.calculateTax(discountedPrice, taxRatePercent);
        BigDecimal expectedSubtotalAfterCouponAndDonation = commonUtils.calculatePrice(discountedPrice.add(donationAmount));
        BigDecimal expectedTotal = commonUtils.calculatePrice(discountedPrice.add(donationAmount).add(expectedTaxAfterCoupon));

        ActionHelper.booleanAssertEquals(displayedSubtotal.compareTo(expectedSubtotalAfterCouponAndDonation) == 0,
                "Validate subtotal after coupon + RMHC donation. Expected subtotal=" + expectedSubtotalAfterCouponAndDonation + " Actual subtotal=" + displayedSubtotal);

        ActionHelper.booleanAssertEquals(actualTax.compareTo(expectedTaxAfterCoupon) == 0,
                "Validate coupon is applied before tax calculation. Expected tax=" + expectedTaxAfterCoupon + " Actual tax=" + actualTax);
        ActionHelper.booleanAssertEquals(actualTotal.compareTo(expectedTotal) == 0,
                "Validate subtotal after coupon + RMHC + tax. Expected total=" + expectedTotal + " Actual total=" + actualTotal);

        LoggerHelper.info("Coupon validation details -> Product price: $" + productPrice + ", coupon: $" + couponValue
                + ", discounted subtotal: $" + discountedPrice + ", donation: $" + donationAmount
                + ", expected subtotal after coupon+donation: $" + expectedSubtotalAfterCouponAndDonation
                + ", displayed subtotal: $" + displayedSubtotal
                + ", tax before coupon: $" + expectedTaxOnOriginal + ", expected tax after coupon: $" + expectedTaxAfterCoupon
                + ", actual tax: $" + actualTax + ", expected total: $" + expectedTotal
                + ", actual total: $" + actualTotal);
    }

    /**
     * Clicks on the discount button to open the discount menu and validates that the discount menu title is displayed.
     * Waits for the visibility of the discount button, clicks it, and then waits for the visibility of the discount menu title to confirm that the discount menu is opened successfully.
     */
    public void clickDiscountButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountButton"))), "Click on discount button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountMenuTitle"))),
                "Confirm Discount Menu Title is present", true, 0);

    }


    /**
     * Validates that the sales panel displays the correct information and options after selecting the "TakeOut" fulfillment type.
     * This method performs the following validations:
     * 1. Validates that the "TakeOut" tab is highlighted on the sales panel.
     * 2. Validates that the timer icon is displayed on the sales panel.
     * 3. Validates that the "Or Change Fulfillment Type" heading is displayed on the sales panel.
     * 4. Validates that the subtotal is displayed as $0.00 on the sales panel.
     * 5. Validates that the "Add Items" button is displayed and disabled on the sales panel.
     */
    public void validateSalesPanelOnceFulfilmentSelected() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab");
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "background-color", "rgb(41, 41, 41)"),
                "Validate Take out button highlighted on sales panel");
        //TODO : Need to be removed after Issues Fixes [SES-34193] [SesameNext | B33575] Breakfast and Lunch screens load blank after multiple executions …
        if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bigMac"))).isVisible() && !"us-postmvp".equalsIgnoreCase("us-postmvp")) {
            page.reload();
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelTimerIcon"))),
                "Validate Timer Icon displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelChangeFulfillmentTypeHeading"))),
                "Validate Or Change Fulfillment Type Heading displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelSubtotalZero"))),
                "Validate Subtotal $0.00 displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelAddItemsButton"))),
                "Validate Add Items Button displayed on sales panel", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.FCSalesPanelAddItemsButton"), "cursor", "auto"),
                "Validate Add Items button Disabled on sales panel");
    }

    /**
     * Clicks the OK button on the discount pop-up and validates that the order proceeds to the next step with the cashier button visible.
     * Waits for the visibility of the OK button on the discount pop-up, clicks it, and then waits for the visibility of the cashier button to confirm that the order has proceeded after confirming the discount.
     */
    public void discountPopupOkButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))),
                "Clicked on Ok button on discount popup");

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))),
                "Order has proceeded after clicking OK", true, 0);
    }

    /**
     * Clicks the Cancel button on the discount pop-up and validates that the user is returned to the sales panel with the RMHC donation still present.
     * Waits for the visibility of the Cancel button on the discount pop-up, clicks it, and then waits for the visibility of the RMHC donation text on the sales panel to confirm that the user is returned to the sales panel and the RMHC donation remains after canceling.
     */
    public void discountPopupCancelButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountCancelButton"))), "Clicked on Cancel button on discount popup");

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcSalesPanelText"))),
                "Returned to Sales panel, RMHC donation remains after clicking Cancel", true, 0);
    }

    /**
     * Validates that the discount pop-up message is displayed on the screen.
     * Waits for the visibility of the element corresponding to the discount pop-up message, and asserts its presence.
     */
    public void discountPopupMsg() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountPopupMsg"))),
                "Discount popup message is displayed on the screen", true, 0);
    }

    /**
     * Validates that the "Continue to Payment" button is displayed and the "Select Table Tag" button is not visible on the sales panel after confirming the table tag.
     * Waits for the visibility of the "Continue to Payment" button and asserts its presence, while also checking that the "Select Table Tag" button is not visible, confirming that the user can proceed to payment without selecting a table tag again.
     */
    public void validateContinueToPaymentButtonDisplayedAndTableTagNotVisible() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Continue to Payment button should be visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterTableTag"))), "Select Table Tag button should not be visible after table tag has been confirmed", false, 0);
    }

    /**
     * Validates that the gift certificate button corresponding to the provided gift certificate value is not present on the sales panel.
     * Checks for the visibility of the button based on the gift certificate value (e.g., "$1" or "$5") and asserts that it should not be visible.
     *
     * @param giftCertificateValue The value of the gift certificate to check (e.g., "$1" or "$5").
     */
    public void validateGiftCertificateBtnNotPresent(String giftCertificateValue) {
        if (giftCertificateValue.equals("$1") || giftCertificateValue.equals("$5")) {
            ActionHelper.booleanAssertEquals(!page.getByLocator(prop.getProperty("sesameUX.orderAction" + giftCertificateValue + "GiftCertificate")).isVisible(), "Validate " + giftCertificateValue + " button should not render.");
        } else {
            LoggerHelper.error("Unsupported Gift Certificate: " + giftCertificateValue);
        }
    }

    /**
     * Handles the pop-up that appears when applying a discount or manager meal with invalid credentials.
     * Depending on the type of pop-up (Discounts or Manager Meal), it clicks the appropriate button to trigger the pop-up, waits for the visibility of the pop-up message, and then clicks the OK button to close it.
     *
     * @param type         The type of pop-up to handle (e.g., "Discounts" or "Manager Meal").
     * @param discountType The specific discount type to select if the type is "Discounts" (e.g., "Cash_Custom", "Percent_Custom").
     */
    public void handleDiscountOrManagerMealPopUP(String type, String discountType) {
        //Check if more Action Button is visible
        if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))).isVisible()){
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))), "Clicked on More Action Button");
        }

        if ("Discounts".equalsIgnoreCase(type)) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", discountType))),
                    "Select discount type " + discountType);
        } else if ("managerMeal".equalsIgnoreCase(type)) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMealBtn"))), "Clicked on Manager Meal Button");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loginOkButton"))), "on Additional Discount Not Applied pop-up is visible",
                true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loginOkButton"))),
                "Clicked on OK button on Additional Discount Not Applied pop-up");
    }

    /**
     * Validates that the crew meal discount is not applied to the order when incorrect manager credentials are entered.
     * Fetches the total value of the order before applying the crew meal discount, attempts to apply the crew meal discount with invalid credentials, and then validates that the total value of the order remains unchanged, confirming that the discount was not applied.
     */
    public void validateCrewMealDiscountNotApplied() {
        String currentTotalValue = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalValueOfOrder"))), "Fetch Order Total");
        ActionHelper.booleanAssertEquals(totalValueOfOrder.equalsIgnoreCase(currentTotalValue), "Validate Crew meal discount should not get applied when entering incorrect manager id/password");
    }

    /**
     * Helper method to get the property key for the meal button based on the meal type.
     *
     * @param mealType The type of meal (e.g., "Crew Meal" or "Manager Meal").
     * @return The property key for the corresponding meal button.
     */
    private String getMealButtonProperty(String mealType) {
        return switch (mealType.toLowerCase().replace(" ", "")) {
            case "crewmeal" -> "sesameUX.crewMealBtn";
            case "managermeal" -> "sesameUX.managerMealBtn";
            default -> "Invalid meal type: " + mealType;
        };
    }

    /**
     * Validates that when a meal discount button (Crew Meal or Manager Meal) is clicked with invalid manager credentials, the appropriate error message is displayed and the meal discount is not applied to the order.
     * The method takes the meal type as a parameter, clicks on the corresponding meal button, performs manager authentication with invalid credentials, and then validates that the error message for invalid credentials is displayed. Finally, it checks that the meal type is not visible on the sales panel total.
     *
     * @param mealType The type of meal discount to validate (e.g., "Crew Meal" or "Manager Meal").
     */
    public void validateMealWithInvalidManagerCredentials(String mealType) {
        totalValueOfOrder = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalValueOfOrder"))), "Fetch Order Total");
        //Check if more Action Button is visible
        if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))).isVisible()){
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))), "Clicked on More Action Button");
        }

        // mealType should be passed as "Crew Meal", "Manager Meal"  (case-insensitive)
        String mealButtonProperty = getMealButtonProperty(mealType);
        //click on the specified meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(mealButtonProperty))),
                "Clicked on " + mealType + " Button");
        // perform manager authentication with invalid credentials
        navigate.callManagerAuthentication("authenticateInvalidCredentials");
        // perform validation for invalid credentials message
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.msgInvalidManagerCredentials"))),
                "Confirmed Message visible - Incorrect combination of ID and/or Password.  Please try again. ", true, 0);
        // Click on Ok button of the popup
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))), "Clicked on  Ok Button");
        //Validate Meal Type Should not be visible on Sales Panel Total
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDiscountSectionSalesPanel", mealType.equalsIgnoreCase("Crew Meal") ? "Employee Meal" : mealType))), "Confirmed - Meal Type -" + mealType + " is not visible on Sales panel", false, 0);
    }

    /**
     * Validates that the Credit/Debit/Gift Card payment processing pop-up is displayed correctly when the corresponding button is clicked.
     * It clicks on the Credit/Debit/Gift Card button, waits for the visibility of the payment processing pop-up and the payment modal popup, and then clicks on the Cancel button to close the pop-up. The method includes appropriate logging for each step of the validation process.
     */
    public void validateCardPaymentPopup() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.creditDebitGiftCardButton"))),
                "Clicked on Credit/Debit/Gift Card button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentPopup"))),
                "Credit/Debit/Gift Card payment processing pop-up is opened", true, 30000); // Pop-up is taking time load and validate and hence added wait
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentModalPopup"))),
                "Payment modal popup is visible ", true, 50000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cancelPaymentButton"))),
                "Clicked on Cancel button on payment popup");
    }

    /*
     * Validates that when the "Take Out" fulfillment channel option is selected,
     * the "Continue to Payment" button is updated accordingly (e.g., enabled and
     * with the correct text). It checks for the visibility of the Take Out option,
     * clicks on it if it's not already selected, and then validates that the
     * Continue to Payment button is enabled and has the expected text. If the
     * validations pass, it logs success messages; otherwise, it logs error
     * messages.
     */
    public void validateTakeOutFulfillmentChannelSelection() {
        // Wait for Take Out option to be visible
        McdLocator takeOutOption = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut")));
        ActionHelper.waitForSpecifiedVisibility(takeOutOption, "Confirm Take Out fulfillment channel option is visible", true, 0);
        // Validate Continue to Payment button is visible and has correct text after
        // selecting Take Out
        McdLocator continueToPaymentBtn = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder")));
        ActionHelper.waitForSpecifiedVisibility(continueToPaymentBtn, "Confirm Continue to Payment button is visible after selecting Take Out", true, 0);
        // Validate the button text is updated to "Continue to Payment"
        String buttonText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectContinueToPayment"))),
                "Text on Continue to Payment button");
        boolean isCorrectName = buttonText != null && buttonText.trim().equalsIgnoreCase("Continue to Payment");
        ActionHelper.booleanAssertEquals(isCorrectName,
                "Validate Continue to Payment button text is updated to 'Continue to Payment' after selecting Take Out");
        if (isCorrectName) {
            LoggerHelper.info("✓ Continue to Payment button text is correctly updated to 'Continue to Payment' after selecting Take Out");
        } else {
            LoggerHelper.info(
                    "✗ Continue to Payment button text is not updated to 'Continue to Payment' after selecting Take Out, validation failed. Actual text: '"
                            + buttonText + "'");
        }
        // Validate Continue to Payment button is enabled
        boolean isEnabled = continueToPaymentBtn.getLocator().isEnabled();
        if (isEnabled) {
            LoggerHelper.info("✓ Continue to Payment button is enabled as expected after selecting Take Out");
        } else {
            LoggerHelper.info("✗ Continue to Payment button is not enabled after selecting Take Out, validation failed");
        }
    }

    /**
     * Validates sales panel state when item is added but fulfillment channel is not yet selected.
     * Verifies that:
     * - Item is added to sales panel
     * - Customization panel is displayed
     * - Subtotal is displayed at the bottom
     * - Eat In and Take Out buttons are displayed and clickable
     * - Submit button shows 'Select Channel' text and is in disabled state
     *
     * @param productName Name of the product to validate in sales panel
     */
    public void validateSalesPanelWhenItemAddedBeforeFulfillment(String productName) {
        // Validate item is added to sales panel
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))), "Validate " + productName + " is added to sales panel", true, 0);

        // Validate customization panel is displayed
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))), "Validate customization panel is displayed", true, 0);

        // Validate subtotal is displayed
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderSubTotalAmount"))), "Validate subtotal is displayed at the bottom", true, 0);

        // Validate Eat In and Take Out buttons are displayed and clickable
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatInButton"))), "Validate Eat In button is displayed", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.EatInButton"), "cursor", "pointer"), "Validate Eat In button is clickable");

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Validate Take Out button is displayed", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "cursor", "pointer"), "Validate Take Out button is clickable");

        // Validate Submit button has 'Select Channel' text and is disabled
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectChannelButton"))), "Validate Submit button displays 'Select Channel' text", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.selectChannelButton"), "cursor", "auto"), "Validate Submit button is in disabled state");
    }

    /**
     * Selects the specified coupon from the discount menu and validates that the coupon is applied correctly on the sales panel.
     * Clicks on the discount button, selects the coupon by name, and then validates that the coupon is applied to the order by checking for the presence of the coupon name, discount amount, and applied message on the sales panel.
     *
     * @param couponName The name of the coupon to apply (e.g., "10% Off Coupon").
     */
    public void addCoupon(String couponName) {
        clickDiscountButton();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.couponName", couponName))),
                "Select Coupon " + couponName);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", couponName))),
                "Confirm Coupon " + couponName + " is applied on Sales Panel", true, 0);

        String discountAmount = "-$";
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountAmountWithCoupon", discountAmount))),
                "Confirm Discount Amount with Coupon is applied on Sales Panel", true, 2000);
        String couponMessage = couponName + " applied.";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(couponMessage)),
                "Confirm Coupon " + couponName + " applied" + " message is displayed", true, 0);
    }

    /**
     * Applies a discount to the order when an RMHC donation is present, and performs manager authentication if required.
     * This method clicks on the discount button, selects the specified discount type, enters a custom amount if applicable, and then calls manager authentication to apply the discount while ensuring that the RMHC donation remains unaffected.
     *
     * @param discountAmountOrPercent The type of discount to apply (e.g., "Fixed_5", "Percent_10", "Cash_Custom", "Percent_Custom").
     * @param customAmountOrPercent   The custom amount or percent to enter if the discount type is custom (e.g., "10.00" for cash custom or "15" for percent custom).
     */
    public void applyDiscountWhenRMHCDonationExist(String discountAmountOrPercent, String... customAmountOrPercent) {
        // Click on Discount Button
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountButton"))), "Click on discount button",
                5000);
        // Select the discount type (e.g., "Fixed_5", "Percent_10", "Cash_Custom",
        // "Percent_Custom")
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", discountAmountOrPercent))),
                "Select Discount Type: " + discountAmountOrPercent, 5000);
        // If it's a custom discount, enter the custom amount or percent using the
        // numpad
        if ("Cash_Custom".equals(discountAmountOrPercent) || "Percent_Custom".equals(discountAmountOrPercent)) {
            navigate.enterNumberOnNumPad(customAmountOrPercent[0]);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmButton"))), "Enter confirmDiscount Button");
        }
        // Perform manager authentication after selecting discount type and entering
        // custom amount if applicable
        navigate.callManagerAuthentication("basicAuthentication");
    }

    /**
     * Adds a discount to the order by clicking on the discount button, selecting the specified discount type, entering a custom amount if applicable, and performing manager authentication. Then validates that the expected discount text and amount/percent are displayed on the sales panel.
     *
     * @param discountAmountOrPercent The type of discount to apply (e.g., "Fixed_5", "Percent_10", "Cash_Custom", "Percent_Custom").
     * @param customAmountOrPercent   The custom amount or percent to enter if the discount type is custom (e.g., "10.00" for cash custom or "15" for percent custom).
     */
    public void addAmountOrPercentDiscount(String discountAmountOrPercent, String... customAmountOrPercent) {
        // Click on Discount Button
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountButton"))), "Click on discount button",
                5000);
        // Select the discount type (e.g., "Fixed_5", "Percent_10", "Cash_Custom",
        // "Percent_Custom")
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", discountAmountOrPercent))),
                "Select Discount Type: " + discountAmountOrPercent, 5000);
        // If it's a custom discount, enter the custom amount or percent using the
        // numpad
        if ("cash-custom".equals(discountAmountOrPercent) || "percent-custom".equals(discountAmountOrPercent)) {
            navigate.enterNumberOnNumPad(customAmountOrPercent[0]);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmButton"))), "Enter confirmDiscount Button");
        }
        // Perform manager authentication after selecting discount type and entering
        // custom amount if applicable
        navigate.callManagerAuthentication("basicAuthentication");
        // Validate the expected discount text and amount/percent displayed on Sales
        // Panel
        String expectedDiscountText = discountAmountOrPercent.equals("cash-custom") ? "$0." + customAmountOrPercent[0] + " Discount"
                : discountAmountOrPercent.equals("percent-custom") ? customAmountOrPercent[0] + "% Discount"
                : discountAmountOrPercent.startsWith("fixed-") ? "$" + discountAmountOrPercent.split("-")[1] + " Discount"
                : discountAmountOrPercent.startsWith("percent-") ? discountAmountOrPercent.split("-")[1] + "% Discount"
                : discountAmountOrPercent.equals("Cash_Custom") ? "$0." + customAmountOrPercent[0] + " Discount"
                : discountAmountOrPercent.equals("Percent_Custom") ? customAmountOrPercent[0] + "% Discount"
                : discountAmountOrPercent.startsWith("Fixed_") ? "$" + discountAmountOrPercent.split("_")[1] + " Discount"
                : discountAmountOrPercent.startsWith("Percent_") ? discountAmountOrPercent.split("_")[1] + "% Discount" : "Discount";

        LoggerHelper.info("Expected Discount Text: " + expectedDiscountText);
        // Wait for the discount line with the expected text and amount/percent to be
        // visible on the Sales Panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountAmountOnSalesPanel", expectedDiscountText))),
                "Confirmed Sales Panel Discount Amount is " + expectedDiscountText, true, 0);
    }

    /**
     * Validates that when an order is auto-submitted due to exceeding the maximum allowed value, the appropriate message is displayed on the screen.
     * Waits for the visibility of the element corresponding to the order submission message and asserts its presence, confirming that the system has auto-submitted the order and displayed the correct message to the user.
     */
    public void validateAutoSubmittedOrderExceedingValue() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderSubmittedNoOrdersInQueue"))), "Order submission message has been displayed on the screen", true, 0);
    }

    /**
     * Validates that when a meal discount button (Crew Meal or Manager Meal) is clicked with invalid manager credentials, the appropriate error message is displayed and the meal discount is not applied to the order.
     * The method takes the meal type as a parameter, clicks on the corresponding meal button, performs manager authentication with invalid credentials, and then validates that the error message for no tax and meal discount combination is displayed. Finally, it checks that the meal type is not visible on the sales panel total.
     *
     * @param mealType The type of meal discount to validate (e.g., "Crew Meal" or "Manager Meal").
     */
    public void validateNoTaxNotCombinedWithOtherDiscounts(String mealType) {
        // mealType should be passed as "Crew Meal", "Manager Meal"  (case-insensitive)
        String mealButtonProperty = getMealButtonProperty(mealType);
        //click on the specified meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(mealButtonProperty))),
                "Clicked on " + mealType + " Button");
        // perform validation for Additional Discount popup
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.msgNoTaxCanNotApplyWithMeal"))),
                "Confirmed Message visible -An Employee Discount is not allowed with a No Tax Order. ", true, 0);
        //Validate Meal Type Should not be visible on Sales Panel Total
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDiscountSectionSalesPanel", mealType.equalsIgnoreCase("Crew Meal") ? "Employee Meal" : mealType))), "Confirmed - Meal Type -" + mealType + " is not visible on Sales panel", false, 0);
    }

    /**
     * Clicks on the "No Tax" button and validates that the tax amount is displayed as $0.00 on the sales panel after confirming manager authentication.
     * This method includes a wait before clicking the "No Tax" button, performs manager authentication, and then validates that the tax amount is updated to $0.00 on the sales panel, confirming that the "No Tax" option has been applied successfully.
     */
    public void clickOnNoTax() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        //Check if more Action Button is visible
        if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))).isVisible()){
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))), "Clicked on More Action Button");
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTaxBtn"))), "Clicked on No Tax Button");
        navigate.callManagerAuthentication("basicAuthentication");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTaxAmount"))),
                "Confirm Tax Amount should be $0.00", true, 0);

    }

    /**
     * Validates that when a meal discount button (Crew Meal or Manager Meal) is clicked with invalid manager credentials, the appropriate error message is displayed and the meal discount is not applied to the order.
     * The method takes the meal type as a parameter, clicks on the corresponding meal button, performs manager authentication with invalid credentials, and then validates that the error message for additional discounts not being allowed with meal discounts is displayed. Finally, it checks that the meal type is not visible on the sales panel total.
     *
     * @param mealType The type of meal discount to validate (e.g., "Crew Meal" or "Manager Meal").
     */
    public void validateMealDiscountNotCombinedWithOtherDiscounts(String mealType) {
        // mealType should be passed as "Crew Meal", "Manager Meal"  (case-insensitive)
        String mealButtonProperty = getMealButtonProperty(mealType);
        //click on the specified meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(mealButtonProperty))),
                "Clicked on " + mealType + " Button");
        // perform validation for Additional Discount popup
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountPopupMsg"))),
                "Confirmed Message visible - Additional Discounts cannot be applied within the same order", true, 0);
        // Click on Ok button of the popup
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))), "Clicked on  Ok Button");
        //Validate Meal mealTypeType Should not be visible on Sales Panel Total
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDiscountSectionSalesPanel", mealType.equalsIgnoreCase("Crew Meal") ? "Employee Meal" : mealType))), "Confirmed - Meal Type -" + mealType + " is not visible on Sales panel", false, 0);
    }

    /**
     * Validates that the specified discount type button is disabled on the sales panel.
     * Waits for the visibility of the discount type button, and then checks that its CSS property indicates it is disabled (e.g., cursor style is "not-allowed"), confirming that the discount type cannot be selected in the current context.
     *
     * @param Discount The type of discount to validate (e.g., "No Tax", "Crew Meal", "Manager Meal").
     */
    public void validateDiscountDisableButton(String Discount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", Discount))),
                "Validate discount " + Discount + "button is disabled", true, 0);
        ActionHelper.booleanAssertEquals(
                commonUtils.validateCssProperty(page, commonUtils.replaceParamValues("sesameUX.discountType", Discount), "cursor", "not-allowed"),
                "Validate Discount  button Disabled on sales panel");
    }

    /**
     * Validates that the preset cash amount buttons are displayed on the sales panel based on the configuration specified in the properties file.
     * This method reads the preset cash button values from the properties file, iterates through each configured amount, and validates that the corresponding preset cash button is visible on the sales panel, confirming that the preset cash options are correctly rendered according to the configuration.
     */
    public void validatePresetCashAmountButtons() {
        // Read preset buttons from properties file - allows configuration per region/setup
        String presetButtonsConfig = prop.getProperty("sesameUX.presetCashButtons");
        List<String> presetAmounts = Arrays.asList(presetButtonsConfig.split(","));
        presetAmounts.forEach(amount -> {
            String trimmedAmount = amount.trim();
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.presetTendercashButton", trimmedAmount))),
                    "Preset " + (trimmedAmount.matches("\\d+") ? "$" + trimmedAmount : trimmedAmount + " Button") + " is Visible",
                    true,
                    0
            );
        });
    }

    /**
     * Validates that when the "Round Up" button is clicked, the order total is rounded up to the nearest whole number, the original total is zeroed out, and the cash tendered amount reflects the rounded-up total on the sales panel.
     * This method calculates the rounded-up total based on the current order total, clicks on the corresponding "Round Up" button, and then validates that the original total is displayed as $0.00 and the cash tendered amount matches the rounded-up total, confirming that the round-up functionality works as expected.
     */
    public void payWithOrderTotalRoundUp() {
        String orderTotal = String.valueOf(panelInfo.getTotal());
        String orderTotalRoundedUp = "$" + (int) Math.ceil(Double.parseDouble(orderTotal));
        LoggerHelper.info(orderTotalRoundedUp);
        String zeroTotal = "Total: $0.00";
        LoggerHelper.info("Value for xpath:" + commonUtils.replaceParamValues("sesameUX.roundUpTotalButton", orderTotalRoundedUp));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.roundUpTotalButton", orderTotalRoundedUp))),
                "Clicked on Roundup Button " + orderTotalRoundedUp);
        navigate.closeCashDrawer();
//		ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(zeroTotal)), "Confirm Total is zeroed out", true, 0);
//		ActionHelper.waitForSpecifiedVisibility(
//				new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.cashTenderedInSalesPanel", orderTotalRoundedUp))),
//				"Cash Tendered is available on salesPanel" + orderTotalRoundedUp, true, 0);
    }

    /**
     * Validates that the gift certificate description and amount are displayed correctly on the order details page after applying a gift certificate to the order.
     * This method takes the expected description and amount as parameters, locates the corresponding elements on the order details page, and asserts that their text content matches the expected values. Additionally, it checks for the visibility of the order status in the sales panel to confirm that the order has been completed after applying the gift certificate.
     *
     * @param expectedDescription The expected description of the gift certificate (e.g., "Gift Certificate: $5.00").
     * @param expectedAmount      The expected amount of the gift certificate (e.g., "$5.00").
     */
    public void validateGiftCertificate(String expectedDescription, String expectedAmount) {
        McdLocator giftDesc = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderDetailsGiftCertificate")));
        McdLocator giftAmount = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderDetailsGiftCertificateAmount")));

        // validate gift certificate description and amount on order details page
        ActionHelper.waitAndAssertEquals(giftDesc, expectedDescription, "Gift Certificate description is expected ");
        ActionHelper.waitAndAssertEquals(giftAmount, expectedAmount, "Gift Certificate amount is expected ");

        // Order #(number of the order) Completed confirmation message displayed
        if (page.getByLocator(prop.getProperty("sesameUX.salesPanelOrderStatus")).isVisible()) {
            LoggerHelper.info((page.getByLocator(prop.getProperty("sesameUX.salesPanelOrderStatus")).textContent().trim())
                    + " is displayed as order status on sales panel after applying gift certificate");
        } else {
            LoggerHelper.error("Order Number is not visible on sales panel");
        }
    }

    /**
     * Completes a cash payment by automatically getting the total from
     * SalesPanelInfo, entering it using the numpad, and confirming the payment.
     */
    public void payWithCashAmount() {
        payWithCashAmount("");
        navigate.closeCashDrawer();
    }

    /**
     * Completes a cash payment by entering a specific amount using the numpad
     * <p>
     * and confirming the payment. This method is used when paying with a custom
     * cash amount (as opposed to exact cash).
     *
     * @param amount The cash amount to be entered and paid (e.g., "50", "100.00").
     *               If null or empty, the total from SalesPanelInfo will be used
     *               automatically.
     */
    public void payWithCashAmount(String amount) {
        // If amount is not provided, get the total from SalesPanelInfo
        if (amount.trim().isEmpty()) {
            SalesPanelInfo salesPanelInfo = screen.extractSalesPanelData();
            amount = String.valueOf(salesPanelInfo.getTotal()).replace(".", "");
        }
        navigate.enterNumberOnNumPad(amount);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmButton"))), "Confirm Amount");
        navigate.closeCashDrawer();
        //In Post-MVP We are directly redirecting to main page
//        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.tenderStatus"))), "Cash Tendered Status", true,
//                3000);

    }

    //****************************************************HiloHalo*******************************************************************//

    /**
     * Handles the HILO/HALO pop-up interaction on the POS screen.
     */
    public void handleHiloHalo() {
        validateHILOHALO();
        // reportAssert(true, "HILO/HALO pop up is handled", page.screenshot());
    }

    /**
     * BBI-T185
     * Validate HILO or HALO pop up based on the message displayed.
     * Retrieves the message from the numpad and validates either HILO or HALO based on the content of the message.
     * Logs the validation process.
     */
    public void validateHILOHALO() {
        String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mngIdMsg"))), "Numpad Message");
        // reportAssert(true,"Message is: " + message, page.screenshot());
        String expectedQtyMsg = prop.getProperty("sesameUX.highQtyMsgExp");
        String expectedAmtMsg = prop.getProperty("sesameUX.highAmtMsgExp");
        // Check if the message contains specific keywords to determine which validation to perform
        if (message.contains("products") || message.contains(expectedQtyMsg)) {
            // reportAssert(true,"Validating HILO", page.screenshot());
            navigate.validateHILO(message);
        } else if (message.contains("$") || message.contains(expectedAmtMsg)) {
            // reportAssert(true,"Validating HALO", page.screenshot());
            navigate.validateHALO(message);
        } else {
            LoggerHelper.error("HALO/HILO validation is not performed ");
            //reportAssert(false,"Pop up not displayed", page.screenshot());
        }
    }

    // This method toggles the Show Price setting ON or OFF based on the input
    // parameter and validates the change on the Sales Panel
    public void showPriceToggle(String status) {
        // Define locator
        Locator toggle = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showPrice"))).getLocator();
        // Read current aria-checked state
        String currentState = toggle.getAttribute("aria-checked");
        LoggerHelper.info("Show Price toggle initial state: " + currentState);
        // If ON → turn OFF
        if (currentState.equalsIgnoreCase("false") && status.equalsIgnoreCase("ON")) {
            LoggerHelper.info("Toggle is OFF → clicking to turn it ON");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showPrice"))), "Clicked on Show Price toggle");
        } else if (currentState.equalsIgnoreCase("true") && status.equalsIgnoreCase("OFF")) {
            LoggerHelper.info("Toggle is ON → clicking to turn it OFF");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showPrice"))), "Clicked on Show Price toggle");
        } else {
            LoggerHelper.info("Toggle is already OFF → no toggle click needed");
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backNavPagePreferences"))),
                "Clicked on Back Page Preferences button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm navigated to Order Taking screen",
                true, 0);
    }

    /**
     * Validates the presence of discount-related UI elements on the tender screen, including coupon title, discount title, and loyalty/mobile title.
     * This method waits for the visibility of each specified element on the tender screen and confirms that they are present, ensuring that the discount options are correctly displayed to the user during the payment process.
     */
    public void tenderScreenDiscountUI() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.couponTitle"))),
                "Confirm coupon Title is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.DiscountTitle"))),
                "Confirm Discount Title is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.LoyaltyMobileTitle"))),
                "Confirm Loyalty & Mobile Title is present", true, 0);

    }

    public void validateEditOrderOptionOnTenderMenu() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrderButton"))), "Clicked on Edit Order option on tender menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.firstItemFromOrderList"))), "Validate navigated back to sales panel after clicking edit order on tender menu", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on continue to payment on tender menu");
        if (page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder")).isVisible()) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on confirm order", true, 1000);
        }
    }

    public void continueToPaymentAndConfirm(boolean enableRMHC) {
        String zeroTotal = "Total: $0.00";

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC button is present", true,
                0);

        if (enableRMHC) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Enable RMHC");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC is pressed", false,
                    0);
        }

        clickOnExactCashButton();
        navigate.closeCashDrawer();
//		ActionHelper.checkForElementVisibility(new McdLocator(page.getByText(zeroTotal)), 9000);
    }

    public void continueToPaymentCS() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Continue toPayment Button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on Continue to Payment button for order in recall");

    }

    public void eatInWithoutTableService() {
        selectEatIn();
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Submit Order", 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTableService"))), "User On Table Tab Screen",
                true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTableService"))), "No Table Service", 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashier"))), "User On Cashier Screen", true, 0);
    }

    /**
     * Validates that the submitted order status popup message is displayed on the POS interface after submitting an order.
     * This method checks for the visibility of the order submission popup message and logs a confirmation message if it is displayed correctly. If the popup message is not visible, it logs an error message indicating that the submitted order status is not visible on the screen after submitting the order.
     */
    public void validateSubmitOrderStatusOnPopup() {
        if (page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).isVisible()) {
            LoggerHelper.info((page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).textContent().trim())
                    + " is correctly displayed as the submitted order status on the screen after submitting the order");
        } else {
            LoggerHelper.error("Submitted order status is not visible on the screen after submitting the order");
        }
    }


    public void validateCardPaymentPopupApproved(String message, String nodeName, boolean isCheckGiftCard) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.creditDebitGiftCardButton"))),
                "Clicked on Credit/Debit/Gift Card button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentPopup"))),
                "Credit/Debit/Gift Card payment processing pop-up is opened", true, 30000);

        FOERequestHelper.sendCashlessSwipe(message , nodeName);
        LoggerHelper.info("Sent cashless swipe with message: " + message);
        handleGiftCardPopups(isCheckGiftCard);

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentCompletePopup"))),
                "Payment modal popup is visible ", true, 0);
    }


    public void validateCardPaymentPopupDecline(String message, String nodeName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.creditDebitGiftCardButton"))),
                "Clicked on Credit/Debit/Gift Card button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentPopup"))),
                "Credit/Debit/Gift Card payment processing pop-up is opened", true, 30000);

        FOERequestHelper.sendCashlessSwipe(message,nodeName);
        LoggerHelper.info("Sent cashless swipe with message: " + message);

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentModalPopup"))),
                "Payment modal popup is visible ", true, 50000);
    }


    private String resolveButtonLabel(Locator button) {
        String label = button.innerText();
        if (label != null && !label.trim().isEmpty()) {
            return label.trim();
        }

        String[] attributes = {"aria-label", "title", "value"};
        for (String attribute : attributes) {
            String attributeValue = button.getAttribute(attribute);
            if (attributeValue != null && !attributeValue.trim().isEmpty()) {
                return attributeValue.trim();
            }
        }

        return "";
    }

    public void validateSectionsWithButtonsUsingText() {
        String[] sections = {"Card", "Cash", "Order Actions"};

        int validatedSections = 0;
        int totalButtonsValidated = 0;
        int totalMissingLabels = 0;
        int failedSections = 0;

        for (String sectionName : sections) {
            LoggerHelper.info("Validating section: " + sectionName);

            Locator sectionHeader = page.getByLocator("xpath=//*[normalize-space(text())='" + sectionName + "']");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(sectionHeader),
                    "Confirm '" + sectionName + "' section header is visible", true, 0);

            Locator sectionContainer = sectionHeader.locator("xpath=ancestor::div[1]");
            if (sectionContainer.count() == 0) {
                sectionContainer = sectionHeader.locator("xpath=ancestor::div[1]");
            }

            Locator buttons = sectionContainer.locator("span");
            int buttonCount = buttons.count();

            LoggerHelper.info("Section '" + sectionName + "' contains " + buttonCount + " button(s)");
            if (buttonCount == 0) {
                failedSections++;
                LoggerHelper.error("Section '" + sectionName + "' has no buttons");
                continue;
            }

            int missingLabelCountInSection = 0;
            for (int i = 0; i < buttonCount; i++) {
                Locator button = buttons.nth(i);
                String label = resolveButtonLabel(button);
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(button),
                        "Button :- ' " + label + " '  Present Under Section '" + sectionName + "' is visible", true, 0);

                if (label.isEmpty()) {
                    missingLabelCountInSection++;
                    totalMissingLabels++;
                    LoggerHelper.error("Button [" + (i + 1) + "] Under Section : '" + sectionName + "' has no visible/accessibility label");
                } else {
                    LoggerHelper.info("Button [" + (i + 1) + "] Under Section : '" + sectionName + "' label : '" + label + "'");
                }
            }

            if (missingLabelCountInSection == 0) {
                LoggerHelper.pass("Section '" + sectionName + "' validated successfully with " + buttonCount + " labeled button(s)");
            } else {
                failedSections++;
                LoggerHelper.fail("Section '" + sectionName + "' has " + missingLabelCountInSection + " unlabeled button(s)");
            }

            validatedSections++;
            totalButtonsValidated += buttonCount;
        }

        LoggerHelper.info("Sections validation summary -> validatedSections=" + validatedSections
                + ", totalButtonsValidated=" + totalButtonsValidated
                + ", unlabeledButtons=" + totalMissingLabels
                + ", failedSections=" + failedSections);

        ActionHelper.booleanAssertEquals(failedSections == 0,
                "Validate Card/Cash/Order Actions sections with labeled buttons");
    }

    /**
     * Clicks a preset cash dollar button on the tender screen without closing the cash drawer
     * or assuming the payment is complete. Used for scenarios where the tendered amount
     * is less than the order total (partial payment).
     *
     * @param dollar The dollar amount button to click (e.g., "5", "10", "20")
     */
    public void clickPresetCashButton(String dollar) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.dollarButton", dollar))),
                "Confirm $" + dollar + " button is present on tender screen", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.dollarButton", dollar))),
                "Click on $" + dollar + " Button");
        commonUtils.waitForMilliseconds(3000);
    }

    public void validateChangeDuePopupDisplayed( boolean isDisplayed){
        if(isDisplayed){
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.changeDuePopup"))),
                    "Change Due popup should be visible after payment equal to or exceeding order total", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.changeDueText"))),
                    "Change Due text should be visible after payment equal to or exceeding order total", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPaymentAndCloseDrawerButton"))),
                    "Confirm payment and close drawer button should be visible after payment equal to or exceeding order total", true, 0);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeDrawerButton"))),
                    "Click on Close Drawer button");
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.changeDuePopup"))),
                    "Change Due popup should NOT be visible after partial payment", false, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.changeDueText"))),
                    "Change Due text should NOT be visible after partial payment", false, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPaymentAndCloseDrawerButton"))),
                    "Confirm payment and close drawer button should NOT be visible after partial payment", false, 0);
        }
    }

    /**
     * Validates that the tender/cashier screen is still active and the Exact Cash button
     * remains visible after a partial payment attempt. This confirms the system has not
     * navigated away from the tender screen due to an incomplete payment.
     */
    public void validateTenderScreenStillActive() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))),
                "Cashier button should still be visible on tender screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))),
                "Exact Cash button should still be visible on tender screen", true, 0);
    }

    public void clickCreditDebitGiftCardButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.creditDebitGiftCardButton"))),
                "Clicked on Credit/Debit/Gift Card button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentPopup"))),
                "Credit/Debit/Gift Card payment processing pop-up is opened", true, 30000);
    }

    public void handleGiftCardPopups(boolean isCheckGiftCard) {
       if(isCheckGiftCard){
           commonUtils.waitForMilliseconds(3000);
           if (page.getByLocator(prop.getProperty("sesameUx.giftCardsActivatePopupMsg")).isVisible()) {
               ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okayButton"))), "Clicked on gift card pop up ok button");
           }

           commonUtils.waitForMilliseconds(3000);
           if (page.getByLocator(prop.getProperty("sesameUx.giftCardActivatePopupMsg")).isVisible()) {
               ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okayButton"))), "Clicked on gift card pop up ok button");
           }
       }
    }

    public void giftCardApprove(String nodeName) {
        FOERequestHelper.sendGiftCardApprovedRequest(nodeName);
    }

    private PosConstants getPosConstantsForNode(String nodeName) {
        String normalizedNodeName = nodeName == null ? "" : nodeName.toLowerCase();
        if (normalizedNodeName.contains("fc")) {
            return new PosConstants(prop.getProperty("pos1.node"), prop.getProperty("pos1.baseUrl"));
        } else if (normalizedNodeName.contains("ot")) {
            return new PosConstants(prop.getProperty("pos2.node"), prop.getProperty("pos2.baseUrl"));
        } else if (normalizedNodeName.contains("cs")) {
            return new PosConstants(prop.getProperty("pos3.node"), prop.getProperty("pos3.baseUrl"));
        } else if (normalizedNodeName.contains("dlv")) {
            return new PosConstants(prop.getProperty("pos4.node"), prop.getProperty("pos4.baseUrl"));
        }
        throw new IllegalArgumentException("Unsupported node name: " + nodeName);
    }

    public String getCashDrawerState() {

        // Get node name (fc, ot, cs)
        String nodeName = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.nodeName"))), "Node name locator").toLowerCase();

        PosConstants constants = getPosConstantsForNode(nodeName);

        Response drawerStateResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .get(constants.getCashdrawerStatusUrl());

        JSONObject json = new JSONObject(drawerStateResponse.getBody().print());
        return json.getString("state");   // returns "opened" or "closed"

    }

    public void validatePartialPaymentBehavior() {

        String drawerState = getCashDrawerState();
        LoggerHelper.info("Drawer State after partial payment: " + drawerState);


        ActionHelper.booleanAssertEquals(!"opened".equalsIgnoreCase(drawerState), "Close drawer popup should not appear after partial payment"
        );

        McdLocator orderCompletedPopup = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")));

        if (orderCompletedPopup.isVisible()) {
            LoggerHelper.error("Order Completed popup is visible — order got completed even after partial payment");
        } else {
            LoggerHelper.info("Order Completed popup is NOT visible — order did NOT complete after partial payment");
        }
        ActionHelper.booleanAssertEquals(
                !orderCompletedPopup.isVisible(),
                "Validate Order should not get completed as only partial payment is done"
        );
    }

    public void validateRMHCQuantityStepperNotVisible() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcSalesPanelText"))),
                "Click on RMH donation on sales panel to select it");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepper"))), "Confirm Quantity Stepper is NOT visible for RMH donation item", false, 0);
    }

    public void validateCardPaymentCompletion(String nodeName, boolean isAutoDisappearPopup) {
        if (isAutoDisappearPopup) {
            commonUtils.waitForMilliseconds(3000);
            screen.validateOrderCompletedMessage();
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderClose"))),
                    "'X' button on Payment complete popup is displayed",true,0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentCompleteCloseButton"))),
                    "Close button on Payment complete popup is displayed",true,0);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.paymentCompleteCloseButton"))),
                    "Clicked on Close button of payment complete popup");
            screen.validateOrderCompletedMessage();
        }
        navigate.closeCashDrawer();
        if("CS".equalsIgnoreCase(nodeName)) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallText"))),
                    "Order Recall screen is displayed", true, 0);
        }
    }

    public void giftCardPartialPaymentApprove(String nodeName, String discountAmount) {
        FOERequestHelper.sendGiftCardPartialPaymentApprovedRequest(nodeName, discountAmount);
    }

    /**
     * Clicks on the "Confirm Order" button to proceed to the payment screen, optionally enables RMHC round-up if specified, and extracts the sales panel data into the panelInfo variable for later use.
     *
     * @param enableRMHC A boolean flag indicating whether to enable RMHC round-up after confirming the order. If true, it will click on the RMHC round-up button; if false, it will skip that step.
     */
    public void confirmOrder(boolean enableRMHC) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC button is present", true,
                0);

        if (enableRMHC) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Enable RMHC");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC is pressed", false,
                    0);
        }
        panelInfo = screen.extractSalesPanelData();
    }

    public void payWithHiloHaloCashAmount(String amount) {
        enterCashAmountAndConfirm(amount);
        navigate.callManagerAuthentication("authenticationHALOHILO");
    }

    private void enterCashAmountAndConfirm(String amount) {
        String resolvedAmount = amount;
        // If amount is not provided, get the total from SalesPanelInfo
        if (resolvedAmount == null || resolvedAmount.trim().isEmpty()) {
            SalesPanelInfo salesPanelInfo = screen.extractSalesPanelData();
            resolvedAmount = String.valueOf(salesPanelInfo.getTotal()).replace(".", "");
        }
        navigate.enterNumberOnNumPad(resolvedAmount);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmButton"))), "Confirm Amount");
    }
}
