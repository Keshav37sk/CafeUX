package sesame_library.NavigationAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.INavigationAction;
import helperMethods.interfaces.IOrderAction;
import helperMethods.interfaces.IScreenAction;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import mcd.core.loggers.LogManager;
import org.json.JSONObject;
import org.testng.log4testng.Logger;
import posOperations.PosConstants;
import sesame_library.OrderAction.OrderActionFactory;
import sesame_library.PromotionAction.PromotionActionFactory;
import sesame_library.ScreenAction.ScreenActionFactory;


import java.util.List;
import java.util.Properties;

import static org.testng.Assert.assertEquals;

/**
 * Base class for POS Navigation operations.
 * Handles navigation between different POS screens and common interaction patterns.
 */
public class NavigationActionBase implements INavigationAction {
    private static final Logger LOGGER = Logger.getLogger(NavigationActionBase.class);
    private final CommonUtils commonUtils;
    protected McdPage page;
    protected Properties prop;
    protected String nodeName = "";
    protected String baseURL = "";
    private final String market;
    IOrderAction order;
    IScreenAction screen;

    /**
     * Constructs a new NavigationActionBase instance.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public NavigationActionBase(Properties prop, String market) {
        LOGGER.info("Initializing NavigationAction");
        this.prop = prop;
        this.market = market;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Lazily resolves OrderAction to avoid constructor recursion with OrderActionBase.
     */
    protected IOrderAction getOrderAction() {
        if (order == null) {
            order = OrderActionFactory.getInstance(prop, market);
        }
        return order;
    }

    /**
     * Lazily resolves ScreenAction to avoid constructor recursion with ScreenActionBase.
     */
    protected IScreenAction getScreenAction() {
        if (screen == null) {
            screen = ScreenActionFactory.getInstance(prop, market);
        }
        return screen;
    }



