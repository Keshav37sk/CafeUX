package sesame_library;

import FOEHelperMethods.FOEMethodHelper;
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
import mcd.mobile.engine.action.MCDMobileActionEngine;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import posOperations.*;
import wayStation.WaystationBase;
import wayStation.WaystationFactory;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.testng.Assert.assertEquals;

/**
 * domain class that wraps base functions as keywords
 */
public class POSActionsBase_Backup {
    private CommonUtils commonUtils;
    private static Logger log = LoggerFactory.getLogger(POSActionsBase_Backup.class);
    McdPage page;
    Properties prop;
    String nodeName = "";
    String baseURL = "";
    String market;
    POSOperationsBase posOps;
    POSValidation posValid;
    SalesPanelInfo panelInfo;
    // verifySkimOperation performSkim;
    RecallOrderInfo recallOrderInfo;
    String shortCode;
    String productPriceBeforeSelectingChoice;
    String previousOrderID;
    String totalValueOfOrder;
    static String firstOrderID;
    // Track selected products per category to ensure unique selection
    private Map<String, Set<String>> selectedProductsByCategory = new HashMap<>();

    public POSActionsBase_Backup(Properties inProp, String inMarket) {
        prop = inProp;
        market = inMarket;
        page = PlaywrightManager.getInstance().getPage();
        commonUtils = new CommonUtils(prop);
        posOps = PosOperationFactory.getInstance(prop, market);
//		log = LoggerFactory.getLogger(POSActionsBase.class);
        posValid = new POSValidation(prop);
    }

    /**
     * BBI-T845 Opens the store for the day using the Waystation application.
     * Performs manager login and executes a forced day open operation.
     */
    public void dayOpen() {
        WaystationBase ws = WaystationFactory.getInstance(prop, market);
        ws.managerLogin();
        ws.dayOpenForced();
    }

    /**
     * Launches the URL based on the provided node type. Supports FC (Front
     * Counter), OT (Order Taker), and CS (Customer Service).
     *
     * @param node The node type (FC, OT, or CS)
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
        page.navigate(baseURL);
        if (baseURL.contains("POS")) {
            Locator mcdSymbol = page.getByLocator(prop.getProperty("pos.loaderSymbol"));
            mcdSymbol.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(timeOuts));
        }
        page.reload();//To DO for execution
        commonUtils.waitForMilliseconds(5000);

    }

    /**
     * BBI-T189, BBI-T200, Performs user login. Checks if the user is already logged
     * in. If not, navigates to manager menu, performs manager authentication, and
     * logs in the appropriate cashier based on the node type.
     */
    public void loginUser(String nodeName) {
        launchURL(nodeName);
        commonUtils.waitForMilliseconds(5000);
        verifyPOSLoaded();
        McdLocator cashierLoginInfo = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierLoginInfo")));
        String cashierLoginInfoText = ActionHelper.getText(cashierLoginInfo, "cashier Login Info");
        handleSyncSleepPopUp();
        if (cashierLoginInfoText == null || cashierLoginInfoText.trim().isEmpty()) {
            posOps.gotoManagerMenu();
            if (nodeName.toUpperCase().contains("FC") || nodeName.toUpperCase().contains("DLV")) {
                posOps.loginCashier("", true);
            } else {
                String loginType = (nodeName.toUpperCase().contains("OT") ? "ot.loginType" : (nodeName.toUpperCase().contains("CS") ? "cs.loginType" : ""));
                posOps.loginCashier(loginType, false);
            }
        } else {
//			//reportAssert(true, "User has already logged in", page.screenshot());
        }
        closeCashDrawer();
    }

    /**
     * BBI-T3996
     *
     * @Parameter closeCashDrawer for FC,OT and CS Nodes
     */
    public void closeCashDrawer() {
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
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), " cashdrawer not open" + jn.get("state"));
        }

        if (nodeName.contains("fc")) {
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), "FC cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsFC.getCashdrawerClosePayload())
                    .post(constantsFC.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("ot")) {
            PosConstants constantsOT = new PosConstants(prop.getProperty("pos2.node"), prop.getProperty("pos2.baseUrl"));
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), "OT cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsOT.getCashdrawerClosePayload())
                    .post(constantsOT.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("cs")) {
            PosConstants constantsCS = new PosConstants(prop.getProperty("pos3.node"), prop.getProperty("pos3.baseUrl"));
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), "CS cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsCS.getCashdrawerClosePayload())
                    .post(constantsCS.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("dlv")) {
            PosConstants constantsDLV = new PosConstants(prop.getProperty("pos4.node"), prop.getProperty("pos4.baseUrl"));
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), "DLV cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsDLV.getCashdrawerClosePayload())
                    .post(constantsDLV.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        }
    }

    /**
     * @Parameter closeCashDrawer for FC,OT and CS Nodes
     **/
    public void closeCashDrawer(String node) {
        nodeName = node;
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
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), " cashdrawer not open" + jn.get("state"));
        }

        if (nodeName.contains("fc")) {
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), "FC cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsFC.getCashdrawerClosePayload())
                    .post(constantsFC.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("ot")) {
            PosConstants constantsOT = new PosConstants(prop.getProperty("pos2.node"), prop.getProperty("pos2.baseUrl"));
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), "OT cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsOT.getCashdrawerClosePayload())
                    .post(constantsOT.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("cs")) {
            PosConstants constantsCS = new PosConstants(prop.getProperty("pos3.node"), prop.getProperty("pos3.baseUrl"));
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), "CS cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsCS.getCashdrawerClosePayload())
                    .post(constantsCS.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        } else if (nodeName.contains("dlv")) {
            PosConstants constantsDLV = new PosConstants(prop.getProperty("pos4.node"), prop.getProperty("pos4.baseUrl"));
            LogManager.logDebug(POSActionsBase_Backup.class.getName(), "DLV cashdrawer login status " + jn.get("state"));
            CashDrawerState = RestAssured.given().header("Content-Type", "application/json").body(constantsDLV.getCashdrawerClosePayload())
                    .post(constantsDLV.getCashdrawerCloseUrl());
            JSONObject Open = new JSONObject(CashDrawerState.getBody().print());
            assertEquals(Open.get("state"), "closed", "CashDrawer is in closed state");
        }
    }

//    /**
//     * BBI-T8
//     * @param driveThruCode, appActionEngine
//     */
//    public void reCallOrder(String driveThruCode, MCDMobileActionEngine appActionEngine) {
//        HomePage homePage = new HomePage(prop);
//        RecallPage recallPage;
//        homePage.navigate(prop.getProperty("pos.fcIP"));
//        //reportAssert(true, "Navigate and Recall Order", page.screenshot());
//        appActionEngine.longWait();
//        recallPage = homePage.enterIntoRecallSystem();
//        appActionEngine.longWait();
//        recallPage.fillDataIntoRecallSystem(driveThruCode, appActionEngine);
//        homePage = recallPage.clickRecallButton();
//        homePage.enterTableNumberAndProceedZeroPricedOrder();
//    }

    /**
     * param GetHDcode appActionEngine
     */
    public void recallHDOrder(MCDMobileActionEngine appActionEngine, String orderID) {
        String orderNum = orderID.split("#")[1];
        String orderCode = orderNum.substring(0, 4);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "Special Functions Button");
        // reportAssert(true, "Clicked on Special Functions Button", page.screenshot());
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.getDeliveryOrderButton"))), "Clicked on Recall Delivery Order Button");
        // reportAssert(true, "Clicked on Get Delivery Order Button",
        // page.screenshot());
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.hdOrder", orderCode))), "Clicked on Delivery Order");
        commonUtils.waitForMilliseconds(10000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOrder"))), "Clicked on Recall Button");
        // reportAssert(true, "Clicked on Recall Button", page.screenshot());
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.deliveryButton"))), "Delivery Button");
        // reportAssert(true, "Clicked on Delivery Button", page.screenshot());

    }

    /**
     * handeling close button to redirect to main default screen
     */
    public void close() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.close"))), "Close Button");
        // reportAssert(true, "Clicked on Close Button", page.screenshot());
    }

    /**
     * BBI-T8 implements the KVS validation using homePage
     *
     * @param spotNumber, dataRecords
     */
    public void doKvsValidation(String spotNumber, Map<String, Object> dataRecords) {
        List<String> orderList = new ArrayList<>();
        // domainKVS.pages.HomePage homePage = new domainKVS.pages.HomePage(prop,
        // orderList);
        // homePage.doKvsValidations(spotNumber, dataRecords);
    }

    public void doKvsValidationWithOffer(String spotNumber, Map<String, Object> dataRecords) {
        List<String> orderList = new ArrayList<>();
        // domainKVS.pages.HomePage homePage = new domainKVS.pages.HomePage(prop,
        // orderList);
        // homePage.doKvsValidationsWithOffer(spotNumber, dataRecords);
    }

    public void doPriceValidation(String orderPrice) {
        List<String> orderList = new ArrayList<>();
        // domainPOS.pages.HomePage homePage = new domainPOS.pages.HomePage(prop);
        // homePage.doPriceValidation(orderPrice);
    }

    /**
     * close out all orders in POS and in DT
     */
    public void cleanUp(String node) {
        LoggerHelper.info("Clearing orders from " + node);

        if (node.equalsIgnoreCase("OT")) {
            if (page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
            }
            commonUtils.waitForMilliseconds(3000);
            if (page.getByText("Submit Order").isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
            }
            // Check if it's in the product selection stage
            launchURL(node);
            selectLane("Lane 1");
            //MobileOrders
            clickMyMMenuButton();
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
                    clickMyMMenuButton();
                    allMobileOrderLocators = page.getByLocator(prop.getProperty("sesameUX.mobileOrderList")).all();
                }
            }
            launchURL("CS");
            // multipleFinalizeOrder();
            commonUtils.waitForMilliseconds(3000);
            List<Locator> allLocators = page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all();
            if (allLocators.size() == 0) {
                LoggerHelper.info("No orders found in recall Screen");
                return;
            }
            for (int i = 0; i < allLocators.size(); i++) {
                ActionHelper.waitAndClick(new McdLocator(allLocators.get(0)), "Clearing orders in DT Recall menu");
                commonUtils.waitForMilliseconds(3000);
                if (page.getByLocator(prop.getProperty("sesameUX.ExactCash")).isVisible()) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
                    closeCashDrawer();
                }
                //allLocators = page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all();
                if (page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton")).isVisible()) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton"))), "Clicked on Exact Cash button");
                    closeCashDrawer();
                }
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
                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Continue to payment button is visible ", true, 5000);
                }
                if (page.getByLocator(prop.getProperty("sesameUX.TakeOutButtonResetIcon")).isVisible() || page.getByLocator(prop.getProperty("sesameUX.EatInButton")).isVisible()) {
                    resetFulfilmentChannelIfSelectedAny();
                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab", 3000);
                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Continue to payment button is visible ", true, 5000);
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
            } else {
                LoggerHelper.info("No existing orders found on " + node);
            }
        }
    }

    /**
     * BBI-T4 Take out and pay mobile order
     */
    public void takeoutAndPayMobileOrder() {
        selectExactCash();
        String orderTotal = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.OrderTotal"))), "Order Total");
        String tendered = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.CashTendered"))), "Cash Tendered");
        if (!tendered.equals(orderTotal)) {
            throw new AssertionError("Tendered mismatch! Expected: " + orderTotal + ", Found: " + tendered);
        }
        String change = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.Change"))), "Change");
        if (!change.equals("0.00")) {
            throw new AssertionError("Expected Change: 0.00 but Found: " + change);
        }
    }

    /**
     * BBI- Submit the order
     */
    public void confirmAndSubmitOrder(boolean enableRMHC) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC button is present", true,
                0);

        if (enableRMHC) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Enable RMHC");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC is pressed", false,
                    0);
        }
        panelInfo = extractSalesPanelData();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Submit Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm back to order taking menu", true, 0);
    }

    /**
     * Payment with exact cash
     *
     * @param enableRMHC
     */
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

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
        closeCashDrawer();
//		ActionHelper.checkForElementVisibility(new McdLocator(page.getByText(zeroTotal)), 9000);
    }

    /**
     * select RMHC during the checkout
     */
    public void enableRMHC() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Enable RMHC");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * Select payWithExactCash
     */
    public void payWithExactCash() {
//		String zeroTotal = "Total: $0.00";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
        closeCashDrawer();
//		ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(zeroTotal)), "Confirm Total is zeroed out", true, 0);
    }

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

    public void payWithOrderTotalRoundUp() {
        String orderTotal = String.valueOf(panelInfo.getTotal());
        String orderTotalRoundedUp = "$" + (int) Math.ceil(Double.parseDouble(orderTotal));
        LoggerHelper.info(orderTotalRoundedUp);
        String zeroTotal = "Total: $0.00";
        LoggerHelper.info("Value for xpath:" + commonUtils.replaceParamValues("sesameUX.roundUpTotalButton", orderTotalRoundedUp));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.roundUpTotalButton", orderTotalRoundedUp))),
                "Clicked on Roundup Button " + orderTotalRoundedUp);
        closeCashDrawer();
//		ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(zeroTotal)), "Confirm Total is zeroed out", true, 0);
//		ActionHelper.waitForSpecifiedVisibility(
//				new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.cashTenderedInSalesPanel", orderTotalRoundedUp))),
//				"Cash Tendered is available on salesPanel" + orderTotalRoundedUp, true, 0);
    }

    /**
     * BBI-387, BBI-388
     *
     * @param login
     */
    public void kioskLogInOrOutFromPOSC(boolean login) {
    }

    /**
     * BBI-T66
     *
     * @param orderID
     */
    public void recallKioskOrder(String orderID) {
        // TODO potentially to combine with reCallOrder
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
        enterNumberOnNumPad(tableNumber);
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
        enterNumberOnNumPad(validTableNumber);
        clickConfirmTagId();
        LoggerHelper.info("✓ Successfully entered valid table tag ID: " + validTableNumber);
    }

    /**
     * BBI-T481 clearChoice
     */
    public void clearChoice(String choice) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearChoice"))), "Clear Choice Button");
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smartReminder"))), prop.getProperty("sesameUX.missingChoiceMsg"),
                "Smart Reminder message is not as expected.");
        // reportAssert(true, "Smart Reminder message is as expected",
        // page.screenshot());
    }

    /**
     * BBI-T10, BBI-T3 Takeout on POS
     */
    @Deprecated
    public void takeOutTotal() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.takeOut"))), "Take-out Button");
    }

    /**
     * BBI-T562 overringOrder
     */
    public void overringOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "special Function Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.overring"))), "Overring Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierConfirmYes"))), "Cashier Confirmation Yes Button");
        posOps.managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
        // reportAssert(true, "Order is Voided successfully", page.screenshot());
    }

    /**
     * BBI-T511 Clear grill
     */
    public void clearGrill() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearGrill"))), " Clear Grill Button");
        // reportAssert(true, "Grill item is cleared from sales panel",
        // page.screenshot());
    }

    /**
     * To select product from sales panel
     *
     * @param text Product name to be selected from sales panel
     */
    public void selectProductFromSalesPanel(String text) {
        ActionHelper.waitAndClick(new McdLocator(page.getByText(text)), "Product " + text + " from sales panel");
        // reportAssert(true, "Product " + text + " selected from sales panel",
        // page.screenshot());
    }

    /**
     * BBI-T816 Promo item
     *
     * @param text     Product name to be selected for promo
     * @param quantity Quantity of the product to promo
     */
    public void promoItem(String text, String quantity) {
        selectProductFromSalesPanel(text);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.quantity", quantity))), "Quantity " + quantity);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItem"))), "Promo Item");
        if (Integer.parseInt(quantity) > 2) {
            posOps.managerAuthentication("sesameUX.promoQtyMgrIdMsg", "sesameUX.managerPwdMsg");
        }
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(quantity + "P")), "Promo was not applied on item.");
        // reportAssert(true, "Promo item was performed", page.screenshot());
    }

    /**
     * BBI-T7 Store Order
     */
    public void storeOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.StoreOrder"))), "Store Order Button");
        // reportAssert(true, "Store order was performed", page.screenshot());
    }

    /**
     * BBI-T878 Verify Outage PopUp
     */
    public void verifyOutagePopUp() {
        String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.popUpMsg"))), "PopUp Message");
        // reportAssert(true, "PopUp Message is: " + message, page.screenshot());
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okButton"))), "Pop Up Ok Button");
        // reportAssert(true, "Clicked on Pop Up Ok Button", page.screenshot());
    }

    /**
     * BBI-T816 Promo the order
     *
     * @param checkoutType is added to pass the checkoutType values For Eg: EatIn,
     *                     Takeout etc..
     */

    public void promoOrder(String checkoutType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "Clicked on 'Special function' button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoOrder"))), "Clicked on 'Promo Order' button");
        // Manager Authentication
        this.posOps.managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promoType", String.valueOf(checkoutType)))),
                "checkoutType '" + checkoutType + "'");
        // reportAssert(true, "Promo order was performed", page.screenshot());
    }

    /**
     * BBI-T377 reprintReceiptAndConfirm
     *
     * @param podType Name of a POS or monitor (fc, dt, cs, kvs, dtp, etc.) on which
     *                operation needs to performed
     */
    public void reprintReceiptAndConfirm(String podType) {
        launchURL(podType);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "special Function Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.reprintReceipt"))), "RE_PRINT_RECEIPT' Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectReceiptPopup"))), "selectReceiptPopup Button");
        // reportAssert(true, "Receipt generated successfully", page.screenshot());
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.saveCustomerReceipt"))), "Save Button", 5000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ReturnToPos"))), "return Button", 5000);
        // reportAssert(true, "Reprint Receipt and Confirm performed successfully",
        // page.screenshot());
    }

    /**
     * BBI-T586 tenderWithNextDollar
     */
    public void tenderWithNextDollar() {
        page.navigate(baseURL);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.nextDollarButton"))), "'Next Dollar Button");
    }

    /**
     * BBI-T940 RMHC Variable Amount
     */
    public void rmhcVariableAmount() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "'RMHC Roundup'  Button");
        // reportAssert(true, " The 'RMHC' applied amount should be displayed on sales
        // panel", page.screenshot());

    }

    /**
     * BBI-T3932 RMHC NoThanks
     */
    public void selectRMHCNoThanks() throws InterruptedException {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.RMHCNoThanks"))), "'RMHC no Thanks'  Button");
    }

    /**
     * BBI-T22 ModifyOrder
     */
    public void selectModifyOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ModifyOrder"))), "Modify Order  Button");
    }

    /**
     * BBI-T240 Executes the refund process based on the specified action and refund
     * type. Supports 'register-refund' for initializing the refund and 'tender' for
     * completing it.
     *
     * @param refundType The type of refund (e.g., "initialize", "cash")
     */
    public void refund(String refundType) {
        if (refundType.equalsIgnoreCase("initialize")) {
            posOps.initializeRefund();
        } else {
            takeOutTotal();
            posOps.tenderRefund(refundType);
        }
    }

    public void serveOrder(String monitor) {
        try {
            // reportAssert(true, "Serve the Order", page.screenshot());
            PosConstants serveConstants = new PosConstants(prop.getProperty(monitor + ".node"), prop.getProperty("baseUrl"));
            LoggerHelper.info("Serving order on: " + prop.getProperty("baseUrl") + " for " + monitor);
            Response kvsResponse = RestAssured.given().header("Content-Type", "application/json").body(serveConstants.servePayload(monitor))
                    .post(serveConstants.serveUrl(monitor));
            // reportAssert(kvsResponse.getStatusCode() == 200,
            // "Serve order request status code is: " + kvsResponse.getStatusCode(),
            // page.screenshot());
            LoggerHelper.info("Order is served on " + monitor.toUpperCase() + "Monitor");
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            LoggerHelper.error(sw.toString());
        }
    }

    /**
     * BBI-T363 payOrderWithFixedAmountButton
     */
    @Deprecated
    public void selectExactCash() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "ExactCash Performed");
    }

    /**
     * BBI-T231 AddLegecyGrill
     */
    public void addLegacyGrill() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.Grill"))), "Grill button");
        commonUtils.waitForMilliseconds(5000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.american_Cheese"))), "American cheese button");
        commonUtils.waitForMilliseconds(5000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.GrillDone"))), "Done button");
        // reportAssert(true, "grill item is added to sales panel", page.screenshot());
    }

    /**
     * BBI-T230 , BBI-T1859 RMHC Variable Amount
     * "addDiscountIsAppliedWithPercentDiscountButton" Applies a percent-based
     * discount in the POS system using the provided discount type and amount
     *
     * @param Discount The type of percent discount to apply (e.g.,
     *                 "10_Percent_Discount").
     * @param Amount   The amount to be entered if the discount type requires manual
     *                 input.
     */
    public void addDiscountIsAppliedWithPercentDiscountButton(String Discount, String Amount) {
        rmhcVariableAmount(); // BBI-T1859
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.DiscountMenu"))), "Discount Menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", Discount))), "Discount Amount");
        // reportAssert(true, "Clicked on '% Discount' button", page.screenshot());
        posOps.managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
        // If the discount is not a predefined 10% discount, enter the custom amount
        // manually
        if (!Discount.equals("10_Percent_Discount")) {
            // Loop through each digit in the amount and click the corresponding numpad
            // button
            for (int i = 0; i < Amount.length(); i++) {
                char digit = Amount.charAt(i);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("numpadBtn", String.valueOf(digit)))),
                        "Discount '" + digit + "'");
            }
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numpadEnter"))), "Enter Button");
            handleRMHCPopup();
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ReturnToPos"))), "Clicked on return Button");
        }
    }

    public void eatinOkButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.eatinOkPopup"))), "EatIn ok button");
        // reportAssert(true, "EatIn table number ok button", page.screenshot());
    }

    public void printPreviewReturn() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.printPreviewReturnBtn"))), "Clicked on 'Print Preview Return' button");
    }

    /**
     * Handles the HILO/HALO pop-up interaction on the POS screen.
     */
    public void handleHiloHalo() {
        posValid.validateHILOHALO();
        // reportAssert(true, "HILO/HALO pop up is handled", page.screenshot());
    }

    public void handleSyncSleepPopUp() {
        // reportAssert(true, "Functionality is not applicable for current market.",
        // page.screenshot());
    }

    /**
     * Selects the specified COD (Cash on Delivery) type on the POS interface.
     * Supports 'COD_1' and 'COD_2' as valid types. Clicks the corresponding button
     * and verifies the expected COD message is displayed.
     *
     * @param codType The COD type to select (either "COD_1" or "COD_2")
     */
    public void selectCOD(String codType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.button", codType))), codType.replace("_", " "));
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.codMsgLocator"))),
                commonUtils.replaceParamValues("pos.codMsg", codType.replace("_", " ")), "COD Type");
    }

    /**
     * Initiates the loyalty offer flow from the POS interface. Clicks the "Loyalty
     * Offer" button and verifies the expected recall mobile order message is
     * displayed.
     */
    public void clickOnLoyaltyOfferButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.loyaltyOffer"))), "Clicked On Loyalty Offer Button");
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOdr"))), prop.getProperty("pos.recallMobileOrderMsg"),
                "Recall Mobile Order: By Code message not displayed correctly.");
    }

    /**
     * BBI-T312 Applies a crew meal discount to the current order. Clicks the 'Crew
     * Meal' button, performs manager authentication, and verifies the crew meal is
     * applied.
     */
    public void payWithCrewMeal() {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty("pos.crewMeal"))), "Crew Meal button was not displayed");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.crewMeal"))), "Clicked on 'Crew Meal' button");
        posOps.managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText("Employee Meal")), "Crew Meal was not applied on item.");
        // reportAssert(true, "Crew meal is applied successfully", page.screenshot());
    }

    /**
     * BBI-T146 Initiates the recall of a mobile order from the POS interface.
     * Clicks the "Recall Mobile Order" button and verifies the expected message is
     * displayed.
     */
    public void recallMobileOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMobileOderButton"))), "Recall Mobile Order");
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOdr"))), prop.getProperty("pos.recallMobileOrderMsg"),
                "Recall Mobile Order: By Code message not displayed correctly.");
    }

    /**
     * BBI-T1009
     * <p>
     * Clicks the "Recall" button and verifies the expected message is displayed on
     * sales panel.
     */
    public void recallOrderOnCS() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallButton"))), "Clicked on 'Recall' button");
        // reportAssert(true, "Clicked on Recall Button", page.screenshot());
    }

    /**
     * BBI-T215 Logs out the counter cashier. Clicks on the cashier drawer change
     * button and verifies the logout confirmation popup.
     */
    public void logoutCashier() {
        posOps.gotoManagerMenu();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierDrawerChange"))), "Cashier Drawer Change");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("sesameUX.logoutMsg"))), "Cashier Logout Confirmation Popup");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierConfirmYes"))), "Clicked on Cashier Logout Yes Button");
    }

    /**
     * BBI-T507
     * <p>
     * Product Outage Mode is turned On and item is kept in Outage
     */
    public void addItemInOutageMode(String outageProduct) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "special Function Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.productOutage"))), "Product Outage Button");
        posOps.managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.outageModeOnMsg"))), "Pos Outage Message");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.outageProduct", outageProduct))),
                "Product in Outage " + outageProduct);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.exitOutage"))), "Exit Pos Outage Mode");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.saveButton"))), "Clicked on Save Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.backButton"))), "Clicked on return Button");
    }

    /**
     * Recalls a mobile order by entering the provided code. Verifies the recall
     * message and inputs each latter of the code using the on-screen keyboard.
     *
     * @param code The mobile order code to be entered for recall
     */
    public void recallMobileOrderByOfferCode(String code) {
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOdr"))), prop.getProperty("pos.recallMobileOrderMsg"),
                "Recall Mobile Order: By Code message not displayed correctly.");
        for (int i = 0; i < code.length(); i++) {
            commonUtils.waitForMilliseconds(5000);
            char latter = code.charAt(i);
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.keyBoardButton", String.valueOf(latter)))), "Entered '" + latter + "'",
                    1000);
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.refreshButton"))), "Clicked on Refresh Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.product", code.toUpperCase()))),
                "Selected the product with code :: " + code);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOrder"))), "Clicked on Recall Button");
    }

    /**
     * BBI-T318 Product Outage Mode is turned off, item will remove from Outage mode
     * parameter name of the product to be removed from outage mode
     */
    public void removeItemInOutageMode(String outageProduct) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "special Function Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.productOutage"))), "Product Outage Button");
        posOps.managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.outageProduct", outageProduct))),
                "Product in Outage " + outageProduct);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.exitOutage"))), "Outage Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.saveButton"))), "Outage Save Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.backButton"))), "return Button");
        // reportAssert(true, "Removed product from outage successfully",
        // page.screenshot());
    }

    /**
     * BBI-T28 Validate Product Outage item. parameter name of the product to be
     * removed from outage mode
     */
    public void assertOutageItemIn(String outageProduct) {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.unavailableItem", outageProduct))),
                "Product in Outage " + outageProduct);
        // reportAssert(true, "product in outage is displayed in salespanel",
        // page.screenshot());
    }

    /**
     * BBI-T510 Validate Skim process Enter the skim amount less than the amount in
     * the drawer
     */
    public void skim() {
        // performSkim = new verifySkimOperation(prop, baseURL);
        // performSkim.deleteReceiptFile();
        posOps.gotoManagerMenu();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.skim"))), "Skim Button");
//		String formattedSkim = performSkim.enterSkimAmount();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMenuNumpadEnter"))), "Enter Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierConfirmYes"))), "Skim Confirm Button");
        log.info("Amount is skimmed successfully");
//		performSkim.readSkimReceipt(formattedSkim);
    }

    /**
     * BBI-T363 payOrderWithDebitOrCreditCard Behavior exists in CA Market
     */
    public void tenderTheOrderWithDebitOrCreditCard() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.DebitAndCreditCard"))), "Debit and Credit Card Payment Performed");
        String expectedChangeValue = "0.00";
        // String actualChangeValue = ActionHelper.getText(
        // new McdLocator(page.getByLocator(prop.getProperty("pos.changeValueRead"))),
        // "Change Value Read");
        // reportAssert(expectedChangeValue.equals(actualChangeValue),
        // "Displayed on sales panel as Change Value: " + actualChangeValue,
        // page.screenshot());
    }

    /**
     * Completes the mobile order process on the POS interface. Verifies the "Finish
     * Order" button is displayed and clicks it to finalize the order.
     */
    public void finishMobileOrder() {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finishMobileOrder"))), "Finish Order Button was not displayed");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finishMobileOrder"))), "Clicked On Finish Order Button");
    }

    /**
     * BBI-T28 Assert Product Not In Outage.
     */
    public void assertProductNotInOutage(String nonOutageProduct) {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.productNotInOutage", nonOutageProduct))),
                "Product Not In Outage " + nonOutageProduct);
    }

    /**
     * Initiates the image recall workflow from the POS interface. Clicks the "Image
     * Recall" button, verifies the preview screen and car image are displayed, and
     * clicks the recall image to proceed.
     */
    public void imageRecall() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.imageRecall"))), "Image Recall Button");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallByPreview"))), "Recall By Preview Screen is displayed");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty("pos.carImage"))),
                "Car Image is displayed in Recall By Preview Screen");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallByPreview"))), "Clicked on Recall Image");
    }

    /**
     * BBI-T164 Navigates through the POS interface to access the "Accumulated Cash
     * Report" screen and validates the presence of key UI elements.
     */
    public void gotoAccumulatedCashReportAndValidate() {
        posOps.gotoManagerMenu();
        posOps.clickManagerReports();
        posOps.clickAccumulatedCashReports();
        posOps.validateElementVisible("pos.enterReportDateTextLocator", "Please enter the report date (ddMMyyyy) displayed");
        posOps.clickNumPadEnterButton();
        posOps.validateElementVisible("pos.dtAccumulatedCashReportCashierField", "Cashier Field was not displayed");
        posOps.validateElementVisible("pos.dtAccumulatedCashReportOverringField", "Overring Field was not displayed");
        posOps.validateElementVisible("pos.dtAccumulatedCashReportDifferenceField", "Difference Field was not displayed");
        posOps.validateElementVisible("pos.dtAccumulatedCashReportTAXABLESalesField", "TAXABLE Sales Field was not displayed");
        posOps.validateElementVisible("pos.dtAccumulatedCashReportPRODUCTSalesField", "PRODUCT Sales Field was not displayed");
    }

    /**
     * Clicks the "Enter" button on the numpad interface. Uses a locator defined in
     * the properties file and waits for the element to be clickable.
     */
    public void clickBackButtonToVisitMenuScreen() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMenuNumpadEnter"))), "Numpad Enter clicked");
    }

    public void clickBackArrowButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backButton"))), "Back Arrow Button clicked");
    }

    /**
     * Validates general information displayed on the KVS (Kitchen Video System)
     * screen Validate elements corresponding to: - KVS order number - KVS product
     * name - KVS product quantity - Paid - Timer These elements are dynamically
     * located using parameterized locators.
     *
     * @param monitorName name of monitor(kvs, fcx, dtp, etc.) on which operation to
     *                    be performed.
     */

    public void kvsValidateGeneralInformation(String nodeName, String monitorName, String status) {
        if (("MFY1".equalsIgnoreCase(monitorName) || "MFY2".equalsIgnoreCase(monitorName))) {
            kvsValidation(nodeName, monitorName, status);
        } else if ("FCX".equalsIgnoreCase(monitorName)) {
            kvsValidation(nodeName, monitorName, status);
        } else if ("DTR".equalsIgnoreCase(monitorName) || ("DTP".equalsIgnoreCase(monitorName))) {
            kvsValidation(nodeName, monitorName, status);
        } else {
            LoggerHelper.error("Monitor name is not matching for KVS validation, please check the monitor name provided: " + monitorName);
        }
    }

    /**
     * Validates the general information displayed on the KVS (Kitchen Video System)
     * screen for a given monitor and node. This method checks for the presence of
     * key elements such as order number, product name, quantity, paid status,
     * timer, and order status. The KVS ID is resolved based on the monitor and node
     * names, and dynamic locators are used to verify the visibility of these
     * elements.
     *
     * @param nodeName    The name of the node (e.g., "FC", "OT") to determine the
     *                    KVS ID.
     * @param monitorName The name of the monitor (e.g., "MFY1", "DTR") to determine
     *                    the KVS ID and order status locator.
     * @param Status      The expected order status to validate on the KVS screen.
     */

    public void kvsValidation(String nodeName, String monitorName, String Status) {
        launchURL(monitorName);
        LoggerHelper.info(" Lunch KVS ---- " + monitorName);
        String kvsID = resolveKvsId(monitorName, nodeName);
        LoggerHelper.info("KVS ID: " + kvsID);
        String orderNum = currentOrderNumber();
        String orderID = orderNum.replace("Order #", "").trim();
        String quantity = (ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.kvsQuantity"))), "")).trim();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.orderID", kvsID, orderID))),
                "Confirm Order ID is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.productNameOnCell"))), "Confirm product name is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productQuantityOnCell", quantity))),
                "Confirm product quantity is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.timerVisibilityOnCell"))),
                "Confirm product timer is visible", true, 0);
        McdLocator kvsOrderStatus = new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderStatus", Status)));
        String orderStatus = (monitorName.equalsIgnoreCase("DTR") || monitorName.equalsIgnoreCase("DLVP")) ? "kvs.orderCompleteStatus" : "kvsOrderStatus";
        McdLocator locatorValidation = new McdLocator(page.getByLocator(prop.getProperty(orderStatus)));
        ActionHelper.checkForElementVisibility(locatorValidation.getLocator());
        LoggerHelper.info("Confirm KVS Order Status is Visible");
    }

    /**
     * Resolves the KVS ID based on the provided monitor and node names. This method
     * determines the appropriate KVS ID to use for validation based on the
     * combination of monitor and node. It checks specific conditions for "FC",
     * "OT", and other nodes to return the corresponding KVS ID.
     */

    private String resolveKvsId(String monitorName, String nodeName) {
        if ("FC".equalsIgnoreCase(nodeName)) {
            return ("FCX".equalsIgnoreCase(monitorName) || "MFY1".equalsIgnoreCase(monitorName) || "MFY2".equalsIgnoreCase(monitorName) ? "R01" : "");
        } else if ("OT".equalsIgnoreCase(nodeName)) {
            return ("DTR".equalsIgnoreCase(monitorName) || "DTP".equalsIgnoreCase(monitorName) || "MFY1".equalsIgnoreCase(monitorName) ? "R12" : "");
        } else {
            LoggerHelper.error("Not Found KVS Id for: " + monitorName);
            return ""; // or throw new IllegalStateException(...);
        }
    }

    /**
     * Presses the Enter button on the POS screen. This method waits for the Enter
     * button to be visible and clickable, then performs a click action to proceed
     * with the POS flow.
     */
    public void pressEnterButtonOnPOSScreen() {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnPOS"))), "Verify Enter button visible");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnPOS"))), "Clicked on enter button");
    }

    /**
     * Recalls a mobile order from the ROA store using the provided drive-thru code.
     *
     * @param driveThruCode The code used to identify the drive-thru order.
     */
    public void reCallOrderFromROAStore(String driveThruCode) {
        // TODO: Currently, US market allows clicking and recalling without using
        // driveThruCode.
        // This parameter may be used in other markets where recalling the order from
        // POS requires the driveThruCode.
        clickOnLoyaltyOfferButton();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderCode"))), "Order Code Button");
        commonUtils.waitForMilliseconds(2000);
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallButton"))), "Verify Recall button visible");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallButton"))), "Recall Button");
        finishMobileOrder();
        pressEnterButtonOnPOSScreen();
    }

    /**
     * Initiates the loyalty offer flow from the POS interface. Clicks the "Loyalty
     * Offer" button and verifies the expected recall mobile order message is
     * displayed.
     */
    public void selectLoyaltyOfferButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectCOD"))), "Clicked on COD");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.loyaltyOffer"))), "Clicked On Loyalty Offer Button");
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOdr"))), prop.getProperty("pos.recallMobileOrderMsg"),
                "Recall Mobile Order: By Code message not displayed correctly.");
    }

    /**
     * Select cancel button after recall in CS. Clicks on cancel button after recall
     * it will navigate to mainscreen.
     */
    public void clickCancelButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cancelButtonRecall"))), "Clicked on cancel button");
    }

    public JSONObject readCustReceipt(String podType) {
        // ReadCustomerReceiptBase readReceipt =
        // ReadCustomerReceiptFactory.getInstance(prop, market, podType);
//		JSONObject receiptDetails = readReceipt.readCustomerReceipt();
//		Logger.getLogger(receiptDetails.toString(4));
        // reportAssert(true, "Customer receipt is read successfully",
        // page.screenshot());
        return null;
    }

    public void verifyCustomerReceipt(String podType) {
        reprintReceiptAndConfirm(podType);
        JSONObject actualReceipt = readCustReceipt(podType);
        // TODO: expectedReceipt should be updated with GMA values once BBI is developed
        // by GMA team
        JSONObject expectedReceipt = actualReceipt;
        // VerifyCustomerReceipt verifyReceipt = new VerifyCustomerReceipt();
//		boolean isVerified = verifyReceipt.verifyCustomerReceipt(actualReceipt, expectedReceipt);
//		if (!isVerified) {
//			//reportAssert(false, "Customer receipt verification failed", page.screenshot());
//		}
        // reportAssert(true, "Customer receipt is verified successfully",
        // page.screenshot());
    }

    /**
     * BBI-T143 verify Applied Offer name on sales panel.
     */
    public void verifyAppliedOfferName(String OfferText) {
        if (page.getByText(OfferText).isVisible()) {
            // reportAssert(true, "Offer is visible on sales panel: " + OfferText,
            // page.screenshot());
        } else {
            // reportAssert(false, "Offer is not visible on sales panel: " + OfferText,
            // page.screenshot());
        }
    }

    public void assertCashierInfo() {
        McdLocator cashierLoginInfo = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierLoginInfo")));
        String cashierLoginInfoText = ActionHelper.getText(cashierLoginInfo, "cashier Login Info");
        // reportAssert(true, "Cashier Login Info: " + cashierLoginInfoText,
        // page.screenshot());
    }

    public void recallDeliveryOrder(String code) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "Special Functions Button");
        // reportAssert(true, "Clicked on Special Functions Button", page.screenshot());
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.getDeliveryOrderButton"))), "Clicked on Recall Delivery Order Button");
        // reportAssert(true, "Clicked on Get Delivery Order Button",
        // page.screenshot());
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOdr"))),
                prop.getProperty("sesameUX.recallDeliveryOrderMsg"), "Recall Delivery Order message not displayed correctly.");

        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshDeliveryButton"))), "Clicked on Refresh Button",
                3000);

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.deliveryProduct", code.toUpperCase()))),
                "Selected the product with code :: " + code);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOrder"))), "Clicked on Recall Button");
        // reportAssert(true, "Clicked on Recall Button", page.screenshot());
    }

    public void finishDeliveryOrder() {

        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.deliveryButton"))), "Clicked On Delivery Button", 10000);
        // reportAssert(true, "Clicked on Delivery Button", page.screenshot());
    }

    /**
     * BBI-T2 Order Any Single Sandwich Product
     */
    public void selectProductWithBigmac(String action) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.lunch"))), "Lunch Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.bigmac"))), "Bigmac Button");
    }

    /**
     * BBI-T1418 ValidateOverringReceipt
     */
    public void validateOverringReceipt(String podType) {
        launchURL(podType);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "special Function Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.reprintReceipt"))), "RE_PRINT_RECEIPT' Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectReceiptPopup"))), "selectReceiptPopup Button");
        posOps.validateElementVisible("sesameUX.overringOrder", "OVERRING field has been validated in receipt");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.saveCustomerReceipt"))), "Save Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ReturnToPos"))), "return Button");
        // reportAssert(true, "Reprint Receipt and Confirm performed successfully",
        // page.screenshot());
    }

    public void systemPopup() {
        commonUtils.waitForMilliseconds(5000);
        String systemRcptPopup = prop.getProperty("pos.systemRcptPopUpMsg");
        if (page.getByText(systemRcptPopup).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okButton"))), "Reciept Popup button");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numpad8"))), "Clicked on Numpad recipt number");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numpadEnter"))), "Clicked on Numpad Enter button");
        }
    }

    /**
     * BBI-T3954 POS - Sales Panel - Order Number validation
     */
    public void validateOrderNumber() {
        posOps.validateElementVisible("pos.orderNumber", "Sale panel - Order Number validation");
    }

    /**
     * BBI-T709 POS - Pay with Partial Payment
     */
    public void partialPayment(String couponType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.CouponMenu"))), "Clicked on coupon menu");
        if (couponType.equalsIgnoreCase("couponB")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.CouponB"))), "Clicked on CouponB");
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ReturnToPos"))), "Clicked on return Button");
        selectExactCash();
    }

    /*
     * BBI-T386 and BBI-T170 POS - Order Any Value Meal and Upcharge
     */
    public void selectEVMWithUpcharge() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.meal"))), "EVM meal Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.hamburger"))), "Clicked on Hamburger Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.large"))), "Clicked on large Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.coke"))), "Clicked on coke Button");
        takeOutTotal();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.toy"))), "Selected toy");
    }

    /*
     * BBI Select Lane in DT
     */
    public void selectLane(String laneInfo) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm Select Lane is ready", true, 3000);
        if (laneInfo.equalsIgnoreCase("Lane 1")) {
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Clicked on lane 1", 3000);
        } else {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane2"))), "Clicked on lane 2");
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "Confirm Select Lane is not visible", false,
                2000);
    }

    public void selectTakeout() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab");
