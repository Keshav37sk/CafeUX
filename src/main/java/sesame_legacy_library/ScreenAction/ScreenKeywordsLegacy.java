package sesame_legacy_library.ScreenAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * Legacy ScreenKeywords - orchestrates screen actions for legacy POS.
 */
public class ScreenKeywordsLegacy {

    private static final Logger LOGGER = Logger.getLogger(ScreenKeywordsLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected ScreenActionBaseLegacy screen;

    public ScreenKeywordsLegacy(Properties prop, String market) {
        LOGGER.info("Initializing ScreenKeywordsLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
        this.screen = ScreenActionFactoryLegacy.getInstance(prop, market);
    }

    public void validateProductsOnSalesPanel(String expectedLine) {
        LoggerHelper.info("Starting: Validate Products on Sales panel (Legacy)");
        screen.validateSalesPaneLAll(expectedLine);
        LoggerHelper.pass("Products on Sales panel validated successfully");

    }
    public void smartReminder() {
            LoggerHelper.info("Starting: Verify Smart Reminder (Legacy)");
            screen.verifySmartReminder();
            LoggerHelper.pass("Smart Reminder verified successfully");
    }


}

