package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

public class FCRegressionDefect extends BaseTest {
    @Override
    protected String getMarket() {
        return "US";
    }

    @Override
    protected String getReportName() {
        return "FC Regression Defect";
    }

    @Override
    protected String getReportFileName() {
        return "FC Regression Defect";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void SES_34931_Validate_Order_Not_Finishing_Without_Complete_Payment() {
        LoggerHelper.setTestName("GATRT-17742 SES-34931  B34764 Validate orders are not finishing without complete payment when paid less than the total amount");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac Meal");
        order.selectProduct("Coke");
        payment.selectTakeout();
        payment.clickContinueToPaymentButtonFC();
        payment.clickPresetCashButton("5");
        payment.validateChangeDuePopupDisplayed(false);
        payment.validateTenderScreenStillActive();
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void SES_34909_B34588_Validate_No_Change_Due_Popup_Displayed_For_Gift_Card_Exact_Cash_Payment() {
        LoggerHelper.setTestName("GATRT 17743 SES-34909 [B34588] Validate No Change Due popup is displayed when a gift card order is placed using exact cash");
        navigate.launchURL("FC");
        order.selectProduct("Giftcard $5", "Other");
        payment.selectTakeout();
        payment.clickContinueToPaymentButtonFC();
        payment.clickPresetCashButton("10");
        payment.handleGiftCardPopups(true);
        navigate.closeCashDrawer();
        payment.handleGiftCardPopups(true);
        navigate.navigateToOrderTakingFC();
        order.selectProduct("Giftcard $5", "Other");
        payment.selectTakeout();
        payment.clickContinueToPaymentButtonFC();
        payment.payWithExactCash();
        payment.handleGiftCardPopups(true);
        navigate.closeCashDrawer();
        payment.handleGiftCardPopups(true);
        payment.validateChangeDuePopupDisplayed(false);
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void SES_34551_Validate_Partial_Payment_Order_Completion() {
        LoggerHelper.setTestName("GATRT-17748 [SES-34551] B33989 - Validate user should be able to complete the order with partial payment");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac");
        order.selectProduct("Big Mac");
        order.selectProduct("Quarter Pounder with Cheese");
        payment.selectTakeout();
        payment.clickContinueToPaymentButtonFC();
        payment.clickPresetCashButton("10");
        payment.validateChangeDuePopupDisplayed(false);
        payment.validatePartialPaymentBehavior();
        payment.validateTenderScreenStillActive();
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void CTR_T111417_GATRT_177355_Validate_Submit_button_screen_is_not_displayed() {
        LoggerHelper.setTestName("CTR-111417 GATRT-17735 [SES-33788] - Validate Submit button screen is not displayed when user clicks on Edit Order button");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Coke", "Drinks");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        screen.validateOrderTakingScreenWithProduct("Big Mac");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void CTR_T106489_GATRT_17730_Validate_Delivery_options_should_not_display_on_tender_screen() {
        LoggerHelper.setTestName("CTR-106489 GATRT-17730 Validate Delivery options should not be displayed on tender screen");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Coke", "Drinks");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        screen.validateDeliveryOptionsNotDisplayedOnTenderScreen();
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

}