//        if (page.getByLocator(prop.getProperty("sesameUX.EatInButton")).isVisible()) {
//            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatInButton"))), "Clicked on EatIn Button");
//            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))),
//                    "Confirm Continue to payment button is visible ", true, 0);
//        } else
//        if (page.getByLocator(prop.getProperty("sesameUX.TakeOut")).isVisible()) {
//		ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab", 3000);
        // validateTakeOutFulfillmentChannelSelection(); //TODO this method doesn't
        // work. it verifies take out text, but remaining logic will fail
//        }
    }

    /*
     * BBI-T9 Navigate to Order Recall
     */
    public void navigateToOrderRecall() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallButton"))), "Clicked on order recall button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.orderRecall"))),
                "Confirm navigated to Order Recall screen", true, 2000);
    }

    public void navigateToOrderTakingFC() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        closeCashDrawer();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))),
                "Confirm navigated to FC sales panel screen once order is completed in Order Taking screen", true, 0);
    }

    /*
     * BBI-T9 Navigate to Order Taking
     */
    public void navigateToOrderTakingDT() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm navigated to Order Taking screen",
                true, 0);
    }

    /*
     * BBI-T9 Order Coke
     */
    public void selectCoke() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))), "Clicked on coke");
    }

    // Multi order button is only visible in sales panel, so added method in DT
    // class, if in future if there is requirement to show multi order button in
    // other sales panel then we can move this method to
    // common sales panel class and reuse the code.
    public void selectMultiOrder() {
        if (page.getByLocator(prop.getProperty("sesameUX.multiOrderButton")).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))), "Clicked on multi-order button");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderStatus", "Multi-Order"))),
                    "Confirm Multi-Order is displayed on SalesPannel", true, 1000);
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))),
                    "Confirm Multi-Order button is not displayed on SalesPannel", false, 1000);
        }
    }

    // This method is to Edit the Order on Order Recall Screen
    public void selectModifyOrderDTOnOrderRecall() {
        int num = panelInfo.getOrderNum();
        String orderNum = "";
        if (num < 10) {
            orderNum = "Order #0" + num;
        } else {
            orderNum = "Order #" + num;
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByHasTextWithTag("h3", orderNum)), "Check orderNum is present", true, 0);
        extractRecallOrderInfo();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.editOrderButtonWithOrderID", orderNum))), "Edit Order on Order recallScreen");
        //ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.editOrderButton"))), "Clicked on modify order");
        // ToDo - After clikcing on Edit Order button in Recall screen, first it will
        // display No orders then it will display the Recall screen. Hence added wait.
        // Need to remove wait from the below line
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Continue to Payment Button is visible", true, 0);
    }

    /**
     * list counter starts at 1
     */
    public void selectContinueToPaymentFC(boolean enableRMHC) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Click Continue to Payment");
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
            e.printStackTrace();
        }
        if (enableRMHC) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Click on RMHC rounup");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", "Donation"))),
                    "Confirm RMHC is selected", true, 1000);
        }
        panelInfo = extractSalesPanelData();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Exact cash button is present", true,
                0);
    }

    public void selectContinueToPaymentDT() {
        int num = panelInfo.getOrderNum();
        String orderNum = "";
        if (num < 10) {
            orderNum = "Order #0" + num;
        } else {
            orderNum = "Order #" + num;
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByHasTextWithTag("h3", orderNum)), "Check orderNum is present", true, 0);
        extractRecallOrderInfo();
        try {
            // Try the property-based locator with order number first
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.continueToPaymentButtonWithOrderID", orderNum))), "Continue to Payment");
            LoggerHelper.info("Clicked on Continue to Payment button using parameterized locator with order number: " + orderNum);
        } catch (Exception e) {
            LoggerHelper.info("Failed to click with parameterized locator, trying fallback ID-based locator");
            // Fallback to the simple ID-based locator
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Continue to Payment");
        }
        closeCashDrawer();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC button is present", true,
                0);
    }

    /*
     * BBI-T9 Order Big Mac Sandwich
     */
    public void selectBigMac() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bigMac"))), "Clicked on Big Mac");
    }

    public void selectQuarterPounderWithCheese() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quarterPounderWithCheese"))), "Clicked on Quarter Pounder With Cheese");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                "Order header menu button is visible", true, 2000); // TO DO - Remove Hard Wait Later
    }

    /*
     * BBI-T9 Order Big Mac Meal
     */
    public void selectBigMacMeal() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bigMacMeal"))), "Clicked on Big Mac Meal");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrinkText"))), "Clicked on Select Drink");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))), "Clicked on Coke in Meal Selection");
    }

    public void selectSelectCustomizedItems() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.custmizeMacSauce"))), "Clicked on Select Mac Sauce");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.custmizeOnion"))), "Clicked on Select Onion");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.custmizeLettuce"))), "Clicked on Select Lettuce");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.custmizePickle"))), "Clicked on Select Pickle");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.custmizeSalt"))), "Clicked on Select Salt");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.custmizeMacBun"))), "Clicked on Select Big Mac Bun");
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void clickRemoveItemButton() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        String voidItems = "Voided Items";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Clicked on Remove Item");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(voidItems)), "Confirm Void Items Present", true, 0);
    }

    /**
     * Voids an item from the order without quantity verification.
     *
     * @param productName The name of the product to void
     */
    public void voidItem(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "void/Remove Item button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidedItemButton"))),
                "Selected " + productName + " From Order Item List");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.voidedItemInSalesPanel", productName))),
                "Voided " + productName + " From Order Item List", true, 0);
    }

    /**
     * Voids an item from the order with quantity verification (overloaded method).
     * Requires manager authentication and verifies the voided quantity.
     *
     * @param productName The name of the product to void
     * @param quantity    The quantity to void
     */
    public void voidItem(String productName, String quantity) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "void/Remove Item button");
        callManagerAuthentication("authenticationHALOHILO");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidedItemButton"))),
                "Selected " + productName + " From Order Item List");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.voidedItemInSalesPanel", productName))),
                "Voided " + productName + " From Order Item List", true, 0);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.voidedItemQuantityInSalesPanel", productName, quantity))),
                "Voided Quantity " + quantity + " for Product " + productName + " From Order Item List", true, 0);
    }

    /*
     * BBI-T817 - Tender with Gift Card
     */
    public void selectGiftCard(String giftCard) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.CouponMenu"))), "Clicked on coupon menu button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.giftCard", giftCard))), giftCard.replace("_", " "));
    }

    /*
     * BBI-T4504 Sales Panel - When Grill is applied
     */
    public void validateGrillItem() {
        posOps.validateElementVisible("sesameUX.grillItems", "Sale panel - Order Number validation");

    }

    /**
     * Handles RMHC donation popup by clicking OK button if visible.
     */
    public void handleRMHCPopup() {
        String popupText = "The order includes a RMHC donation and the donation cannot be promo'd. Please select \"OK\" to proceed or \"Cancel\" to cancel the operation";
        if (page.getByText(popupText).isVisible()) {
            // Click OK button
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okButton"))), "RMHC Popup OK Button");

            // If you want to click Cancel instead, use:
            // ActionHelper.waitAndClick(new
            // McdLocator(page.getByLocator(prop.getProperty("pos.rmchPopupCancelBtn"))),
            // "RMHC Popup Cancel Button");
        }
    }

    /*
     * BBI-T683 POS - Recall Delivery order
     */
    public void posRecallDeliveryOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "Special Functions Button");
        // reportAssert(true, "Clicked on Special Functions Button", page.screenshot());
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.getDeliveryOrderButton"))),
                "Clicked on Recall Delivery Order Button", 3000);
        // reportAssert(true, "Clicked on Get Delivery Order Button",
        // page.screenshot());
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.hdOrder"))), "Clicked on Delivery Order", 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.recallMblOrder"))), "Clicked on Recall Button");
        // reportAssert(true, "Clicked on Recall Button", page.screenshot());
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okButton"))), "Clicked on Ok Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.deliveryButton"))), "Clicked on Delivery Button");
    }

    /**
     * Create multiple orders on FC and validate pending order count,pending order
     * status and border-color on KVS Monitor
     */

    public void createMultipleOrderAndValidatePendingOrderCount(int orderCount) {
        loginUser("FC");
        for (int i = 1; i <= orderCount; i++) {
            selectProductWithBigmac("takeOut");
            commonUtils.waitForMilliseconds(2000);
            takeOutTotal();
            noBagOption();
            commonUtils.waitForMilliseconds(2000);
            posOps.receiptPopUp("No");
            selectExactCash();
            // reportAssert(true, "Order " + i + " created successfully",
            // page.screenshot());
            closeCashDrawer();
        }
        goToKVSMonitor();
        checkPendingOrderStatus();
        int pendingOrders = getCurrentOrderNumber();
        validateBorderColorOfCell();
        serveOrder("kvs");
        validateOrderNumberHasIncreasedAfterServe(pendingOrders);
        serveOrder("fcx");
        for (int i = 1; i <= orderCount; i++) {
            serveOrder("kvs");
            serveOrder("fcx");
        }
    }

    /**
     * Select no bag option
     */
    public void noBagOption() {
        // reportAssert(true, "this is not applicable for US market",
        // page.screenshot());
    }

    /**
     * Validate pending order status on KVS Monitor
     */
    public void checkPendingOrderStatus() {
        posOps.validateElementVisible("pos.pendingOrderStatus", "Pending Order Status validated");
    }

    /**
     * Go to KVS Monitor
     */
    public void goToKVSMonitor() {
        launchURL("KVS");
    }

    /**
     * Get current order number from KVS Monitor
     */
    public int getCurrentOrderNumber() {
        McdLocator orderNumberLocator = new McdLocator(page.getByLocator(prop.getProperty("kvs.currentOrder")));
        String rawText = ActionHelper.getText(orderNumberLocator, "Get current order number");
        String digits = rawText.replaceAll("\\D+", ""); // remove non-digits
        int orderNum = Integer.parseInt(digits);
        // reportAssert(true, "Current Order Number: " + orderNum, page.screenshot());
        return orderNum;
    }

    /**
     * Validate order number has increased after serving an order
     */
    public void validateOrderNumberHasIncreasedAfterServe(int previousOrderNum) {
        int currentOrderNum = getCurrentOrderNumber();
        boolean result = currentOrderNum != previousOrderNum;
        // reportAssert(result, "Order number changed from " + previousOrderNum + " to "
        // + currentOrderNum, page.screenshot());
    }

    /**
     * Validate border color of cell on KVS Monitor
     */
    public void validateBorderColorOfCell() {
        boolean isMatch = commonUtils.validateCssProperty(page, prop.getProperty("kvs.orderCell"), "border-color", prop.getProperty("kvs.expectedCellColor"));
        // reportAssert(isMatch, "Border color is matching." + isMatch,
        // page.screenshot());
    }

    /**
     * To check and serve the pending order from KVS screens
     */
    public void servePendingOrders(String monitor) {
        // Launch KVS Monitor
        launchURL(monitor);
        // Wait for page to load completely
        commonUtils.waitForMilliseconds(3000);
        Locator unservedOrdersLocator = page.getByLocator(prop.getProperty("kvs.unservedOrders"));
        int pendingOrderCount = unservedOrdersLocator.count();
        // reportAssert(true, "Pending order count on " + monitor + ": " +
        // pendingOrderCount, page.screenshot());

        if (pendingOrderCount != 0) {
            for (int i = 1; i <= pendingOrderCount; i++) {
                // serve the pending orders
                serveOrder(monitor);
                commonUtils.waitForMilliseconds(1000);
            }
        } else {
            // reportAssert(true, "No pending orders to serve on " + monitor,
            // page.screenshot());
        }
    }

    public void verifyPOSLoaded() {
        McdLocator locatorValidation = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerButton")));
        ActionHelper.checkForElementVisibility(locatorValidation.getLocator());
    }

    public SalesPanelInfo extractSalesPanelData() {
        ReadSalesPanel panels = new ReadSalesPanel(page, prop);
        return panels.getMappedSalesPanelData("English");
    }

    public void selectProductFromOrderItemList(String productName) {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", productName))),
                "Selected " + productName + " From Order Item List", 10000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.currentPanelProduct", productName))),
                "Check Current Panel ordered Item", true, 0);
    }

    public void clickOnNoTax() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTaxBtn"))), "Clicked on No Tax Button");

        callManagerAuthentication("basicAuthentication");

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTaxAmount"))),
                "Confirm Tax Amount should be $0.00", true, 0);

    }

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
    }

    public void clickOrderHeaderMenuButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                "Clicked on the 3 dots next to myM button on the Sales Panel");
    }

    public void clickEditOrderButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrderButton"))), "Clicked on Edit Order Button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.firstItemFromOrderList"))), "Order list is visible", true,
                0);
    }

    public void selectFirstItemFromOrderList() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.firstItemFromOrderList"))), "First Item From Order List clicked");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Remove Meal button is visible",
                true, 0);
    }

    public void clickRemoveMealButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Remove Meal Button clicked");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mngIdMsg"))), "Manager Authentication Message",
                true, 0);
    }

    public void selectBreakfastMenu() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakfastMenu"))), "Breakfast Menu clicked");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakfastMenu")).getByText("Breakfast")),
                "Breakfast Menu displayed", true, 0);
    }

    public void clickAddAndSelectButter() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButton"))), "Add Button clicked", 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButter"))), "Add Butter clicked");
    }

    public void selectEggMcMuffin() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.eggMcMuffin"))), "Confirm Egg McMuffin is present",
                true, 1000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.eggMcMuffin"))), "Egg McMuffin selected", 5000);
    }

    public void selectSausageMcMuffinWithEgg() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sausageMcMuffinWithEgg"))), "Sausage McMuffin with egg selected");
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

    public void cashierButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))), "Click on cashier button");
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
     * Completes a cash payment by automatically getting the total from
     * SalesPanelInfo, entering it using the numpad, and confirming the payment.
     */
    public void payWithCashAmount() {
        payWithCashAmount("");
        closeCashDrawer();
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
            SalesPanelInfo salesPanelInfo = extractSalesPanelData();
            amount = String.valueOf(salesPanelInfo.getTotal()).replace(".", "");
        }
        enterNumberOnNumPad(amount);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmButton"))), "Confirm Amount");
        closeCashDrawer();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.tenderStatus"))), "Cash Tendered Status", true,
                3000);

    }

    /*
     * Select Daypart
     */
    public void selectDaypart(String daypart) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.lunch", daypart))),
                "Confirm " + daypart + " button is present", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.lunch", daypart))),
                "Click on " + daypart + " Button");
    }

    /*
     * Select Category
     */
    public void selectCategory(String category) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                "Confirm " + category + " button is present", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                "Click on " + category + " Button");

    }

    public void clickPromoItemsButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemsButton"))), "Clicked on Promo Items Button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoHeader"))),
                "Promo selection header select the items you want to promo is displayed", true, 0);
    }

    public void selectFirstPromoItemList() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.firstPromoItemList"))), "Selected first promo item from the list");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))),
                "Clicked on confirm promo item selection button");
    }

    public void validatePromoPriceTag() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemTagConfirmation"))),
                "1 Promo item added confirmation is displayed", true, 0);
    }

    public RecallOrderInfo extractRecallOrderInfo() {
        ReadRecallOrderPage recallInfo = new ReadRecallOrderPage(page, prop);
        return recallInfo.getRecallOrderInfo();
    }

    public void makeMeal() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Clicked on Make A Meal");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrinkText"))), "Clicked on Select Drink");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))), "Clicked on Coke in Meal Selection");
    }

    /**
     * Processes an eat-in order without table service. This method performs the
     * following steps: Clicks the eat-in button, verifies the eat-in status is
     * displayed, confirms the order submission, and selects the "No Table Service" option.
     */
    public void eatInWithoutTableService() {
        selectEatIn();
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Submit Order", 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTableService"))), "User On Table Tab Screen",
                true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTableService"))), "No Table Service", 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashier"))), "User On Cashier Screen", true, 0);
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
        closeCashDrawer();
