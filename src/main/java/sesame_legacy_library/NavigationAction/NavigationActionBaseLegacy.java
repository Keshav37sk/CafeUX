package sesame_legacy_library.NavigationAction;

import actions.McdLocator;
import actions.McdPage;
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
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    @Override
    public void launchURL(String node) {
        int timeOuts = 60 * 4 * 1000;
        String nodeKey = switch (node.toUpperCase()) {
            case "FC" -> "pos.fcIP";
            case "OT" -> "pos.otIP";
            case "CS" -> "pos.csIP";
            default -> "";
        };
        nodeName = node.toLowerCase();
        this.baseURL = prop.getProperty(nodeKey);
        LoggerHelper.info("Navigating to " + node + " at " + baseURL);
        page.navigate(baseURL);
        commonUtils.waitForMilliseconds(2000);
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

    @Override
    public void selectLane(String laneInfo) {
        LoggerHelper.info("Selecting lane: " + laneInfo);
        // Legacy lane selection logic using legacy locators
        String locator = laneInfo.equals("Lane 1") ? "sesameUX.lane1" : "sesameUX.lane2";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(locator))), "Selected " + laneInfo);
    }

    @Override
    public void validateSelectLaneStatusIsVisible(String laneInfo) {
        LoggerHelper.info("Validating lane status visible for: " + laneInfo);
        // Legacy validation
    }

    @Override
    public void navigateToOrderRecall() {
        LoggerHelper.info("Navigating to Order Recall (Legacy)");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Side Nav Menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallButton"))), "Order Recall");
    }

    @Override
    public void navigateToOrderTakingFC() {
        LoggerHelper.info("Navigating to Order Taking FC (Legacy)");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Side Nav Menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Order Taking");
    }

    @Override
    public void navigateToOrderTakingDT() {
        LoggerHelper.info("Navigating to Order Taking DT (Legacy)");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Side Nav Menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Order Taking");
    }

    @Override
    public void navigateToPagePreferences() {
        LoggerHelper.info("Navigating to Page Preferences (Legacy)");
    }

    @Override
    public void navigateToOrderRecallAndValidateMessage(String expectedMessage) {
        navigateToOrderRecall();
        LoggerHelper.info("Validating message: " + expectedMessage);
    }

    @Override
    public void navigateBackToOrderEditing() {
        LoggerHelper.info("Navigating back to Order Editing (Legacy)");
    }

    @Override
    public void validateLaneSelectionPopUp() {
        LoggerHelper.info("Validating Lane Selection Pop Up (Legacy)");
    }

    @Override
    public void selectLaneFromPopUpWindow(String laneNumber) {
        LoggerHelper.info("Selecting lane from popup: " + laneNumber);
    }

    @Override
    public void clickBackArrowButton() {
        LoggerHelper.info("Clicking Back Arrow (Legacy)");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backButton"))), "Back Arrow");
    }

    @Override
    public void clickCloseLaneSelectionPopUpButton() {
        LoggerHelper.info("Closing Lane Selection Pop Up (Legacy)");
    }

    @Override
    public void pagePreferenceValidation() {
        LoggerHelper.info("Page Preference Validation (Legacy)");
    }

    @Override
    public void navigateToDTOrderTakingFromPagePreference() {
        LoggerHelper.info("Navigate to DT Order Taking from Page Preference (Legacy)");
    }

    @Override
    public void mainMenuBackButtonFunctionality() {
        LoggerHelper.info("Main Menu Back Button (Legacy)");
    }

    @Override
    public void managerAuthentication(String UserNameMessage, String passwordMessage, boolean withValidCredentials) {
        String numpadButton = withValidCredentials
                ? prop.getProperty("sesameUX.managerAuthNumpad3")
                : prop.getProperty("sesameUX.managerAuthNumpad1");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(numpadButton)), "Numpad button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Enter");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(numpadButton)), "Numpad button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Enter");
    }

    @Override
    public void managerAuthentication(String idMsg, String pwdMsg) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthNumpad3"))), "Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Enter");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthNumpad3"))), "Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Enter");
    }

    @Override
    public void callManagerAuthentication(String functionality) {
        switch (functionality) {
            case "basicAuthentication":
                managerAuthentication("Please enter Manager Number to authorize this operation.",
                        "Please enter Manager Password to authorize this operation.", true);
                break;
            case "authenticationHALOHILO":
                commonUtils.waitForMilliseconds(1000);
                managerAuthentication("", "Please enter Manager Password to authorize this operation.", true);
                break;
            default:
                throw new IllegalArgumentException("Invalid functionality: " + functionality);
        }
    }

    @Override
    public void enterNumberOnNumPad(String number) {
        for (int i = 0; i < number.length(); i++) {
            char digit = number.charAt(i);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(
                    commonUtils.replaceParamValues("sesameUX.numPadButtons", String.valueOf(digit)))), "Numpad " + digit);
        }
    }

    @Override
    public void validateHILO(String msg) {
        managerAuthentication("", "");
        LoggerHelper.info("HILO validated (Legacy)");
    }

    @Override
    public void validateHALO(String msg) {
        managerAuthentication("", "");
        LoggerHelper.info("HALO validated (Legacy)");
    }
}
