package sesame_library.MobileOrderAction;

import FOEHelperMethods.FOEMethodHelper;
import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IMobileOrderAction;
import helperMethods.interfaces.INavigationAction;
import helperMethods.interfaces.IScreenAction;
import org.testng.log4testng.Logger;
import sesame_library.NavigationAction.NavigationActionFactory;
import sesame_library.ScreenAction.ScreenActionFactory;


import java.util.Properties;

public class MobileOrderActionBase implements IMobileOrderAction {
    private static final Logger LOGGER = Logger.getLogger(MobileOrderActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    INavigationAction navigate;
    IScreenAction screen;
    String shortCode;

    /**
     * Constructs a new MobileOrderActionBase instance.
     *
     * @param prop   Properties containing configuration and locator values.
     * @param market
     */
    public MobileOrderActionBase(Properties prop, String market) {
        LOGGER.info("Initializing MobileOrderActionBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.navigate = NavigationActionFactory.getInstance(prop, market);
        this.screen = ScreenActionFactory.getInstance(prop, market);
    }

    public void verifyLoyaltyCodeScenarios() {
        String testShortCode = "1234";
        String shortCode = FOEMethodHelper.getLastShortCode();

        // Locators
        McdLocator enterMobileCodeBtn = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterMobileCode")));
        McdLocator mobileOrderInput = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox")));
        McdLocator refreshBtn = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshButtonLoyaltyMobileOrderScreen")));
        McdLocator clearBtn = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearInputButtonLoyaltyMobileOrderScreen")));

        // OPEN loyalty / mobile code screen
        ActionHelper.waitAndClick(enterMobileCodeBtn, "Click on Enter Mobile/Loyalty code button");
        ActionHelper.waitForSpecifiedVisibility(mobileOrderInput, "Mobile Code Input Field is visible", true, 0);

        // Refresh scenario
        LoggerHelper.info("Validating Refresh button functionality on Loyalty Mobile Order screen: Entering short code " + testShortCode + " and clicking refresh should keep the same mobile order displayed");
        enterNumberOnNumPad(testShortCode);
        ActionHelper.waitAndAssertInputValueEquals(mobileOrderInput, testShortCode, "Refresh scenario:Validate Recall Mobile Order Input Box value matches expected");
        ActionHelper.waitAndClick(refreshBtn, "Clicked refresh button on loyalty mobile order screen");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Validating refreshed mobile order code " + shortCode, true, 0
        );

        // Clear Input scenario
        LoggerHelper.info("Validating Clear Input button functionality on Loyalty Mobile Order screen: Entering short code " + testShortCode + " and clicking clear should keep the same mobile order displayed");
        enterNumberOnNumPad(testShortCode);
        ActionHelper.waitAndAssertInputValueEquals(mobileOrderInput, testShortCode, "Clear Input scenario:Validate Recall Mobile Order Input Box value matches expected text : " + testShortCode);
        ActionHelper.waitAndClick(clearBtn, "Clicked clear input button");

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Verify mobile order code " + shortCode + " remains after clearing input", true, 0);

        // Backspace scenario
        LoggerHelper.info("Validating Backspace button functionality on Loyalty Mobile Order screen: Entering short code " + testShortCode + " and clicking backspace should keep the same mobile order displayed");
        enterNumberOnNumPad(testShortCode);
        ActionHelper.waitAndAssertInputValueEquals(mobileOrderInput, testShortCode, "Backspace scenario:Validate Recall Mobile Order Input Box value matches expected text : " + testShortCode);
        McdLocator backspaceBtn = new McdLocator(page.getByLocator(
                commonUtils.replaceParamValues("sesameUX.numPadButtons", "Backspace")
        ));
        // Perform multiple backspaces (4 times)
        for (int i = 0; i < testShortCode.length(); i++) {
            ActionHelper.waitAndClick(backspaceBtn, "Clicked backspace button");
        }
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm mobile order code " + shortCode + " is still present after backspaces", true, 0);

        // Invalid code scenario
        LoggerHelper.info("Validating invalid code scenario on Loyalty Mobile Order screen: Entering invalid short code " + testShortCode + " should display error message and keep the same mobile order displayed");
        enterInvalidLoyaltyCode(testShortCode, true);
        ActionHelper.waitAndAssertInputValueEquals(mobileOrderInput, testShortCode, "Invalid code scenario:Validate Recall Mobile Order Input Box value matches expected text : " + testShortCode);
        validateInvalidLoyaltyCodeErrorMessage();
    }

    /**
     * Enters a number using the on-screen numpad by clicking each digit
     * sequentially. This method uses the mobile recall keyboard locator.
     *
     * @param number The number to be entered on the numpad as a String (e.g.,
     *               "123", "50.00")
     */
    public void enterNumberOnNumPad(String number) {
        for (int i = 0; i < number.length(); i++) {
            char digit = number.charAt(i);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileRecallNumPadButtons", String.valueOf(digit)))),
                    "Mobile Order Keyboard Number '" + digit + "'");
        }
    }

