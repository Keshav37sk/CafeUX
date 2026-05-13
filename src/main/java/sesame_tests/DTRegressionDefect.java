package sesame_tests;

import FOEHelperMethods.FOERequestHelper;
import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

public class DTRegressionDefect extends BaseTest {
    @Override
    protected String getReportName() {
        return "DT Regression Defect";
    }

    @Override
    protected String getReportFileName() {
        return "DT Regression Defect";
    }

    @Override
    protected String getCleanupMode() {
        return "OT";
    }

    // TODO: Dummy code for reference purposes; remove once development starts.
    @Test(groups = {"DTRegressionDefect"})
    public void CTR_T1234_GATRT_1234_DT_PlaceOrderWithOTCS() {
        LoggerHelper.setTestName("CTR-T1234 GATRT-1234 DT - Place Order with OT/CS");
    }

    @Test(groups = {"DTRegressionDefect"})
    public void CTR_T86125_GATRT_17703_Validate_Card_Payment() {
        LoggerHelper.setTestName("CTR-T86125 - GATRT-17703 : [SES-20925] - Next - POS DT - Validate Card Payment: Gift Card");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Giftcard $10", "Other");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        // Click on debit/credit button
        // Hit approve request for credit and debit request

        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        // Add step to : Click Credit/Debit/Gift Card
        FOERequestHelper.sendGiftCardApprovedRequest();
        screen.validateOrderCompletedMessage();
    }
}