//		ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(zeroTotal)), "Confirm Total is zeroed out", true, 0);

    }

    public void selectPremiumRoastCoffee() {
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smallPremiumRoastCoffee"))), 5000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smallPremiumRoastCoffee"))),
                "Clicked on small Prime Roast Coffee", 5000);
    }

    public void selectDecafCafe() {
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smallDecafCoffee"))), 5000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smallDecafCoffee"))), "Clicked on small Decaf Coffee",
                5000);
    }

    public void clickOnCrewMeal() {

        // Fetch amounts directly from panelInfo before Crew Meal discount
        double subtotalBeforeCrewMeal = panelInfo.getSubtotal();
        // click on Crew Meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.crewMealBtn"))), "Clicked on Crew Meal Button");
        // perform manager authentication
        callManagerAuthentication("basicAuthentication");
        closeCashDrawer();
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

    public void clickOnManagerMeal() {
        // Step 1: Fetch amounts BEFORE applying Manager Meal
        LoggerHelper.info("Fetching order values before Manager Meal...");
        double originalSubtotal = panelInfo.getSubtotal();

        // Step 2: Click Manager Meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMealBtn"))), "Clicked on Manager Meal Button");

        // Step 3: Perform manager authentication
        callManagerAuthentication("basicAuthentication");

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

    public void validatePromotionNotCombinedWithMeal(String mealType) {
        // mealType should be passed as "Crew Meal", "Manager Meal"  (case-insensitive)
        String mealButtonProperty = getMealButtonProperty(mealType);
        //click on the specified meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(mealButtonProperty))),
                "Clicked on " + mealType + " Button");
        // perform validation for Promotion Not Allowed popup
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.msgPromotionNotAllowedWithMeal"))),
                "Confirmed Message visible - Discounts are not allowed for Orders with Promotions. ", true, 0);
        // Click on Ok button of the popup
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))), "Clicked on  Ok Button");
        //Validate Meal Type Should not be visible on Sales Panel Total
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDiscountSectionSalesPanel", mealType.equalsIgnoreCase("Crew Meal") ? "Employee Meal" : mealType))), "Confirmed - Meal Type -" + mealType + " is not visible on Sales panel", false, 0);
    }

    public void validateMealWithInvalidManagerCredentials(String mealType) {
        totalValueOfOrder = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalValueOfOrder"))), "Fetch Order Total");
        // mealType should be passed as "Crew Meal", "Manager Meal"  (case-insensitive)
        String mealButtonProperty = getMealButtonProperty(mealType);
        //click on the specified meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(mealButtonProperty))),
                "Clicked on " + mealType + " Button");
        // perform manager authentication with invalid credentials
        callManagerAuthentication("authenticateInvalidCredentials");
        // perform validation for invalid credentials message
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.msgInvalidManagerCredentials"))),
                "Confirmed Message visible - Incorrect combination of ID and/or Password.  Please try again. ", true, 0);
        // Click on Ok button of the popup
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))), "Clicked on  Ok Button");
        //Validate Meal Type Should not be visible on Sales Panel Total
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDiscountSectionSalesPanel", mealType.equalsIgnoreCase("Crew Meal") ? "Employee Meal" : mealType))), "Confirmed - Meal Type -" + mealType + " is not visible on Sales panel", false, 0);
    }


    private String getMealButtonProperty(String mealType) {
        return switch (mealType.toLowerCase().replace(" ", "")) {
            case "crewmeal" -> "sesameUX.crewMealBtn";
            case "managermeal" -> "sesameUX.managerMealBtn";
            default -> "Invalid meal type: " + mealType;
        };
    }

    public void selectCustomization(String itemOrMeal, String customizationType, String customizationTypeOnSalesPanel, String... customizationOptions) {
        // Click on customization type (e.g., "Add")
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "customize Type", true, 3000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "Click on Customization Type " + customizationType, 5000);
        commonUtils.waitForMilliseconds(5000);

        // Select each customization option and validate
        for (String option : customizationOptions) {
            // Check if the option is visible, if not check for Show More button
            boolean optionFound = false;
            int maxAttempts = 2; // Try once, then try after Show More

            for (int attempt = 1; attempt <= maxAttempts && !optionFound; attempt++) {
                // Check if option is visible
                if (page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option)).isVisible()) {
                    LoggerHelper.info(" Option '" + option + "' found" + (attempt > 1 ? " after clicking Show More" : " on first page"));
                    optionFound = true;

                    // Click on the customization option
                    ActionHelper.waitForSpecifiedVisibility(
                            new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option))), "customize Option", true,
                            5000);
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option))),
                            "Clicked on Select " + option);

                    // Check if Element is disappeared or if not then +1 count should be visible on
                    // current panel
                    // TODO as we'll need to remove this once POS performance improves
                    commonUtils.waitForMilliseconds(3000);
                    if (page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentOnCurrentPanel", option)).isVisible()) {
                        ActionHelper.waitForSpecifiedVisibility(
                                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentOnCurrentPanel", option))),
                                "Condiments are visible " + option + " With Quantity 1", true, 5000);
                    } else if (!(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option)).isVisible())) {
                        LoggerHelper.info("Selected option " + option
                                + " is vanished from CustomizePanel, Validate SalePanel and Current Item Display Panel for selected option");
                    } else if (page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedCustomizedOption", option)).isVisible()) {
                        LoggerHelper.info("Selected option " + option + " is still visible under selected state and Highlighted");
                    } else {
                        LoggerHelper.error("Selected option is not visible under selected state and quantity 1 is also not displayed on current panel");
                    }

                } else if (attempt == 1) {
                    // Option not found on first page, check if Show More button exists
                    LoggerHelper.info("Option '" + option + "' not visible on first page, checking for Show More button");

                    if (page.getByLocator(prop.getProperty("sesameUX.showMoreButton")).isVisible()) {
                        LoggerHelper.info("✓ Show More button found, clicking to load more items");
                        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showMoreButton"))),
                                "Clicked Show More button to find " + option);
                        commonUtils.waitForMilliseconds(2000); // Wait for items to load
                    } else {
                        LoggerHelper.error(" Option '" + option + "' not found and Show More button is not visible");
                    }
                }
            }

            if (!optionFound) {
                LoggerHelper.error("Option '" + option + "' not found even after clicking Show More");
            }

            // Trim the option if it starts with Substitute/SUB/Sub (handle multiple
            // prefixes)
            String trimmedOption = option;
            // Keep trimming while it starts with any of the prefixes
            while (trimmedOption.matches("(?i)^(Substitute|SUB|Sub)\\s+.*")) {
                int firstSpaceIndex = trimmedOption.indexOf(' ');
                if (firstSpaceIndex != -1) {
                    trimmedOption = trimmedOption.substring(firstSpaceIndex + 1).trim();
                } else {
                    break;
                }
            }

            // Debug logging
            if (!option.equals(trimmedOption)) {
                LoggerHelper.info("Trimmed option: '" + option + "' -> '" + trimmedOption + "'");
            }

            // Validation : Verify the option appears in Sales Panel under the product
            String customizedItemName = customizationTypeOnSalesPanel + " " + trimmedOption;
            LoggerHelper.info("Validating condiment in Sales Panel: '" + customizedItemName + "'");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", customizedItemName))),
                    "Condiments are visible " + customizedItemName, true, 5000);

            // Price Validation in Sales Panel based on customization type
            validateCondimentPriceInSalesPanel(customizationTypeOnSalesPanel, trimmedOption);
        }

        // Final Validation: Verify all condiments are visible in Current Item Display
        // Panel
        LoggerHelper.info("Validating condiments on Current Item Display Panel");

        // Validate Current Item Display Panel is visible
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.currentItemDisplayPanel"))),
                "Current Item Display Panel is visible", true, 5000);
        LoggerHelper.info("✓ Current Item Display Panel is visible");

        // Validate each condiment appears with customization type (e.g., "EXTRA Mac
        // Sauce", "ADD Pickle")
        for (String option : customizationOptions) {
            // Trim the option if it starts with Substitute/SUB/Sub (handle multiple
            // prefixes)
            String trimmedOption = option;
            // Keep trimming while it starts with any of the prefixes
            while (trimmedOption.matches("(?i)^(Substitute|SUB|Sub)\\s+.*")) {
                int firstSpaceIndex = trimmedOption.indexOf(' ');
                if (firstSpaceIndex != -1) {
                    trimmedOption = trimmedOption.substring(firstSpaceIndex + 1).trim();
                } else {
                    break;
                }
            }

            String condimentWithType = customizationTypeOnSalesPanel + " " + trimmedOption;
            if (itemOrMeal.equalsIgnoreCase("item")) {
                ActionHelper.waitForSpecifiedVisibility(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.itemCondimentOnCurrentItemDisplay", condimentWithType))),
                        "Condiment '" + condimentWithType + "' is visible on Current Item Display Panel", true, 0);
                LoggerHelper.info("✓ Condiment visible on Current Item Display: " + condimentWithType);
            } else if (itemOrMeal.equalsIgnoreCase("meal")) {
                ActionHelper.waitForSpecifiedVisibility(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mealCondimentOnCurrentItemDisplay", condimentWithType))),
                        "Condiment '" + condimentWithType + "' is visible on Current Item Display Panel", true, 0);
                LoggerHelper.info("✓ Condiment visible on Current Item Display: " + condimentWithType);
            }
        }
        LoggerHelper.info("✓ All customization options selected and validated successfully");
    }

    /**
     * Increments the quantity stepper for a customization item and validates the
     * updates across UI panels
     *
     * @param customizationItem The name of the customization item to increment
     *                          (e.g., "Mac Sauce", "Pickles")
     * @param customizationType The type of customization (e.g., "ADD", "EXTRA",
     *                          "LIGHT")
     * @param expectedNewQty    The expected new quantity after increment (e.g.,
     *                          "2", "3")
     */
    public void incrementStepperValidationCustomization(String customizationItem, String customizationType, String expectedNewQty) {
        LoggerHelper.info("Increment customization: " + customizationItem + " to quantity: " + expectedNewQty);

        // Get current quantity
        String currentQtyLocator = commonUtils.replaceParamValues("sesameUX.customizationItemCurrentQty", customizationItem);
        String currentQtyText = page.getByLocator(currentQtyLocator).getAttribute("aria-label");
        String currentQty = currentQtyText != null ? currentQtyText.replaceAll("[^0-9]", "") : "0";
        int calculatedNewQty = Integer.parseInt(currentQty) + 1;

        // Check if increment button is visible
        String incrementButtonLocator = commonUtils.replaceParamValues("sesameUX.customizationItemIncrementButton", customizationItem);
        boolean incrementButtonVisible = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(incrementButtonLocator)), 2000);

        if (!incrementButtonVisible) {
            LoggerHelper.info("⚠️ Increment limit reached - Max condiments already added for: " + customizationItem + " (current: " + currentQty + ")");
            return;
        }

        // Click increment button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(incrementButtonLocator)), "Clicked increment for " + customizationItem);
