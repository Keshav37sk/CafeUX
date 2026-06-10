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


    @Test(timeOut = 300000,groups = {"Cashless", "Smoke"})
    public void CTR_T86124_CTR_T86197_CTR_T86919_GATRT_17702_DT_ValidateCardPayment() {
        LoggerHelper.setTestName("CTR-T86124, CTR-T86919 and CTR-T86197 GATRT-17702 [SES-20925] - Next - POS DT - Validate Card Payment: Debit/Credit");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.validateCardPaymentPopupApproved("Approved","CS",false);
        payment.validateCardPaymentCompletion("CS", true);
    }

    @Test(timeOut = 300000,groups = {"Cashless", "Smoke"})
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

    @Test(timeOut = 300000,groups = {"Cashless", "Smoke"})
    public void CTR_T86125_CTR_T86758_GATRT_17703_Validate_Card_Payment() {
        LoggerHelper.setTestName("CTR-T86125 and CTR-T86758- GATRT-17703 : [SES-20925] - Next - POS DT - Validate Card Payment: Gift Card");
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

    @Test(timeOut = 300000,groups = {"Cashless", "Smoke"})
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

    @Test(timeOut = 300000,groups = {"Cashless"})
    public void CTR_T86757_GATRT_17689_Validate_Partial_Gift_Card_Payment_And_UI_Updates() {
        LoggerHelper.setTestName("CTR-T86757 - GATRT-17689 : [SES-24053][AC#2,AC#3][DT Order_GiftCard Partial Payment]-Validate Partial Gift Card Payment and UI Updates");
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
        screen.validateCreditDebitGiftCardModel();
        payment.giftCardPartialPaymentApprove("CS", "3.00");
        /*
         ** TODO: need to add validation once get approval from CTR team on below steps
         *  Verify the Sesame UI
         *         * Sales Panel should show a Gift Card line item in the order with the value already paid (discounted)
         *         * Message (smart reminder ) Gift card applied remaining total :$nn should be displayed on bottom of the screen.
         *         * And the Total amount should be updated in the screen
         */
        screen.validatePanelPostGiftCardPartialPayment("3.00");
        payment.payWithExactCash();
    }
    @Test(timeOut = 300000,groups = {"Cashless"})
    public void CTR_T86944_GATRT_17705_CashlessPaymentScenario2() {
        LoggerHelper.setTestName("CTR-T86944 GATRT-17705 - M2.5 Cashless payment - Scenario 2");
        navigate.launchURL("OT");
        order.selectBigMac();
        navigate.validateLaneSelectionPopUp();
        navigate.selectLaneFromPopUpWindow("Lane1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "Lunch", "6");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$1");
        payment.applyGiftCertificate("$5");
        payment.clickOnCrewMeal("DT");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Cheeseburger");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$5");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$1");
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        payment.validateGiftCertificateNotPresentOnSalesPanel("PD $1 Gift Certif.");
        payment.continueToPaymentAndConfirm(false);
    }

}
