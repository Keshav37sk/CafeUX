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
    public void CTR_T87504_GATRT_17701_Validate_Partial_Payment_Through_Gift_Card() {
        LoggerHelper.setTestName("CTR-T87504 - GATRT-17701: [SES-24367][AC#5,AC#4][FC Gift Card] Validate partial payment flow through gift card -Eat IN");
        navigate.launchURL("FC");
        payment.selectTakeout();
        order.selectProduct("Giftcard $10", "Other");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        payment.handleGiftCardPopups();

        order.selectProduct("Big Mac");
        payment.eatInOrder("10");
        payment.clickCreditDebitGiftCardButton();
        screen.validateCreditDebitGiftCardModel();
        payment.giftCardApprove("FC");
        screen.validateOrderCompletedMessage();
    }
}