    /**
     * Launches the URL based on the provided node type. Supports FC (Front
     * Counter), OT (Order Taker), CS (Customer Service), and other node types.
     *
     * @param node The node type (FC, OT, CS, MFY1, MFY2, DTP, DTR, FCX, DLV, DLVP, DLVR, ORB)
     */
    public void launchURL(String node) {
        int timeOuts = 60 * 4 * 1000;
        LoggerHelper.info("NodeName is ---" + node);
        String targetNode = node == null ? "" : node.trim();
        nodeName = switch (targetNode.toUpperCase()) {
            case "FC" -> "pos.fcIP";
            case "OT" -> "pos.otIP";
            case "CS" -> "pos.csIP";
            case "MFY1" -> "kvs1";
            case "MFY2" -> "kvs2";
            case "DTP" -> "DTP";
            case "DTR" -> "DTR";
            case "FCX" -> "kvs.fcxIP";
            case "DLV" -> "pos.dlvIP";
            case "DLVP" -> "DLVP";
            case "DLVR" -> "DLVR";
            case "ORB" -> "kvs.orbIP";
            default -> "";
        };
        this.baseURL = prop.getProperty(nodeName);
        LOGGER.info("Launching URL for node: " + node + " at " + baseURL);
        page.navigate(baseURL);
        if (baseURL.contains("POS")) {
            Locator mcdSymbol = page.getByLocator(prop.getProperty("pos.loaderSymbol"));
            mcdSymbol.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(timeOuts));
        }
        if ("fc".equalsIgnoreCase(targetNode) || "ot".equalsIgnoreCase(targetNode) || "cs".equalsIgnoreCase(targetNode)) {
            LOGGER.info("If the cash drawer is open, the user needs to close it");
        }

    }
    public void closeCashDrawer() {
        closeCashDrawer("");
        LoggerHelper.info("Node value is empty or null, skipping cash drawer close operation.");
    }

    /**
     * @Parameter closeCashDrawer for FC,OT and CS Nodes
     **/
    public void closeCashDrawer(String node) {
        if(node.trim().isEmpty()){
            nodeName = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.nodeName"))), "Node name locator");
            nodeName = nodeName.toLowerCase();
            LoggerHelper.info("Node value is null or empty we are taking node name from screen  : " + nodeName);
        }else{
            nodeName = node;
            LoggerHelper.info("Node value is not empty or null  : " + nodeName);
        }
        PosConstants constantsFC = new PosConstants(prop.getProperty("pos1.node"), prop.getProperty("pos1.baseUrl"));
        Response CashDrawerState = null;

        for (int i = 1; i <= 3; i++) {
            if (nodeName.contains("fc")) {
                CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsFC.getCashdrawerClosePayload())
                        .post(constantsFC.getCashdrawerCloseUrl());
            } else if (nodeName.contains("ot")) {
                PosConstants constantsOT = new PosConstants(prop.getProperty("pos2.node"), prop.getProperty("pos2.baseUrl"));
                CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsOT.getCashdrawerClosePayload())
                        .post(constantsOT.getCashdrawerCloseUrl());
            } else if (nodeName.contains("cs")) {
                PosConstants constantsCS = new PosConstants(prop.getProperty("pos3.node"), prop.getProperty("pos3.baseUrl"));
                CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsCS.getCashdrawerClosePayload())
                        .post(constantsCS.getCashdrawerCloseUrl());
            } else if (nodeName.contains("dlv")) {
                PosConstants constantsDLV = new PosConstants(prop.getProperty("pos4.node"), prop.getProperty("pos4.baseUrl"));
                CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsDLV.getCashdrawerClosePayload())
                        .post(constantsDLV.getCashdrawerCloseUrl());
            }
            JSONObject jn = new JSONObject(CashDrawerState.getBody().print());
            if (jn.get("state").equals("opened")) {
                break;
            } else {
                try {
                    Thread.sleep(2000);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
        JSONObject jn = new JSONObject(CashDrawerState.getBody().print());
        if (!jn.get("state").equals("opened")) {
            LogManager.logDebug(NavigationActionBase.class.getName(), " cashdrawer not open" + jn.get("state"));
        }

        if (nodeName.contains("fc")) {
            LogManager.logDebug(NavigationActionBase.class.getName(), "FC cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsFC.getCashdrawerClosePayload())
                    .post(constantsFC.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("ot")) {
            PosConstants constantsOT = new PosConstants(prop.getProperty("pos2.node"), prop.getProperty("pos2.baseUrl"));
            LogManager.logDebug(NavigationActionBase.class.getName(), "OT cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsOT.getCashdrawerClosePayload())
                    .post(constantsOT.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("cs")) {
            PosConstants constantsCS = new PosConstants(prop.getProperty("pos3.node"), prop.getProperty("pos3.baseUrl"));
            LogManager.logDebug(NavigationActionBase.class.getName(), "CS cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsCS.getCashdrawerClosePayload())
                    .post(constantsCS.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("dlv")) {
            PosConstants constantsDLV = new PosConstants(prop.getProperty("pos4.node"), prop.getProperty("pos4.baseUrl"));
            LogManager.logDebug(NavigationActionBase.class.getName(), "DLV cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsDLV.getCashdrawerClosePayload())
                    .post(constantsDLV.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        }
    }

    /**
     * Selects a lane on the Order Taking screen.
     *
     * @param laneInfo Lane identifier ("Lane 1" or "Lane 2")
     */
    public void selectLane(String laneInfo) {
        validateLaneVisibilityOnOrderTakingScreen();
        if (laneInfo.equalsIgnoreCase("Lane 1")) {
            commonUtils.waitForMilliseconds(2000);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))),
                    "Clicked on lane 1");
        } else {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane2"))),
                    "Clicked on lane 2");
        }
        validateSelectLaneButtonIsNotVisible();
    }

    /**
     * Helper method to validate that the selected lane status is visible on the sales panel header.
     * Waits for the lane status element to be visible as confirmation of successful lane selection.
     *
     * @param laneInfo The lane information to validate in the header (e.g., "Lane 1" or "Lane 2")
     */
    public void validateSelectLaneStatusIsVisible(String laneInfo) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.salesPanelHeaderLaneSelectionText", laneInfo))),
                "Confirm " + laneInfo + " is displayed in sales panel header", true, 1000);
        LoggerHelper.pass("✓ " + laneInfo + " is displayed in sales panel header, lane selection successful");
    }

    /**
     * Navigates to Order Recall screen.
     */
    public void navigateToOrderRecall() {
        clickOnSideNavMenu();
        clickOnOrderRecallButton();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.orderRecall"))),
                "Confirm navigated to Order Recall screen", true, 2000);
    }

    /**
     * Navigates to Order Taking screen from FC (Front Counter).
     */
    public void navigateToOrderTakingFC() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        closeCashDrawer();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))),
                "Confirm navigated to FC sales panel screen once order is completed in Order Taking screen", true, 0);
    }

    /**
     * BBI-T9 Navigate to Order Taking screen from DT (Drive Thru).
     */
    public void navigateToOrderTakingDT() {
        clickOnSideNavMenu();
        clickOnOrderTakingButton();
        validateLaneVisibilityOnOrderTakingScreen();
    }

    /**
     * Navigates to the Page Preferences menu from the side navigation
     * and validates that the Page Preferences screen is displayed.
     */
    public void navigateToPagePreferences() {
        clickOnSideNavMenu();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Confirm Page Preferences is present", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Clicked on Page Preferences button");
    }

    /**
     * Navigates to Order Recall screen and validates the expected message.
     *
     * @param expectedMessage The expected message to validate on Order Recall screen
     */
    public void navigateToOrderRecallAndValidateMessage(String expectedMessage) {
        clickOnSideNavMenu();
        clickOnOrderRecallButton();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.OrderRecallExistingOrderMessage"))),
                "Order Recall Existing Message is displayed", true, 0);
        String actualErrorMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.OrderRecallExistingOrderMessage"))),
                "Order Recall existing order message");
        commonUtils.strAssertEquals(actualErrorMessage, expectedMessage, "Validate existing order message on Order Recall screen");
        validateSalesPanelOrderStatusVisibility();
    }

    /**
     * Navigates back to the order editing screen.
     */
    public void navigateBackToOrderEditing() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backButton"))),
                "Clicked back button to return to order editing");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.currentItemDisplayPanel"))),
                "Order editing screen is visible", true, 0);
    }

    /**
     * Helper method to click on side navigation menu button.
     * Reduces code duplication across navigation methods.
     */
    private void clickOnSideNavMenu() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))),
                "Clicked on side nav menu");
    }

    /**
     * Helper method to click on order recall button.
     * Reduces code duplication in navigation methods.
     */
    private void clickOnOrderRecallButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallButton"))),
                "Clicked on order recall button");
    }

    /**
     * Helper method to click on order taking button.
     * Reduces code duplication in navigation methods.
     */
    private void clickOnOrderTakingButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))),
                "Clicked on order taking button");
    }

    /**
     * Helper method to validate Lane visibility on Order Taking screen.
     * Waits for nodeFCX selector to be visible as confirmation of Order Taking screen.
     */
    public void validateLaneVisibilityOnOrderTakingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))),
                "As Lane selection button is Visible, Confirmed navigated to Order Taking screen", true, 0);
    }

    /**
     * Helper method to validate Lane visibility on Order Taking screen.
     * Waits for takeout selector to be visible as confirmation of Order Taking screen.
     */
    private void validateTakeOutButtonVisibilityOnOrderTakingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))),
                "Confirm navigated to FC sales panel screen as Takeout Button is Visible , once order is completed in Order Taking screen", true, 0);
    }

    /**
     * Helper method to validate that the Select Lane button is not visible.
     * Used after selecting a lane to confirm that the button is no longer displayed.
     */
    private void validateSelectLaneButtonIsNotVisible() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))),
                "Confirm Select Lane is not visible", false, 2000);
    }

    /**
     * Helper method to validate Sales Panel Order Status visibility.
     * Waits for the order status element in the sales panel to be visible as confirmation that the sales panel is displayed.
     */
    private void validateSalesPanelOrderStatusVisibility() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.salesPanelOrderStatus"))),
                "Validate Sales panel is displayed", true, 0);
    }

    public void validateLaneSelectionPopUp() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.laneSelectionPopup"))),
                " ✓ Confirm Drive Thru Lane Selection Pop-up and message are  displayed", true, 1000);
    }

    public void selectLaneFromPopUpWindow(String laneNumber) {
        commonUtils.waitForMilliseconds(1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.laneNumberOption", laneNumber))),
                "Clicked on laneNumber : " + laneNumber);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmLaneSelectionButton"))),
                "Clicked on confirm lane selection button", 0);
