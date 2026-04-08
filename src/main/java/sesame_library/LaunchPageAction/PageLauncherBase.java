package sesame_library.LaunchPageAction;

import actions.McdPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * Base class for Page Launcher automation.
 * Handles page initialization and URL launching for different node types (OT, FC, CS, etc.)
 *
 * Note: Navigation operations have been moved to NavigationActionBase.
 * This class focuses solely on launching URLs for different POS nodes.
 */
public class PageLauncherBase {
    private static final Logger LOGGER = Logger.getLogger(PageLauncherBase.class);
    protected McdPage page;
    protected Properties prop;
    protected String nodeName = "";
    protected String baseURL = "";

    /**
     * Constructs a new PageLauncherBase instance.
     * Initializes the Playwright page.
     * @param prop Properties containing configuration and locator values.
     */
    public PageLauncherBase(Properties prop) {
        LOGGER.info("Initializing PageLauncher");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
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
    }
}
