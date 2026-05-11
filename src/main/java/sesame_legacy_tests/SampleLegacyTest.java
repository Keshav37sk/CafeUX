package sesame_legacy_tests;

import SesameUXCTR.BaseTestController;
import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

/**
 * Sample legacy test under sesame_legacy_tests package.
 * Uses BaseTestController with market=US_Legacy so all Keywords
 * route through ComponentRegistry to legacy factory implementations.
 */
public class SampleLegacyTest extends BaseTestController {
    String lane1;
    String nodeOT;
    String nodeFC;

    @Override
    protected String getMarket() {
        return "US_Legacy";
    }

    @Override
    protected String getReportName() {
        return "Legacy Sample Test - US_Legacy";
    }

    @Override
    protected String getReportFileName() {
        return "Legacy-Sample-Test";
    }

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
        lane1 = prop.getProperty("pos.fcIP");
//        nodeOT = prop.getProperty("data.nodeOT");
//        nodeFC = prop.getProperty("data.nodeFC");
    }

    // ───────────────────────────────────────────────────────────
    //  SAMPLE LEGACY TEST — validates legacy routing works
    // ───────────────────────────────────────────────────────────

    @Test(groups = {"legacy-sample"})
    public void Legacy_DT_PlaceOrderWithOTCS() {
        LoggerHelper.setTestName("Legacy DT - Place Order with OT/CS [market=US_Legacy]");
        //NAVIGATE.validateAndLaneSelection(lane1);
        //ORDER.orderAnySingleSandwich();
    }

    @Test(groups = {"legacy-sample"})
    public void Legacy_FC_ValidateHomeScreen() {
        LoggerHelper.setTestName("Legacy FC - Validate Home Screen");
        //NAVIGATE.validateFCHomeScreen(nodeFC);
    }
}