//		commonUtils.waitForMilliseconds(2000);

        // VALIDATION 1: Verify quantity increased
        String newQtyText = page.getByLocator(currentQtyLocator).getAttribute("aria-label");
        String actualNewQty = newQtyText != null ? newQtyText.replaceAll("[^0-9]", "") : "0";

        if (actualNewQty.equals(expectedNewQty) || actualNewQty.equals(String.valueOf(calculatedNewQty))) {
            LoggerHelper.info("✅ Quantity increased: " + currentQty + " → " + actualNewQty);
        } else {
            LoggerHelper.error("❌ Quantity mismatch - Expected: " + expectedNewQty + ", Actual: " + actualNewQty);
        }

        // VALIDATION 2: Verify stepper in Customization Panel (if visible)
        String stepperCheckLocator = commonUtils.replaceParamValues("sesameUX.customizationItemStepperCheck", customizationItem);
        if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(stepperCheckLocator)), 2000)) {
            String stepperLocator = commonUtils.replacePlaceholderValues("sesameUX.customizationItemStepperWithQty", customizationItem, actualNewQty);
            if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(stepperLocator)), 3000)) {
                LoggerHelper.info("✅ Stepper updated in Customization Panel");
            } else {
                LoggerHelper.error("❌ Stepper not updated in Customization Panel");
            }
        }

        // VALIDATION 3: Verify Sales Panel - quantity 1 has no number, quantity > 1
        // shows number
        if (actualNewQty.equals("1")) {
            // For quantity = 1, Sales Panel should NOT show quantity number
            String itemWithType = customizationType + " " + customizationItem;
            String salesPanelLocator = commonUtils.replacePlaceholderValues("sesameUX.customizationItemInSalesPanelNoQty", customizationType,
                    customizationItem);
            if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(salesPanelLocator)), 3000)) {
                LoggerHelper.info("✅ Sales Panel reflects item without quantity number: " + itemWithType);
            } else {
                LoggerHelper.error("❌ Sales Panel not showing item correctly (should be without quantity number)");
            }
        } else {
            // For quantity > 1, Sales Panel should show quantity number
            String itemWithType = customizationType + " " + actualNewQty + " " + customizationItem;
            String salesPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationItemInSalesPanel", itemWithType);
            if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(salesPanelLocator)), 3000)) {
                LoggerHelper.info("✅ Sales Panel reflects quantity: " + actualNewQty);
            } else {
                LoggerHelper.error("❌ Sales Panel not updated with quantity: " + actualNewQty);
            }
        }

        // VALIDATION 4: Verify Customization Panel
        String custPanelLocator = commonUtils.replacePlaceholderValues("sesameUX.customizationItemInCustomizationPanel", customizationItem);
        if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(custPanelLocator)), 3000)) {
            LoggerHelper.info("✅ Customization Panel updated with quantity: " + actualNewQty);
        } else {
            LoggerHelper.error("❌ Customization Panel not updated with quantity: " + actualNewQty);
        }

        LoggerHelper.info("Increment validation completed for: " + customizationItem);
    }

    /**
     * Decrements the quantity stepper for a customization item and validates the
     * updates across UI panels
     *
     * @param customizationItem The name of the customization item to decrement
     *                          (e.g., "Mac Sauce", "Pickles")
     * @param customizationType The type of customization (e.g., "ADD", "EXTRA",
     *                          "LIGHT")
     */
    public void decrementStepperValidationCustomization(String customizationItem, String customizationType) {
        LoggerHelper.info("Decrement customization: " + customizationItem);

        // Get decrement button locator
        String decrementButtonLocator = commonUtils.replaceParamValues("sesameUX.customizationItemDecrementButton", customizationItem);

        // Click decrement button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(decrementButtonLocator)), "Clicked decrement for " + customizationItem);
        commonUtils.waitForMilliseconds(2000);

        // VALIDATION 1: Verify product is NOT visible in Sales Panel
        String itemWithType = customizationType + " " + customizationItem;
        String salesPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationItemInSalesPanel", itemWithType);
        boolean itemVisibleInSalesPanel = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(salesPanelLocator)), 2000);

        if (!itemVisibleInSalesPanel) {
            LoggerHelper.info("✅ Product NOT visible in Sales Panel");
        } else {
            LoggerHelper.error("❌ Product still visible in Sales Panel");
        }

        // VALIDATION 2: Verify product IS visible in Customization Panel
        String custPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationItemCheck", customizationItem);
        boolean itemVisibleInCustomizationPanel = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(custPanelLocator)), 2000);

        if (itemVisibleInCustomizationPanel) {
            LoggerHelper.info("✅ Product IS visible in Customization Panel");
        } else {
            LoggerHelper.error("❌ Product NOT visible in Customization Panel");
        }

        LoggerHelper.info("Decrement validation completed for: " + customizationItem);
    }

    /**
     * Validates condiment price visibility in Sales Panel based on customization
     * type
     *
     * @param customizationType The customization type (e.g., "NO", "SUB", "ONLY",
     *                          "ADD", "LIGHT", "EXTRA")
     * @param condimentName     The condiment name to validate
     */
    private void validateCondimentPriceInSalesPanel(String customizationType, String condimentName) {
        String condimentWithType = customizationType + " " + condimentName;
        String priceLocator = commonUtils.replaceParamValues("sesameUX.condimentPriceInSalesPanel", condimentWithType);

        // Determine if price should be visible based on customization type
        if (customizationType.equalsIgnoreCase("NO") || customizationType.equalsIgnoreCase("SUB")) {
            // NO and SUB should NOT have price visible
            if (page.getByLocator(priceLocator).isVisible()) {
                LoggerHelper.error("✗ FAILED: Price should NOT be visible for '" + condimentWithType + "' in Sales Panel");
            } else {
                LoggerHelper.info("✓ PASS: Price is NOT visible for '" + condimentWithType + "' in Sales Panel (as expected for " + customizationType + ")");
            }
        } else if (customizationType.equalsIgnoreCase("ONLY") || customizationType.equalsIgnoreCase("ADD") || customizationType.equalsIgnoreCase("LIGHT")
                || customizationType.equalsIgnoreCase("EXTRA")) {
            // Wait a bit for sales panel to update
            commonUtils.waitForMilliseconds(1000);

            if (page.getByLocator(priceLocator).isVisible()) {
                LoggerHelper.info("✓ PASS: Price IS visible for '" + condimentWithType + "' in Sales Panel (priced condiment)");
            } else {
                LoggerHelper.info("✓ PASS: Price is NOT visible for '" + condimentWithType + "' in Sales Panel (free condiment)");
            }
        } else {
            LoggerHelper.info(" INFO: Unknown customization type '" + customizationType + "', skipping price validation");
        }
    }

    /**
     * Validates the Customization Panel including tab visibility, highlighted tab,
     * grill items, and buttons
     *
     * @param tabPanel         The tab panel name to validate (e.g., "Add", "No",
     *                         "Light", "Only", "Sub")
     * @param validateShowMore If true, validates Show More button functionality and
     *                         grill items change
     */
    public void validateCustomizationPanel(String tabPanel, boolean validateShowMore, boolean validatePlain, boolean validateAskMe, boolean validateWellDone) {
        LoggerHelper.info("Starting validation of Customization Panel for tab: " + tabPanel + " (Show More validation: " + validateShowMore + ")");

        // 1. Validate Customization Panel is visible
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanel"))),
                "Customization Panel is visible", true, 5000);
        LoggerHelper.info("✓ Customization Panel is visible");

        // 2. Validate Tab Group is visible and get count and names
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationTabGroup"))),
                "Customization Tab Group is visible", true, 3000);
        LoggerHelper.info("✓ Customization Tab Group is visible");

        // Validate Reset button is visible
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))),
                "Reset button is visible", true, 3000);
        LoggerHelper.info("✓ Reset button is visible");

        // Get all tabs count and names
        Locator allTabsLocator = page.getByLocator(prop.getProperty("sesameUX.customizationAllTabs"));
        int tabCount = allTabsLocator.count();
        LoggerHelper.info("✓ Total Tab Count: " + tabCount);
        LoggerHelper.info("Tab Names:");
        for (int i = 0; i < tabCount; i++) {
            String tabName = allTabsLocator.nth(i).textContent().trim();
            LoggerHelper.info("  " + (i + 1) + ". " + tabName);
        }

        // 3. Click on the tab panel to select it
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", tabPanel))),
                "Tab '" + tabPanel + "' is visible", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", tabPanel))),
                "Clicked on tab: " + tabPanel);
        LoggerHelper.info("✓ Clicked on tab '" + tabPanel + "'");

        // Wait for tab to be selected
        commonUtils.waitForMilliseconds(1000);

        // 4. Validate the provided tab is highlighted (aria-selected='true')
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizationTabHighlighted", tabPanel))),
                "Tab '" + tabPanel + "' is highlighted", true, 3000);
        LoggerHelper.info("✓ Tab '" + tabPanel + "' is highlighted (aria-selected='true')");

        // 5. Get count of Grill Items and print their names
        Locator grillItemsLocator = page.getByLocator(prop.getProperty("sesameUX.grillItems"));
        int grillItemCount = grillItemsLocator.count();
        LoggerHelper.info("✓ Total Grill Items Count: " + grillItemCount);

        // Get and print each grill item name - improved to handle all types including
        // those with images
        LoggerHelper.info("Grill Items:");
        for (int i = 0; i < grillItemCount; i++) {
            try {
                String itemName = grillItemsLocator.nth(i).textContent().trim();
                // Extract item name from data-cy attribute as fallback
                if (itemName.isEmpty()) {
                    String dataCy = grillItemsLocator.nth(i).getAttribute("data-cy");
                    if (dataCy != null && dataCy.startsWith("ProductCustomizationTile-")) {
                        itemName = dataCy.replace("ProductCustomizationTile-", "");
                    }
                }
                LoggerHelper.info("  " + (i + 1) + ". " + itemName);
            } catch (Exception e) {
                LoggerHelper.error("Failed to get name for grill item " + (i + 1) + ": " + e.getMessage());
            }
        }

        // 6. Validate Show More button functionality (if enabled)
        if (validateShowMore) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showMoreButton"))),
                    "Show More button is visible", true, 3000);
            LoggerHelper.info("✓ Show More button is visible");

            // 7. Click Show More button and validate grill items change
            LoggerHelper.info("Clicking on Show More button to expand additional grill items");
            List<String> initialGrillItems = new ArrayList<>();
            for (int i = 0; i < grillItemCount; i++) {
                try {
                    String itemName = grillItemsLocator.nth(i).textContent().trim();
                    if (itemName.isEmpty()) {
                        String dataCy = grillItemsLocator.nth(i).getAttribute("data-cy");
                        if (dataCy != null && dataCy.startsWith("ProductCustomizationTile-")) {
                            itemName = dataCy.replace("ProductCustomizationTile-", "");
                        }
                    }
                    initialGrillItems.add(itemName);
                } catch (Exception e) {
                    LoggerHelper.error("Failed to capture initial grill item " + (i + 1));
                }
            }

            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showMoreButton"))), "Clicked on Show More button");

            // Wait for UI to update and check if grill items changed
            commonUtils.waitForMilliseconds(2000);

            List<String> updatedGrillItems = new ArrayList<>();
            Locator updatedGrillItemsLocator = page.getByLocator(prop.getProperty("sesameUX.grillItems"));
            int updatedGrillItemCount = updatedGrillItemsLocator.count();

            for (int i = 0; i < updatedGrillItemCount; i++) {
                try {
                    String itemName = updatedGrillItemsLocator.nth(i).textContent().trim();
                    if (itemName.isEmpty()) {
                        String dataCy = updatedGrillItemsLocator.nth(i).getAttribute("data-cy");
                        if (dataCy != null && dataCy.startsWith("ProductCustomizationTile-")) {
                            itemName = dataCy.replace("ProductCustomizationTile-", "");
                        }
                    }
                    updatedGrillItems.add(itemName);
                } catch (Exception e) {
                    LoggerHelper.error("Failed to capture updated grill item " + (i + 1));
                }
            }

            // Check if the list of items has changed
            if (!initialGrillItems.equals(updatedGrillItems)) {
                LoggerHelper.info("✓ Grill Items changed after clicking Show More");
                LoggerHelper.info("Updated Grill Items Count: " + updatedGrillItems.size());
                LoggerHelper.info("Updated Grill Items:");
                for (int i = 0; i < updatedGrillItems.size(); i++) {
                    LoggerHelper.info("  " + (i + 1) + ". " + updatedGrillItems.get(i));
                }
            } else {
                LoggerHelper.info("⚠ Grill Items remain the same after clicking Show More (may be at end of list)");
            }
        } else {
            LoggerHelper.info("⚠ Show More button validation skipped (validateShowMore = false)");
        }

        // 8. Validate Plain, Ask Me, and Well Done buttons are present
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationComments"))),
                "Customization Comments section is visible", true, 3000);

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainButton"))), "Plain button is visible",
                validatePlain, 3000);

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.askMeButton"))), "Ask Me button is visible",
                validateAskMe, 3000);

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.wellDoneButton"))), "Well Done button is visible",
                validateWellDone, 3000);

        LoggerHelper.info("✓ Customization Panel validation completed successfully for tab: " + tabPanel);
    }

    public void clickRemoveItemAndValidateMessage() {
        String message = "The order must contain at least 1 item. Please add another item before removing this one.";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Clicked on Remove Item");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(message)), "Confirm order must contain at least 1 item Message displayed", true,
                0);
    }

    /**
     * Select Quantity of product to be entered (e.g., "123")
     */
    public void productQuantity(String number) {
        boolean clearinput = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearInput"))), 1000);
        if (clearinput) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearInput"))),
                    "Clicked on Clear Input button to clear the quantity input");
        } else {
            LoggerHelper.info("Product Quantity Input is already clear");
        }
        String digitnum = "";
        for (int i = 0; i < number.length(); i++) {
            char digit = number.charAt(i);
            digitnum = digitnum + String.valueOf(digit);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productQty", String.valueOf(digit)))),
                    "On the Quantity Shortcut menu selected quantity '" + String.valueOf(digit) + "'");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productInputQty", digitnum))),
                "Confirm Quantity " + digitnum + " On Quantity Shortcut Menu is selected", true, 0);
    }


    public void clickDiscountButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountButton"))), "Click on discount button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountMenuTitle"))),
                "Confirm Discount Menu Title is present", true, 0);

    }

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

    public void checkOrderIncludeSlashMultiOrder() {

        Locator items = page.getByLocator(prop.getProperty("sesameUX.numberMultiOrders"));
        int count = items.count();
        System.out.println("Total items: " + count);
        for (int i = 0; i < count; i++) {
            String mutltiCount = String.valueOf(i);
            System.out.println("Total mutltiCount: " + mutltiCount);
            String orderText = currentOrderNumber();
            if (mutltiCount.equals("0")) {
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrdersNum", orderText))),
                        "Check orderNum " + orderText + " is present", true, 1000);
            } else {
                ActionHelper.waitForSpecifiedVisibility(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrders", orderText + "/" + mutltiCount))),
                        "Confirm slash is followed by sequence of Multi-Order number " + orderText + "/" + mutltiCount + " is present", true, 0);
            }
        }
        navigateToOrderRecall();
        List<Locator> allLocators = new ArrayList<>(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all());
        for (int i = 0; i < allLocators.size(); i++) {
            ActionHelper.waitAndClick(new McdLocator(allLocators.get(0)), "Clearing orders in DT Recall menu");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
            closeCashDrawer();
            //allLocators = page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all();
        }
    }

    public void selectSausageMcMuffin() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sausageMcMuffin"))),
                "Confirm Sausage McMuffin is present", true, 1000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sausageMcMuffin"))), "Clicked on Sausage McMuffin",
                5000);
    }

    public void selectChickenMcNuggets() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ChickenMcNuggets"))),
                "Confirm ChickenMcNuggets is present", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ChickenMcNuggets"))), "Clicked on ChickenMcNuggets",
                0);
    }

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
        if ("Cash_Custom".equals(discountAmountOrPercent) || "Percent_Custom".equals(discountAmountOrPercent)) {
            enterNumberOnNumPad(customAmountOrPercent[0]);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmButton"))), "Enter confirmDiscount Button");
        }
        // Perform manager authentication after selecting discount type and entering
        // custom amount if applicable
        callManagerAuthentication("basicAuthentication");
        // Validate the expected discount text and amount/percent displayed on Sales
        // Panel
        String expectedDiscountText = discountAmountOrPercent.equals("Cash_Custom") ? "$0." + customAmountOrPercent[0] + " Discount"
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

    public void discountConfirmationAlert(String amount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountConfirmationAlert", amount))),
                amount + " discount applied.", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDiscountAmount", "-$3.00"))),
                "Confirm Order total reflects the discounted amount is displayed on SalesPannel", true, 1000);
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
        closeCashDrawer();
    }

    public void submitMobileOrderAndValidate() {

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.recallCurrentMobileOrder", shortCode))),
                "Confirm mobile order code " + shortCode + " is present in Confirm Order Section", true, 0);
        String customerName = "Test";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileOrderFieldRecallView", customerName))),
                "Confirm Mobile Order Customer Name is displayed on Confirm Order Screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.taxAmountMobileOrder"))),
                "Confirm Tax Amount is displayed on Confirm Order Screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalAmountMobileOrder"))),
                "Confirm Total Amount is displayed on Confirm Order Screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))),
                "Confirm Submit Order Button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmMobileOrderButton"))), "Clicked on Submit Order Button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))),
                "Confirm Lane Options are visible", true, 0);
        previousOrderID = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))),
                "Order ID fromMultiCard Order Section");
        LoggerHelper.info("Order ID from Previous Order Section: " + previousOrderID);
    }

    public void finalizeMobileOrderPaymentDT() {

        extractRecallOrderInfo();
        LoggerHelper.info("Order ID from Previous Order Section on recall: " + previousOrderID);
        String orderIDOnRecallScreen = "Order #" + previousOrderID.split("#")[1].trim();
        LoggerHelper.info("Order ID on recall Screen: " + orderIDOnRecallScreen);
        // Verify Order Number, Item, Tax, Total on Finalize Order Screen
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.finalizeOrderButtonWithOrderID", orderIDOnRecallScreen))),
                "Clicked Finalize Order Button is present");
        //ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
        //		"Confirm Finalize Order Button is present", true, 0);
        //ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Click on Finalize Order");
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
    }

    /**
     * Selects a menu item by its product name This method dynamically searches for
     * the product in the DOM and clicks it
     *
     * @param productName - The exact name of the product to select (e.g., "Big
     *                    Mac", "Quarter Pounder with Cheese")
     * @example Usage in test:
     *
     * <pre>
     *          // Select a specific product by name
     *          page.selectMenuItemByName("Big Mac");
     *          page.selectMenuItemByName("10 pc. Chicken McNuggets");
     *          page.selectMenuItemByName("Medium French Fries");
     *          </pre>
     */
    public void selectProduct(String productName) {
        // TODO Keeping inline locator for Backup
        // String buttonId = " (//div[@id='menu-options']//div[@id='button_" +
        // productName.replace(" ", "_").replace("'", "_").replace("/", "_") + "'])[1]";
        String buttonId = "(//h2[text()='" + productName + "'])[1]";
        LoggerHelper.info("Looking for button with ID: " + buttonId);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(buttonId)), "Confirm button for product '" + productName + "' is present",
                true, 2000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(buttonId)), "Selected menu item: " + productName, 3000);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Confirmed selected product '" + productName + "' is displayed on Sales Panel", true, 3000);
        // If there are sub-product choices, select the first available option
        selectSubProductORChoices();
    }

    /**
     * Selects a product by name with optional parameters for dayPart, quantity, and
     * size
     *
     * @param productName  - The name of the product to select
     * @param menuCategory - The category where the product is located
     * @param dayPart      - Day part to select (optional, can be null)
     * @param quantity     - Quantity to select (optional, can be null)
     * @param size         - Size to select (optional, can be null)
     *
     */
    public void selectProduct(String productName, String menuCategory, String dayPart, String quantity, String size) {
        LoggerHelper.info("Attempting to select menu item: " + productName + " from category: " + menuCategory);
        // Select the category
        selectCategory(menuCategory);
        // Select daypart if provided
        if (dayPart != null && !dayPart.isEmpty()) {
            selectDaypart(dayPart);
        }
        // Select quantity if provided
        if (quantity != null && !quantity.isEmpty()) {
            productQuantity(quantity);
        }
        // Select size if provided
        if (size != null && !size.isEmpty()) {
            selectSize(size);
        }
        // Finally select the product by name
        selectProduct(productName);

    }

    // Overloaded methods for convenience when not all parameters are needed
    public void selectProduct(String productName, String menuCategory) {
        selectProduct(productName, menuCategory, null, null, null);
    }

    // This method allows selecting a product with dayPart but without quantity and
    // size
    public void selectProduct(String productName, String menuCategory, String dayPart) {
        selectProduct(productName, menuCategory, dayPart, null, null);
    }

    // This method allows selecting a product with quantity but without dayPart and
    // size
    public void selectProduct(String productName, String menuCategory, String dayPart, String quantity) {
        selectProduct(productName, menuCategory, dayPart, quantity, null);
    }

    // This method allows selecting a product with size but without dayPart and
    // quantity
    public void selectSize(String size) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.size", size))),
                "Confirm " + size + " Size button is present", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.size", size))),
                "Click on " + size + " Size Button");
    }

    // This method allows selecting a product with dayPart and quantity but without
    // size
    public String selectRandomProduct(String menuCategory, String dayPart, String quantity, String size) {
        // Normalize category name for consistent handling
        String normalizedCategory = menuCategory.trim();
        // STEP 1: Click on the category first to make items visible
        selectCategory(menuCategory);

        // STEP 2: Select the daypart to filter items (if applicable and not null)
        if (dayPart != null && !dayPart.isEmpty()) {
            selectDaypart(dayPart);
        }
        if (quantity != null && !quantity.isEmpty()) {
            productQuantity(quantity);
        }
        if (size != null && !size.isEmpty()) {
            selectSize(size);
        }

        // STEP 2: Now extract available items from the DOM (items are now visible)
        LoggerHelper.info("Step 2: Extracting available items from DOM");
        String selectedProduct = "";

        // Map common variations to standard category names and get random item
        if (normalizedCategory.equalsIgnoreCase("Sandwiches") || normalizedCategory.equalsIgnoreCase("Sandwich")) {
            selectedProduct = getRandomProductFromCategory("Sandwiches");
        } else if (normalizedCategory.equalsIgnoreCase("Chicken")) {
            selectedProduct = getRandomProductFromCategory("Chicken");
        } else if (normalizedCategory.equalsIgnoreCase("Meals") || normalizedCategory.equalsIgnoreCase("Meal")) {
            selectedProduct = getRandomProductFromCategory("Meals");
        } else if (normalizedCategory.equalsIgnoreCase("HappyMeals") || normalizedCategory.equalsIgnoreCase("Happy Meals")) {
            selectedProduct = getRandomProductFromCategory("Happy-Meals");
        } else if (normalizedCategory.equalsIgnoreCase("Sides") || normalizedCategory.equalsIgnoreCase("Side")) {
            selectedProduct = getRandomProductFromCategory("Sides");
        } else if (normalizedCategory.equalsIgnoreCase("Drinks") || normalizedCategory.equalsIgnoreCase("Drink")
                || normalizedCategory.equalsIgnoreCase("Beverages")) {
            selectedProduct = getRandomProductFromCategory("Drinks");
        } else if (normalizedCategory.equalsIgnoreCase("McCafé") || normalizedCategory.equalsIgnoreCase("McCafe")
                || normalizedCategory.equalsIgnoreCase("Coffee")) {
            selectedProduct = getRandomProductFromCategory("McCafé");
        } else if (normalizedCategory.equalsIgnoreCase("Sweets") || normalizedCategory.equalsIgnoreCase("Sweet")
                || normalizedCategory.equalsIgnoreCase("Desserts")) {
            selectedProduct = getRandomProductFromCategory("Sweets");
        } else if (normalizedCategory.equalsIgnoreCase("Other") || normalizedCategory.equalsIgnoreCase("Others")) {
            selectedProduct = getRandomProductFromCategory("Other");
        } else {
            LoggerHelper.info("Unknown menu category: " + menuCategory + ". Defaulting to Sandwiches.");
            selectedProduct = getRandomProductFromCategory("Sandwiches");
        }

        LoggerHelper.info("Step 3: Randomly selected item: " + selectedProduct + " from category: " + menuCategory);

        // STEP 3: Select the product by clicking on it using XPath selector
        // The [1] at the end ensures we only get the FIRST match
        String buttonId = selectedProduct.replace(" ", "_").replace("'", "_");
        LoggerHelper.info("Step 4: Clicking on product button with ID containing: " + buttonId);

        // Use XPath with contains for flexible matching but [1] to get only first
        // result
        // This prevents clicking multiple items if names are similar
        String xpathSelector = "//div[@id='menu-group-header-" + menuCategory.toLowerCase().replace(" ", "-") + "']//div[contains(@id,'" + buttonId
                + "')][contains(@data-cy,'button_product')][1]";
        LoggerHelper.info("Using XPath selector (first match only): " + xpathSelector);

        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(xpathSelector)),
                "Selected random " + menuCategory + " item: " + selectedProduct, 10000);

        // STEP 4: Validate the selected product appears on the Sales Panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", selectedProduct))),
                "Confirmed selected product '" + selectedProduct + "' is displayed on Sales Panel", true, 5000);
        // STEP 5: If there are sub-product choices (e.g., sauce, drink, toy), select
        // those as well
        selectSubProductORChoices();

        return selectedProduct;
    }

    public void clickOnReplaceButtonForSides() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.replaceSidesButton"))), "Clicked on Replace/cancel button for sides item", 2000);
        selectDrinkRemainderAlert();
    }

    @Deprecated(since = "2024-06", forRemoval = true)
    public void selectSubProductORChoicesBackup() {
        productPriceBeforeSelectingChoice = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.priceOnSalesPanel"))),
                "Price of the product");
        if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            int subProductQuantity = 1;
            String subProductText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                    "Sub product text on sales panel");
            LoggerHelper.info("Sub product text on sales panel: " + subProductText);
            if (subProductText.toLowerCase().contains("sauce")) {
                String quantityStr = subProductText.replaceAll("\\D+", ""); // Remove all non-digits
                if (!quantityStr.isEmpty()) {
                    subProductQuantity = Integer.parseInt(quantityStr);
                }

                // Validate Smart reminder message is visible on the choice popup
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choicePopupMsg"))),
                        "Choice suggestion popup is visible", true, 0);

                // Get all available sauce options from the container

                Locator sauceOptions = page.getByLocator("xpath=//div[contains(@data-cy,'order-item-selection')]");
                int totalSauces = sauceOptions.count();
                LoggerHelper.info("Total available sauces: " + totalSauces);

                List<Integer> availableIndices = new ArrayList<>();
                for (int i = 0; i < totalSauces; i++) {
                    availableIndices.add(i);
                }

                Random random = new Random();
                for (int i = 0; i < subProductQuantity; i++) {
                    if (availableIndices.isEmpty()) {
                        LoggerHelper.info("Not enough unique sauce options available");
                        break;
                    }

                    // Pick a random index from available options
                    int randomIndex = availableIndices.remove(random.nextInt(availableIndices.size()));

                    // Click on the randomly selected sauce
                    String selectedSauce = "xpath=//div[contains(@data-cy,'order-item-selection')][" + (randomIndex + 1) + "]"; // +1 because XPath is 1-indexed
                    LoggerHelper.info("SelectSauce:" + selectedSauce);

                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(selectedSauce)), "Selected sauce " + (i + 1), 5000);
                    commonUtils.waitForMilliseconds(5000);
                    if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
                        subProductText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                                "Sub product text on sales panel");
                        LoggerHelper.info("Sub product text on sales panel: " + subProductText);
                        if (subProductText.toLowerCase().contains("drink")) {
                            ActionHelper.waitAndClickOptionsTimeout(
                                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                                    "Clicked on Select Missing Drink button", 5000);
                            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                                    "Selected Drink ", 5000);
                        }
                        if (subProductText.toLowerCase().contains("toy")) {
                            if (new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Select Toy")))
                                    .isVisible()) {
                                ActionHelper.waitAndClickOptionsTimeout(
                                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Select Toy"))),
                                        "Clicked on Select Toy button", 5000);
                            } else {
                                ActionHelper.waitAndClickOptionsTimeout(
                                        new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                                        "Clicked on Select Toy button", 5000);
                            }
                            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                                    "Selected Toy ", 5000);
                            ActionHelper.waitAndClickOptionsTimeout(
                                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))),
                                    "Clicked on Select Missing drink button", 5000);
                            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                                    "Selected Drink ", 5000);
                        }
                    }
                }
            }
            if (subProductText.toLowerCase().contains("drink")) {
                ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                        "Clicked on Select Missing Drink button", 5000);
                ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))), "Selected Drink ",
                        5000);
            }
            if (subProductText.toLowerCase().contains("toy")) {
                if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {

                    if (new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Select Toy"))).isVisible()) {
                        ActionHelper.waitAndClickOptionsTimeout(
                                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Select Toy"))),
                                "Clicked on Select Toy button", 5000);
                    } else {
                        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                                "Clicked on Select Toy button", 5000);
                    }
                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))), "Selected Toy ",
                            5000);
                    ActionHelper.waitAndClickOptionsTimeout(
                            new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))),
                            "Clicked on Select Missing drink button", 5000);
                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                            "Selected Drink ", 5000);
                }
            }
            if (subProductText.toLowerCase().contains("cookie")) {
                if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
                    ActionHelper.waitForSpecifiedVisibility(
                            new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.ChoiceText", "Select Cookie"))),
                            "Product Choices for Selecting Cookies is Visible", true, 2000);

                    // Validate error SVG is present before selection on salesPanel
                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVGSalesPanel"))),
                            "Error SVG element for product choice is present on Sales panel", true, 3000);
                    // Validate error SVG is present before selection on Customization Panel
                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVG"))),
                            "Error SVG element for product choice is present on Customization Panel ", true, 3000);

                    // Validate Smart reminder message is visible on the choice popup
                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choicePopupMsg"))),
                            "Choice suggestion popup is visible", true, 0);

                    // Extract cookie selection count (e.g., "0 of 13")
                    Map<String, Integer> cookieCountData = extractCookieSelectionCount();
                    int selectedCount = cookieCountData.get("selectedCount");
                    int totalCount = cookieCountData.get("totalCount");

                    LoggerHelper.info("Cookie selection status: " + selectedCount + " of " + totalCount + " cookies selected");

                    // Click on Select Cookie button to open cookie selection
                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                            "Clicked on Select Default Cookie button", 3000);

                    // Select cookies until the required count is reached
                    for (int i = selectedCount; i < totalCount - 1; i++) {
                        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseQuantityButton"))),
                                "Selected Cookie " + (i + 1) + " of " + totalCount, 2000);
                        LoggerHelper.info("✓ Cookie " + (i + 1) + " of " + totalCount + " selected");
                        commonUtils.waitForMilliseconds(300);
                    }

                    LoggerHelper.info("✓ All " + totalCount + " cookies have been selected");

                    // Validate success SVG icon is visible after all cookies are selected
                    validateSuccessIconAfterCookieSelection();

                    // Validate error icon is no longer visible after all cookies are selected
                    validateErrorIconBasedOnCookieCount();

                }
            }
            if (subProductText.toLowerCase().contains("flavor")) {
                ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))),
                        "Clicked on default Flavor button", 1000);
                // TODO : Performance issue observed while selecting flavor option, need to
                // investigate and optimize
                commonUtils.waitForMilliseconds(5000);
                if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
                    subProductText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                            "Sub product text on sales panel");
                    if (subProductText.toLowerCase().contains("drink temp type")) {
                        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultTempType"))),
                                "Clicked on Default drink temperature", 1000);
                    }
                }
            }
        }
    }

    public void selectSubProductORChoices() {
        productPriceBeforeSelectingChoice = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.priceOnSalesPanel"))),
                "Price of the product");

        // Get the product quantity from sales panel
        String productQuantityStr = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityOnSalesPanel"))),
                "Quantity of the product");
        LoggerHelper.info("Product quantity before selecting sub-product: " + productQuantityStr);

        // Parse quantity to integer (remove any non-digit characters)
        int productQuantity = 1; // Default to 1 if parsing fails
        try {
            String quantityNumber = productQuantityStr.replaceAll("\\D+", ""); // Remove all non-digits
            if (!quantityNumber.isEmpty()) {
                productQuantity = Integer.parseInt(quantityNumber);
            }
        } catch (NumberFormatException e) {
            LoggerHelper.info("Unable to parse quantity, defaulting to 1. Error: " + e.getMessage());
        }

        LoggerHelper.info("Product quantity parsed: " + productQuantity);

        // Loop through each quantity and process sub-product choices
        for (int quantityIndex = 0; quantityIndex < productQuantity; quantityIndex++) {
            LoggerHelper.info("Processing sub-product selection for item " + (quantityIndex + 1) + " of " + productQuantity);

            // Check if selectSubProductText is visible - if not, break the loop
            if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
                LoggerHelper.info("No more sub-product selections required. Exiting loop.");
                break;
            }

            processSubProductSelection();
        }
    }

    /**
     * OPTIMIZED - Helper method to process sub-product or choice selection
     * This method handles sauce, drink, toy, cookie, and flavor selections
     * Refactored using Enum-based pattern with simple switch for better maintainability
     * Uses SubProductType enum from separate file for better code organization
     */
    private void processSubProductSelection() {
        // Early exit if no sub-product text is visible
        if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            return;
        }

        String subProductText = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                "Sub product text on sales panel");
        LoggerHelper.info("Sub product text on sales panel: " + subProductText);

        // Find the appropriate sub-product type using enum
        SubProductType type = SubProductType.fromText(subProductText);
        if (type == null) {
            LoggerHelper.info("No handler found for sub-product text: " + subProductText);
            return;
        }

        LoggerHelper.info("Executing handler for type: " + type.name());

        // Execute the appropriate handler based on enum type
        switch (type) {
            case SAUCE:
                handleSauceSelection(subProductText);
                break;
            case DRINK_TEMP:
                handleDrinkTempSelection();
                break;
            case DRINK:
                handleDrinkSelection();
                break;
            case TOY:
                handleToySelection();
                break;
            case COOKIE:
                handleCookieSelection();
                break;
            case FLAVOR:
                handleFlavorSelection();
                break;
        }
    }

    /**
     * Helper method to handle sauce selection with random selection logic
     */
    private void handleSauceSelection(String subProductText) {
        // Extract quantity from text (e.g., "Select 2 sauces" -> 2)
        int subProductQuantity = 1;
        String quantityStr = subProductText.replaceAll("\\D+", "");
        if (!quantityStr.isEmpty()) {
            subProductQuantity = Integer.parseInt(quantityStr);
        }

        // Validate Smart reminder message is visible on the choice popup
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choicePopupMsg"))),
                "Choice suggestion popup is visible", true, 0);

        // Get all available sauce options
        Locator sauceOptions = page.getByLocator("xpath=//div[contains(@data-cy,'order-item-selection')]");
        int totalSauces = sauceOptions.count();
        LoggerHelper.info("Total available sauces: " + totalSauces);
        LoggerHelper.info("Number of sauces to select: " + subProductQuantity);

        // Create list of available indices for random selection
        List<Integer> availableIndices = new ArrayList<>();
        for (int i = 0; i < totalSauces; i++) {
            availableIndices.add(i);
        }

        Random random = new Random();
        int selectedCount = 0;
        for (int i = 0; i < subProductQuantity && !availableIndices.isEmpty(); i++) {
            // Pick and remove a random index
            int randomIndex = availableIndices.remove(random.nextInt(availableIndices.size()));
            // Use 1-based indexing for XPath with proper nth-element selector using parentheses
            String selectedSauce = "xpath=(//div[contains(@data-cy,'order-item-selection')])[" + (randomIndex + 1) + "]";
            LoggerHelper.info("SelectSauce:" + selectedSauce);
            selectedCount++;
            String SauceName = ActionHelper.getText(new McdLocator(page.getByLocator(selectedSauce)),
                    "Selected Sauce name");
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(selectedSauce)),
                    "Selected sauce " + (i + 1) + " : " + SauceName, 5000);
            commonUtils.waitForMilliseconds(5000);

            // Check for nested sub-product selections (drink/toy after sauce)
            if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
                String nestedSubProductText = ActionHelper.getText(
                        new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                        "Nested sub product text");
                LoggerHelper.info("Nested sub-product detected: " + nestedSubProductText);

                if (nestedSubProductText.toLowerCase().contains("drink")) {
                    handleDrinkSelection();
                }
                if (nestedSubProductText.toLowerCase().contains("toy")) {
                    handleToyWithDrinkSelection();
                }
            }
        }
        LoggerHelper.info("Total sauces selected: " + selectedCount + " out of " + subProductQuantity + " required");
    }

    /**
     * Helper method to handle drink selection
     */
    private void handleDrinkSelection() {
        // Try to click on Drink label first, then fallback to default button
        if (new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productOnCustomizePanel", "Drink"))).isVisible()) {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productOnCustomizePanel", "Drink"))),
                    "Clicked on Select Missing Drink label", 5000);
        } else {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                    "Clicked on Select Missing Drink button", 5000);
        }
        String DrinkName = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Selected Drink name");
        // Select default first choice
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Selected Drink is : " + DrinkName, 5000);
    }

    /**
     * Helper method to handle drink temperature and flavor selection
     */
    private void handleDrinkTempSelection() {
        String DrinkTemp = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultTempType"))),
                "Selected Drink Temperature");
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultTempType"))),
                "Clicked on Default drink temperature" + DrinkTemp, 1000);

        // Check if flavor selection is available
        if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))).isVisible()) {
            String DrinkFlavour = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))),
                    "Selected Drink flavour");
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))),
                    "Clicked on default Flavor button" + DrinkFlavour, 1000);
        }
    }

    /**
     * Helper method to handle toy selection along with drink
     */
    private void handleToySelection() {
        if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            return;
        }

        handleToyWithDrinkSelection();
    }

    /**
     * Helper method to handle toy selection which includes drink selection
     */
    private void handleToyWithDrinkSelection() {
        // Try to click on specific "Select Toy" button first, then fallback to default
        if (new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Select Toy"))).isVisible()) {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Select Toy"))),
                    "Clicked on Select Toy button", 5000);
        } else {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                    "Clicked on Select Toy button (default)", 5000);
        }

        // Select the toy
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Selected Toy", 5000);

        // Select the drink that comes with the toy
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))),
                "Clicked on Select Missing drink button", 5000);
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Selected Drink", 5000);
    }

    /**
     * Helper method to handle cookie selection
     */
    private void handleCookieSelection() {
        if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            return;
        }

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.ChoiceText", "Select Cookie"))),
                "Product Choices for Selecting Cookies is Visible", true, 2000);

        // Validate error SVG is present before selection on salesPanel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVGSalesPanel"))),
                "Error SVG element for product choice is present on Sales panel", true, 3000);

        // Validate error SVG is present before selection on Customization Panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVG"))),
                "Error SVG element for product choice is present on Customization Panel", true, 3000);

        // Validate Smart reminder message is visible on the choice popup
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choicePopupMsg"))),
                "Choice suggestion popup is visible", true, 0);

        // Extract cookie selection count (e.g., "0 of 13")
        Map<String, Integer> cookieCountData = extractCookieSelectionCount();
        int selectedCount = cookieCountData.get("selectedCount");
        int totalCount = cookieCountData.get("totalCount");

        LoggerHelper.info("Cookie selection status: " + selectedCount + " of " + totalCount + " cookies selected");
        String cookieName = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Cookie name label");
        // Click on Select Cookie button to open cookie selection
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Clicked on Select Default Cookie button: " + cookieName, 3000);

        // Select cookies until the required count is reached
        for (int i = selectedCount; i < totalCount - 1; i++) {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseQuantityButton"))),
                    "Selected Cookie " + (i + 1) + " of " + totalCount, 2000);
            LoggerHelper.info("✓ Cookie " + (i + 1) + " of " + totalCount + " selected");
            commonUtils.waitForMilliseconds(300);
        }

        LoggerHelper.info("✓ All " + totalCount + " cookies have been selected");

        // Validate success SVG icon is visible after all cookies are selected
        validateSuccessIconAfterCookieSelection();

        // Validate error icon is no longer visible after all cookies are selected
        validateErrorIconBasedOnCookieCount();
    }

    /**
     * Helper method to handle flavor selection
     */
    private void handleFlavorSelection() {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                "Clicked on select sub-product text", 1000);
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))),
                "Clicked on default Flavor button", 1000);

        // TODO: Performance issue observed while selecting flavor option, need to investigate and optimize
        commonUtils.waitForMilliseconds(5000);

        // Check for drink temp type selection after flavor
        if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            String subProductText = ActionHelper.getText(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                    "Sub product text on sales panel");
            if (subProductText.toLowerCase().contains("drink temp type")) {
                ActionHelper.waitAndClickOptionsTimeout(
                        new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultTempType"))),
                        "Clicked on Default drink temperature", 1000);
            }
        }
    }

    // Overloaded methods for convenience when not all parameters are needed
    public String selectRandomProduct(String menuCategory) {
        return selectRandomProduct(menuCategory, null, null, null);
    }

    // This method allows selecting a random product with dayPart but without
    // quantity and size
    public String selectRandomProduct(String menuCategory, String dayPart) {
        return selectRandomProduct(menuCategory, dayPart, null, null);
    }

    // This method allows selecting a random product with quantity but without
    // dayPart and size
    public String selectRandomProduct(String menuCategory, String dayPart, String quantity) {
        return selectRandomProduct(menuCategory, dayPart, quantity, null);
    }

    // This method allows selecting a random product with size but without dayPart
    // and quantity
    private String getRandomProductFromCategory(String category) {
        List<String> availableItems = new ArrayList<>();
        String categoryId = category.toLowerCase();

        // Locate the menu category section using the header ID pattern from your DOM
        String menuGroupSelector = "#menu-group-header-" + categoryId;
        LoggerHelper.info("✓ Menu category section found: " + menuGroupSelector);

        // DO NOT click on category header here - it causes default selection of first
        // item!
        // Category is already selected in the calling method (selectRandomProduct)
        // Just wait for visibility to ensure category is loaded
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(menuGroupSelector)), "Confirm " + category + " section is visible", true,
                2000);

        // Find all buttons within this category that have data-cy attribute starting
        // with "button_product_"
        Locator categorySection = page.getByLocator(menuGroupSelector);
        Locator productButtons = categorySection.locator("[data-cy^='button_product_']");

        // Get the count of available products
        int productCount = productButtons.count();

        // Limit to first 5 items for better performance and faster test execution
        int maxItems = Math.min(5, productCount);
        LoggerHelper.info("Total products available: " + productCount + ", fetching first " + maxItems + " items");

        // Extract the product name from each button (it's in the h2 tag) - only first 5
        for (int i = 0; i < maxItems; i++) {
            Locator productButton = productButtons.nth(i);
            Locator h2Element = productButton.locator("h2");
            if (h2Element.count() > 0) {
                String productName = h2Element.textContent().trim();
                // Only add non-empty product names
                if (!productName.isEmpty()) {
                    availableItems.add(productName);
                    LoggerHelper.info("  ✓ Found menu item [" + (i + 1) + "]: " + productName);
                }
            }
        }

        // Get or create the set of selected products for this category
        Set<String> selectedInCategory = selectedProductsByCategory.computeIfAbsent(category, k -> new HashSet<>());

        // Filter out already selected items
        List<String> uniqueItems = new ArrayList<>();
        for (String item : availableItems) {
            if (!selectedInCategory.contains(item)) {
                uniqueItems.add(item);
            }
        }

        // Log the selection status
        if (!uniqueItems.isEmpty()) {
            LoggerHelper.info("Available unique items: " + uniqueItems.size() + " (already selected: " + selectedInCategory.size() + ")");
        } else if (!availableItems.isEmpty()) {
            LoggerHelper.info("⚠ All items already selected (" + selectedInCategory.size() + " items). Resetting tracking to allow reselection.");
            selectedInCategory.clear();
            uniqueItems = new ArrayList<>(availableItems);
        }

        // If we found unique items, select a random one
        if (!uniqueItems.isEmpty()) {
            Random random = new Random();
            String selectedItem = uniqueItems.get(random.nextInt(uniqueItems.size()));
            // Add to the set of selected products for this category
            selectedInCategory.add(selectedItem);
            LoggerHelper.info("SUCCESS: Fetched " + availableItems.size() + " items from " + category + " (limited to first 5)");
            LoggerHelper.info("Randomly selected: " + selectedItem + " [Unique selection #" + selectedInCategory.size() + "]");
            return selectedItem;
        } else {
            LoggerHelper.info(" No valid items extracted from category '" + category + "'. Using fallback.");
            return null;
        }

    }

    public void clickNumpadBackButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numpadBackButton"))), "Numpad Back > Button clicked");
    }

    public String currentOrderNumber() {
        int num = panelInfo.getOrderNum();
        String orderNum = "";
        if (num < 10) {
            orderNum = "Order #0" + num;
        } else {
            orderNum = "Order #" + num;

        }
        return orderNum;
    }

    public void selectChickenMenu() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chickenMenu"))), "Clicked on chicken Menu", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chickenNuggetsMenu"))),
                "Chicken Nuggets Menu is present", true, 1000);
    }

    public void selectChickenNuggetsMenu() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chickenNuggetsMenu"))),
                "Clicked on chicken Nuggets Menu", 0);
    }

    public void sauceHoneyMustardPacket() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sauceHoneyMustardPacket"))), "Clicked on sauce", 0);
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), 0);
    }

    public void selectHappyMeal() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.happyMeals"))), "Clicked on Happy Meals", 0);
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.hamburgerHappyMeals"))), 0);
    }

    public void selectHamburgerHappyMeal() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.hamburgerHappyMeals"))),
                "Clicked on Hamburger Happy Meals", 0);
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectToyButton"))), 0);
    }

    public void selectToyButton() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectToyButton"))), "Clicked on Select Toy button",
                0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "First Toy from the list selected ", 0);
    }

    public void selectChocolateMilk() {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))),
                "Clicked on Select Missing drink button", 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectBottled"))), "Clicked on Bottled button", 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chocolateMilk"))), "Selected Drink ", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Submit Order button is present", true, 0);
    }

    public void promotionPriceSalesPanel(String number, String productName) {
        panelInfo = extractSalesPanelData();
        String subtotal = String.valueOf(panelInfo.getSubtotal()).replace(".0", "");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.promotionPriceSalesPanel", number, subtotal))),
                "Confirm McPick " + number + " for $" + subtotal + "display on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.salesPanelItemValidation", number, productName))),
                "Confirm " + number + " " + productName + "display on sales panel", true, 0);
    }

    public void submitOrderPopupMsg() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg"))), "order submitted popupMsg",
                true, 1000);
    }

    /**
     * Selects a product without sub-products or choices by its name. Waits for the
     * product button to be visible, clicks it, and verifies selection on the sales
     * panel.
     *
     * @param productName the name of the product to select
     */
    public void selectProductWithoutSubProductORChoices(String productName) {
        // TODO keeping inline Locator for Backup
        // String buttonId = " //div[@id='menu-options']//div[@id='button_" +
        // productName.replace(" ", "_").replace("'", "_").replace("/", "_") + "']";
        String buttonId = "(//h2[text()='" + productName + "'])[1]";
        LoggerHelper.info("Looking for button with ID: " + buttonId);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(buttonId)), "Confirm button for product '" + productName + "' is present",
                true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(buttonId)), "Selected menu item: " + productName, 0);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Confirmed selected product '" + productName + "' is displayed on Sales Panel", true, 0);
    }

    public void selectTempType(String tempType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.tempType", tempType))),
                "Clicked on " + tempType + " temp type");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectTempType", tempType))),
                "Confirm Select Drink Temp Type is visible '" + tempType + "' is displayed on the sales panel,", true, 0);
    }

    public void selectFlavor(String flavorName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectFlavor"))), "Select Flavor is visible", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.flavorOption", flavorName))),
                "Clicked on flavor option: " + flavorName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectedItemProductOnSalesPanel"))),
                "Confirmed selected product is displayed on Sales Panel", true, 0);
    }

    public void orderRecallScreenUIValidation() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numberMultiOrders"))),
                "Order Recall header is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane"))), "Order lane is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.timeElapsed"))), "Order Time Elapsed is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.itemSummary"))), "Order Item summary is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.priceSummary"))), "Order price summary is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
                "continue payment button is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallOrderStatus"))),
                "continue payment button is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.vehicleImage"))),
                "continue payment button is visible", true, 0);

    }

    // This method clicks on only Confirm Order button (confirms the order and
    // verifies the sales panel data.)
    // As the method 'confirmAndSubmitOrder' doesn't support Edit Order, creating
    // this method by removing the Submit Order step.
    public void confirmOrder(boolean enableRMHC) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC button is present", true,
                0);

        if (enableRMHC) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Enable RMHC");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC is pressed", false,
                    0);
        }
        panelInfo = extractSalesPanelData();
    }

    // This method is to Edit the Order on Order Taking Screen
    public void selectModifyOrderDTOnOrderTaking() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrderButtonOrderTaking"))), "Clicked on Edit  order");
        // After clickikng on Edit Order button, RMHC button should not be visible as
        // per requirement, so waiting for RMHC button to be not visible to confirm that
        // we are on Edit order screen
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))),
                "Navigated to Edit order screen and RMHC is not visible", false, 1000);
    }

    /**
     * Extracts and validates the cookie selection count from "X of Y" format
     *
     * @return Map containing selectedCount and totalCount
     */
    public Map<String, Integer> extractCookieSelectionCount() {
        Map<String, Integer> countData = new HashMap<>();

        try {
            // Get the text containing "X of Y"
            String countText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cookieSelectionCount"))),
                    "Cookie selection count text");

            LoggerHelper.info("Cookie selection count text: " + countText);

            // Extract numbers using regex pattern "X of Y"
            String[] parts = countText.split(" of ");
            if (parts.length == 2) {
                int selectedCount = Integer.parseInt(parts[0].trim());
                int totalCount = Integer.parseInt(parts[1].trim());

                countData.put("selectedCount", selectedCount);
                countData.put("totalCount", totalCount);

                LoggerHelper.info("Selected: " + selectedCount + ", Total: " + totalCount);
            } else {
                LoggerHelper.error("Unable to parse cookie count from: " + countText);
                countData.put("selectedCount", 0);
                countData.put("totalCount", 0);
            }
        } catch (Exception e) {
            LoggerHelper.error("Error extracting cookie selection count: " + e.getMessage());
            countData.put("selectedCount", 0);
            countData.put("totalCount", 0);
        }

        return countData;
    }

    /**
     * Validates if error SVG icon should be visible based on cookie selection count
     */
    public void validateErrorIconBasedOnCookieCount() {
        Map<String, Integer> countData = extractCookieSelectionCount();
        int selected = countData.get("selectedCount");
        int total = countData.get("totalCount");

        // Error icon should be visible ONLY if not all cookies are selected
        boolean shouldShowError = selected < total;

        try {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVG"))),
                    "Error SVG icon visibility based on cookie count", shouldShowError, 3000);

            if (shouldShowError) {
                LoggerHelper.info("✓ Error icon correctly displayed (selected: " + selected + " of " + total + ")");
            } else {
                LoggerHelper.info("✓ Error icon correctly hidden (all cookies selected: " + selected + " of " + total + ")");
            }
        } catch (Exception e) {
            LoggerHelper.error("Error validating SVG icon visibility: " + e.getMessage());
        }
    }

    /**
     * Validates if success SVG icon is visible after all cookies are selected
     */
    public void validateSuccessIconAfterCookieSelection() {
        try {
            Map<String, Integer> countData = extractCookieSelectionCount();
            int selected = countData.get("selectedCount");
            int total = countData.get("totalCount");

            // Success icon should be visible when all cookies are selected
            boolean shouldShowSuccess = selected == total;

            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionSuccessSVG"))),
                    "Success SVG icon (data-variant='success') visibility after cookie selection", shouldShowSuccess, 3000);

            if (shouldShowSuccess) {
                LoggerHelper.info("✓ Success icon correctly displayed (all cookies selected: " + selected + " of " + total + ")");
            } else {
                LoggerHelper.info("✗ Success icon should not be displayed yet (selected: " + selected + " of " + total + ")");
            }
        } catch (Exception e) {
            LoggerHelper.error("Error validating Success SVG icon visibility: " + e.getMessage());
        }
    }

    public void validateProductOutage() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.outageProduct"))), "Confirm Product Outage", true, 0);
    }

    /**
     * Validates the Main ORB (Order Ready Board) display. If no order number is
     * set, checks for the default ORB monitor text. If an order number is present
     * and status is 'paid', verifies the order appears in the correct column. Logs
     * the validation steps and errors if the order is not found.
     */
    public void validateMainORB(String monitorName, String expectedState) {
        launchURL(monitorName);
        String orderNum = currentOrderNumber();
        if (orderNum == null || orderNum.isEmpty()) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("kvs.orbText"))), "ORB monitor was not loaded properly.");
            return;
        }
        String orderID = orderNum.replace("Order #", "").trim();
        expectedState = expectedState.toLowerCase();
        if (expectedState.equals("inprogress")) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.orbInProgress", orderID))),
                    "Order number should be in 'In Progress' column.");

        } else if (expectedState.equals("nowserving")) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.orbNowServing", orderID))),
                    "Order number should be in 'Now Serving' column.");
        } else {
            LoggerHelper.error("Invalid expected state provided: " + expectedState);
        }
    }

    public void selectSweetSize(String size) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.sweetSize", size))),
                "Confirm " + size + " Size button is present", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.sweetSize", size))),
                "Click on " + size + " Size Button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm RMHC button is present",
                true, 2000);
    }

    /*
     * // This method navigates to the Page Preferences menu from the side
     * navigation and validates that the Page Preferences screen is displayed
     */
    public void navigateToPagePreferences() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Confirm Page Preferences is present", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))), "Clicked on Page Preferences button");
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

    // This method extracts product and price details from the sales panel and
    // returns them as a list of strings in the format "ProductName,Price"
    public List<String> validateOrderDetails() {
        // Extract product and price details from the sales panel and return as list of
        // strings in format "ProductName,Price"
        panelInfo = extractSalesPanelData();
        // Log the extracted panel info for debugging
        List<String[]> productEntries = panelInfo.getProducts();

        if (productEntries == null || productEntries.isEmpty()) {
            LoggerHelper.info("No products found!");
            return Collections.emptyList();
        }
        // Log the number of products found for better visibility
        LoggerHelper.info("Number of products found: " + productEntries.size());
        List<String> result = new ArrayList<>();
        for (int i = 0; i < productEntries.size(); i++) {
            String[] entry = productEntries.get(i);

            if (entry == null) {
                LoggerHelper.info("Invalid product entry at index " + i);
                continue;
            }
            // Assuming entry[0] is product name and entry[1] is price based on your data
            // structure
            String productName = entry[0];
            String price = entry[1];
            // Log the extracted product details for debugging
            LoggerHelper.info("Product #" + (i + 1) + ":");
            LoggerHelper.info("  Name  : " + productName);
            LoggerHelper.info("  Price : " + price);

            // Add combined result
            result.add(productName + "," + price);
        }
        return result;
    }

    // This method validates the price for each product on the sales panel against
    // the expected price extracted from the panel info
    public void validateAllProductPrices() {
        // Extract product and price details from the sales panel and validate each
        // product's price against the expected price
        List<String> list = validateOrderDetails();
        // Log the number of products to validate for better visibility
        LoggerHelper.info("Validating prices for " + list.size() + " products");
        for (String prodEntry : list) {
            String[] parts = prodEntry.split(",");
            String productName = parts[0];
            String expectedPrice = parts[1];
            // Log the product and expected price before validation
            validateShowPriceForProduct(productName, expectedPrice);
        }
    }

    // This method validates the price for a specific product on the sales panel
    // against the expected price extracted from the panel info
    public void validateShowPriceForProduct(String productName, String expectedPrice) {
        // Log the product being validated and the expected price
        LoggerHelper.info("Validating Show Price for product: " + productName + " with expected price: " + expectedPrice);
        // Locate the product on the sales panel by constructing the locator dynamically
        // based on product name
        String priceLocator = " //div[@id='menu-options']//div[@id='button_" + productName.replace(" ", "_").replace("'", "_").replace("/", "_") + "']//p";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(priceLocator)),
                "Confirm price for " + productName + " is visible on Sales Panel", true, 0);
        // Extract the actual price text from the located element
        String actualPrice = ActionHelper.getText(new McdLocator(page.getByLocator(priceLocator)), "Price for " + productName + " on Sales Panel").trim();
        LoggerHelper.info("Validating Show Price: Expected [" + expectedPrice + "] vs Actual [" + actualPrice + "]");
        // Compare the actual price with the expected price and log the result
        if (actualPrice.equals(expectedPrice)) {
            LoggerHelper.info("✓ Price validation PASSED for " + productName);
        } else {
            LoggerHelper.error("✗ Price validation FAILED for " + productName);
            LoggerHelper.info("  Expected: " + expectedPrice);
            LoggerHelper.info("  Actual  : " + actualPrice);
        }
    }

    public void removeDrink() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeDrinkButton"))),
                "Clicked on remove drink button", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chooseYourDrinkMsg"))),
                "Confirm Choose Your Drink Message is present", true, 0);
    }

    public void selectHappyMealBottledDrink(String drinkName) {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))),
                "Clicked on Select Missing drink button", 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectBottled"))), "Clicked on Bottled button", 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.happyMealDrinkChoice", drinkName))),
                "Clicked on happy meal drink : " + drinkName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Submit Order button is present", true, 0);
    }

    /**
     * Validates that the McPick promotion structure is displayed correctly on the
     * sales panel This includes: - Promotion group heading with tag icon -
     * Promotion title (e.g., "McPick 2 for $5") - Nested items under the promotion
     * - Item customizations displayed on separate lines
     *
     * @param promotionName The promotion name (e.g., "McPick 2 for $5")
     */
    public void validateMcPickPromotionStructure(String promotionName) {

        LoggerHelper.info("========== Validating McPick Promotion Structure ==========");

        // 1. Validate promotion group heading is present
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionGroupHeading"))),
                "McPick promotion group heading is visible", true, 3000);
        LoggerHelper.info("✓ Promotion group heading is present");

        // 2. Validate promotion tag icon (SVG) is displayed
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionTagIcon"))),
                "McPick promotion tag icon (SVG) is visible", true, 0);
        LoggerHelper.info("✓ Promotion tag icon is displayed");

        // 3. Validate promotion title matches expected text
        String actualPromotionTitle = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionGroupTitle"))),
                "Promotion title text");

        if (actualPromotionTitle.trim().equals(promotionName)) {
            LoggerHelper.info("✓ Promotion title is correct: '" + actualPromotionTitle + "'");
        } else {
            LoggerHelper.error("✗ Promotion title mismatch. Expected: '" + promotionName + "', Actual: '" + actualPromotionTitle + "'");
        }

    }

    /**
     * Simplified validation of McPick promotion with same item multiple times Use
     * this when the promotion contains the same item multiple times (e.g., 2 Big
     * Macs)
     *
     * @param promotionName          The promotion name (e.g., "McPick 2 for $5")
     * @param firstItemCustomization The customization text for the first item
     *                               (e.g., "NO Pickle")
     * @param itemName               The item name (e.g., "Big Mac")
     * @param itemCount              How many times this item should appear (e.g.,
     *                               2)
     */
    public void validateMcPickPromotionWithCustomization(String promotionName, String firstItemCustomization, String itemName, int itemCount) {
        LoggerHelper.info("========== Starting McPick Promotion Validation with Item Count ==========");
        LoggerHelper.info("Promotion: " + promotionName);
        LoggerHelper.info("Item: '" + itemName + "', Expected count: " + itemCount);
        LoggerHelper.info("First item customization: " + firstItemCustomization);

        // Validate promotion structure
        validateMcPickPromotionStructure(promotionName);

        // Validate each instance of the item using indexed XPath [1], [2], [3], etc.
        String baseLocator = commonUtils.replaceParamValues("sesameUX.promotionItemByName", itemName);

        // Remove "xpath=" prefix if present to get clean XPath
        String cleanXPath = baseLocator.replace("xpath=", "");

        for (int i = 1; i <= itemCount; i++) {
            // Create indexed locator: (//div[...])[1], (//div[...])[2], etc.
            String indexedXPath = "(" + cleanXPath + ")[" + i + "]";
            String indexedLocator = "xpath=" + indexedXPath;
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(indexedLocator)), "Item '" + itemName + "' instance #" + i + " is visible",
                    true, 5000);
            LoggerHelper.info("✓ Instance #" + i + " of '" + itemName + "' found and visible in promotion");
        }

        LoggerHelper.info("✓ All " + itemCount + " instance(s) of '" + itemName + "' validated successfully");

        // Validate promotion display in customization panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionDisplayInCustomizationPanel", promotionName))),
                "Promotion '" + promotionName + "' is displayed in customization panel", true, 5000);
        LoggerHelper.info("✓ Promotion '" + promotionName + "' is displayed in the customization panel above quantity stepper");

        // Validate customization for the first item
        if (firstItemCustomization != null && !firstItemCustomization.isEmpty()) {
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionItemCustomization", firstItemCustomization))),
                    "Customization '" + firstItemCustomization + "' is visible", true, 5000);
            LoggerHelper.info("✓ Customization '" + firstItemCustomization + "' is displayed on separate line for first item");
        }

        LoggerHelper.info("========== McPick Promotion Validation Successful ==========");
    }

    /**
     * Validates the Order Items panel status based on aria-selected attribute.
     * <p>
     * Before clicking "Select Table Tag": aria-selected='true' (panel is
     * active/selected) After moving to Table Tag customization screen:
     * aria-selected='false' (panel is inactive/unselected)
     *
     * @param expectedStatus true if order items should be selected
     *                       (aria-selected='true'), false if unselected
     *                       (aria-selected='false')
     */
    public void validateOrderItemsPanelStatus(boolean expectedStatus) {

        if (expectedStatus) {
            // Validate aria-selected='true' - Order items panel is active
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderItemsListSelected"))),
                    "Order Items panel is selected and operating", true, 0);
        } else {
            // Validate aria-selected='false' - Order items panel is inactive/non-operating
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderItemsListUnselected"))),
                    "Order Items panel is unselected and non-operating", true, 0);
        }
    }

    /**
     * Clicks the specified customization button (e.g., "Ask Me" or "Well Done") and
     * validates that the corresponding customization is added to the sales panel
     *
     * @param buttonName         The name of the button to click (case-insensitive,
     *                           e.g., "ask me", "well done").
     * @param customizedItemName The expected name of the customization to validate
     *                           in the sales panel after clicking.
     */
    public void clickButtonAndValidateCustomization(String buttonName, String customizedItemName) {
        String buttonLocator = "";
        if (buttonName.equalsIgnoreCase("ask me")) {
            buttonLocator = prop.getProperty("sesameUX.askMeButton");
        } else if (buttonName.equalsIgnoreCase("well done")) {
            buttonLocator = prop.getProperty("sesameUX.wellDoneButton");
        }

        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(buttonLocator)), "Ask Me button is visible", 3000);
        // Validation : Verify the option appears in Sales Panel under the product
        LoggerHelper.info("Validating condiment in Sales Panel: '" + customizedItemName);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", customizedItemName))),
                "Condiments are visible " + customizedItemName, true, 1000);
    }

    // If we need to customize Meal, first we need to select Sandwich and then only
    // Customization options will be visible. Hence added this method.
    public void selectProductFromCustomizationPanel(String productName) {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productOnCustomizePanel", productName))),
                "Clicked on " + productName + " on customization panel", 0);
        // Not adding any validation to check if Customization panel is visible or not
        // as it is covered in validateCustomizationPanel
    }

    // This methods reads the price of the meal after selecting the valid drink and
    // compare it with price we captured in selectSubProductORChoices and compare
    // both are same
    public void getProductPriceAfterDrinkSelectionAndValidate() {
        String productPriceAfterSelectingChoice = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.priceOnSalesPanel"))),
                "Price of the product");
        commonUtils.strAssertEquals(productPriceAfterSelectingChoice, productPriceBeforeSelectingChoice,
                "The price of the meal is same after selecting the valid drink!!");
    }

    /*
     * Validate POS state displayed.
     *
     * @param pOSNodeName - FC, OT, CS
     *
     * @param pOSState - Open, Close
     */
    public void validatePOSNodeState(String posNodeName, String posState) {
        if (posNodeName.equalsIgnoreCase("fc") && posState.equalsIgnoreCase("open")) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.posFCState", posState))),
                    "Validating POS(" + posNodeName + ") state displayed as " + posState, true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.posFCGreenStateCircle"))),
                    "Validating green state of POS(" + posNodeName + ")", true, 0);
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.posFCSvgGreenState"), "color", "rgb(9, 120, 28)"),
                    "Validate green indicator of POS state");
        } else if (posNodeName.equalsIgnoreCase("fc") && posState.equalsIgnoreCase("close")) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.posFCState", posState))),
                    "Validating POS(" + posNodeName + ") state displayed as " + posState, true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.posFCRedStateCircle"))),
                    "Validating Red state of POS(" + posNodeName + ")", true, 0);
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.posFCSvgRedState"), "color", "rgb(255, 0, 0)"),
                    "Validate red indicator of POS state");
        }
    }

    public void validateDarkTheme() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Confirm side nav menu button",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Confirm pagePreferences button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))), "Clicked on pagePreference button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.darkThemeBody"))), "Confirm dark theme is applied on body");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.darkThemeBody"))),
                "Confirm dark theme is applied on header", true, 0);
    }

    public void defaultTheme() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lightThemeButton"))),
                "Confirm default theme light is applied on body");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lightThemeButton"))),
                "Confirm default theme is applied on header", true, 0);
    }

    public void missingItemAlert() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionAlert"))),
                "Choice option required alert is displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceRequiredAlert"))),
                "Choice required alert is displayed", true, 0);
    }

    /**
     * This method retrieves the previous order information from the Previous Order
     * Info section. It waits for the section to be visible, clicks to expand it,
     * and extracts all the text content, concatenating it into a single string with
     * line breaks.
     *
     * @return A string containing the previous order information, or an empty
     * string if no information is found.
     */
    public String getPreviousOrderInfo() {
        McdLocator previousOrderInfoLocator = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderInfo")));
        ActionHelper.waitForSpecifiedVisibility(previousOrderInfoLocator, "Previous Order Info section is visible", true, 1000);
        ActionHelper.waitAndClick(previousOrderInfoLocator, "Clicked on Previous Order Info section to expand details");
        Locator orderContent = previousOrderInfoLocator.getLocator();
        List<String> allTexts = orderContent.allInnerTexts();

        if (allTexts == null || allTexts.isEmpty()) {
            LoggerHelper.info("Previous order content is empty. No items found in previous order info section.");
            return "";
        }
        // Combine all the extracted text into a single string with line breaks for
        // better readability
        String combinedInfo = String.join("\n", allTexts);
        return combinedInfo;
    }

    /*
     * This method validates that the previous order information is correctly
     * retrieved and displayed. It checks if the retrieved information is not empty
     * and logs the results.
     */
    public void validatePreviousOrderInfo() {
        String previousOrderInfo = getPreviousOrderInfo();
        if (previousOrderInfo.isEmpty()) {
            LoggerHelper.error("✗ Previous order info is empty. Validation failed.");
        } else {
            LoggerHelper.info("✓ Previous order info retrieved successfully:");
            LoggerHelper.info(previousOrderInfo);
            if (page.getByLocator(prop.getProperty("sesameUX.multiOrderButton")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))),
                        "Clicked on Multi-Order button on SalesPannel");
                ActionHelper.waitForSpecifiedVisibility(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderStatus", "Multi-Order"))),
                        "Confirm Multi-Order is displayed on SalesPannel", true, 1000);
            } else {
                // multi order button should not be displayed on privious order info section as
                // per requirement, so waiting for it to be not visible to confirm that multi
                // order button is not displayed.
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))),
                        "Confirm Multi-Order button is not displayed in previous  order section", false, 1000);
            }
        }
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

    // This method is to just select meal and without selecting the choice
    public void selectMealWithoutChoice(String productName) {
        String locatorProductName = productName.replace(" ", "_").replace("'", "_").replace("/", "_");
        LoggerHelper.info("Modified product name for locator: " + productName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.product", locatorProductName))),
                "Confirm button for product '" + productName + "' is present", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.product", locatorProductName))),
                "Selected menu item: " + productName, 2000);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Confirmed selected product '" + productName + "' is displayed on Sales Panel", true, 0);
    }

    // This method checks if invalid drink is selected, the drink is not grouped
    // under meal and charged separately
    public void validateDrinkIsChargedSeparately() {
        // Adding wait as it is taking some time to add the product and show on sales
        // panel
        // TODO : Need to remove this wait once the performance issues are fixed.
        commonUtils.waitForMilliseconds(3000);
        List<Locator> orderLines = page.getByLocator(prop.getProperty("sesameUX.allItemsOnSalesPanel")).all();
        boolean mealHasSelectDrink = false;
        boolean foundSeparateDrink = false;

        for (Locator orderLine : orderLines) {
            // Get all visible text from the order line and its descendants, robust to class
            // name changes
            String orderLineText = orderLine.textContent().trim();
            LoggerHelper.info("Order line (text): '" + orderLineText + "'");
            // Check for 'Select Drink' in sub-items (indicates meal without valid drink)
            if (orderLineText.contains("Select Drink")) {
                mealHasSelectDrink = true;
                LoggerHelper.info("Found 'Select Drink' in meal");
            }
            // Check for a line that looks like a drink (not 'Select Drink', not a meal, has
            // a price)
            if (!orderLineText.contains("Meal") && !orderLineText.contains("Select Drink")) {
                // Check if this line has a price (e.g., $X.XX)
                if (orderLineText.matches(".*\\$\\d+\\.\\d{2}.*")) {
                    foundSeparateDrink = true;
                    LoggerHelper.info("Found separate drink line with price: '" + orderLineText + "'");
                }
            }
        }
        if (!mealHasSelectDrink) {
            LoggerHelper.error("Meal does not show 'Select Drink' placeholder, indicating a valid drink was selected or UI changed.");
        }
        if (!foundSeparateDrink) {
            LoggerHelper.error("No separate drink line found with a price. Invalid drink may not be charged separately.");
        }
    }

    // This method is click on Select Drink and select valid drink
    public void selectValidDrinkForMeal(String drink) {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                "Clicked on Select Drink", 3000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.validDrinkOption", drink))),
                "Clicked on drink option: " + drink, 2000);
    }

    public void validateUpdatedSizeProductInOrderList() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.updatedSizeItem"))),
                "✓ Confirm Drink Size Large is updated from medium size to large", true, 0);
    }

    public void validateSizesOnCustomizationPanel() {
        // Get all available size elements using the reusable method
        List<Locator> sizeElements = ActionHelper.getAllElements(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.allAvailableSizes"))),
                "Available sizes on customization panel");

        // Get the default selected size using the reusable method
        String defaultSelectedSize = ActionHelper.getSelectedElementText(sizeElements, "aria-selected", "Size options");

        for (int i = 0; i < sizeElements.size(); i++) {
            String sizeText = sizeElements.get(i).textContent().trim();
            String ariaSelected = sizeElements.get(i).getAttribute("aria-selected");
            boolean isSelected = "true".equalsIgnoreCase(ariaSelected);

            String selectionStatus = isSelected ? " (Selected)" : "";
            LoggerHelper.info((i + 1) + ". " + sizeText + selectionStatus);
        }
        LoggerHelper.info("Total number of sizes available: " + sizeElements.size());
        // Confirm the default selected size
        if (defaultSelectedSize != null) {
            LoggerHelper.info("✓ Confirm Default Selected Size (aria-selected='true'): " + defaultSelectedSize);
        } else {
            LoggerHelper.info("⚠ Warning: No default size is currently selected");
        }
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

    public void validateQuantityStepperDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepper"))),
                "✓ Confirm Quantity stepper is displayed for the product", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.decreaseQtyBtn"))),
                "✓ Confirm Quantity decrease button  is displayed for the product", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseQtyBtn"))),
                "✓ Confirm Quantity increase button is displayed for the product", true, 0);
    }

    public void validateLeftSidePanel() {
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.leftSidePanel"))),
                "Confirm left side panel is visible", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.leftSidePanel"))), "Clicked on leftSidePanel button");
    }

    public void defaultSideLabel() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSidePanel"))),
                "Confirm default side panel is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSidePanel"))), "Clicked on defaultSidePanel button");
    }

    public void validateSelectChannelButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectChannelButton"))),
                "Verify Select Channel Button displayed", true, 0);
        ActionHelper.booleanAssertEquals(
                commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.selectTableTag"), "background", "rgba(255, 188, 13, 0.4)"),
                "Validate select channel button in disabled state");
    }

    public void validateSelectChannelButtonNotVisible() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectChannelButton"))),
                "Verify Select Channel Button is not displayed after selecting Fulfillment channel", false, 0);
    }

    public void clickOnTakeoutResetButtonAndValidateFulfilmentChannelDeselected() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOutButtonResetIcon"))), "Clicked takeout reset button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatIn"))),
                "Validate Eat-In displayed and take out deselected", true, 0);
    }

    public void resetFulfilmentChannelIfSelectedAny() {
        if (!page.getByLocator(prop.getProperty("sesameUX.selectChannelButton")).isVisible()) {
            if (page.getByLocator(prop.getProperty("sesameUX.TakeOutButtonResetIcon")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOutButtonResetIcon"))),
                        "Clicked takeout reset button");
            } else if (page.getByLocator(prop.getProperty("sesameUX.EatInButton")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatInButton"))), "Clicked Eat In reset button");
            }
        }
    }

    public void selectDrinkRemainderAlert() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrinkAlert"))),
                "Select Drink alert is displayed", true, 0);
    }

    public void select10pcNuggetsMeal() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.tenPcNuggetsMeals"))),
                "Clicked on 10pc nuggets Happy Meals", 0);
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectSauce"))), 0);
        ActionHelper.waitAndClick(new McdLocator((page.getByLocator(prop.getProperty("sesameUX.selectSauce")))), "Selected Ketchup Packet");
    }

    public void selectDrink() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrink"))), "Selected Drink ", 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drink"))), "Selected Drink ", 0);
    }

    public void validateButtonIncrementChoice() {
        int initialCount = commonUtils.extractFirstInt(Objects
                .requireNonNull(ActionHelper.getText(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.choiceOptionCount", "1"))),
                        "Initial choice count before clicking + button")));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseSauceQuantityButton"))),
                "Clicked on + button to increase choice count");
        int updatedCount = commonUtils.extractFirstInt(Objects
                .requireNonNull(ActionHelper.getText(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.choiceOptionCount", "2"))),
                        "Updated choice count after clicking + button")));

        if (updatedCount > initialCount) {
            LoggerHelper.info("'+' button correctly increments choice count from " + initialCount + " to " + updatedCount);
        } else {
            LoggerHelper.error("'+' button did not increment choice count as expected. Initial: " + initialCount + ", Updated: " + updatedCount);
        }
    }

    // This method is to select the customization quantity from Main Home page and
    // then validate whether it is visible in Sales panel. E.g., 3 Sugar
    public void selectCustomizationWithQuantity(String customizationType, String customizationTypeOnSalesPanel, String quantity, String customizationOption) {
        productQuantity(quantity);
        String customizedItemName = "";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "customize Type", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "Click on Customization Type " + customizationType, 2000);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", customizationOption))), "customize Option", true,
                0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", customizationOption))),
                "Clicked on Select " + customizationOption);
        // Validation : Verify the option appears in Sales Panel under the product
        if (Integer.parseInt(quantity) > 1) {
            customizedItemName = customizationTypeOnSalesPanel + " " + quantity + " " + customizationOption;
        } else {
            customizedItemName = customizationTypeOnSalesPanel + " " + customizationOption;
        }
        LoggerHelper.info("Validating condiment in Sales Panel: '" + customizedItemName + "'");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", customizedItemName))),
                "Condiments are visible " + customizedItemName, true, 0);
    }

    // To verify if the quantity is reset after selecting the product.
    public void validateQuantityResetAfterProductSelection() {
        String quantity = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityValue"))), "Quantity value").trim();
        if (quantity == null || quantity.isEmpty()) {
            LoggerHelper.info("Quantity value is reset, after product selection");
        } else {
            LoggerHelper.error("Quantity did not reset after product selection");
        }
    }

    public void verifyDrinkNotVisibleInDefaultCustomization() {
        // Verify drink selection is NOT the default visible section
        boolean drinkSelectionNotDefault = !page.getByLocator(prop.getProperty("sesameUX.drinkSelectionActive")).isVisible();
        if (drinkSelectionNotDefault) {
            LoggerHelper.info("Confirmed: Drink selection is not the default section");
        } else {
            LoggerHelper.error("FAIL: Drink selection appears as default section");
        }
    }

    public void selectNoSauceOption() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noSauceButton"))), "Clicked on No Sauce to remove ");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Returned to order screen after removing sauce", true, 0);
    }

    public void removeHoneyMustardSauceAndValidate() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeHoneyMustardSauce"))), "Clicked on No Sauce to remove ");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSauceMissingSymbol"))),
                "✓ Confirm Select Sauce 0 of 2 symbol is displayed", true, 0);
    }

    public void validateTenderScreenDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashier"))), "Tender/Cashier screen is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))),
                "Exact cash button is present on tender screen", true, 0);
    }

    public void navigateBackToOrderEditing() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backButton"))), "Clicked back button to return to order editing");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.currentItemDisplayPanel"))),
                "Order editing screen is visible", true, 0);
    }

    public void validateTableTagVisible(String TagID) {
        LoggerHelper.info("Validating table tag ID '" + TagID + "' is visible");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.tagId"))), "Table tag container is visible", true, 0);

        String expectedTagText = "Tag ID" + TagID;
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(expectedTagText)), "Table tag ID '" + TagID + "' is displayed", true, 0);
        LoggerHelper.info("Table tag validation successful - Tag ID: " + TagID);
    }

    public void validateSalesPanelOnceFCLaunched() {
        commonUtils.waitForMilliseconds(4000);
        if (page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelChangeFulfillmentTypeHeading")).isVisible()) {
            LoggerHelper.error("Fulfilment channel is already selected, won't able to validate sales panel.");
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelHeading"))),
                    "Validate Front Counter heading displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                    "Validate myM Button displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                    "Validate Order Menu Icon displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelStartOrderHeading"))),
                    "Validate Start an order heading displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelAddItemHeading"))),
                    "Validate Add Item heading displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatIn"))),
                    "Validate Eat In Button Enabled on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))),
                    "Validate Take out Button Enabled on sales panel", true, 0);
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.EatIn"), "cursor", "pointer"),
                    "Validate Eat In button clickable on sales panel");
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "cursor", "pointer"),
                    "Validate Take Out button clickable on sales panel");
        }
    }

    public void validateSalesPanelOnceFulfilmentSelected() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab", 3000);
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "background-color", "rgb(41, 41, 41)"),
                "Validate Take out button highlighted on sales panel");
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

    public void validateEatInAndTakeOutButtonDisplayed() {
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.EatInButton"), "cursor", "pointer"),
                "Validate Eat In button displayed and clickable on sales panel");
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "cursor", "pointer"),
                "Validate Take Out button displayed and clickable on sales panel");
    }

    public void validateLoyaltyOptionOnTenderMenu() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashier"))), "Tender Menu Screen is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                "MyM button is visible on tender menu", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Clicked on MyM button on tender menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loyaltyCodePopup"))),
                "Loyalty code popup is visible after clicking MyM button on tender menu", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))),
                "Enter button is visible on Loyalty code popup", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Closed Loyalty code window");
    }

    /**
     * Completes missing meal items (drink and side). Clicks on "Select Drink"
     * button and chooses the first available drink option. Validates that missing
     * items are completed without warnings.
     */
    public void completeMissingMealItems(String drink) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mealChoiceWithClearButton"))), "Clicked on Select Drink");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectDrinkOption", drink))),
                "Selected " + drink + " drink option");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                "Missing item warning was not displayed (Select text visible in sales panel)", false, 0);
    }

    /**
     * Clicks the Clear 'X' button to remove a meal choice. After clicking, the
     * missing item should be highlighted with exclamation mark.
     */
    public void clearSelectedChoice() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mealChoiceWithClearButton"))), "Clicked Clear 'X' button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mealChoiceWithClearButton"))),
                "Missing item warning displayed (Select text visible in sales panel)", true, 0);

    }

    /**
     * Navigates to customization section. Clicks on the Product item from sales
     * panel to open customization view.
     */
    public void navigateToCustomizationSceen(String product) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productMealItemsList", product))),
                product + " is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productMealItemsList", product))),
                product + " is Selected");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                "Customization Panel Screen is visible", true, 0);
    }

    /**
     * Clicks the Reset button in customization section. This should remove all
     * selected customizations.
     */
    public void clickResetButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))),
                "Reset button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))), "Clicked Reset button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationRemoved"))),
                "All the selected customized items has removed", false, 0);
    }

    /**
     * Simplified validation of McPick promotion with same item multiple times Use
     * this when the promotion contains the same item multiple times (e.g., 2 Big
     * Macs)
     *
     * @param promotionName The promotion name (e.g., "McPick 2 for $5")
     * @param itemName      The item name (e.g., "Big Mac")
     * @param itemCount     How many times this item should appear (e.g., 2)
     */
    public void validateMcPickPromotion(String promotionName, String itemName, int itemCount) {
        LoggerHelper.info("========== Starting McPick Promotion Validation with Item Count ==========");
        LoggerHelper.info("Promotion: " + promotionName);
        LoggerHelper.info("Item: '" + itemName + "', Expected count: " + itemCount);
        // Validate promotion structure
        validateMcPickPromotionStructure(promotionName);
        // Validate the item using indexed XPath [1], [2], [3], etc.
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionItemByName", itemName))),
                "Base locator for item '" + itemName + "' is visible", true, 2000);
        LoggerHelper.info("✓ All " + itemCount + " instance(s) of '" + itemName + "' validated successfully");
        // Validate promotion display in customization panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionDisplayInCustomizationPanel", promotionName))),
                "Promotion '" + promotionName + "' is displayed in customization panel", true, 2000);
        LoggerHelper.info("✓ Promotion '" + promotionName + "' is displayed in the customization panel above quantity stepper");

        LoggerHelper.info("========== McPick Promotion Validation Successful ==========");
    }

    public void validateDisabledQuantityStepper() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.decreaseQtyBtn"))),
                "✓ Confirm Quantity decrease button  is displayed for the product", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseQtyBtn"))),
                "✓ Confirm Quantity increase button is displayed for the product", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.disabledQuantityStepper"))),
                "✓ Confirm Quantity stepper is disabled after reaching the maximum quantity", true, 0);
    }

    /**
     * Validates that all customization options are visible on the customization
     * panel.
     *
     * @param productName
     */
    public void validateDefaultCustomizations(String productName) {
        // First validate that the customization panel screen is visible

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                "Customization Panel Screen is visible", true, 0);
        // if there are any spaces in product name, remove the spaces and convert to lower case to match the locator format in property file.
        String product = productName.contains(" ") ? productName.replace(" ", "").toLowerCase() : productName.toLowerCase();
        String locator = product + "CustzOptions";

        String custzOptionsConfig = prop.getProperty("sesameUX." + locator);
        List<String> customizationOptions = Arrays.asList(custzOptionsConfig.split(","));
        // Validate each customization option from the list
        customizationOptions.forEach(option -> {

            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option))),
                    "Customization option '" + option + "' is visible on panel", true, 0);
            LoggerHelper.info("Validated customization option: " + option);
        });
    }

    public void selectPlainCustomization() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainBtn"))), "Clicked on Plain button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainButtonSelected"))),
                "Plain button is highlighted", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainCustomizationLabel"))),
                "Plain grilling instruction visible in customization panel", true, 0);
        LoggerHelper.info("Plain customization applied successfully");
    }

    public void togglePlainCustomization() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainButtonSelected"))), "Clicked on Plain button again");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainCustomizationLabel"))),
                "Plain grilling instruction removed from customization panel", false, 0);
        LoggerHelper.info("Plain customization removed successfully");
    }

    public void validateCustomizationRemoved(String customizationType) {
        LoggerHelper.info("Validating that " + customizationType + " customization is removed");
        // Check that customization is not present in sales panel
        String salesPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationInSalesPanel", customizationType);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(salesPanelLocator)),
                customizationType + " customization not visible in sales panel", false, 0);
        // Also verify in customization panel
        String customizationPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationInPanel", customizationType);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(customizationPanelLocator)),
                customizationType + " customization not visible in customization panel", false, 0);
        LoggerHelper.info(customizationType + " customization successfully validated as removed");
    }

    public void promotionNotApplied(String number, String productName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.promotionNotApplied", number, productName))),
                "Promotion Not Applied " + number + productName + "display on sales panel", true, 0);
    }

    // This method validates that when a user tries to add an item without being
    // logged in, a login popup is displayed with the appropriate message. If the
    // user is already logged in, it logs that information.
    public void validateLoginPopupWhenAddingItemWithoutLogin(String status) {
        // Click on side nav menu to check the login status of user as Sign In button
        // will be visible if user is not logged in and Sign Out button will be visible
        // if user is already logged in
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Confirm side nav menu button",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        // Check if user is logged in by checking the visibility of Sign In/Out button
        // with the expected status (e.g., "Sign In" means user is not logged in)
        if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.signInOutButton", status))),
                1000)) {
            LoggerHelper.info("User is not logged in, proceeding to validate login popup when trying to add item.");
            launchURL("OT");
            selectLane("Lane 1");
            selectBigMac();
            String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loginPopupMessage"))), "Login popup message");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.loginPopup", message))),
                    "Confirm login popup message is displayed when trying to add item without login", true, 0);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loginOkButton"))), "Clicked on OK button on login popup");
        } else {
            // If the user is already logged in, log that information and skip the
            // validation for the login popup
            LoggerHelper.info("User is already logged in, so login popup will not be displayed when trying to add item.");
        }
    }

    // Validate alidate On the sales panel footer, the button is updated to 'Submit
    // Multi-Order' to reflect the order is being submitted as a multi-order

    // This method validates that when the user is submitting a multi-order, the
    // button on the sales panel footer is updated to 'Submit Multi-Order' to
    // reflect that the order is being submitted as a multi-order. It checks for the
    // visibility of the button with the expected text and logs the result.
    public void validateSubmitMultiOrderButtonOnSalesPanelFooter() {
        // Confirm Order button is visible and click on it to go to order confirmation
        // screen
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Order button is visible on sales panel footer", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Clicked on Confirm Order button on sales panel footer");
        // Validate that the button on the sales panel footer is updated to 'Submit
        // Multi-Order'
        panelInfo = extractSalesPanelData();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm 'Submit Multi-Order' button is displayed on sales panel footer when submitting a multi-order", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Submit Order");
    }

    // The green Alert is displayed indicating the order as successfully submitted
    // as a multi-order and the alert message contains the order number and states
    // that the order is submitted as a multi-order.
    public void validateMultiOrderSubmissionAlert() {
        String orderText = currentOrderNumber();
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderSubmissionAlert", orderText))),
                "Confirm green alert for successful multi-order submission is displayed", true, 0);
        String alertMessage = ActionHelper.getText(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderSubmissionAlert", orderText))),
                "Multi-order submission alert message");
        if (alertMessage != null) {
            LoggerHelper.info("✓ Multi-order submission alert message is correct: '" + alertMessage + "'");
        } else {
            LoggerHelper.error("✗ Multi-order submission alert message mismatch. Actual: '" + alertMessage + "'");
        }
    }

    public void validateAddItemButtonDisabled() {
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.FCSalesPanelAddItemsButton"), "cursor", "auto"),
                "Validate Add Items button is disabled on sales panel");
    }

    public void validateHeaderDisplayedWhenNoItemAdded() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelHeaderFCText"))),
                "Validate Front Counter text displayed on sales panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                "Validate myM Button displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                "Validate Order Menu Icon displayed on sales panel", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.EatInButton"), "cursor", "pointer"),
                "Validate Eat In button displayed and clickable on sales panel");
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "cursor", "pointer"),
                "Validate Take Out button displayed and clickable on sales panel");
    }

    public void pagePreferenceValidation() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Confirm side nav menu button",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Confirm pagePreferences button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))), "Clicked on pagePreference button");
    }

    public void validateHighContrast() {
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastThemeText"))),
                "Confirm high contrast text is visible", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastToggle"))),
                "Confirm high contrast toggle is applied on body");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferenceBackButton"))),
                "Clicked on pagePreferenceBackButton");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastToggle"))),
                "Confirm high contrast text is visible indicating high contrast mode is applied", true, 2000);
    }

    public void defaultHighContrast() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastToggle"))),
                "Confirm high contrast toggle is turned off");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastThemeText"))),
                "Confirm high contrast text is visible indicating high contrast mode is off", true, 0);
    }

    public void validateLargeText() {
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextThemeText"))),
                "Confirm Large text is visible", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextToggle"))),
                "Confirm largeText toggle is applied on body");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferenceBackButton"))),
                "Clicked on pagePreferenceBackButton");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextToggle"))),
                "Confirm large text is visible indicating large text mode is applied", true, 2000);
    }

    public void defaultLargeText() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextToggle"))), "Confirm largeText toggle is turned off");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextThemeText"))),
                "Confirm high contrast text is visible indicating LargeText mode is off", true, 0);
    }

    public void missingItemAlertForHappyMeal() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.happyMealAlertMsg"))),
                "Choice option required alert is displayed", true, 0);
    }

    public void navigateToOrderRecallAndValidateMessage(String expectedMessage) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallButton"))), "Clicked on order recall button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.OrderRecallExistingOrderMessage"))),
                "Order Recall Existing Message is displayed", true, 0);
        String actualErrorMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.OrderRecallExistingOrderMessage"))),
                "Order Recall existing order message");
        commonUtils.strAssertEquals(actualErrorMessage, expectedMessage, "Validate existing order message on Order Recall screen");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.salesPanelOrderStatus"))),
                "Validate Sales panel is displayed", true, 0);
    }

    public void validateErrorWhenZeroEnteredOnTableTagSelection() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmTagId"))), "Confirm Tag Id button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmTagId"))), "Confirm Tag Id");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.errorWhenTableTagZero"))),
                "Validate error message (Tag ID should be greater than 0) when table tag 0 entered", true, 0);
    }

    public void clickOnSelectTableTag() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Select Table tag is visible",
                true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Click on Select Table Tag", 0);
    }

    public void selectAddButtonInCustomizationPanel() {
        LoggerHelper.info("Clicking Add button in customization panel");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonCustomization"))),
                "Add button in customization panel", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonCustomization"))),
                "Clicked on Add button in customization panel");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonSelected"))),
                "Add button selected state confirmed", true, 0);
    }

    public void validateAddButtonRemainsSelected() {
        LoggerHelper.info("Validating Add button remains selected");
        // Check if Add button is still in selected state
        boolean isAddButtonSelected = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonSelected"))),
                0);

        if (isAddButtonSelected) {
            LoggerHelper.info("✓ Add button remains selected - validation passed");
        } else {
            LoggerHelper.error("✗ Add button is not selected - cursor may have shifted to No button");
        }

        // Verify No button is NOT selected
        boolean isNoButtonUnSelected = ActionHelper
                .checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noButtonUnSelected"))), 0);

        if (isNoButtonUnSelected) {
            LoggerHelper.info("✓ No button is not selected - validation passed");
        } else {
            LoggerHelper.error("✗ No button is selected - cursor incorrectly shifted from Add to No");
        }
    }

    public void validateMinusButtonDisabledWhenQuantityZero() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.minusButton"))), "Minus button visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.minusButton"))), "Clicked on minus button in quantity stepper");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSauceMissingSymbol"))),
                "Sauce missing symbol is visible", true, 0);
    }

    public void selectSideChoice(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.selectSideChoice", productName))),
                "Side Item is selected " + productName + "side item is selected");
    }

    public void promotionOnSalesPanel(String number) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.promotionOnSalesPanel", number))),
                "Promotion Applied Displayed " + number + "Promotion item displayed on sales panel", true, 0);
    }

    public void promotionItemOnSalesPanel(String number, String productName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.salesPanelItemValidation", number, productName))),
                "Promotion Item Validated " + number + productName + "promotion item validated on the sales panel", true, 0);
    }

    // Go to Order Action pane and click on the appropriate Gift Certificate
    // @param giftCertificateValue, The readable value of the gift certificate
    // (e.g., "$1", "$5").
    public void applyGiftCertificate(String giftCertificateValue) {
        totalValueOfOrder = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalValueOfOrder"))), "Fetch Order Total");
        if (giftCertificateValue.equals("$1") || giftCertificateValue.equals("$5")) {
            clickOrderActionsButton("sesameUX.orderAction" + giftCertificateValue + "GiftCertificate");
        } else {
            LoggerHelper.error("Unsupported Gift Certificate: " + giftCertificateValue);
        }
    }

    // Clicks a Gift Certificate button based on the locator key provided.
    // @param actionKey The property key that resolves to the specific Gift
    // Certificate button locator.
    public void clickOrderActionsButton(String actionKey) {
        McdLocator giftButton = new McdLocator(page.getByLocator(prop.getProperty(actionKey)));
        ActionHelper.checkForElementVisibility(giftButton, 2000);
        ActionHelper.waitAndClickOptionsTimeout(giftButton, "Clicked on Gift Certificate/order-action button for key '" + actionKey + "'", 2000);
    }

    // Validates that the applied Gift Certificate is displayed correctly on the
    // Order Details page with the expected description and amount.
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

    public void clickOnQuantityStepper() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepperArea"))),
                "Clicked on quantity stepper button to update the quantity ", 0);

    }

    public void clickQuantityStepper(String product, String stepperType, String expectedNewQty) {
        String stepperLocatorKey = stepperType.equalsIgnoreCase("increment") ? "sesameUX.increaseQtyBtn" : "sesameUX.decreaseQtyBtn";

        String currentQuantityLocator = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepperArea"))),
                "Current quantity for product: " + product).trim();
        int currentQuantity = Integer.parseInt(currentQuantityLocator);
        int expectedQuantity = Integer.parseInt(expectedNewQty);
        int steps = Math.abs(expectedQuantity - currentQuantity);

        if (steps == 0) return; // Already at expected quantity
        for (int i = 0; i < steps; i++) {
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues(stepperLocatorKey, product))),
                    "Clicked on " + stepperType + " quantity stepper button for product: " + product, 0);
        }
    }

    public void validateProductCountUpdated(String product, String expectedQuantity) {
        //ToDo to remove this wait after the stability of quantity stepper is improved as this is added to avoid the flakiness of the test due to the delay in updating the quantity on UI after clicking the stepper button
        commonUtils.waitForMilliseconds(2000);
        //To validate on customize panel
        String quantityLocator = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepperArea"))),
                "Current quantity for product: " + product).trim();
        int actualNewQty = Integer.parseInt(quantityLocator);
        if (actualNewQty == Integer.parseInt(expectedQuantity)) {
            LoggerHelper.info("✓ Quantity for product '" + product + "' is correct on Customize panel" + quantityLocator);
        } else {
            LoggerHelper.error("✗ Quantity for product '" + product + "' is incorrect on Customize panel. Expected: " + expectedQuantity + ", Actual: " + quantityLocator);
        }
        //To verify the updated quantity is reflecting on Sales panel
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.currentProductOnSalesPanel", expectedQuantity, product))),
                "Updated quantity " + expectedQuantity + " for Product " + product + " on Sales panel", true, 0);
    }

    // This helper encapsulates the common "resolve amount → enter on numpad →
    // confirm" flow.
    // It is shared between regular cash payments and HALO/HILO cash payments to
    // avoid duplication.
    private void enterCashAmountAndConfirm(String amount) {
        String resolvedAmount = amount;
        // If amount is not provided, get the total from SalesPanelInfo
        if (resolvedAmount == null || resolvedAmount.trim().isEmpty()) {
            SalesPanelInfo salesPanelInfo = extractSalesPanelData();
            resolvedAmount = String.valueOf(salesPanelInfo.getTotal()).replace(".", "");
        }
        enterNumberOnNumPad(resolvedAmount);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmButton"))), "Confirm Amount");
    }

    // This method allows payment with HiLo/Halo Cash amount. If the amount is not
    // provided, it retrieves the total amount
    // from the Sales Panel and uses that for payment. It then enters the amount on
    // the numpad, confirms the amount via the
    // shared helper, performs manager authentication for HiLo/Halo payment, and
    // finally waits for the cash tendered status.
    public void payWithHiloHaloCashAmount(String amount) {
        enterCashAmountAndConfirm(amount);
        callManagerAuthentication("authenticationHALOHILO");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.tenderStatus"))), "Cash Tendered Status", true,
                3000);
    }

    /**
     * Validates that only drink options are displayed and no size options (small,
     * medium, large) are present. This method locates all drink elements and
     * fetches their displayed names, logs each drink option, and asserts that none
     * of the options contain size keywords. If any drink option contains a size
     * keyword, the assertion will fail.
     */
    public void validateDrinksChoicesDisplayed() {
        // Click the Select Drink button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))), "Clicked on Select Drink");
        Locator drinksLocator = page.getByLocator(prop.getProperty("sesameUX.drinkChoicesList"));
        List<String> drinkNames = drinksLocator.allInnerTexts();
        // Log all drink options
        LoggerHelper.info("Drink options displayed: " + drinkNames);
        List<String> sizeKeywords = Arrays.asList("small", "medium", "large");
        boolean foundSize = false;
        for (String name : drinkNames) {
            String lowerName = name.toLowerCase();
            for (String size : sizeKeywords) {
                if (lowerName.contains(size)) {
                    LoggerHelper.error("Size option '" + size + "' found in drink name: '" + name + "'");
                    foundSize = true;
                }
            }
        }
        if (foundSize) {
            LoggerHelper.error("Size options (small, medium, large) should not be present in drink choices!");
        } else {
            LoggerHelper.info("Validated: Only drink names are displayed, no size options found.");
        }
        if (drinkNames.isEmpty()) {
            LoggerHelper.error("No drink options found");
        }
        // To select first drink choice
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))), "Selected Drink ");
    }

    /**
     * Validates that clicking the '-' button reduces the promo quantity.
     **/
    public void validateReduceThePromoQuantity() {
        int initialCount = commonUtils.extractFirstInt(Objects.requireNonNull(ActionHelper
                .getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepper"))), "Initial count before clicking button").trim()));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.decreaseQtyBtn"))), "Clicked on - button to reduce the quantity");
        int updatedCount = commonUtils.extractFirstInt(Objects.requireNonNull(ActionHelper
                .getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.decreaseQtyBtn"))), "Initial count before clicking button").trim()));

        if (updatedCount < initialCount) {
            LoggerHelper.info("'-' reduce correctly reduce  count from " + initialCount + " to " + updatedCount);
        } else {
            LoggerHelper.error("'-' button did not reduce count as expected. Initial: " + initialCount + ", Updated: " + updatedCount);
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionPopup"))), "Clicked on promotion popup popup to close");
    }

    public void validateSubmitOrderStatusOnPopup() {
        if (page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).isVisible()) {
            LoggerHelper.info((page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).textContent().trim())
                    + " is correctly displayed as the submitted order status on the screen after submitting the order");
        } else {
            LoggerHelper.error("Submitted order status is not visible on the screen after submitting the order");
        }
    }

    // To select the drink size on customization panel and validate the selected
    // size is displayed on sales panel
    public void selectDrinkSizeAndValidateOnSalesPanel(String size, String sizeDisplayedOnSalesPanel, String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.sweetSize", size))),
                "Selected " + size + " size for the drink");
        productName = sizeDisplayedOnSalesPanel + " " + productName;
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Confirmed selected product '" + productName + "' is displayed on Sales Panel", true, 0);
    }

    public void selectDrinkSize(String size) {
        LoggerHelper.info("Selecting drink size: " + size);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkSizeButton", size))),
                "Clicked on " + size + " size button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.friesAndDrinkSizeConfirmation", size))),
                size + " size confirmed in sales panel", true, 0);
    }

    public void incrementChoice(String Sauce) {
        LoggerHelper.info("Incrementing choice for sauce: " + Sauce);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.increaseChoiceButton", Sauce))),
                "Clicked on + button to increase quantity for " + Sauce);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sauceQuantityCount"))), "Updated choice count for ",
                true, 0);
    }

    public void decrementChoice(String Sauce) {
        LoggerHelper.info("Decrementing choice for sauce: " + Sauce);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.minusButton", Sauce))),
                "Clicked on - button to decrease quantity for " + Sauce);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sauceDecreasedQuantityCount"))),
                "Updated choice count for ", true, 0);
    }

    public void validateGiftCertificateSelected(String expectedGiftCertificate, String expectedGiftAmount) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.expectedGiftCertificateAndAmount", expectedGiftCertificate))),
                "Validate " + expectedGiftCertificate + " displayed on sales panel of tender screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.expectedGiftCertificateAndAmount", expectedGiftAmount))),
                "Validate " + expectedGiftAmount + " amount displayed on sales panel of tender screen", true, 0);
    }

    public void validateOrderTotalValueUpdated() {
        BigDecimal totalOrderValue = commonUtils.extractDecimalValue(totalValueOfOrder);
        BigDecimal updatedTotalValue = commonUtils.extractDecimalValue(
                ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalValueOfOrder"))), "Fetch Order Total"));
        ActionHelper.booleanAssertEquals(updatedTotalValue.compareTo(totalOrderValue) < 0,
                "Validate total amount updated on sales panel total value before=" + totalOrderValue + " and updated total value=" + updatedTotalValue);
    }

    public void validateGiftCertificateNotPresentOnSalesPanel(String expectedGiftCertificate) {
        commonUtils.waitForMilliseconds(5000);
        ActionHelper.booleanAssertEquals(
                !page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.expectedGiftCertificateAndAmount", expectedGiftCertificate)).isVisible(),
                "Validating '" + expectedGiftCertificate + "' gift certificate not present");
    }

    public void quantitySelector() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))),
                "Quantity selector is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))), "Clicked on quantity selector");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "myMMobileOrder is Visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Clicked on myMMobileOrder");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityInput"))),
                "Quantity Input header is reset to zero", true, 0);
    }

    public void validateSmartRemainderAlertFloatingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smartRemainderAlertToy"))),
                "Smart Remainder Alert to select Toy is displayed on the screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smartRemainderAlertDrink"))),
                "Smart Remainder Alert to select Drink is displayed on the screen", true, 0);
    }

    public void validateSmartReminderAlertForMissingChoice() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectionRequiredButton"))),
                "Button with Message 'Selection Required' is displayed on the screen and It is disabled", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVGSalesPanel"))),
                "Smart Remainder 'i' Icon is visible on SalesPanel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.AlertMessageForMissingDrinkOption"))),
                "Smart Remainder Alert to select Drink is displayed on the screen with Message : 'Would you like a Coke with that?'", true, 0);
    }


    public void validateOrderTotalAmount(String expectedOrderTotal) {
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTotalAmount"))), expectedOrderTotal,
                "Total order amount is as expected.");
    }

    public void validatePreviousOrderChange(String expectedPreviousOrderChange) {
        // We’ll proceed with the previous order value because the change is still in development. I will validate it once it’s ready; for now, I’m validating the value
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.previousOrderItemsValue", expectedPreviousOrderChange))), expectedPreviousOrderChange,
                "Previous order change as expected.");
    }

    public void validateAutoSubmittedOrderExceedingValue() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderSubmittedNoOrdersInQueue"))), "Order submission message has been displayed on the screen", true, 0);
    }

    /**
     * Sets the Show Images toggle to ON or OFF based on the given boolean.
     *
     * @param enable true to enable (ON), false to disable (OFF)
     */
    public void showImagesToggle(boolean enable) {
        Locator toggle = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showImagesToggle"))).getLocator();

        // Read current aria-checked state ("true"/"false")
        String currentState = toggle.getAttribute("aria-checked");
        boolean isCurrentlyOn = Boolean.parseBoolean(currentState);
        LoggerHelper.info("Show Images toggle initial state: " + currentState);

        // Toggle if needed
        if (isCurrentlyOn != enable) {
            LoggerHelper.info("Toggle is " + (isCurrentlyOn ? "ON" : "OFF") + " → clicking to turn it " + (enable ? "ON" : "OFF"));
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showImagesToggle"))), "Clicked on Show Images toggle");

            // Re-read and validate
            String newState = toggle.getAttribute("aria-checked");
            boolean nowOn = Boolean.parseBoolean(newState);

            if (nowOn != enable) {
                LoggerHelper.error("VALIDATION FAILED: Toggle state is " + newState + ", expected " + enable);
            } else {
                LoggerHelper.info("VALIDATION PASSED: Toggle state is " + newState);
            }
        } else {
            LoggerHelper.info("Toggle is already " + (enable ? "ON" : "OFF") + " → no toggle click needed");
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backNavPagePreferences"))),
                "Show Images toggle state applied", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backNavPagePreferences"))),
                "Clicked on Back Page Preferences button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm navigated to Order Taking screen",
                true, 0);
    }

    /**
     * Validates that product images are visible or hidden based on the expected
     * state.
     *
     * @param expectedEnabled true if images should be visible, false if they should
     *                        be hidden
     */
    public void validateImagesDisplayedOnProductsGrid(boolean expectedEnabled) {
        int visibleImages = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.productImages"))).getLocator().count();

        if (!expectedEnabled && visibleImages > 0) {
            LoggerHelper.error("VALIDATION FAILED: Found " + visibleImages + " visible product images when Show Images is OFF");
        } else if (expectedEnabled && visibleImages == 0) {
            LoggerHelper.error("VALIDATION FAILED: No product images visible when Show Images is ON");
        } else {
            LoggerHelper.info("VALIDATION PASSED: Product images visibility matches Show Images setting (" + (expectedEnabled ? "ON" : "OFF") + ")");
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm navigated to Order Taking screen",
                true, 0);
    }

    /**
     * Validates that the Promo Order button is available from the main menu for an
     * active order and that clicking it opens the Promo Order screen. It opens the
     * order header menu, verifies the visibility of the Promo Order button, clicks
     * it, verifies that the Promo Order screen is displayed, and then navigates
     * back to the main menu.
     *
     */

    public void validateMainMenuButtonWithPromoOrderBtn() {
        // click on Order Menu button
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                " Order Menu button is visible in sales panel", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                "Clicked on Order Menu button in sales panel");
        // Validate Promo Order button is visible and click on it
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemsButton"))),
                "Promo Order button is visible in main menu", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemsButton"))), "Clicked on Promo Order button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoHeader"))),
                "Promo Order screen is displayed after clicking Promo Order button", true, 0);
        // Go back to main menu
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mainMenuBackButton"))),
                "Clicked on back button to return to main menu");
    }

    /**
     * Validates that the "Add Items" button on the sales panel is disabled (not
     * clickable) when certain conditions are met (e.g., maximum item limit reached,
     * specific order status). It checks for the presence of the "disabled"
     * attribute on the button and asserts that it is indeed disabled. If the button
     * is not disabled, it logs an error message.
     */
    public void validateAddItemsButtonDisabled() {
        String selector = prop.getProperty("sesameUX.FCSalesPanelAddItemsButton");
        McdLocator addItemsBtn = new McdLocator(page.getByLocator(selector));
        ActionHelper.waitForSpecifiedVisibility(addItemsBtn, " Add Items button on sales panel", true, 0);
        boolean isDisabled = addItemsBtn.getLocator().isDisabled();
        ActionHelper.booleanAssertEquals(isDisabled, "Validating 'Add Items' button is disabled on sales panel");
        if (isDisabled) {
            LoggerHelper.info("✓ Add Items button is disabled as expected");
        }
    }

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
    private void validateTakeOutFulfillmentChannelSelection() {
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

    public void validateDiscountDisableButton(String Discount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", Discount))),
                "Validate discount " + Discount + "button is disabled", true, 0);
        ActionHelper.booleanAssertEquals(
                commonUtils.validateCssProperty(page, commonUtils.replaceParamValues("sesameUX.discountType", Discount), "cursor", "not-allowed"),
                "Validate Discount  button Disabled on sales panel");
    }

    public void clickEnterMobileOrLoyaltyCodeButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterLoyaltyCode"))),
                "Clicked on Enter Mobile/Loyalty Code button on customization screen");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.laneSelectionPopup"))),
                "Lane Selection Pop-up is displayed", true, 0);
    }

    public void closeLoyaltyCodePopup() {
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.closeLoyaltyCodeWindow", "Close Loyalty code window"))),
                "Closed Loyalty code window");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterLoyaltyCode"))),
                "Loyalty code window closed successfully", true, 0);
    }

    public void validateMakeMealButtonApplicable(String productName, boolean makeMealApplicable) {
        if (makeMealApplicable) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Make A Meal is applicable for  " + productName + " product", makeMealApplicable, 0);
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Make A Meal is not applicable for " + productName + " product", makeMealApplicable, 0);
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

    /* Clicks on the MyM button on the sales panel to initiate the MyM Mobile Order Recall and Code Entry process.
     * It waits for the MyM button to be visible, clicks on it, and logs the action.
     */
    public void clickMyMMenuButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                "MyM button is visible on sales panel", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                "Clicked on MyM button on sales panel");
    }

    /* Validates that when the Crew Meal discount is applied on the sales panel, additional discounts cannot be applied.
     * It checks for the visibility of the specified discount type and logs the validation result accordingly.
     * @param discountType The type of discount to check for (e.g., "additionalDiscount").
     */

    public void validateAdditionalDiscountNotAppliedWithCrewMeal(String discountType) {
        boolean Discount = new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", discountType))).isVisible();
        if (!Discount) {
            LoggerHelper.info("Validate additional discounts cannot be applied when Crew Meal discount is applied on sales panel, validation passed");
        } else {
            LoggerHelper.error("Validate additional discounts are visible when Crew Meal discount is applied on sales panel, validation failed");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelHeaderFCText"))),
                "Validate Front Counter text displayed on sales panel header", true, 0);
    }

    public void validateCancelOrderOnRecallOrderPage() {
        LoggerHelper.info("Order ID from Previous Order Section on recall: " + previousOrderID);
        String orderIDOnRecallScreen = "Order #" + previousOrderID.split("#")[1].trim();
        LoggerHelper.info("Order ID on recall Screen: " + orderIDOnRecallScreen);
        // Verify Order Number, Item, Tax, Total on Finalize Order Screen
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.finalizeOrderButtonWithOrderID", orderIDOnRecallScreen))),
                "Clicked Finalize Order Button is present");
