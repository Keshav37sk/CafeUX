package sesame_legacy_library.PaymentAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IPaymentAction;
import org.testng.log4testng.Logger;

import java.util.Properties;

public class PaymentActionBaseLegacy implements IPaymentAction {

    private static final Logger LOGGER = Logger.getLogger(PaymentActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;

    public PaymentActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing PaymentActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }

    @Override
    public void handleHiloHalo() {
        validateHILOHALO();
        LoggerHelper.info("HILO/HALO pop up is handled");
    }
    @Override
    public void validateHILOHALO() {
        // Re-resolve page to ensure we're on the correct POS browser
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        String message = null;
        try {
            commonUtils.waitForMilliseconds(5000);
            McdLocator numpadMsg = new McdLocator(page.getByLocator(prop.getProperty("pos.numpadMsg")));
            if (!ActionHelper.checkForElementVisibility(numpadMsg, 15000)) {
                LoggerHelper.info("HILO/HALO pop up not displayed - numpad not visible after 15s");
                return;
            }
            message = ActionHelper.getText(numpadMsg, "Numpad Message");
            LoggerHelper.info("HILO/HALO message displayed: " + message);
        } catch (Exception e) {
            LoggerHelper.info("HILO/HALO pop up not displayed - no numpad message found");
            return;
        }
        String expectedQtyMsg = prop.getProperty("pos.highQtyMsgExp");
        String expectedAmtMsg = prop.getProperty("pos.highAmtMsgExp");
        // Check if the message contains specific keywords to determine which validation to perform
        if (message != null && (message.contains("products") || message.contains(expectedQtyMsg))) {
            LoggerHelper.info("HILO message detected based on content.");
            validateHILO();
            validateHILOHALO();
        } else if (message != null && (message.contains("$") || message.contains(expectedAmtMsg))) {
            LoggerHelper.info("HALO message detected based on content.");
            validateHALO();
        } else {
            LoggerHelper.info("Pop up not displayed");
        }
    }


    public void validateHALO() {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.highAmountLimitIdMsg"))), "HALO pop up was not displayed");
        LoggerHelper.info("HALO pop up displayed with message: " + prop.getProperty("pos.highAmountLimitIdMsg"));
        managerAuthentication("pos.highAmountLimitIdMsg", "pos.managerPwdMsg");
        LoggerHelper.info("HALO validated successfully.");
    }
    public void validateHILO() {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.highQuantityLimitMsg"))), "HILO pop up was not displayed");
        LoggerHelper.info("HILO pop up displayed with message: " + prop.getProperty("pos.highQuantityLimitMsg"));
        managerAuthentication("pos.highQuantityLimitMsg", "pos.managerPwdMsg");
        LoggerHelper.info("HILO validated successfully.");
    }
    @Override
    public void managerAuthentication(String idMsg, String pwdMsg) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.numpad3"))), "User ID Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.returnID("enter"))), "User ID Enter");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.numpad3"))), "Password Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.returnID("enter"))), "Password Enter");
        LoggerHelper.info("Clicked on 'Enter' button");
    }
    @Override
    public void takeOutTotal() {
        commonUtils.waitForMilliseconds(5000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.takeOut"))),"Take-out Button",true,0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.takeOut"))), "Click on Take-out Button");
        LoggerHelper.info("Clicked on TakeOut button.");
    }

    @Override
    public void selectExactCash() {
        // Re-resolve page to ensure we're on the correct POS browser
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        //Adding wait since it's taking time for exact cash button to appear
        commonUtils.waitForMilliseconds(5000);
        McdLocator exactCashLocator = new McdLocator(page.getByLocator(prop.getProperty("pos.ExactCash")));

        if (exactCashLocator.isVisible()) {
            ActionHelper.waitAndClick(exactCashLocator, "ExactCash Performed");
            LoggerHelper.info("Clicked on Exact Cash button using standard click.");
        } else {
            LoggerHelper.warning("Exact cash is not visible");
        }
    }

}

