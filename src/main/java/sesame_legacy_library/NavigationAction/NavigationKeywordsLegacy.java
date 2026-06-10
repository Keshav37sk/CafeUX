package sesame_legacy_library.NavigationAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.INavigationAction;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * Legacy NavigationKeywords — orchestrates navigation and login operations
 * using the legacy library implementation.
 */
public class NavigationKeywordsLegacy {
    private static final Logger LOGGER = Logger.getLogger(NavigationKeywordsLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected INavigationAction navigate;

    public NavigationKeywordsLegacy(Properties prop, String market) {
        LOGGER.info("Initializing NavigationKeywordsLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
        navigate = NavigationActionFactoryLegacy.getInstance(prop, market);
    }

    /**
     * Launches the POS URL for the given node and performs cashier login.
     * The legacy launchURL already handles waiting for the loader and calling loginUser.
     * @param node The POS node to launch (e.g. "FC", "OT", "CS", "DLV").
     */
    public void launchPos(String node) {
        LoggerHelper.info("Launching POS with node: " + node);
        navigate.launchURL(node);
        LoggerHelper.pass("POS launched with node: " + node);
    }

    public void handleSkimPopup(){
        LoggerHelper.info("Handling Skim Popup if displayed");
        navigate.skimPopup();
        LoggerHelper.pass("Skim Popup handled successfully");
    }

    public void closeCashDrawer() {
        navigate.closeCashDrawer();
    }

    public void recallOrder(){
        LoggerHelper.info("Recalling Order");
        navigate.navigateToOrderRecall();
        LoggerHelper.pass("Order recall successful");

    }
    public void selectPackaging(String packagingText) {
        LoggerHelper.info("Selecting packaging: " + packagingText);
        navigate.selectPackaging(packagingText);
        LoggerHelper.pass("✓ Packaging selected: " + packagingText);
    }

    public void resetPackaging() {
        LoggerHelper.info("Resetting packaging");
        navigate.resetPackaging();
        LoggerHelper.pass("✓ Packaging reset");
    }

}

