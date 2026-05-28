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

/**
 * Legacy PaymentKeywords - orchestrates payment actions for legacy POS.
 */
public class PaymentKeywordsLegacy {

    private static final Logger LOGGER = Logger.getLogger(PaymentKeywordsLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected PaymentActionBaseLegacy payment;
    protected IPaymentAction paymentAction;

    public PaymentKeywordsLegacy(Properties prop, String market) {
        LOGGER.info("Initializing PaymentKeywordsLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
        this.payment = PaymentActionFactoryLegacy.getInstance(prop, market);
    }

    public void hiloHalo() {
        LoggerHelper.info("Starting: Handle HILO/HALO (Legacy)");
        payment.handleHiloHalo();
        LoggerHelper.pass("HILO/HALO handled successfully");
    }

    public void managerAuth(String idMsg, String pwdMsg) {
        LoggerHelper.info("Starting: Manager Authentication (Legacy)");
        payment.managerAuthentication(idMsg, pwdMsg);
        LoggerHelper.pass("Manager Authentication completed successfully");
    }
    public void takeOutTotalAmount() {
        LoggerHelper.info("Starting: Validate Take Out Total (Legacy)");
        payment.takeOutTotal();
        LoggerHelper.pass("Take Out Total validated successfully");
    }
    public void exactCash(){
        LoggerHelper.info("Starting: Select Exact Cash (Legacy)");
        payment.selectExactCash();
        LoggerHelper.pass("Exact Cash selected successfully");
    }
}