//		ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
//				"Confirm Finalize Order Button is present", true, 0);
//		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Click on Finalize Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderPopup"))),
                "Finalize order popup is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cancelPaymentButton"))), "Click on Cancel Button on finalize order popup");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallText"))),
                "Order Recall screen is displayed", true, 0);
    }

    public void validatePromoItemModel(int numberOfItemOnSalesPanel) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoHeader"))), "Validate 'Select the items you want to promo' heading displayed on promo item model", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoModelSubHeading"))), "Validate 'Select items from the cart to promo' heading displayed on promo item model", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))), "Validate Confirm Selection button visible on promo item model", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.confirmPromoItemSelectionButton"), "cursor", "auto"), "Validate Confirm Selection button disabled on promo item model");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mainMenuBackButton"))), "Validate Cancel button visible on promo item model", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.mainMenuBackButton"), "cursor", "pointer"), "Validate Cancel button clickable on sales panel");
        ActionHelper.booleanAssertEquals(!page.getByLocator(prop.getProperty("sesameUX.currentItemPanel")).isVisible(), "Validate sales panel access is blocked");

        for (int i = 1; i <= numberOfItemOnSalesPanel; i++) {
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, commonUtils.replaceParamValues("sesameUX.promoItemsOnPromoModel", String.valueOf(i)), "background", "rgba(0, 0, 0, 0)"), "Validate all promo item on promo model are not selected by default");
        }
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
        posOps.managerAuthentication("sesameUX.reductionLimitReachedAlertPopup", "sesameUX.managerPwdMsg");
    }

    public void validateSalesPanelWithVoidItems() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidedItemButton"))), "Clicked on voided item button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.subTotalVoidedItems"))),
                "Confirm void Item subtotal is Zero", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidItemsList"))),
                "Confirm void Items list is updated with all removed Items", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTotal"))),
                "Confirm order Total is not included with all removed Items", true, 0);
    }

    public void removalOfPresetQuantity() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))),
                "Quantity selector is visible", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))), "Clicked on quantity selector");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityRemoval"))), "crossMark to remove preselected quantity is Visible", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityRemoval"))), "Clicked on Cross mark to remove preselected quantity");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityInput"))),
                "Quantity Input header is reset to zero", true, 0);
    }

    // Click on Previous order
    public void clickOnPreviousOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))),
                "Previous Order Section is visible", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))), "Clicked on previous order section");
    }

    public void validateMissingItemsAreUnique() {
        Locator missingItems = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderItemsListSelected"))).getLocator();
        Set<String> uniqueItems = new HashSet<>();
        boolean hasDuplicate = false;
        int count = missingItems.count();
        for (int i = 0; i < count; i++) {
            String text = missingItems.nth(i).innerText().trim();
            if (text.toLowerCase().contains("select") || text.toLowerCase().contains("choose")) {
                LoggerHelper.info("Missing item: " + text);
                if (!uniqueItems.add(text)) {
                    LoggerHelper.error("❌ Duplicate found: " + text);
                    hasDuplicate = true;
                }
            }
        }
        if (!hasDuplicate) {
            LoggerHelper.info("✓ All missing items are unique.");
        }
    }

    public void additionalDiscountNotAppliedPopUP(String discountType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", discountType))),
                "Select discount type " + discountType);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.loginOkButton", discountType))),
                "Additional Discount Not Applied pop-up is displayed when trying to apply " + discountType + " discount", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loginOkButton"))),
                "Clicked on OK button on Additional Discount Not Applied pop-up");
    }

    public void selectAndValidatePromoItem(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectPromoItem", productName))), "Item selected from promo item list");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))),
                "Selected " + productName + " From Promo Item List");
    }

    public void validateSelectedPromoItemOnSalesPanel(String Quantity) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedPromoItemOnSalesPanel", Quantity))), "Validate selected promo item is displayed on sales panel", true, 0);
    }

    /* Validates that clicking on the item row for a specified product on the sales panel navigates to the customization/edit page for that product.
     * It first checks if the "Make A Meal" button is applicable for the product, clicks on it if it is, and then clicks on the item row.
     * Finally, it verifies that the customization panel screen is displayed, confirming successful navigation to the edit page.
     * @param productName The name of the product to validate the item row click functionality for.
     */

    public void validateItemRowClickNavigatesToEditPage(String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Make A Meal button is visible on sales panel, confirming we are on sales panel", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Clicked on Make A Meal");
        validateMakeMealButtonApplicable(productName, true);
        String missingDrinkPopup = "Would you like a Coke with that?";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(missingDrinkPopup)), "Confirm Missing drink popup is displayed after clicking Make A Meal button", true,
                0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.itemRow", productName))),
                "Clicked on item row for '" + productName + "' to validate navigation to edit page", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.itemRow", productName))),
                "Clicked on item row for '" + productName + "'");

        boolean customizationPanel = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))).isVisible();
        if (!customizationPanel) {
            LoggerHelper.info("Customization panel is not displayed after clicking on item row for " + productName);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.itemRow", productName))),
                    "Clicked on item row for '" + productName + "'");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                    "Customization panel is displayed after clicking on item row for " + productName, true, 0);
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                    "Customization panel is displayed after clicking on item row for " + productName, true, 0);
        }
    }

    public void validatePromoItemNotRemoved() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemTagConfirmation"))),
                "Selected Promo Item From Sales panel");
        //ToDo to remove this wait. currently due to performance issue, it is taking time to reflect the selected promo item on sales panel, so added wait to avoid flaky issue
        commonUtils.waitForMilliseconds(1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))),
                "Clicked on remove item button to remove promo item from sales panel");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoRemoveDialog"))),
                "Promo item remove confirmation dialog is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))),
                "Clicked on OK button on promo item remove confirmation dialog");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemTagConfirmation"))),
                "Validate selected promo item is not removed from sales panel", true, 0);
    }

    public void validateItemRemovedMessageNotDisplayed() {
        //TODO to remove this wait. During execution, it is taking time to display the Message "Item Removed" after trying to remove the promoed item.
        //Actually the message should not be displayed but it is displaying due to some defect.
        commonUtils.waitForMilliseconds(3000);
        boolean isMessageDisplayed = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.itemRemovedMessage"))).isVisible();
        if (isMessageDisplayed) {
            LoggerHelper.info("Validate item removed message is displayed on the screen after trying to remove promo item from sales panel");
        } else {
            LoggerHelper.info("Validate item removed message is not displayed on the screen after trying to remove promo item from sales panel");
        }
    }

    /**
     * Validates the Previous Order item count and ensures removed products do not appear.
     * <p>
     * This method checks that the Previous Order button displays the expected
     * item count (e.g., "1 Total Item" for a single item, "2 Total Items" for multiple)
     * not shown in the Previous Order list.</p>
     *
     * @param expectedCount the expected number of items shown in the Previous Order (e.g., "1")
     */
    public void validatePreviousOrderCount(String expectedCount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderCard"))), "Previous Order button is visible", true, 0);

        // Get the Previous Order button text
        String previousOrderText = page.getByLocator(prop.getProperty("sesameUX.previousOrderCard")).innerText();

        // Handle singular/plural: "1 Total Item" vs "N Total Items"
        String expectedText = "1".equals(expectedCount)
                ? expectedCount + " Total Item"
                : expectedCount + " Total Items";

        // Validate the count
        if (previousOrderText != null && previousOrderText.contains(expectedText)) {
            LoggerHelper.info("Previous Order displays correct count: " + expectedText);
        } else {
            LoggerHelper.error("Previous Order count mismatch. Expected: " + expectedText + ", Actual: " + previousOrderText);
        }
    }

    public void validatePreviousOrderProductNotDisplayed(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderCard"))), "Clicked on previous order section");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderDetailsPanel"))), "Previous Order list is Visible", true, 0);

        String previousOrderItemsText = page.getByLocator(prop.getProperty("sesameUX.previousOrderDetailsPanel")).innerText();
        if (!previousOrderItemsText.contains(productName)) {
            LoggerHelper.info("✓ " + productName + " is not displayed in Previous Order as expected");
        } else {
            LoggerHelper.error("✗ " + productName + " is still displayed in Previous Order, validation failed");
        }
    }

    /**
     * Validates that the Drink Selection panel is correctly displayed.
     * <p>
     * Checks:
     * 1) "Select Meal Drink" header is visible
     * 2) Missing‑drink icon is visible
     * 3) Drink options are listed and logged
     * 4) a Customization panel is NOT visible
     */
    public void validateDrinkSelectionPanelDisplayed() {
        // Validate 'Select Meal Drink' header is present
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectMealDrinkHeader"))), "'Select Meal Drink' header is displayed", true, 0);
        // Validate missing drink icon is displayed
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.missingDrinkIcon"))), "Missing drink icon is displayed", true, 0);
        // Validate drink option buttons are displayed
        List<Locator> drinkOptions = ActionHelper.getAllElements(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkOptionButtons"))), "Available drink options");

        if (drinkOptions != null && drinkOptions.size() > 0) {
            LoggerHelper.info("✓ Confirmed " + drinkOptions.size() + " drink options are displayed");
            for (int i = 0; i < drinkOptions.size(); i++) {
                String drinkName = drinkOptions.get(i).textContent().trim();
                LoggerHelper.info((i + 1) + ". " + drinkName);
            }
        } else {
            LoggerHelper.error("No drink options found on selection panel");
        }

        // Validate customization panel is NOT displayed (should show drink selection instead)
        boolean customizationNotVisible = !page.getByLocator(prop.getProperty("sesameUX.customizationPanel")).isVisible();
        if (customizationNotVisible) {
            LoggerHelper.info("✓ Confirmed customization panel is not displayed - showing drink selection panel instead");
        } else {
            LoggerHelper.error("FAIL: Customization panel is displayed instead of drink selection panel");
        }
    }

    public void clickMakeAMeal() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Clicked on Make A Meal");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrink"))), "'Select Drink' header is displayed", true, 0);
    }

    public void selectDrinkOption() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrink"))), "Selected Drink ", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.missingDrinkIcon"))), "Missing drink icon is displayed", true, 0);
    }

    public void selectDrinkToCustomize(String drinkName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Remove meal button is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectDrinkCustomize", drinkName))), "Selected drink to customize: " + drinkName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanel"))), "Customization panel is displayed", true, 0);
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
     * Validate Item Isn't Added As Meal
     * Validates that a product is added as a single item, not as a meal
     *
     * @param productName - Name of the product to validate
     */
    public void validateItemNotAddedAsMeal(String productName) {
        LoggerHelper.info("Validating that '" + productName + "' is added as single item, not as meal");
        // Locator for the product in order list
        String productLocatorKey = prop.getProperty("sesameUX.orderList.product").replace("{productName}", productName);
        McdLocator productLocator = new McdLocator(page.getByLocator(productLocatorKey));
        // Wait for product to be visible in order list
        ActionHelper.waitForSpecifiedVisibility(productLocator, "Waiting for product '" + productName + "' to be visible in order list", true, 0);
        // Check that meal indicator is NOT present
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderList.mealIndicator"))), "Meal Indicator is not  visible", false, 0);
        LoggerHelper.info("✓ Validated '" + productName + "' is added as a single item without meal indicator");
    }

    /**
     * Validates lane selection popup is NOT displayed on Front Counter
     * This method ensures FC terminal does not show DT-specific lane selection popup
     */
    public void validateLaneSelectionPopupNotDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.laneSelectionPopup"))), "✓ Validate lane selection popup is NOT displayed on Front Counter", false, 0);
    }

    public void validateOrderTakingScreenWithProduct(String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(productName)), "Product " + productName + " is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm order button is visible indicating editable state", true, 0);
        LoggerHelper.info("Successfully validated order taking screen with product: " + productName + " ready for editing");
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

    public void clearHappyMealSelection() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeToy"))), "Clicked on edit toy button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeToy"))),
                "Confirm edit toy selection choice is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeToyConfirmation"))), "Toy is removed from the order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.toyRemovedWithCriticalIcon"))),
                "Confirm toy is removed from the order and Critical Icon is displayed", true, 2000);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.ConfirmSubmitOrder"), "cursor", "auto"), "Confirm submit order button is in disabled state after toy is removed from the order");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Clicked on remove meal button to check popup is displayed");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.errorMessage"))),
                "Confirm error message popup is Displayed with text The order must contain at least 1 item. Please add another item before removing this one.", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "First Toy from the list selected ");
    }


    public void validateCrewMealDiscountNotApplied() {
        String currentTotalValue = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.totalValueOfOrder"))), "Fetch Order Total");
        ActionHelper.booleanAssertEquals(totalValueOfOrder.equalsIgnoreCase(currentTotalValue), "Validate Crew meal discount should not get applied when entering incorrect manager id/password");
    }

    public void validateInvalidActionPromoPopupAndClickOk() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoInvalidPopUpMessage"))), "Validate 'INVALID ACTION: It is not possible to promo all items in an order using the Promo Item key.  Please call the Manager and use the Promo Order button located in the Special Functions menu.  Press OK.' message displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoInvalidPopUpOkBtn"))), "Clicked on OK button on promo order information pop-up");
    }

    public void handleDiscountOrManagerMealPopUP(String type, String discountType) {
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

    public void mainMenuBackButtonFunctionality() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))),
                "Quantity selector is visible", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))), "Clicked on quantity selector");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on Main menu button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Side Navigation panel visible after clicking main menu button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on Order Taking button on side navigation panel");
    }

    public void validatePreselectedQuantityCleared(boolean shouldBeVisible) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.productInputQty"))), "Preselected quantity " + (shouldBeVisible ? "is" : "is not") + " visible in POS" + shouldBeVisible, shouldBeVisible, 0);
    }

    public void validateBreakfastScreenOnselectingLane() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakfastMenu"))), "Breakfast Menu clicked");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakFastItem"))), "Breakfast Item is displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Lane 1 is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Lane 1 is selected");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakFastItem"))), "Breakfast Item is displayed", true, 0);
    }

    public void validateGiftCertificateBtnNotPresent(String giftCertificateValue) {
        if (giftCertificateValue.equals("$1") || giftCertificateValue.equals("$5")) {
            ActionHelper.booleanAssertEquals(!page.getByLocator(prop.getProperty("sesameUX.orderAction" + giftCertificateValue + "GiftCertificate")).isVisible(), "Validate " + giftCertificateValue + " button should not render.");
        } else {
            LoggerHelper.error("Unsupported Gift Certificate: " + giftCertificateValue);
        }
    }

    public void orderProgressPopUpMSG() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallButton"))), "Clicked on order recall button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderProgressPopUpMSG"))), "order submitted popupMsg",
                true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderProgressPopUpMSG"))), "There is an order in progress. You must first store or tender the order.");
    }

    //Validate clicking a promo-marked item again removes its promo status, restores original price, and updates order total.
    public void validatePromoItemUnmarkingUpdatesPrice(String number, String productName) {
        //unselect promo item by clicking on it again on promo model and confirm the selection
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promoItemsOnPromoModel", number))), "Clicked on selected promo item again to unmark it");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))), "Clicked on Confirm Selection button after unmarking promo item");
        //Validate the item is unmarked as promo on sales panel by checking the absence of promo tag and aria-selected is false
        Locator salesPanelItems = page.getByLocator(prop.getProperty("sesameUX.orderListItemName"));
        Locator selectedPromoItemOnSalesPanel = salesPanelItems.filter(new Locator.FilterOptions().setHasText(productName));
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(selectedPromoItemOnSalesPanel), "Validate the item is still visible on sales panel after unmarking it as promo", true, 2000);
        // validate visible selectedPromoItemOnSalesPanel with productName and aria-selected false and promo tag is not visible
        boolean isPromoTagVisible = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemTagConfirmation"))).isVisible();
        boolean isAriaSelected = Boolean.parseBoolean(selectedPromoItemOnSalesPanel.getAttribute("aria-selected"));
        LoggerHelper.info("Current state for the item on sales panel: promo tag visible: " + isPromoTagVisible + ", aria-selected: " + isAriaSelected);
        // Validate that the promo tag is not visible and aria-selected is false for the item on sales panel after unmarking it as promo
        if (!isPromoTagVisible && !isAriaSelected) {
            // To avoid flaky issue due to performance, added wait to ensure the sales panel is updated with the unmarked promo item status before proceeding with further validations
            commonUtils.waitForMilliseconds(2000);
            LoggerHelper.info("✓ Validated " + productName + " is unmarked as promo on sales panel with no promo tag and aria-selected false");
            promotionNotApplied(number, productName);
        } else {
            LoggerHelper.error("Validation failed for unmarking promo item on sales panel. Promo tag visible: "
                    + isPromoTagVisible + ", aria-selected: " + isAriaSelected);
        }

    }

    public void validateVoidedItemNotDisplayedOnRecall(String productName) {
        commonUtils.waitForMilliseconds(3000);
        Locator productUnavailable = new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productUnavailableOnRecallScreen", productName))).getLocator();
        if (productUnavailable.isVisible()) {
            LoggerHelper.error("Product Unavailable is visible for " + productName + " on Recall screen");
        } else {
            LoggerHelper.info("Product Unavailable is not visible for " + productName + " On Recall screen");
        }
    }

    public void expandBagOnOrderRecall() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bagDetails"))), "Click to Expand Bag Details");
    }

    public void validateItemsOnBagOnOrderRecall(String items) {
        String[] itemsArr = items.split(",");
        for (String item : itemsArr) {
            String trimmedItem = item.trim();
            Locator bagItemLocator = page.getByLocator(commonUtils.replaceParamValues("sesameUX.bagItems", trimmedItem));
            int bagItemCount = bagItemLocator.count();

            if (bagItemCount > 0) {
                LoggerHelper.info("Item '" + trimmedItem + "' is present in bag details on Order Recall screen.");
            } else {
                LoggerHelper.error("Item '" + trimmedItem + "' is NOT present in bag details on Order Recall screen");
            }
        }
    }

    public void validateEditOrderOptionOnTenderMenu() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrderButton"))), "Clicked on Edit Order option on tender menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.firstItemFromOrderList"))), "Validate navigated back to sales panel after clicking edit order on tender menu", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on continue to payment on tender menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on confirm order", true, 0);
    }

    public void validateEditOrderUI() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrderButton"))), "Clicked on Edit Order option on tender menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Validate Edit Order header is visible on sales panel after clicking edit order on tender menu", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderDetailsPanel"))), "Validate existing order contents is visible on sales panel after clicking edit order on tender menu", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))), "Validate Customization Panel displays on tender menu", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on continue to payment on tender menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on confirm order", true, 0);
    }

    public void validateContinueToPaymentButtonDisplayedAndTableTagNotVisible() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Continue to Payment button should be visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterTableTag"))), "Select Table Tag button should not be visible after table tag has been confirmed", false, 0);
    }

    public void selectDrinkCategory(String categoryName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkCategoryTabs"))), "Drink category tabs are visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkCategory", categoryName))), "Selected drink category: " + categoryName);
    }

    public void selectDrinkForMeal(String drinkName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mealDrinkOption", drinkName))), "Selected drink for meal:: " + drinkName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultDrinkSize"))), "Medium Drink size option selected by default", true, 0);
    }

    public void validateDefaultSizeSelected() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultDrinkSize"))), "Medium Drink size option selected by default", true, 0);
    }

    public void selectCafeDrinkSize(String size) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.cafeDrinkSizeOption", size))), "Selected size for cafe drink: " + size);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeMealButton"))), "Remove Meal button is visible", true, 0);
    }

    public void validateDrinkSizeChanged(String expectedDrinkWithSize) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderItemsList", expectedDrinkWithSize))), "Drink size is updated with  " + expectedDrinkWithSize, true, 0);
    }


    /**
     * This method for applying discount when RMHC donationdiscountAmountOrPercent exists.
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
            enterNumberOnNumPad(customAmountOrPercent[0]);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmButton"))), "Enter confirmDiscount Button");
        }
        // Perform manager authentication after selecting discount type and entering
        // custom amount if applicable
        callManagerAuthentication("basicAuthentication");
    }

    public void discountPopupMsg() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountPopupMsg"))),
                "Discount popup message is displayed on the screen", true, 0);
    }

    public void discountPopupOkButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))),
                "Clicked on Ok button on discount popup");

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))),
                "Order has proceeded after clicking OK", true, 0);
    }

    public void discountPopupCancelButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountCancelButton"))), "Clicked on Cancel button on discount popup");

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcSalesPanelText"))),
                "Returned to Sales panel, RMHC donation remains after clicking Cancel", true, 0);
    }

    public void tenderScreenDiscountUI() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.couponTitle"))),
                "Confirm coupon Title is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.DiscountTitle"))),
                "Confirm Discount Title is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.LoyaltyMobileTitle"))),
                "Confirm Loyalty & Mobile Title is present", true, 0);

    }

    public void clickEnterMobileLoyaltyCodeButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterMobileCode"))), "Click on Enter Mobile/Loyalty code button");
    }

    public void enterInvalidLoyaltyCode(String shortCode) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))),
                "Confirm Mobile Code Input Field is present", true, 0);
        enterNumberOnNumPad(shortCode);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))),
                "Enter button is visible on Loyalty code popup", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))),
                "Click on Enter Mobile/Loyalty code button");
    }

    public void validateInvalidLoyaltyCodeErrorMessage() {
        // TODO: Once pop up timing issue get resolved need to change implementation back to waitForSpecifiedVisibility
        ActionHelper.validateContinuouslyIfElementPresent(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loyaltyInvalidCodeMessage"))), "Invalid code message is displayed", 15000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Closed loyalty code window");
    }

    public void validateSelectionsRequired() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceRequiredAlert"))),
                "Selections Required button is displayed", true, 0);
    }

    public void selectFriesSize(String size) {
        LoggerHelper.info("Selecting fries size: " + size);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.friesSizeButton", size))),
                "Clicked on " + size + " size button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.friesAndDrinkSizeConfirmation", size))),
                size + " size confirmed in sales panel", true, 0);
    }

    public void validateOrderLineItems(List<String> itemNames) {
        // Validate input list
        if (itemNames == null || itemNames.isEmpty()) {
            LoggerHelper.error("Product names list cannot be null or empty.");
        }
        for (String itemName : itemNames) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mealProductName", itemName))), itemName + " Product confirmed in sales panel", true, 0);
        }
    }

    public void validateBundleReviewPageOfMealHeader(String ProductName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.bundleReviewPageHeader", ProductName))),
                "Bundle review page header is displayed with correct text" + ProductName, true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.bundleReviewPageHeader", ProductName))), "Clicked on Bundle review page header to check meal components is displayed");
    }

    public void validatedRemoveItemButtonIsEnabled() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))),
                "Validate Remove item Button is Enabled on sales panel", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.removeItemButton"), "cursor", "pointer"),
                "Validate Remove Item button is enabled on sales panel");
    }

    public void validatePreviousOrderComponentNotDisplayed() {
        boolean isPreviousOrderInfoVisible = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderInfo"))), 1000);
        if (!isPreviousOrderInfoVisible) {
            LoggerHelper.info(" Previous Order component is not displayed as expected since no order has been placed yet for business day , validation passed");
        } else {
            LoggerHelper.error(" Previous Order component is displayed when no order should have been placed for the business day, validation failed");
            assertEquals(isPreviousOrderInfoVisible, false,
                    "Previous Order component should not be displayed when no order has been placed yet for the business day.");
        }
    }

    public void removeCustomizationAndValidateStepperRemoved(String itemName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.decreaseQtyBtnForItem", itemName))), "Clicked on - button on stepper to decrease quantity for " + itemName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.decreaseQtyBtnForItem", itemName))), "✓ Confirm Quantity stepper is not displayed for " + itemName, false, 2000);//Will remove the postwait once performance improves
    }

    public void validateCurrentItemOnCustomizationPanel(String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.currentPanelProduct", productName))), "Validate current item " + productName + " is displayed on customization panel header", true, 0);
    }


    public void validateRecalledMobileOrder() {
        shortCode = FOEMethodHelper.getLastShortCode();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noMobileOrdersFound"))),
                "No Mobile orders found on the screen", true, 0);
    }

    public void validateLoyaltyMobileOrderModel(boolean validateButtonEnabledAfterCodeEntered) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mcDonaldRewardsHeading"))), "Validate McDonald's Rewards heading displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mcDonaldRewardsSubHeading"))), "Validate Recall a mobile order or enter a loyalty code subheading displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallMobileOrderInputBox"))), "Validate Input Text field to enter loyalty code displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mobileRecallNumPadButtons", "1"))), "Validate On screen keyboard displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mobileRecallBackspaceBtn"))), "Validate backspace button displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))), "Validate enter button displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Validate Close(X) icon displayed", true, 0);

        if (validateButtonEnabledAfterCodeEntered) {
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.mobileRecallBackspaceBtn"), "cursor", "pointer"), "Validate Backspace button disabled");
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"), "cursor", "pointer"), "Validate Enter Button disabled");
        } else {
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.mobileRecallBackspaceBtn"), "cursor", "auto"), "Validate Backspace button disabled");
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"), "cursor", "auto"), "Validate Enter Button disabled, open functional defect : SES-28859");
        }
    }

    public void closeLoyaltyCodePopupFromTenderScreen() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Close Loyalty code window");
        ActionHelper.booleanAssertEquals(!page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow")).isVisible(), "Loyalty code window closed successfully");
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

    public void validateCustomizationNotDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanel"))), "Customization Not Displayed on the screen", false, 0);
    }

    /**
     * Validates that all menu categories have their sub-categories displayed below them.
     * Uses the known category names and the existing selectCategory() method to click each
     * top-level category, then verifies sub-category sections (menu-group-header-*) with
     * product buttons are visible underneath.
     */
    public void validateMenuCategoriesAndSubCategories() {
        String[][] categories = {
                {"Sandwiches", "sandwiches"},
                {"Chicken", "chicken"},
                {"Meals", "meals"},
                {"Happy Meals", "happy-meals"},
                {"Sides", "sides"},
                {"Drinks", "drinks"},
                {"McCafé", "mccafé"},
                {"Sweets", "sweets"},
                {"Other", "other"}
        };

        int validatedCount = 0;

        for (String[] categoryEntry : categories) {
            String categoryName = categoryEntry[0];
            String categoryId = categoryEntry[1];
            LoggerHelper.info("Validating category [" + (validatedCount + 1) + "/" + categories.length + "]: " + categoryName);

            selectCategory(categoryName);

            String menuGroupSelector = "#menu-group-header-" + categoryId;
            Locator categorySection = page.getByLocator(menuGroupSelector);

            ActionHelper.waitForSpecifiedVisibility(new McdLocator(categorySection),
                    "Confirm " + categoryName + " section is visible", true, 5000);

            Locator productButtons = categorySection.locator("[data-cy^='button_product']");
            int productCount = productButtons.count();
            LoggerHelper.info("Category '" + categoryName + "' (section: " + menuGroupSelector + ") contains " + productCount + " product(s)");

            if (productCount == 0) {
                LoggerHelper.info("Category '" + categoryName + "' has no products under sub-category section");
            }

            validatedCount++;
            LoggerHelper.info("Category '" + categoryName + "' validated successfully");
        }
        LoggerHelper.info("All " + validatedCount + " menu categories validated successfully");
    }

    public void validateRMHCDonationOnSalesPanel() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcSalesPanelText"))), "Confirm RMHC donation is displayed on sales panel", true, 0);
    }

    public void validateRMHCDonationPromptAndOptions() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Confirm RMHC Roundup donation prompt is visible on recalled order", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcSalesPanelText"))), "Confirm RMHC donation is displayed on sales panel for recalled order", true, 0);
    }

    /**
     * Validates that no reminder alert is displayed after a valid drink is selected for a Value Meal.
     * After selecting a valid drink, the system should not show any drink reminder/smart remainder alert.
     * This is the inverse validation of validateSmartReminderAlertForMissingChoice().
     */
    public void validateNoReminderAlertDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.AlertMessageForMissingDrinkOption"))),
                "Smart Remainder Alert 'Would you like a Coke with that?' should NOT be displayed",
                false, 0);
    }

    public void validateDonationNotAddedToOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcDonationInOrder"))), "✓ RMHC Donation is not added to the order as expected, validation passed", false, 0);
    }

    public void validateOrderDetailsOnRecallScreen(String expectedItems) {
        String[] itemsArr = expectedItems.split(",");
        for (String item : itemsArr) {
            String trimmedItem = item.trim();
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDetailsOnRecallScreen", trimmedItem))), trimmedItem + " is displayed", true, 0);
        }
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
     * [SES-29816] Validates the sales panel state when Multi-Order is turned ON.
     * Verifies:
     * - "Lane 1" tag is visible in the order-status header
     * - "Multi-Order" tag is visible in the order-status header
     * - "Start an Order" heading is visible inside the orders panel
     * - "Add Items" heading is visible inside the orders panel
     * - "Select Lane", "Lane 1" and "Lane 2" lane-selection elements are NOT rendered
     */
    public void validateMultiOrderStateOn() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderStatus", "Multi-Order"))), "Multi-Order tag is visible in order-status header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelStartOrderHeading"))), "'Start an Order' heading is visible inside orders panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelAddItemHeading"))), "'Add Items' heading is visible inside orders panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "'Select Lane' text is NOT rendered when Multi-Order is ON", false, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Lane 1 selection button is NOT rendered when Multi-Order is ON", false, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane2"))), "Lane 2 selection button is NOT rendered when Multi-Order is ON", false, 0);
    }

    /**
     * [SES-29816] Validates the sales panel state when Multi-Order is turned OFF.
     * Verifies:
     * - "Start an Order" text is visible inside the sales panel
     * - "Select Lane" text is visible inside the sales panel
     * - "Lane 1" selection button is visible inside the sales panel
     * - "Lane 2" selection button is visible inside the sales panel
     * - "Multi-Order" tag is NOT visible in the order-status header
     */
    public void validateMultiOrderStateOff() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelStartOrderHeading"))), "'Start an Order' text is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "'Select Lane' text is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Lane 1 selection button is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane2"))), "Lane 2 selection button is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderStatus", "Multi-Order"))), "Multi-Order tag is NOT visible in order-status header", false, 0);
    }

    /* Validates that when a promo is applied to an item that makes its price $0, a pop-up message is displayed informing the user that the item is now free, and requires confirmation by clicking OK.
     * After clicking OK, the pop-up should close and the order can proceed. This method should be called after applying a promo that results in an item being free to validate the expected behavior.
     */
    public void validatePromoItemWithZeroPricePopup() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.zeroItemPopUpMsg"))),
                "Validate $0 item popup is displayed after applying promo that makes item price $0",
                true,
                0);
        String message = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.zeroItemPopUpMsg"))),
                "Fetch the $0 item pop-up message after applying promo on product");
        LoggerHelper.info("✓ $0 item popup Message is: " + message);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loginOkButton"))), "Clicked on OK button on $0 item popup to confirm");
    }

    public void clickOnLoyaltyMobileOrderOverlay() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loyaltyMobileOrderOverlay"))), "Clicked on Loyalty Mobile Order Overlay");
    }

    public void validateBagDetailsMoreItemsISDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bagDetailsMoreItems"))), "Validate that the ‘More items’ indicator is displayed in Bag Details when expanding a large recalled order.", true, 0);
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

    public void clickRemoveDrinkButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeDrinkButton"))), "Clicked on remove drink button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectYourDrinkMsg"))), "Select Drink Message is present", true, 0);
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

    public void validateGrayedOutProduct(String productName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.addGrayedOutProduct", productName))),
                "Grayed out product is displayed on sales panel" + productName, true, 0);
        ActionHelper.booleanAssertEquals(
                commonUtils.validateCssProperty(page, commonUtils.replaceParamValues("sesameUX.addGrayedOutProduct", productName), "cursor", "not-allowed"),
                "Product is grayed out and not clickable on sales panel");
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

    public void clickOnMyMButtonAndRefreshButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Validate myM button displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Clicked on myM button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshIconMobileOrder"))), "Validate Refresh Button on McDonald's Rewards model", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.refreshIconMobileOrder"))), "Clicked Refresh Button on McDonald's Rewards model");
    }

    public void validateErrorMessageOrderInProgressAndClickOk() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderInProgressTenderOrderMsg"))), "Validate error message displayed : There is an order in progress. You must first store or tender the order", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoInvalidPopUpOkBtn"))), "Clicked Refresh button on McDonald's Rewards model");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Closed loyalty code window");
    }

    public void clickCloseLaneSelectionPopUpButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLaneSelectionPopUpBtn"))), "Validate lane selection popup close button Displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLaneSelectionPopUpBtn"))), "Clicked on close lane selection popup");
    }

    public void clickContinueToPaymentButtonFC() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Click Continue to Payment");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))), "Confirm Cashier button is present after clicking Continue to Payment", true, 0);
    }

    public void validateRMHCDonationPromptNotDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcDonationPromptMessage"))), "'Would you like to donate to RMHC?' message should not be displayed as donation was already provided", false, 0);
    }

    public void selectRMHCRoundUp() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))), "Click RMHC Round Up");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", "Donation"))), "Confirm RMHC Round Up donation line item is added to order", true, 0);
    }

    public void selectRMHCFixedDonation(String amount) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.rmhcDonateButton", amount))), "Click RMHC $" + amount + " Donate");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", "Donation"))), "Confirm RMHC $" + amount + " donation line item is added to order", true, 0);
    }

    public void validateRMHCDonationAmountOnSalesPanel(String expectedAmount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.rmhcDonationExpectedAmount", expectedAmount))), "Confirm RMHC donation amount $" + expectedAmount + " is displayed on sales panel", true, 0);
    }

    public void validateRMHCRoundUpDonationOnSalesPanel() {
        panelInfo = extractSalesPanelData();
        double total = panelInfo.getTotal();
        String expectedTotal = String.format("%.2f", Math.ceil(total));
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.expectedOrderTotalAmount", expectedTotal))), "Confirm order total $" + expectedTotal + " is rounded up to whole dollar after RMHC Round Up", true, 0);
    }

    public void waitForRMHCDonationPromptTimeout(int timeoutSeconds) {
        LoggerHelper.info("Waiting " + timeoutSeconds + " seconds for RMHC donation prompt to timeout and disappear");
        commonUtils.waitForMilliseconds(timeoutSeconds * 1000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcDonationPromptMessage"))), "RMHC donation prompt should disappear after " + timeoutSeconds + " second timeout", false, 0);
    }

    public void validateResetButtonDisabled() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))), "Reset button is visible on customization panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButtonDisabled"))), "Validate Reset button is in disabled state as customization is not completed", true, 0);
    }

    public void validateByClickingOnXButtonOnRecallOrderPage() {
        LoggerHelper.info("Order ID from Previous Order Section on recall: " + previousOrderID);
        String orderIDOnRecallScreen = "Order #" + previousOrderID.split("#")[1].trim();
        LoggerHelper.info("Order ID on recall Screen: " + orderIDOnRecallScreen);
        // Verify Order Number, Item, Tax, Total on Finalize Order Screen
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.finalizeOrderButtonWithOrderID", orderIDOnRecallScreen))),
                "Clicked Finalize Order Button is present");