    public void validateInvalidLoyaltyCodeErrorMessage() {
        // TODO: Once pop up timing issue get resolved need to change implementation back to waitForSpecifiedVisibility
        ActionHelper.validateContinuouslyIfElementPresent(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loyaltyInvalidCodeMessage"))), "Invalid code message is displayed", 15000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Closed loyalty code window");
    }

    public void enterLoyaltyCodeFromTenderScreen(String shortCode) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))), "Confirm Mobile Code Input Field is present", true, 0);
        for (int i = 0; i < shortCode.length(); i++) {
            char digit = shortCode.charAt(i);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileRecallNumPadButtons", String.valueOf(digit)))), "Table Number '" + digit + "'");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))), "Enter button is visible on Loyalty code popup", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))), "Click on Enter Mobile/Loyalty code button", 0);
    }

    public void enterInvalidLoyaltyCode(String shortCode, boolean hitEnterButton) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))),
                "Confirm Mobile Code Input Field is present", true, 0);
        enterNumberOnNumPad(shortCode);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))),
                "Enter button is visible on Loyalty code popup", true, 0);
        if(hitEnterButton) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))),
                    "Click on Enter Mobile/Loyalty code button");
        }
    }

    public void validateLoyaltyMobileOrderModel(boolean validateBackSpaceButtonEnabled, boolean validateEnterButtonEnabled) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mcDonaldRewardsHeading"))), "Validate McDonald's Rewards heading displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mcDonaldRewardsSubHeading"))), "Validate Recall a mobile order or enter a loyalty code subheading displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))), "Validate Input Text field to enter loyalty code displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileRecallNumPadButtons", "1"))), "Validate On screen keyboard displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mobileRecallBackspaceBtn"))), "Validate backspace button displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))), "Validate enter button displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Validate Close(X) icon displayed", true, 0);

        if(validateBackSpaceButtonEnabled) {
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.mobileRecallBackspaceBtn"), "cursor", "pointer"), "Validate Backspace button enabled");
        } else {
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.mobileRecallBackspaceBtn"), "cursor", "auto"), "Validate Backspace button disabled");
        }

        if(validateEnterButtonEnabled) {
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"), "cursor", "pointer"), "Validate Enter Button enabled");
        } else {
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"), "cursor", "auto"), "Validate Enter Button disabled");
        }
    }

    public void injectMobileOrder(String orderType, String fileName) {
        try {
            if (orderType.toLowerCase().contains("store")) {
                FOEMethodHelper foeHelper = new FOEMethodHelper();
                foeHelper.storeOrderFromStaging(fileName);
            } else if (orderType.toLowerCase().contains("transfer")) {
                FOEMethodHelper foeHelper = new FOEMethodHelper();
                foeHelper.transferOrderFromStaging();
            } else {
                LoggerHelper.error("Invalid order type for injection: " + orderType);
            }
        } catch (Exception e) {
            LoggerHelper.error("Exception while executing injectMobileOrder : " + e.getMessage());
        }
    }

    public void enterMobileCodeAndSubmitOrder(String productNames, boolean validateOfferDetails) {

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterMobileCode"))), "Click on Enter Mobile/Loyalty code button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))),
                "Confirm Mobile Code Input Field is present", true, 0);

        shortCode = FOEMethodHelper.getLastShortCode();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm mobile order code " + shortCode + " is present in Mobile Orders Section", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Clicked on mobile order code " + shortCode);
        String customerName = "Test";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileOrderField", customerName))),
                "Confirm Mobile Order Customer Name is displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileOrderField", shortCode))),
                "Confirm 4 Digit Mobile Order Number is displayed", true, 0);
        String[] productList = productNames.split(",");
        for (String productName : productList) {
            String trimmedProductName = productName.trim();
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileOrderField", trimmedProductName))),
                    "Confirm Product Name '" + trimmedProductName + "' is displayed", true, 0);
        }
        if (validateOfferDetails) {
            if (new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileOrderField", "Offer Applied"))).isVisible()) {
                LoggerHelper.info("Offer Applied Message is displayed");
                String offerDetails = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mobileOrderOfferDetails"))), "Offer Details");
                LoggerHelper.info("Offer Details displayed " + offerDetails);
            } else {
                LoggerHelper.error("Offer Applied Message is not displayed");
            }
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))),
                "Confirm Mobile Order Button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))),
                "Clicked on Confirm Mobile Order Button");
    }

    public void submitMobileOrderAndValidate() {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm mobile order code " + shortCode + " is present in Confirm Order Section", true, 0);
        String customerName = "Test T.";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileCustomerName", customerName))),
                "Confirm Mobile Order Customer Name is displayed on Confirm Order Screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.taxAmountMobileOrder"))),
                "Confirm Tax Amount is displayed on Confirm Order Screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalAmountMobileOrder"))),
                "Confirm Total Amount is displayed on Confirm Order Screen", true, 0);

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.submitMobileOrderButton"))),
                "Confirm Submit Order Button is visible", true, 0);
