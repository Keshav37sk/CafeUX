package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

/**
 * DTSmoke Refactored version - Simplified component initialization
 * Extends BaseTest for common setup and teardown operations
 */
public class RefactoringReferenceTest extends BaseTest {

    @Override
    protected String getReportName() {
        return "Smoke Automation - Refactored";
    }

    @Override
    protected String getReportFileName() {
        return "Smoke-Auto-Refactored";
    }

    @Override
    protected String getCleanupMode() {
        return "OT";  // Change to "FC" if your tests primarily use Front Counter
    }


    @Test(groups = { "Test" })
    public void CTR_T1234() {
        LoggerHelper.setTestName("CTR-T100222 GATRT-15333 DT - Place Order with OT/CS");
        pageLaunch.launchURL("OT");

    }
    @Test(groups = {"Functional"})
    public void CTR_T5678() {
        LoggerHelper.setTestName("CTR-T86870_GATRT-15637-[SES-26795][AC#7,AC#8] [Grill Customization]-Verify Sub button functionality from customization panel");
        pageLaunch.launchURL("FC");
        order.selectProduct("Big Mac");
        navigate.selectLane("Lane 1");
    }
}
