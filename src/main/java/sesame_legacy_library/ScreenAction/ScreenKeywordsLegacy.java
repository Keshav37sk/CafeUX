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

    /**
     * Adds expected items for a category without requiring string assignment in test.
     * Call this method once per category, then call validateSalesPanel() to validate.
     */
    public void generateExpectedProdWithPackaging(String quantity, String productDisplayName, String productPrice, String packagingType, String tenderType, String packagingDisplayName, String category) {
        LoggerHelper.info("Adding expected category: " + category);
        screen.generateExpectedProdWithPackaging(quantity, productDisplayName, productPrice, packagingType, tenderType, packagingDisplayName, category);
    }

    /**
     * Validates the sales panel against all accumulated expected items.
     * Reads actual sales panel, compares with expectations, and clears the internal list.
     */
    public void validateSalesPanel() {
        LoggerHelper.info("Validating sales panel items...");
         screen.validateAccumulatedSalesPanelItems();
        LoggerHelper.pass("Sales panel validated successfully");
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

    public void reprintReceipt(){
        LoggerHelper.info("Starting: Reprint Receipt (Legacy)");
        screen.generateReprintReceipt();
        LoggerHelper.pass("Reprint Receipt generated successfully");
    }

    /**
     * Calculates and stores the expected tax for validation.
     */
    public void calculateTaxWithPackaging(String productName, String packagingType, String tenderType, String category) {
        LoggerHelper.info("Starting: Calculate Tax (Legacy)");
        screen.calculateTaxWithPackaging(productName, packagingType, tenderType, category);
    }

    /**
     * Validates the expected tax against actual tax from receipt.
     */
    public void validateTax() {
        LoggerHelper.info("Starting: Validate Tax (Legacy)");
        screen.validateTax();
        LoggerHelper.pass("Tax validated successfully");
    }


    public void modifyOrder(){
        LoggerHelper.info("Starting: Modify Order");
        screen.clickModifyOrder();
        LoggerHelper.pass("Modify Order validated successfully");
    }
}