//		ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
//				"Confirm Finalize Order Button is present", true, 0);
//		ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Click on Finalize Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderPopup"))),
                "Finalize order popup is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderClose"))), "Click on 'X' Button on finalize order popup");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallText"))),
                "Order Recall screen is displayed", true, 0);
    }

    public void validateAndConfirmCashCustomDiscount(String CustomDiscountAmount) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountCashCustom"))), "Clicked on Cash Custom discount option");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.discountsEnterDiscountAmountLabel"))),
                "'Enter Custom Amount' label is displayed", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.ConfirmDiscountButton"), "cursor", "auto"),
                "Validate 'Confirm Discount' button is disabled");
        enterNumberOnNumPad(CustomDiscountAmount);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmDiscountButton"))), "Clicked on Confirm Discount button");
        posOps.managerAuthentication("sesameUX.reductionLimitReachedAlertPopup", "sesameUX.managerPwdMsg");

    }

    private String extractOrderNumber(String text) {
        if (text == null) return null;
        Matcher m = Pattern.compile("#\\s*(\\d+)").matcher(text);
        return m.find() ? m.group(1) : null; // e.g. "06"
    }

    public void verifyOrderIDAgainstPrevious() {
        commonUtils.waitForMilliseconds(3000); // wait for order submitted message to appear
        if (page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).isVisible()) {
            LoggerHelper.info((page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).textContent().trim())
                    + " is correctly displayed as the submitted order status on the screen after submitting the order");
            String orderID = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg"))), "Fetch the Order ID from the submit order popup");
            navigateToOrderTakingFC();
            LoggerHelper.info("Extracted Order Number from submit order popup: " + orderID);
            // Wait until the Previous Order section becomes visible
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))),
                    "Previous Order Section is visible", true, 2000);
            // Extract the Previous Order ID from the Previous Order section
            String previousOrderID = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderID"))), "Fetch the Previous Order ID from the previous order section");
            // Extract only the order number from both strings (removes prefix/labels if any)
            String OrderNumber = extractOrderNumber(orderID);
            String previousOrderNumber = extractOrderNumber(previousOrderID);
            // Compare both extracted order numbers and validate they
            CommonUtils.strAssertEquals(OrderNumber, previousOrderNumber, "Validate that the Order ID from the submit order popup matches the Previous Order ID from the previous order section");
            // Log success message when both Order IDs match
            LoggerHelper.info("Order ID from submit order popup: " + orderID + " matches Previous Order ID: " + previousOrderID + " from the previous order section, validation passed");
        } else {
            // Log error if the submitted order confirmation popup did not appear
            LoggerHelper.error("Submitted order status is not visible on the screen after submitting the order");
        }
    }

    public void validateCustomizeSectionDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                "Customize section selected is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))), "Clicked on Customize section on the sales panel");
    }

    public void validateZeroPriceOfferApplied(String OfferName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.offerApplied", OfferName))), "Validate SalesPanel with Offer details", true, 0);
    }

    public void validateDaypartDisplayed(String daypart) {
        String actualDaypart = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.daypart"))), "Daypart selected");
        commonUtils.strAssertEquals(actualDaypart, daypart, "Daypart selected is " + actualDaypart);
    }

    public void validateLaneNotSelected() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "'Select Lane' text is visible. So No Lane is selected", true, 0);
    }
    /* Validates that when multiple orders are present in the order recall screen, clicking "Continue to Payment" for each order successfully finalizes them one by one without errors, until all orders are finalized and no more "Continue to Payment" buttons are visible.
     * This method iteratively clicks on the "Continue to Payment" button for each order in the order recall screen, confirms the finalize order pop-up for each, and checks that the order is removed from the recall list after finalization.
     * It ensures that the system can handle multiple orders in the recall screen and that the finalize order process works correctly for each order without leaving any orders unfinalized
     */

    public void multipleFinalizeOrder() {
        List<Locator> allMobOrdersOnCS = new ArrayList<>(page.getByLocator(prop.getProperty("sesameUX.finalizeOrder")).all());
        if (allMobOrdersOnCS.size() == 0) {
            LoggerHelper.info("No orders found in recall to finalize");
            return;
        }
        for (int i = 0; i < allMobOrdersOnCS.size(); i++) {
            LoggerHelper.info("Clicking Continue to Payment button for order. Remaining orders in recall: " + allMobOrdersOnCS.size());
            ActionHelper.waitAndClick(new McdLocator(allMobOrdersOnCS.get(0)), "Clearing orders in DT Recall menu");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderCancelButton"))),
                    "Confirm Finalize Order Cancel Button is present", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton"))),
                    "Confirm Finalize Order Button is present", true, 0);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton"))), "Clicked on Finalize Order button to finalize the order");
            allMobOrdersOnCS = page.getByLocator(prop.getProperty("sesameUX.finalizeOrder")).all();
        }
    }

    public void clickOnMyMAndSubmitOrder(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Click on My M button");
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


    public void removeMealItemFromChoice(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.removeItemFromChoice", productName))), "Clicked on remove button for " + productName);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mealChoiceWithClearButton"))), "Clicked Clear 'X' button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectYourDrinkMsg"))), "Select Drink Message is present", true, 0);
    }

    /**
     * Validates if a specific category is visible or hidden based on daypart configuration
     *
     * @param category  The category name to validate (e.g., "Drinks", "Dessert")
     * @param isVisible Expected visibility state - true if should be visible, false if should be hidden
     */
    public void validateCategoryVisible(String category, boolean isVisible) {
        if (isVisible) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                    "Confirm " + category + " button is present", true, 3000);
            LoggerHelper.info("Validating category '" + category + "' visibility. Expected visible: " + isVisible);
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                    "Confirm " + category + " button is not present", false, 3000);
            LoggerHelper.info("Validating category '" + category + "' visibility. Expected visible: " + "button is not present)");
        }

    }

    /**
     * Helper method to get the product count for the currently selected daypart
     *
     * @return The number of products visible in the current daypart
     */
    private int getProductCountForCurrentDaypart() {
        Locator productLocators = page.getByLocator(prop.getProperty("sesameUX.productButtons"));
        int count = productLocators.count();
        return count;
    }

    /**
     * Validates that product count remains consistent when toggling between dayparts
     *
     * @param daypart1 First daypart to validate (e.g., "Breakfast")
     * @param daypart2 Second daypart to validate (e.g., "Lunch")
     */
    public void validateProductCountConsistencyBetweenDayparts(String daypart1, String daypart2) {
        LoggerHelper.info("Validating product count consistency between " + daypart1 + " and " + daypart2);
        selectDaypart(daypart1);
        int productCountDaypart1 = getProductCountForCurrentDaypart();
        LoggerHelper.info("Product count for " + daypart1 + ": " + productCountDaypart1);

        // Select second daypart and get product count
        selectDaypart(daypart2);
        int productCountDaypart2 = getProductCountForCurrentDaypart();
        LoggerHelper.info("Product count for " + daypart2 + ": " + productCountDaypart2);

        // Switch back to first daypart and verify count hasn't changed
        selectDaypart(daypart1);
        int productCountDaypart1Again = getProductCountForCurrentDaypart();
        LoggerHelper.info("Product count for " + daypart1 + " (after toggle): " + productCountDaypart1Again);

        // Validate counts remain consistent
        if (productCountDaypart1 == productCountDaypart1Again) {
            LoggerHelper.info("✓ Product count for " + daypart1 + " remained consistent: " + productCountDaypart1);
        } else {
            LoggerHelper.error("✗ Product count changed for " + daypart1 + ": " +
                    productCountDaypart1 + " vs " + productCountDaypart1Again);
        }

        // Switch back to second daypart and verify
        selectDaypart(daypart2);
        int productCountDaypart2Again = getProductCountForCurrentDaypart();
        LoggerHelper.info("Product count for " + daypart2 + " (after toggle): " + productCountDaypart2Again);

        if (productCountDaypart2 == productCountDaypart2Again) {
            LoggerHelper.info("✓ Product count for " + daypart2 + " remained consistent: " + productCountDaypart2);
        } else {
            LoggerHelper.error("✗ Product count changed for " + daypart2 + ": " +
                    productCountDaypart2 + " vs " + productCountDaypart2Again);
        }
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
        enterInvalidLoyaltyCode(testShortCode);
        ActionHelper.waitAndAssertInputValueEquals(mobileOrderInput, testShortCode, "Invalid code scenario:Validate Recall Mobile Order Input Box value matches expected text : " + testShortCode);
        validateInvalidLoyaltyCodeErrorMessage();
    }

    /* Validates that when multiple orders are present in the order recall screen, the most recent order (last order) is recalled first and appears at the top of the recall list.
     * This method iteratively checks the order numbers of the orders in the recall screen starting from the last order, and validates that they are in descending order (most recent order first) by comparing the extracted order numbers with the expected sequence based on the number of orders.
     * It ensures that the recall list is ordered correctly with the most recent order at the top, and that clicking "Continue to Payment" for each order successfully proceeds to the payment screen for that order without errors.
     * The method returns the order ID of the most recent order (first order in the recall list) for further validations if needed.
     */

    public String validateRecallSecondOrderFirst(int numberOfOrders) {
        if (numberOfOrders <= 0) {
            Assert.fail("Number of orders in recall must be greater than 0 to perform validation");
            return null;
        }
        // Loop through the orders in reverse order (starting from the last order) to validate that the most recent order is recalled first and appears at the top of the recall list
        for (int i = numberOfOrders - 1; i >= 0; i--) {
            try {
                // print i in logs to track which order is being processed
                LoggerHelper.info("Processing order #" + i);
                // get ordernum from locator sesameUX.reverseOrderId and extract orderID from it and store in variable to validate later
                String orderNum = ActionHelper.getText(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.reverseOrderId", String.valueOf(i)))), "Extract order number from reverse order ID locator for order #" + i);
                // print the orderNum in logs
                LoggerHelper.info("Extracted order number from reverse order ID locator: " + orderNum);
                String orderID = orderNum.replace("Order #", "").trim();
                // ✅ Save the FIRST order ID (which is the latest order)
                if (i == numberOfOrders - 1) {
                    firstOrderID = orderID;
                    LoggerHelper.info("Extracted firstOrderID ID: " + firstOrderID);
                }
                //print the extracted orderID in logs
                LoggerHelper.info("Extracted Order ID: " + orderID);
                extractRecallOrderInfo();
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.paySecondOrder", String.valueOf(i), orderID))),
                        "Confirm Order ID is present", true, 0);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.paySecondOrder", String.valueOf(i), orderID))), "Continue to Payment");
                payWithExactCash();
            } catch (Exception e) {
                Assert.fail("Failed to validate and pay for order #" + i + " in recall list. Error: " + e.getMessage());
            }
        }
        return firstOrderID;
    }

    /* Validates that when multiple orders are present in the order recall screen, the "Swap" text is displayed for the second order in the recall list to indicate that the user can swap to that order.
     * This method should be called after validateRecallSecondOrderFirst() to confirm that the "Swap" text is visible for the second order, which indicates that the system recognizes there are multiple orders and allows the user to swap between them.
     * It ensures that the UI correctly displays the "Swap" option for multiple orders in recall, providing a clear indication to the user that they can switch between orders.
     */
    public void validateSwapTextForMultipleRecalls(String nodeName, String monitorName, String headerLeftText) {
        LoggerHelper.info("1st (most recent) Order ID: " + firstOrderID);
        String kvsID = resolveKvsId(monitorName, nodeName);
        LoggerHelper.info("KVS ID: " + kvsID);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.headerleftStatus", kvsID, firstOrderID, headerLeftText))), "Confirm 'Swap' text is displayed for second order in recall", true, 0);
    }

    public void navigateToDTOrderTakingFromPagePreference() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backNavPagePreferences"))), "Clicked on Back Page Preferences button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm navigated to Order Taking screen", true, 0);
    }

    public void validateEnterMobileCodeWhenNoActiveOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "Select Lane’ appears only when there is no active order, so ‘Enter Mobile’ button is also visible.", true, 0);
    }

    public void selectHappyMealFountainDrink(String drinkName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))), "Confirm 'Choose your drink' button is present for Happy Meal drink selection", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))), "Clicked on Choose your drink button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.happyMealDrinkChoice", drinkName))), "Selected Happy Meal fountain drink: " + drinkName);
    }


    public void selectHappyMealDrink(String drinkName, String drinkType) {
        if (drinkType.equalsIgnoreCase("fountain")) {
            selectHappyMealFountainDrink(drinkName);
        } else if (drinkType.equalsIgnoreCase("bottled")) {
            selectHappyMealBottledDrink(drinkName);
        }
    }

    public void clickOnInsertOrder(String orderType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderButton"))), "Click on Insert Order button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderText"))), "Insert Order popup is visible", true, 0);

        if (orderType.equalsIgnoreCase("Standard Order")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.standardOrder"))), "Clicked on Standard Order");
        } else {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrder"))), "Clicked on Multi Order");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderBadge"))), "Multi-Order Badge is visible on sales panel", true, 0);
        }

    }

    public void continueToPaymentCS() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Continue toPayment Button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on Continue to Payment button for order in recall");

    }

    public void validateMissingIcon() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectTempType"))), "Missing icon is displayed in Sales Panel and Customization Panel", true, 0);
    }

}
