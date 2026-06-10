package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class FCCashlessTestcases extends BaseTest {
    @Override
    protected String getMarket() {
        return "US-PostMVP";
    }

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

    @Test(timeOut = 300000, groups = {"Cashless", "Smoke"})
    public void CTR_T86920_CTR_T86918_GATRT_17694_FC_ValidateCardPayment() {
        LoggerHelper.setTestName("CTR-T86920 and CTR-T86918 GATRT-17694 [SES-24243]-Validate that payment flow through Debit card");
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

    @Test(timeOut = 300000, groups = {"Cashless", "Smoke"})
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

    @Test(timeOut = 300000, groups = {"Cashless", "Smoke"})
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

    @Test(timeOut = 300000, groups = {"Cashless", "Smoke"})
    public void CTR_T87504_GATRT_17701_Validate_Partial_Payment_Through_Gift_Card() {
        LoggerHelper.setTestName("CTR-T87504 - GATRT-17701: [SES-24367][AC#5,AC#4][FC Gift Card] Validate partial payment flow through gift card -Eat IN");
        navigate.launchURL("FC");
        payment.selectTakeout();
        order.selectProduct("Giftcard $10", "Other");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        payment.handleGiftCardPopups(true);

        order.selectProduct("Big Mac");
        payment.eatInOrder("10");
        payment.clickCreditDebitGiftCardButton();
        screen.validateCreditDebitGiftCardModel();
        payment.giftCardApprove("FC");
        screen.validateOrderCompletedMessage();
    }

    @Test(timeOut = 300000, groups = {"Cashless"})
    public void CTR_T86943_GATRT_17704_CashlessPaymentScenario1() {
        LoggerHelper.setTestName("CTR-T86943 GATRT-17704 M2.5 Cashless payment - Scenario 1");
        navigate.launchURL("FC");
        payment.selectTakeout();
        order.selectBigMacMealWithQuantity(20);
        payment.selectContinueToPaymentFC(false);
        payment.validateCardPaymentPopupApproved("Approved", "FC",false);
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Cashless", "Smoke"})
    public void CTR_T87502_GATRT_17699_Validate_Partial_Payment_Through_Gift_Card_Eat_In() {
        LoggerHelper.setTestName("CTR-T87502 - GATRT-17699 : [SES-24367][AC#1,AC#2,Ac#3][FC Gift Card] Validate partial payment flow through gift card -Eat IN");
        navigate.launchURL("FC");
        payment.selectTakeout();
        order.selectProduct("Giftcard $10", "Other");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        payment.handleGiftCardPopups(true);

        order.selectProduct("Big Mac", "Sandwiches");
        payment.eatInOrder("10");
        payment.clickCreditDebitGiftCardButton();
        screen.validateCreditDebitGiftCardModel();
        payment.giftCardPartialPaymentApprove("FC", "3.00");
        /*
          ** TODO: need to add validation once get approval from CTR team on below steps
          *  Verify dynamic feedback bar(message on the bottom of the screen) should be display
          *         * Sales Panel should show a Gift Card line item in the order with the value already paid (discounted)
          *         * And the Feedback Bar should display "Gift Card applied. Remaining total: $[amount]"
          *         * And the total discounts are displayed in the total calculation in the Sales Panel
         */
        screen.validatePanelPostGiftCardPartialPayment("3.00");
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Cashless"})
    public void CTR_T87503_GATRT_17700_Validate_Full_Payment_Though_Gift_Card_Take_Out() {
        LoggerHelper.setTestName("CTR-T87503 - GATRT-17700: [SES-24367][AC#5,AC#4][FC Gift Card] Validate full payment flow through gift card -take out");
        navigate.launchURL("FC");
        payment.selectTakeout();
        order.selectProduct("Giftcard $10", "Other");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        payment.handleGiftCardPopups(true);

        order.selectProduct("Big Mac", "Sandwiches");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.clickCreditDebitGiftCardButton();
        screen.validateCreditDebitGiftCardModel();
        payment.giftCardApprove("FC");
        payment.validateCardPaymentCompletion("FC", false);
    }

    @Test(timeOut = 300000, groups = {"Cashless"})
    public void CTR_T87501_GATRT_17698_Validate_Partial_Payment_Through_Gift_Card_Take_Out() {
        LoggerHelper.setTestName("CTR-T87501 - GATRT-17698: [SES-24367][AC#1,AC#2,AC#3][FC Gift Card] Validate partial payment flow through gift card -take out");
        navigate.launchURL("FC");
        payment.selectTakeout();
        order.selectProduct("Giftcard $10", "Other");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        payment.handleGiftCardPopups(true);

        order.selectProduct("Big Mac", "Sandwiches");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.clickCreditDebitGiftCardButton();
        screen.validateCreditDebitGiftCardModel();
        payment.giftCardPartialPaymentApprove("FC", "3.00");
        /*
         ** TODO: need to add validation once get approval from CTR team on below steps
         *  Verify dynamic feedback bar(message on the bottom of the screen) should be displayed
         *         * Sales Panel should show a Gift Card line item in the order with the value already paid (discounted)
         *         * And the Feedback Bar should display "Gift Card applied. Remaining total: $[amount]"
         *         * And the total discounts are displayed in the total calculation in the Sales Panel
         */
        screen.validatePanelPostGiftCardPartialPayment("3.00");
        payment.payWithExactCash();
    }

}