//        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
//                "Confirm Submit Order button is present", true, 1000);
    }

    public void clickBackArrowButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backButton"))), "Back Arrow Button clicked");
    }

    public void clickCloseLaneSelectionPopUpButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLaneSelectionPopUpBtn"))), "Validate lane selection popup close button Displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLaneSelectionPopUpBtn"))), "Clicked on close lane selection popup");
    }

    public void pagePreferenceValidation() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Confirm side nav menu button",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Confirm pagePreferences button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))), "Clicked on pagePreference button");
    }

    public void navigateToDTOrderTakingFromPagePreference() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backNavPagePreferences"))), "Clicked on Back Page Preferences button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm navigated to Order Taking screen", true, 0);
    }

    public void mainMenuBackButtonFunctionality() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))),
                "Quantity selector is visible", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))), "Clicked on quantity selector");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on Main menu button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Side Navigation panel visible after clicking main menu button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on Order Taking button on side navigation panel");
    }

    /**
     * Handles manager authentication by entering the manager number and password.
     * Depending on the validity of the credentials, it interacts with the appropriate numpad buttons and confirms the authentication.
     *
     * @param UserNameMessage      the message prompting for the manager number
     * @param passwordMessage      the message prompting for the manager password
     * @param withValidCredentials a boolean indicating whether to use valid credentials or not
     */
    public void managerAuthentication(String UserNameMessage, String passwordMessage, boolean withValidCredentials) {
        String numpadButton = withValidCredentials
                ? prop.getProperty("sesameUX.managerAuthNumpad3")
                : prop.getProperty("sesameUX.managerAuthNumpad1"); // or any invalid number
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", UserNameMessage))),
                "Manager Number Authorize message", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(numpadButton)),
                "Clicked on Numpad button " + (withValidCredentials ? "3 (valid)" : "1 (invalid)"));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Clicked on Numpad button Enter");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", passwordMessage))),
                "Manager Password Authorize message", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(numpadButton)),
                "Clicked on Numpad button " + (withValidCredentials ? "3 (valid)" : "1 (invalid)"));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Clicked on Numpad button Enter");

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
     * Handles manager authentication based on the specified functionality.
     * Depending on the functionality, it retrieves the appropriate messages and prompts for manager credentials.
     *
     * @param functionality a string indicating the type of manager authentication to perform
     */
    public void callManagerAuthentication(String functionality) {
        switch (functionality) {
            case "basicAuthentication":
                managerAuthentication("Please enter Manager Number to authorize this operation.", "Please enter Manager Password to authorize this operation.", true);
                break;
            case "authenticationHALOHILO":
                commonUtils.waitForMilliseconds(1000);
                String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mngIdMsg"))), "Manager Authentication Message");

                managerAuthentication(message, "Please enter Manager Password to authorize this operation.", true);
                break;
            case "authenticationPromoItem":
                commonUtils.waitForMilliseconds(1000);
                String promoMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthTitle"))), "Manager Authentication Message");
                managerAuthentication(promoMessage, "Please enter Manager Password to authorize this operation.", true);
                //click on ok button on promo item manager auth popup
                //ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okayButton"))), "Clicked on OK button on Promo Item Manager Authentication popup");
                break;
            case "authenticationPromoOrder":
                commonUtils.waitForMilliseconds(1000);
                String promoAuthMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthTitle"))), "Manager Authentication Message");
                managerAuthentication(promoAuthMessage, "Please enter Manager Password to authorize this operation.", true);
                break;
            case "authenticateInvalidCredentials":
                managerAuthentication("Please enter Manager Number to authorize this operation.", "Please enter Manager Password to authorize this operation.", false);
                break;
            default:
                throw new IllegalArgumentException("Invalid functionality: " + functionality);
        }

        closeCashDrawer();
    }

    /**
     * Enters a number using the on-screen numpad by clicking each digit
     * sequentially. Each digit is clicked with a 3-second delay between clicks.
     *
     * @param number The number to be entered on the numpad as a String (e.g.,
     *               "123", "50.00")
     */
    public void enterNumberOnNumPad(String number) {
        for (int i = 0; i < number.length(); i++) {
            char digit = number.charAt(i);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.numPadButtons", String.valueOf(digit)))),
                    "Table Number '" + digit + "'");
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

    public void validateRemoveItemWithManagerAuth() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Clicked on remove item button");
        String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.reductionLimitReachedAlert"))), "Reduction limit reached alert message");
        String expectedMessage = "This sale has reached 3 reductions, the limit is 3. Enter Manager Number to authorize this operation";
        if (message != null) {
            CommonUtils.strAssertEquals(message, expectedMessage, "Validated reduction limit reached alert message");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.reductionLimitReachedAlertPopup"))),
                "Item is voided after entering ManagerAuth ", true, 0);
        callManagerAuthentication("authenticationHALOHILO");
    }

    public void clickOnTakeoutResetButtonAndValidateFulfilmentChannelDeselected() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOutButtonResetIcon"))), "Clicked takeout reset button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatIn"))),
                "Validate Eat-In displayed and take out deselected", true, 0);
    }

    // Click on Previous order
    public void clickOnPreviousOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))),
                "Previous Order Section is visible", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))), "Clicked on previous order section");
    }

    public void LoyaltyCode() {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.enterLoyaltyCode", "Enter mobile or Loyalty code button"))),
                "Clicked on Enter mobile or Loyalty code button", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loyaltyCodePopup"))),
                "Loyalty code text box displayed", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.closeLoyaltyCodeWindow", "Close Loyalty code window"))),
                "Closed Loyalty code window", 0);
    }

    /* Validates the functionality of the MyM Mobile Order Recall and Code Entry screen when accessed from the sales panel.
     * It selects a lane number, confirms the selection, verifies that the MyM Mobile Order Recall and Code Entry screen is displayed, and then closes the screen to return to the sales panel.
     */
    public void validateMyMButtonMobileOrderFunctionality(String laneNumber) {
        validateLaneSelectionPopUp();
        // Click on lane selection dropdown
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.laneNumberOption", laneNumber))),
                "Clicked on laneNumber : " + laneNumber);
        // Confirm lane selection
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmLaneSelectionButton"))),
                "Clicked on Confirm button for lane selection", 0);
        // Verify that the MyM Mobile Order Recall and Code Entry screen is displayed
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mobileOrderScreen"))), "MyM Mobile Order Recall and Code Entry screen is displayed on Sales panel", true, 0);
        // Close the MyM Mobile Order Recall and Code Entry screen
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Clicked on Close button on MyM Mobile Order Recall and Code Entry screen to navigate back to sales panel");
        // Verify that we are back on the sales panel
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.DTSalesPanelHeaderDTText"))), "Sales panel is displayed after closing MyM Mobile Order Recall and Code Entry screen", true, 0);
    }

    public void clickOnMyMButtonAndRefreshButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Validate myM button displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Clicked on myM button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshIconMobileOrder"))), "Validate Refresh Button on McDonald's Rewards model", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshIconMobileOrder"))), "Clicked Refresh Button on McDonald's Rewards model");
    }

    public void validateLaneNotSelected() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "'Select Lane' text is visible. So No Lane is selected", true, 0);
    }

    public void cleanUp(String node) {
        LoggerHelper.info("Clearing orders from " + node);

        if (node.equalsIgnoreCase("OT")) {
            launchURL(node);

            if (page.getByLocator(prop.getProperty("sesameUX.lane1NotSelected")).isVisible()) {
                ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Clicked on lane 1", 3000);
            }

            if(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText")).isVisible()){
                getOrderAction().selectSubProductORChoices();
            }

            if (page.getByText("Confirm Order").isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
            }
            commonUtils.waitForMilliseconds(3000);
            if (page.getByText("Submit Order").isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
            }

            if (page.getByText("Submit Multi-Order").isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
            }

            if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pendingOrderNumber"))).isVisible()){
                getScreenAction().clickOrderHeaderMenuButton();
                getOrderAction().clickOnVoidOrder();
            }
            // Check if it's in the product selection stage

            //MobileOrders
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                    "MyM button is visible on sales panel", true, 0);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                    "Clicked on MyM button on sales panel");
            if (page.getByLocator(prop.getProperty("sesameUX.noMobileOrdersFound")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Close Loyalty PopupScreen");
            } else {
                List<Locator> allMobileOrderLocators = page.getByLocator(prop.getProperty("sesameUX.mobileOrderList")).all();
                LoggerHelper.info("Locator Size : " + allMobileOrderLocators.size());

                while (allMobileOrderLocators.size() > 0) {
                    ActionHelper.waitAndClick(new McdLocator(allMobileOrderLocators.get(0)), "Clearing Mobile Orders");
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))), "Clicked on Confirm Mobile Order Button");
                    commonUtils.waitForMilliseconds(3000);
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))), "Clicked on Submit Order Button");
                    selectLane("Lane 1");
                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                            "MyM button is visible on sales panel", true, 0);
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                            "Clicked on MyM button on sales panel");
                    allMobileOrderLocators = page.getByLocator(prop.getProperty("sesameUX.mobileOrderList")).all();
                }

            }
            launchURL("CS");
            // multipleFinalizeOrder();
            commonUtils.waitForMilliseconds(5000);
            int attempts = 0;
            final int maxAttempts = 30; // safety guard against unstable UI loops

            while (attempts++ < maxAttempts) {
                List<Locator> allLocators = page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all();
                if (allLocators.isEmpty()) {
                    LoggerHelper.info("No orders found in recall Screen");
                    break;
                }

                LoggerHelper.info("Locator Size : " + allLocators.size());
                ActionHelper.waitAndClick(new McdLocator(allLocators.get(0)), "Clearing orders in DT Recall menu");
                commonUtils.waitForMilliseconds(3000);

                if (page.getByLocator(prop.getProperty("sesameUX.ExactCash")).isVisible()) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
                    closeCashDrawer();
                }
                if (page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton")).isVisible()) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton"))), "Clicked on Finalize Order button");
                    closeCashDrawer();
                }
                if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrder"))).isVisible()) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrder"))), "Clicked on Edit button");
                    getScreenAction().clickOrderHeaderMenuButton();
                    getOrderAction().clickOnVoidOrder();
                    commonUtils.waitForMilliseconds(3000);
                }

                if (page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).isVisible()) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Clicked on Continue to payment button");
                    commonUtils.waitForMilliseconds(3000);
                    if (page.getByLocator(prop.getProperty("sesameUX.ExactCash")).isVisible()) {
                        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
                        closeCashDrawer();
                    } else {
                        LoggerHelper.info("Continue to payment button is visible but Exact Cash button is not visible. Retrying with fresh locators.");
                    }
                }
            }

            if (attempts > maxAttempts) {
                LoggerHelper.info("Reached max cleanup attempts in CS recall screen. Exiting to avoid infinite retry.");
            }

            if (page.getByLocator(prop.getProperty("sesameUX.ExactCash")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
                closeCashDrawer();
            }
        }
        // Clearing order from FC
        if (node.equalsIgnoreCase("FC")) {
            // TODO: Need to add condition to check tender in URL.
            // Do exact cash if order is pending on tender screen.
            if (page.getByLocator(prop.getProperty("sesameUX.cashierButton")).isVisible() && !page.getByLocator(prop.getProperty("sesameUX.tenderStatus")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
            }

            commonUtils.waitForMilliseconds(5000); // Launch URL taking time to load the page
            // to check if TakeOut/EatIn is not selected
            if (page.getByLocator(prop.getProperty("sesameUX.salesPanelOrderStatus")).isVisible()) {
                if (page.getByLocator(prop.getProperty("sesameUX.selectChannelButton")).isVisible()) {
                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab", 3000);
                    //ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Continue to payment button is visible ", true, 5000);
                }
                commonUtils.waitForMilliseconds(2000);
                if (page.getByLocator(prop.getProperty("sesameUX.EatInButton")).isVisible()) {
//                    resetFulfilmentChannelIfSelectedAny();
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatInButton"))), "Clicked on Eat In Reset button");
                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab", 3000);
                    //ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Continue to payment button is visible ", true, 5000);
                }
                // if continue to payment button is visible click on it
                if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), 2000)) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Continue to Payment");
                }
                // Tendering the order with exact cash and clicking on Back button since after
                // disabling Cash drawer, the page is not returning back to Order Taking screen
                if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), 5000)) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
                    closeCashDrawer();
                    navigateToOrderTakingFC();
                }

                if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pendingOrderNumber"))).isVisible()){
                  getScreenAction().clickOrderHeaderMenuButton();
                  getOrderAction().clickOnVoidOrder();
                }
            } else {
                LoggerHelper.info("No existing orders found on " + node);
            }
            closeCashDrawer();
        }
    }
}

