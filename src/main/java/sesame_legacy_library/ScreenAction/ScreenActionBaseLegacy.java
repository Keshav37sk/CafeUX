package sesame_legacy_library.ScreenAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import posOperations.RecallOrderInfo;
import posOperations.SalesPanelInfo;

import java.util.List;
import java.util.Properties;

/**
 * Legacy-specific implementation of ScreenAction.
 * Fully independent from sesame_library — no inheritance from ScreenActionBase.
 */
public class ScreenActionBaseLegacy implements helperMethods.interfaces.IScreenAction {

    private static final Logger LOGGER = Logger.getLogger(ScreenActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;

    public ScreenActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing ScreenActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    public void validateSalesPaneLAll(String expectedLine) {
        commonUtils.waitForMilliseconds(1000);
        String[] expectedItems = expectedLine.split(",");
        commonUtils.waitForMilliseconds(3000);
        Locator items = page.getByLocator(".order-panel .order-item:not(.void-line)");
        List<String> actualItems = items.allTextContents().stream().map(text -> text.toLowerCase().replaceAll("\\s+", " ") // normalize spaces
                .replaceAll("/\\w+", "") // remove /md, /lg etc
                .trim()).toList();
        LoggerHelper.info("Expected items : " + expectedLine);
        LoggerHelper.info("Actual items : " + actualItems);
        for (String expected : expectedItems) {

            String normalizedExpected = expected.toLowerCase().replaceAll("\\s+", " ").trim();

            boolean found = actualItems.stream().anyMatch(actual -> actual.replaceAll("[^a-z0-9.]", "") // remove symbols
                    .contains(normalizedExpected.replaceAll("[^a-z0-9.]", "")));

            if (!found) {
                throw new AssertionError(" Item not found: " + normalizedExpected + "\nActual Items: " + actualItems);
            }
        }
        LoggerHelper.info("Sales Panel items validated sucessfully");
    }
    public void verifySmartReminder() {
        String missingItem = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("salespanel.remainingproduct"))), "Remaining Product Message");
        if (missingItem != null) {
            LoggerHelper.info("Missing item message displayed as expected : " + missingItem);
        }
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.smartReminder"))), prop.getProperty("pos.missingChoiceMsg"), "Smart Reminder message is as expected.");
        LoggerHelper.info("Smart Reminder message is displayed correctly.");
    }

    public void handleReceiptPopup(String yesOrNo){
        String receiptPopupMsgLocator = prop.getProperty("pos.receiptPopUpMsg");
        String yesPopupLocator = prop.getProperty("pos.yesPopup");
        String noPopupLocator = prop.getProperty("pos.noPopup");

        McdLocator receiptMessage = new McdLocator(page.getByLocator(receiptPopupMsgLocator));
        boolean isReceiptPopupVisible = ActionHelper.checkForElementVisibility(receiptMessage, 3000);
        if (!isReceiptPopupVisible) {
            LoggerHelper.info("Receipt popup is not visible. Continuing test flow.");
            return;
        }

        McdLocator yesButton = new McdLocator(page.getByLocator(yesPopupLocator));
        McdLocator noButton = new McdLocator(page.getByLocator(noPopupLocator));
        boolean isYesVisible = ActionHelper.checkForElementVisibility(yesButton, 2000);
        boolean isNoVisible = ActionHelper.checkForElementVisibility(noButton, 2000);

        if (!isYesVisible || !isNoVisible) {
            LoggerHelper.warning("Receipt popup message is visible, but Yes/No options are not fully available.");
            return;
        }
        if(yesOrNo.equals("yes")){
            ActionHelper.waitAndClickOptionsTimeout(yesButton, "Receipt popup - Yes", 3000);
            LoggerHelper.info("Clicked 'Yes' on receipt popup.");
        }else {
            ActionHelper.waitAndClickOptionsTimeout(noButton, "Receipt popup - No", 3000);
            LoggerHelper.info("Clicked 'No' on receipt popup.");
        }
    }


    @Override
    public SalesPanelInfo extractSalesPanelData() {
        return null;
    }

    @Override
    public RecallOrderInfo extractRecallOrderInfo() {
        return null;
    }

    @Override
    public void validatePOSNodeState(String posNodeName, String posState) {
    }

    @Override
    public String getPreviousOrderInfo() {
        return null;
    }

    @Override
    public String currentOrderNumber() {
        return null;
    }
}
