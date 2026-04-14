package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

/**
 * MVPSmoke - Sample MVP Smoke Test Suite
 *
 * This is a template class showing how to create MVP test classes.
 * Replace the sample test methods with actual MVP test scenarios.
 *
 * Usage:
 * - Extend BaseTest to create an MVP test class
 * - Override getPropertiesFilePath() to return us-mvp.properties
 * - Implement getReportName() and getReportFileName() abstract methods
 * - Add @Test methods for MVP test scenarios
 *
 * Run with: mvn test -Dtest=sesame_tests.MVPSmoke
 */
public class MVPSmoke extends BaseTest {

    /**
     * Override to use MVP-specific properties file
     * @return Path to the MVP properties file
     */
    @Override
    protected String getPropertiesFilePath() {
        return "src/main/resources/configProperties/us-mvp.properties";
    }

    /**
     * Get the report name for MVP smoke tests
     * @return Report name to display in the extent report
     */
    @Override
    protected String getReportName() {
        return "MVP Smoke Test Report";
    }

    /**
     * Get the report file name for MVP smoke tests
     * @return Report file name (without extension)
     */
    @Override
    protected String getReportFileName() {
        return "MVP_Smoke_Report";
    }

    @Test(groups = { "smoke" })
    public void CTR_T100222_GATRT_15333_DT_PlaceOrderWithOTCS_MVP() {
        LoggerHelper.setTestName("CTR-T100222 GATRT-15333 DT - Place Order with OT/CS MVP");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        launch.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProductWithoutSubProductORChoices("Big Mac");
//        payment.confirmAndSubmitOrder(false);
//        launch.launchURL("CS");
//        payment.selectContinueToPaymentDT();
//        payment.payWithExactCash();

    }


}


