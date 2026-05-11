package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

public class FCRegressionDefect extends BaseTest {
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
        return "OT";
    }// Change to "FC" if your tests primarily use Front Counter}

    @Test(groups = {"FCRegressionDefect"})
    public void CTR_T100222_GATRT_15333_DT_PlaceOrderWithOTCS() {
        LoggerHelper.setTestName("CTR-T100222 GATRT-15333 DT - Place Order with OT/CS");
      navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
      navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }
}
