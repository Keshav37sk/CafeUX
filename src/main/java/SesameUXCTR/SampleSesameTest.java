package SesameUXCTR;

import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

/**
 * Sample test that works with both sesame_library and sesame_legacy_library.
 * <p>
 * Market is controlled via system property: {@code -Dmarket=US} or {@code -Dmarket=US_Legacy}
 * Defaults to "US" if not provided.
 */
public class SampleSesameTest extends BaseTestController {
    String lane1;

    @Override
    protected String getMarket() {
        return System.getProperty("market", "US");
    }

    @Override
    protected String getReportName() {
        return "Sample DT Test - " + getMarket();
    }

    @Override
    protected String getReportFileName() {
        return "Sample-DT-" + getMarket();
    }

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
        lane1 = prop.getProperty("data.lane1");
    }

    // ───────────────────────────────────────────────────────────
    //  SAMPLE TEST — works identically for sesame and legacy
    // ───────────────────────────────────────────────────────────

    @Test(groups = {"sample"})
    public void Sample_DT_PlaceOrderWithOTCS() {
        LoggerHelper.setTestName("Sample DT - Place Order with OT/CS [market=" + market + "]");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);
        ORDER.orderAnySingleSandwich();
        PAYMENT.validateConfirmAndSubmitOrder();
        NAVIGATE.recallOrder(nodeCS);
        PAYMENT.validateAndSelectContinueToPayment(false);
        PAYMENT.validateAndTenderWithExactCash();
    }
}
