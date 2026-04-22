package sesame_library.LaunchPageAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import helperMethods.ActionHelper;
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

import java.util.Properties;

import static org.testng.Assert.assertEquals;

/**
 * Base class for Page Launcher automation.
 * Handles page initialization and URL launching for different node types (OT, FC, CS, etc.)
 * <p>
 * Note: Navigation operations have been moved to NavigationActionBase.
 * This class focuses solely on launching URLs for different POS nodes.
 */
public class PageLauncherBase {
    private static final Logger LOGGER = Logger.getLogger(PageLauncherBase.class);
    protected McdPage page;
    protected Properties prop;
    protected String nodeName = "";
    protected String baseURL = "";
    protected POSActionsBase posActions;

    /**
     * Constructs a new PageLauncherBase instance.
     * Initializes the Playwright page.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public PageLauncherBase(Properties prop, String market) {
        LOGGER.info("Initializing PageLauncher");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.posActions = POSActionsFactory.getInstance(prop, market);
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
        if ("fc".equalsIgnoreCase(nodeName) ||"ot".equalsIgnoreCase(nodeName) ||"cs".equalsIgnoreCase(nodeName)) {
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

}
