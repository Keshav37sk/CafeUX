package sesame_legacy_library.NavigationAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.INavigationAction;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONObject;
import posOperations.PosConstants;

import java.util.Properties;

/**
 * Legacy-specific implementation of INavigationAction.
 * Fully independent from sesame_library — no inheritance from NavigationActionBase.
 */
public class NavigationActionBaseLegacy implements INavigationAction {

    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected String nodeName = "";
    protected String baseURL = "";

    public NavigationActionBaseLegacy(Properties prop, String market) {
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }

    @Override
    public void launchURL(String node) {
        int timeOuts = 60 * 4 * 1000;
        String nodeKey = switch (node.toUpperCase()) {
            case "FC" -> "pos.fcIP";
            case "OT" -> "pos.otIP";
            case "CS" -> "pos.csIP";
            case "MFY1" -> "kvs1";
            case "MFY2" -> "kvs2";
            case "DTP" -> "DTP";
            case "DTR" -> "DTR";
            case "FCX" -> "fcx1";
            case "DLV" -> "pos.dlvIP";
            case "DLVP" -> "DLVP";
            case "DLVR" -> "DLVR";
            case "ORB" -> "kvs.orbIP";
            default -> "";
        };
        nodeName = nodeKey;
        this.baseURL = prop.getProperty(nodeKey);

        // Always resolve the correct page for this node
        page = PlaywrightManager.getInstance().getPageForNode(node);
        if (page == null) {
            page = PlaywrightManager.getInstance().getPage();
        }
        if (page == null) {
            LoggerHelper.error("Playwright page is null for node: " + node + ". Ensure PlaywrightManager.startPlaywrightSession() was called.");
        }

        if (baseURL == null || baseURL.trim().isEmpty()) {
            LoggerHelper.error("No URL configured for node: " + node + " (property key: " + nodeKey + ")");
        }
        boolean isPosNode = baseURL != null && baseURL.toUpperCase().contains("POS");
        if (!isPosNode) {
            // Non-POS nodes (KVS, ORB, etc.): just navigate
            page.navigate(baseURL);
        } else {
            // POS nodes: always navigate to ensure fresh page state (even if user already logged in)
            page.navigate(baseURL);
        }
        // POS nodes: wait for loader to disappear then log in
        if (isPosNode) {
            Locator mcdSymbol = page.getByLocator(prop.getProperty("pos.loaderSymbol"));
            mcdSymbol.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(timeOuts));
            loginUser(node);
            // Set the active POS node to the node we just launched
            PlaywrightManager.getInstance().setActivePosNode(node);
        }
        // After launching, update page reference to the newly active node
        page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        // Non-POS nodes (KVS, ORB, etc.) just navigate — no login needed
    }

    public void loginUser(String nodeName) {
        commonUtils.waitForMilliseconds(2000);
        McdLocator cashierLoginInfo = new McdLocator(page.getByLocator(prop.getProperty("pos.cashierLoginInfo")));

        if (!ActionHelper.checkForElementVisibility(cashierLoginInfo, 3000)) {
            LoggerHelper.info("Cashier Login Info is not visible.");
            return;
        }

        String cashierLoginInfoText = ActionHelper.getText(cashierLoginInfo, "cashier Login Info");
        if (cashierLoginInfoText == null || cashierLoginInfoText.trim().isEmpty()) {
            LoggerHelper.info("Cashier Login Info text is blank. Continuing with login flow.");
            gotoManagerMenu();
            if (nodeName.toUpperCase().contains("FC") || nodeName.toUpperCase().contains("DLV")) {
                loginCashier("", true);
            } else {
                String loginType = (nodeName.toUpperCase().contains("OT") ? "pos.ot.loginType" : (nodeName.toUpperCase().contains("CS") ? "pos.cs.loginType" : ""));
                loginCashier(loginType, false);
            }
            return;
        }
        closeCashDrawer();
        LoggerHelper.info("User has already logged in");
    }

    public void gotoManagerMenu() {
        commonUtils.waitForMilliseconds(5000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.managerButton"))), "Click on Manager Menu Button");
        managerAuthentication("pos.managerIDMsg", "pos.managerPwdMsg");
    }

    @Override
    public void managerAuthentication(String idMsg, String pwdMsg) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.numpad3"))), "User ID Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.returnID("enter"))), "User ID Enter");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.numpad3"))), "Password Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.returnID("enter"))), "Password Enter");
        LoggerHelper.info("Clicked on 'Enter' button");
    }


    public void loginCashier(String loginTypeProperty, boolean isFrontCounter) {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("pos.cashierBtn"))), "Log In Cashier Button", 3000);
        LoggerHelper.info("Clicked on 'Log In Cashier' button");
        if (!isFrontCounter && loginTypeProperty.length() > 0) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.registerPopUpMsg"))), "Register type selection popup not visible");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(loginTypeProperty))), "Register Type Selection");
        } else {
            LoggerHelper.info("Cashier Login Prompt Not Visible");
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.numpad3"))), "Numpad 3 Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.returnID("enter"))), "Enter Button");
        LoggerHelper.info("Clicked on 'Enter' button");
        if (isFrontCounter || ("pos.cs.loginType".equals(loginTypeProperty) && loginTypeProperty.length() > 0)) {
            commonUtils.waitForMilliseconds(3000);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.managerMenuNumpadEnter"))), "Numpad Enter");
            LoggerHelper.info("Clicked on 'Numpad Enter' button");
        }
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.cashierConfirmYes"))), "Yes Button");
        LoggerHelper.info("Clicked on 'Yes' button");
        commonUtils.waitForMilliseconds(1000);
        if (!isFrontCounter) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.backButton"))), "Back Button");
            LoggerHelper.info("Clicked on 'Back' button");
        }
    }

    @Override
    public void closeCashDrawer() {
        PosConstants constantsFC = new PosConstants(prop.getProperty("pos1.node"), prop.getProperty("pos1.baseUrl"));
        for (int i = 1; i <= 3; i++) {
            Response cashDrawerState = null;
            if (nodeName.contains("fc")) {
                cashDrawerState = RestAssured.given().header("Content-Type", "application/json")
                        .body(constantsFC.getCashdrawerClosePayload()).post(constantsFC.getCashdrawerCloseUrl());
            } else if (nodeName.contains("ot")) {
                PosConstants constantsOT = new PosConstants(prop.getProperty("pos2.node"), prop.getProperty("pos2.baseUrl"));
                cashDrawerState = RestAssured.given().header("Content-Type", "application/json")
                        .body(constantsOT.getCashdrawerClosePayload()).post(constantsOT.getCashdrawerCloseUrl());
            } else if (nodeName.contains("cs")) {
                PosConstants constantsCS = new PosConstants(prop.getProperty("pos3.node"), prop.getProperty("pos3.baseUrl"));
                cashDrawerState = RestAssured.given().header("Content-Type", "application/json")
                        .body(constantsCS.getCashdrawerClosePayload()).post(constantsCS.getCashdrawerCloseUrl());
            }
            if (cashDrawerState != null) {
                JSONObject jn = new JSONObject(cashDrawerState.getBody().print());
                if (jn.get("state").equals("opened")) break;
            }
        }
    }

    public void skimPopup() {
        String popupMsgLocator = prop.getProperty("pos.popUpMsg");
        String skimOkLocator = prop.getProperty("pos.skimPopup");
        if (popupMsgLocator == null || popupMsgLocator.trim().isEmpty() || skimOkLocator == null || skimOkLocator.trim().isEmpty()) {
            LoggerHelper.info("Skim popup locators are not configured. Skipping skim popup handling.");
            return;
        }
        McdLocator skimOkButton = new McdLocator(page.getByLocator(skimOkLocator));
        boolean skimVisible = ActionHelper.checkForElementVisibility(skimOkButton, 3000);
        if (!skimVisible) {
            LoggerHelper.info("Skim popup is not visible. Continuing test flow.");
            return;
        }
        String skimPopupText = ActionHelper.getText(new McdLocator(page.getByLocator(popupMsgLocator)), "Skim Popup");
        LoggerHelper.info("Skim popup displayed : " + skimPopupText);
        ActionHelper.waitAndClickOptionsTimeout(skimOkButton, "Skim OK Popup", 3000);
        LoggerHelper.info("Clicked on Skim Ok Popup");

    }

    public void clickPackagingTabOnFloatingScreen() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.packageTab"))), "Clicked on Package tab");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.packagingContent"))), "Floating Packaging Content", true, 0);
    }

    public void selectPackaging(String packagingText) {
        clickPackagingTabOnFloatingScreen();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.packagingOptionByText", packagingText))), "Selected packaging: " + packagingText);
        if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.packagingOptionSelected"))), 3000)) {
            LoggerHelper.info("✓ Packaging '" + packagingText + "' selected successfully");
        } else {
            LoggerHelper.error("✗ Packaging '" + packagingText + "' not showing as selected");
        }
    }

    public void resetPackaging() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.packagingResetButton"))), "Clicked packaging Reset button");
    }

    public void navigateToOrderRecall(){
        McdLocator orderRecallButton = new McdLocator(page.getByLocator(prop.getProperty("pos.orderRecallButton")));
        McdLocator recallOrderButtonCS = new McdLocator(page.getByLocator(prop.getProperty("pos.recallOrderButtonCS")));

        if (ActionHelper.checkForElementVisibility(orderRecallButton, 3000)) {
            ActionHelper.waitForSpecifiedVisibility(orderRecallButton, "Order Recall Button", true, 0);
            ActionHelper.waitAndClick(orderRecallButton, "Clicked on order recall button");
        }
        ActionHelper.waitForSpecifiedVisibility(recallOrderButtonCS, "Order Recall Button in CS", true, 0);
        ActionHelper.waitAndClick(recallOrderButtonCS, "Clicked on order recall button in CS");
    }
}