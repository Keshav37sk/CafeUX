package SesameUXCTR;

import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class FCCTR extends BaseTestController {

    String market = "US-PostMVP";

    @Override
    protected String getReportName() {
        return "FC CTR Automation";
    }

    @Override
    protected String getReportFileName() {
        return "FC CTR-Automation";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";  // Change to "FC" if your tests primarily use Front Counter
    }

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
    }

    @Test(groups = {"Functional"})
    public void CTR_T107600() {
        LoggerHelper.setTestName("CTR T107600 FC_Validate Updated welcome message in displayed on default order taking screen");
//        BBI.BBI_T9318_validateFCHomeScreen("FC");
//        BBI.BBI_T9364_validateWelcomeTextMessageOnOrderTakingScreen();
    }
}
