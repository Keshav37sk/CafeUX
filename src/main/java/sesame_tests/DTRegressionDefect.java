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


    @Test(groups = {"DTRegressionDefect"})
    public void CTR_T86124_GATRT_17702_DT_ValidateCardPayment() {
        LoggerHelper.setTestName("CTR-T86124 GATRT-17702 [SES-20925] - Next - POS DT - Validate Card Payment: Debit/Credit");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.validateCardPaymentPopupApproved("Approved");
    }

    @Test(groups = {"DTRegressionDefect"})
    public void CTR_T86986_GATRT_17696_DT_ValidateNoTaxCardPayment() {
        LoggerHelper.setTestName("CTR-T86986 GATRT-17696 -[SES-24887][AC#3][DT Order]-Validate No Tax with cashless payment flow");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.clickOnNoTax();
        payment.validateCardPaymentPopupApproved("Approved");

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
