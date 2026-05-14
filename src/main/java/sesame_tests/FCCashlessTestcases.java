package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class FCCashlessTestcases extends BaseTest {
    @Override
    protected String getReportName() {
        return "FC Cashless Testcases";
    }

    @Override
    protected String getReportFileName() {
        return "FC Cashless Testcases";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";
    }

    @Test(groups = {"Cashless", "Smoke"})
    public void CTR_T86920_GATRT_17694_FC_ValidateCardPayment() {
        LoggerHelper.setTestName("CTR-T86920 GATRT-17694 [SES-24243]-Validate that payment flow through Debit card");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac");
        order.selectProduct("Quarter Pounder with Cheese");
        order.selectProductFromOrderItemList("Big Mac");
        order.voidItem("Big Mac");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.validateCardPaymentPopupApproved("Approved","FC",false);
        navigate.navigateToOrderTakingFC();
    }

    @Test(groups = {"Cashless", "Smoke"})
    public void CTR_T86986_GATRT_17696_FC_ValidateNoTaxCardPayment() {
        LoggerHelper.setTestName("CTR-T86986 GATRT-17696 -[SES-24887][AC#3]FC Order]-Validate No Tax with cashless payment flow");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.clickOnNoTax();
        payment.validateCardPaymentPopupApproved("Approved","FC",false);
        navigate.navigateToOrderTakingFC();
    }

    @Test(groups = {"Cashless", "Smoke"})
    public void CTR_T111394_GATRT_17708_ValidateCloseDrawerPopupNotDisplayedAfterPartialPayment() {
        LoggerHelper.setTestName("CTR-T111394 GATRT-17708 [SES-34111] - Validate close drawer popup should not be displayed after partial payment");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.addAmountOrPercentDiscount("Fixed_1");
        payment.validatePartialPaymentBehavior();
        payment.cashierButton();
        payment.validateCardPaymentPopupApproved("Approved", "FC",false);
        navigate.navigateToOrderTakingFC();
    }

}
