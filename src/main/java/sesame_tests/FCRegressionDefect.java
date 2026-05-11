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
        return "FC";
    }

    // ToDo: dummy code for reference purpose need to remove once development get started
    @Test(groups = {"FCRegressionDefect"})
    public void CTR_T1234_GATRT_1234_TakeoutOrder() {
        LoggerHelper.setTestName("CTR-T1234 GATRT-1234 FC - Take out Order");
    }
}
