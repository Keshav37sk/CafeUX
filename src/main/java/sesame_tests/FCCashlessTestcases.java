package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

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
    public void CTR_T111394_GATRT_17708_ValidatedCloseDrawerPopupNotDisplayedAfterPartialPayment() {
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
