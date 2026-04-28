package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class FC_CTR_Flow extends BaseTest {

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


    @Test(groups = {"Functional"})
    public void CTR_T107600() {
        LoggerHelper.setTestName("CTR T107600 FC_Validate Updated welcome message in displayed on default order taking screen");
        //launch.launchURL("FC");
//        BBI.BBI_T9318_validateFCHomeScreen("FC");
//        BBI.BBI_T9364_validateWelcomeTextMessageOnOrderTakingScreen();
    }
}
