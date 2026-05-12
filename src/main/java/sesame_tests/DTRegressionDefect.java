package sesame_tests;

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
}
