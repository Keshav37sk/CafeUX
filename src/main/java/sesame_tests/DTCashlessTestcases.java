package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

public class DTCashlessTestcases extends BaseTest {

    @Override
    protected String getMarket() {
        return "US";
    }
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
        payment.validateCardPaymentCompletion("CS", true);
    }

    @Test(groups = {"Cashless", "Smoke"})
    public void CTR_T86985_GATRT_17695_DT_ValidateNoTaxCardPayment() {
        LoggerHelper.setTestName("CTR-T86985 GATRT-17695 -[SES-24887][AC#3][DT Order]-Validate No Tax with cashless payment flow");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.clickOnNoTax();
        payment.validateCardPaymentPopupApproved("Approved","CS",false);
        payment.validateCardPaymentCompletion("CS", true);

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
        payment.validateCardPaymentPopupApproved("Approved", "CS",true);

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

    @Test(groups = {"Cashless", "Smoke"})
    public void CTR_T86754_GATRT_17688_DT_PaymentThroughDebitOrCreditCard() {
        LoggerHelper.setTestName("CTR-T86754 GATRT-17688 [SES-24243][AC#1,#2,#3,#4]- Next - POS DT - Validate successful order payment through debit/credit card");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Coke", "Drinks", "Lunch", "1");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.validateCardPaymentPopupApproved("Approved","CS",false);
        payment.validateCardPaymentCompletion("CS", false);
    }


}
