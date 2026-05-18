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
}
