package SesameCTR.SesameLegacyCTR;

import SesameCTR.BaseTestController;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

/**
 * Sample legacy test under sesame_legacy_tests package.
 * Uses BaseTestController with market=ireland_legacy so all Keywords
 * route through ComponentRegistry to legacy factory implementations.
 */
public class FlexPackaging_FC_CTR extends BaseTestController {
    String nodeFC;
    String nodeMFY1;
    String nodeFCX;
    String nodeORB;

    @Override
    protected String getMarket() {
        return "ireland_legacy";
    }

    @Override
    protected String getReportName() {
        return "Ireland Flex packaging Sample Test ";
    }

    @Override
    protected String getReportFileName() {
        return "Ireland Flex packaging-Sample-Test";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";
    }

    /**
     * Extends the parent @BeforeSuite to also preload the packaging-fee catalog
     * from product-db.xml once for the entire FlexPackaging suite.
     * All test methods in this class share the cached data — no repeated XML parsing.
     */
    @BeforeSuite(alwaysRun = true)
    @Parameters({"market"})
    @Override
    public void setupEnv(@Optional("__DEFAULT_MARKET__") String marketParam) {
        super.setupEnv(marketParam);
        CommonUtils.preloadPackagingFeeCatalog();
    }

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
        nodeFC = prop.getProperty("data.nodeFC");
        nodeMFY1 = prop.getProperty("data.nodeMFY1");
        nodeFCX = prop.getProperty("data.nodeFCX");
        nodeORB = prop.getProperty("data.nodeORB");
    }

    @Test(groups = {"legacy-sample"})
    public void Flex_Sample_Test() {
        LoggerHelper.setTestName("Legacy FC - Validate Home Screen");
        launch.launchPos(nodeFC);
        launch.launchPos(nodeMFY1);
        order.selectProduct("", "1", "_BIG_MAC", "", "");
        screen.validateFlexPackagingSalesPanel("1", "BYO", "EATIN", "Big Mac", "6.60", "Box BYO");
        payment.takeOutTotalAmount();
        screen.handleReceiptPopup("No");
        payment.exactCash();
        kvs.validateKVSNextOrder("Big Mac", "BYO", "MFY1");
        kvs.serveKVSNextOrder();
        launch.launchPos(nodeFCX);
        kvs.validateKVSNextOrder("Big Mac", "BYO", "FCX");
        kvs.serveKVSNextOrder();
    }
}
