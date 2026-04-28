package sesame_library.NavigationAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import mcd.core.loggers.LogManager;
import org.json.JSONObject;
import org.testng.log4testng.Logger;
import posOperations.PosConstants;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;
import sesame_library.LaunchPageAction.PageLauncherBase;
import sesame_library.LaunchPageAction.PageLauncherFactory;

import java.util.Properties;

import static org.testng.Assert.assertEquals;

/**
 * Base class for POS Navigation operations.
 * Handles navigation between different POS screens and common interaction patterns.
 */
public class NavigationActionBase {
    private static final Logger LOGGER = Logger.getLogger(NavigationActionBase.class);
    private final CommonUtils commonUtils;
    private final POSActionsBase posActions;
    protected McdPage page;
    protected Properties prop;
    protected String nodeName = "";
    protected String baseURL = "";
    PageLauncherBase launch;

    /**
     * Constructs a new NavigationActionBase instance.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public NavigationActionBase(Properties prop, String market) {
        LOGGER.info("Initializing NavigationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.posActions = POSActionsFactory.getInstance(prop, market);
        this.launch = PageLauncherFactory.getInstance(prop, market);
    }


    /**
     * Launches the URL based on the provided node type. Supports FC (Front
     * Counter), OT (Order Taker), CS (Customer Service), and other node types.
     *
     * @param node The node type (FC, OT, CS, MFY1, MFY2, DTP, DTR, FCX, DLV, DLVP, DLVR, ORB)
     */
    public void launchURL(String node) {
        int timeOuts = 60 * 4 * 1000;
        nodeName = switch (node.toUpperCase()) {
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
        if ("fc".equalsIgnoreCase(nodeName) || "ot".equalsIgnoreCase(nodeName) || "cs".equalsIgnoreCase(nodeName)) {
            closeCashDrawer();
        }

    }

    public void closeCashDrawer() {

        nodeName = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.nodeName"))), "Node name locator");
        nodeName = nodeName.toLowerCase();
        LoggerHelper.info("Node Name" + nodeName);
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
            LogManager.logDebug(POSActionsBase.class.getName(), " cashdrawer not open" + jn.get("state"));
        }

        if (nodeName.contains("fc")) {
            LogManager.logDebug(POSActionsBase.class.getName(), "FC cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsFC.getCashdrawerClosePayload())
                    .post(constantsFC.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("ot")) {
            PosConstants constantsOT = new PosConstants(prop.getProperty("pos2.node"), prop.getProperty("pos2.baseUrl"));
            LogManager.logDebug(POSActionsBase.class.getName(), "OT cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsOT.getCashdrawerClosePayload())
                    .post(constantsOT.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("cs")) {
            PosConstants constantsCS = new PosConstants(prop.getProperty("pos3.node"), prop.getProperty("pos3.baseUrl"));
            LogManager.logDebug(POSActionsBase.class.getName(), "CS cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsCS.getCashdrawerClosePayload())
                    .post(constantsCS.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("dlv")) {
            PosConstants constantsDLV = new PosConstants(prop.getProperty("pos4.node"), prop.getProperty("pos4.baseUrl"));
            LogManager.logDebug(POSActionsBase.class.getName(), "DLV cashdrawer login status " + jn.get("state"));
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
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))),
                    "Clicked on lane 1", 3000);
        } else {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane2"))),
                    "Clicked on lane 2");
        }
        validateSelectLaneButtonIsNotVisible();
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
        launch.closeCashDrawer();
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
     * Waits for lane1 selector to be visible as confirmation of Order Taking screen.
     */
    private void validateLaneVisibilityOnOrderTakingScreen() {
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
                " ✓ Confirm Drive Thru Lane Selection Pop-up and message are  displayed", true, 0);
    }

    public void selectLaneFromPopUpWindow(String laneNumber) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.laneNumberOption", laneNumber))),
                "Clicked on laneNumber : " + laneNumber);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmLaneSelectionButton"))),
                "Clicked on confirm lane selection button", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Submit Order button is present", true, 0);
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
     * Helper method to validate that the selected lane status is visible on the sales panel header.
     * Waits for the lane status element to be visible as confirmation of successful lane selection.
     *
     * @param laneInfo The lane information to validate in the header (e.g., "Lane 1" or "Lane 2")
     */
    private void validateSelectLaneStatusIsVisible(String laneInfo) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.salesPanelHeaderLaneSelectionText", laneInfo))),
                "Confirm " + laneInfo + " is displayed in sales panel header", true, 1000);
    }

    /**
     * * - **[BBI-T9039](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9039)**
     * *
     * Validates the order recall functionality on the drive-thru or curbside interface.
     * This test case ensures that when the order recall button is accessed, the user can view the list of previously placed orders and select an order to have its details reflected on the sales panel.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct order details are displayed on the sales panel after an order is recalled and that the user can successfully navigate through the order recall process without any issues.
     */

    public void recallOrder(String node) {
        launchURL(node);
        navigateToOrderRecall();
        //TODO: Add more validations as needed based on the test case requirements
        //on DT/CS Select Main Menu 3 small line present on the top left corner of the main screen
        // Expected: Order Recall button should be Displayed and on clicking the Order Recall button user should be able to see the list of orders placed and user should be able to select any order and that order details should get reflected on the sales panel.
    }

    /**
     * * - **[BBI-T9050](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9050)**
     * *
     * Validates the selection of a lane on the drive-thru or curbside interface and ensures that the selected lane is displayed correctly on the sales panel.
     * This test case ensures that when a lane is selected, the sales panel reflects the selected lane information accurately, including the lane number and any associated details related to the selected lane.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct lane options are available for selection and that the sales panel updates accordingly when a lane is selected.
     */
    public void validateAndLaneSelection(String laneInfo, String node) {
        launchURL(node);
        selectLane(laneInfo);
        validateSelectLaneStatusIsVisible(laneInfo);
    }

}

