package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

public class DTCashlessTestcases extends BaseTest {
    @Override
    protected String getReportName() {
        return "DT Cashless Testcases";
    }

    @Override
    protected String getReportFileName() {
        return "DT Cashless Testcases";
    }

    @Override
    protected String getCleanupMode() {
        return "OT";
    }


    @Test(groups = {"Cashless", "Smoke"})
    public void CTR_T86124_GATRT_17702_DT_ValidateCardPayment() {
        LoggerHelper.setTestName("CTR-T86124 GATRT-17702 [SES-20925] - Next - POS DT - Validate Card Payment: Debit/Credit");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.validateCardPaymentPopupApproved("Approved","CS",false);
    }

    @Test(groups = {"Cashless", "Smoke"})
    public void CTR_T86986_GATRT_17696_DT_ValidateNoTaxCardPayment() {
        LoggerHelper.setTestName("CTR-T86986 GATRT-17696 -[SES-24887][AC#3][DT Order]-Validate No Tax with cashless payment flow");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.clickOnNoTax();
        payment.validateCardPaymentPopupApproved("Approved","CS",false);

    }

    @Test(groups = {"Cashless", "Smoke"})
    public void CTR_T86125_GATRT_17703_Validate_Card_Payment() {
        LoggerHelper.setTestName("CTR-T86125 - GATRT-17703 : [SES-20925] - Next - POS DT - Validate Card Payment: Gift Card");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Giftcard $10", "Other");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.validateCardPaymentPopupApproved("Approved", "CS",false);

        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.clickCreditDebitGiftCardButton();
        payment.giftCardApprove("CS");
        screen.validateOrderCompletedMessage();
    }
}
