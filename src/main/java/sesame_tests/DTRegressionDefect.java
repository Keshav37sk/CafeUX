package sesame_tests;

import FOEHelperMethods.FOERequestHelper;
import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

public class DTRegressionDefect extends BaseTest {
    @Override
    protected String getMarket() {
        return "US";
    }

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

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "PlacingOrder"})
    public void SES_34443_GATRT_17750_Validate_ChangeDrinkSizeOnSalesPanel() {
        LoggerHelper.setTestName("GATRT-17750 SES-34443 B33989 Validate user is able to change drink size on sales panel before submitting order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Coke", "Drinks");
        order.selectProduct("Sprite", "Drinks");
        order.selectProduct("Minute Maid Orange Juice", "Drinks");
        order.selectProductFromOrderItemList("Coke");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Large", "Large", "Coke");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Small", "Small", "Coke");
        order.selectProductFromOrderItemList("Sprite");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Large", "Large", "Sprite");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }
}