//        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))), "Clicked on Submit Order Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.submitMobileOrderButton"))), "Clicked on Submit Order Button");
        commonUtils.waitForMilliseconds(2000);
        navigate.closeCashDrawer();

    }


    public void finalizeMobileOrderPaymentDT() {
        commonUtils.waitForMilliseconds(1000);
        if (page.getByLocator(prop.getProperty("sesameUX.ExactCash")).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
            navigate.closeCashDrawer();
        } else {
            LoggerHelper.info("Exact Cash button is not visible, proceeding without clicking it");
        }
        screen.extractRecallOrderInfo();
        // Verify Order Number, Item, Tax, Total on Finalize Order Screen
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
                "Confirm Finalize Order Button is present", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Click on Finalize Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderNumber"))),
                "Confirm Finalize Order Number is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderItemPrice"))),
                "Confirm Finalize Order Item Price is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderTax"))),
                "Confirm Finalize Order Tax is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderTotal"))),
                "Confirm Finalize Order Total is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderStatus"))),
                "Confirm Finalize Order Status is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderPaymentMethod"))),
                "Confirm Payment Method is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderCancelButton"))),
                "Confirm Finalize Order Cancel Button is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton"))),
                "Confirm Finalize Order Button is present", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton"))), "Clicked on Finalize Order button");
        if (page.getByLocator(prop.getProperty("sesameUX.ExactCash")).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
            navigate.closeCashDrawer();
        } else {
            LoggerHelper.info("Exact Cash button is not visible, proceeding without clicking it");
        }
    }

    public void clickOnMyMAndSubmitOrder(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.myMButton"))), "Click on My M button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mobileOrderList"))),
                "Verify mobile order list is displayed in left column", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshIconMobileOrder"))),
                "Refresh Icon is visible on the Mobile order screen", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshIconMobileOrder"))), "Clicked on refresh icon on the Mobile order recall screen");

        shortCode = FOEMethodHelper.getLastShortCode();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm mobile order code " + shortCode + " is present in Mobile Orders Section", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Clicked on mobile order code " + shortCode);
        String customerName = "Test";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileOrderField", customerName))),
                "Confirm Mobile Order Customer Name is displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileOrderField", shortCode))),
                "Confirm 4 Digit Mobile Order Number is displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileOrderField", productName))),
                "Confirm Product Name is displayed", true, 0);

        //  Verify back button returns to default state
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mobileOrderBackButton"))),
                "Click Back button to return to default modal state");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mcDonaldRewardsHeading"))),
                "Verify default modal keyboard view displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Clicked on mobile order code " + shortCode);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))),
                "Confirm Mobile Order Button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))),
                "Clicked on Confirm Mobile Order Button");
    }

    public void clickEnterMobileLoyaltyCodeButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterMobileCode"))), "Click on Enter Mobile/Loyalty code button");
    }

    public void validateRecalledMobileOrder() {
        shortCode = FOEMethodHelper.getLastShortCode();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noMobileOrdersFound"))),
                "No Mobile orders found on the screen", true, 0);
    }

    public void closeLoyaltyCodePopup() {
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.closeLoyaltyCodeWindow", "Close Loyalty code window"))),
                "Closed Loyalty code window");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterLoyaltyCode"))),
                "Loyalty code window closed successfully", true, 0);
    }

    public void validateMobileOrderSubmittedMsg() {
        // TODO: Remove this wait. The "Order Submitted" message takes time to appear after submitting the order.
        commonUtils.waitForMilliseconds(3000); // wait for order submitted message to appear
        if (page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).isVisible()) {
            LoggerHelper.info((page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).textContent().trim())
                    + " is correctly displayed as the submitted order status on the screen after submitting the order");
        } else {
            LoggerHelper.error("Submitted order status is not visible on the screen after submitting the order");
        }
    }

    public void validateCancelOrderOnRecallOrderPage() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
                "Confirm Finalize Order Button is present", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Click on Finalize Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderPopup"))),
                "Finalize order popup is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cancelPaymentButton"))), "Click on Cancel Button on finalize order popup");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallText"))),
                "Order Recall screen is displayed", true, 0);
    }

    public void validateByClickingOnXButtonOnRecallOrderPage() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
                "Confirm Finalize Order Button is present", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Click on Finalize Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderPopup"))),
                "Finalize order popup is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderClose"))), "Click on 'X' Button on finalize order popup");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallText"))),
                "Order Recall screen is displayed", true, 0);
    }

    public void clickEnterMobileOrLoyaltyCodeButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterLoyaltyCode"))),
                "Clicked on Enter Mobile/Loyalty Code button on customization screen");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.laneSelectionPopup"))),
                "Lane Selection Pop-up is displayed", true, 0);
    }

    public void validateDTOrderNotRoutedToFC() {

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterMobileCode"))), "Click on Enter Mobile/Loyalty code button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))),
                "Confirm Mobile Code Input Field is present", true, 0);

        shortCode = FOEMethodHelper.getLastShortCode();
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm DT mobile order is not showing on FC", false, 0);
    }

    public void validateRefreshIconOnMobileOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterMobileCode"))), "Click on Enter Mobile/Loyalty code button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))),
                "Confirm Mobile Code Input Field is present", true, 0);
        shortCode = FOEMethodHelper.getLastShortCode();
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm mobile order code " + shortCode + " is present in Mobile Orders Section", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshIconMobileOrder"))),
                "Refresh Icon is visible on the Mobile order screen", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshIconMobileOrder"))), "Clicked on refresh icon on the Mobile order recall screen");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Closed loyalty code window");
    }

    public void validateZeroPriceOfferApplied(String OfferName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.offerApplied", OfferName))), "Validate SalesPanel with Offer details", true, 0);
    }

    public void verifyPreviousOrderDisplayOnMobileOrderScreen() {
        //Click on Enter Mobile/Loyalty code
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterMobileCode"))), "Click on Enter Mobile/Loyalty code button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))),
                "Confirm Mobile Code Input Field is present", true, 0);
        // get Short code and Click on the mobile order in recall order screen
        shortCode = FOEMethodHelper.getLastShortCode();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm mobile order code " + shortCode + " is present in Mobile Orders Section", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Clicked on mobile order code " + shortCode);
        // Validate Previous order section is displayed with correct details
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mobileOrderPreviousOrderSection"))),
                "Previous Order Section is visible for mobile orders", false, 2000);

        // Click on Continue to Payment and validate order submitted successfully
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))),
                "Confirm Order Button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))), "Clicked on Confirm Order Button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))),
                "Confirm Order Button is visible", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))), "Clicked on Submit Order Button");
    }

    /* Clicks on the MyM button on the sales panel to initiate the MyM Mobile Order Recall and Code Entry process.
     * It waits for the MyM button to be visible, clicks on it, and logs the action.
     */
    public void clickMyMMenuButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                "MyM button is visible on sales panel", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                "Clicked on MyM button on sales panel");
    }

    public void validateEnterMobileCodeWhenNoActiveOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "Select Lane’ appears only when there is no active order, so ‘Enter Mobile’ button is also visible.", true, 0);
    }

    public void clickOnLoyaltyMobileOrderOverlay() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loyaltyMobileOrderOverlay"))), "Clicked on Loyalty Mobile Order Overlay");
    }

    public void clickOnMobileCodeOnLoyaltyModel() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))), "Confirm Mobile Code Input Field is present", true, 0);
        shortCode = FOEMethodHelper.getLastShortCode();
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm mobile order code " + shortCode + " is present in Mobile Orders Section", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Clicked on mobile order code " + shortCode);
    }

    public void validateRewardBadgeOfferIconOnMobileOrderRecall(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rewardTag"))), "Confirm reward tag is displaying on mobile recall screen", true, 0);
    }

    public void validateOrderCompletedMessage() {
        ActionHelper.validateContinuouslyIfElementPresent(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderCompletedMsg"))), "Validate Order # Completed message should be displayed", 5000);
    }

}

