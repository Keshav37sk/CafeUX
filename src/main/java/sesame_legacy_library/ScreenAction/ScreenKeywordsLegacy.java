package sesame_legacy_library.ScreenAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IScreenAction;
import org.testng.log4testng.Logger;

import java.util.Properties;


public class ScreenKeywordsLegacy {

    private static final Logger LOGGER = Logger.getLogger(ScreenKeywordsLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected IScreenAction screen;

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

    public void validateFlexPackagingSalesPanel(String quantity, String packagingType, String tenderType, String productDisplayName, String productPrice, String packagingDisplayName, String category) {
        LoggerHelper.info("Starting: Validate Flex Packaging on Sales panel (Legacy)");
        screen.validateFlexPackagingSalesPanel(quantity, packagingType, tenderType,
                productDisplayName, productPrice, packagingDisplayName, category);
        LoggerHelper.pass("Flex Packaging validated successfully");
    }

    public void smartReminder() {
        LoggerHelper.info("Starting: Verify Smart Reminder (Legacy)");
        screen.verifySmartReminder();
        LoggerHelper.pass("Smart Reminder verified successfully");
    }

    public void handleReceiptPopup(String yesOrNo) {
        LoggerHelper.info("Starting: Handle Receipt Popup (Legacy)");
        screen.receiptPopup(yesOrNo);
        LoggerHelper.pass("Receipt popup handled successfully");
    }

    public void clickOnEatInToggleButton() {
        LoggerHelper.info("Click on Eat In Toggle button");
        screen.clickEatInToggleButton();
        LoggerHelper.pass("Clicked on Eatin Toggle button successfully");
    }

    public void storeOrder(){
        LoggerHelper.info("Starting: Store Order OT (Legacy)");
        screen.storeOrderOT();
        LoggerHelper.pass("Store Order OT validated successfully");
    }
}

