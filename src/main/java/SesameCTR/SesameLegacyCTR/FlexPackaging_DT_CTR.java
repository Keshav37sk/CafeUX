package SesameCTR.SesameLegacyCTR;

import SesameCTR.BaseTestController;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import org.testng.annotations.*;


/**
 * Sample legacy test under sesame_legacy_tests package.
 * Uses BaseTestController with market=ireland_legacy so all Keywords
 * route through ComponentRegistry to legacy factory implementations.
 */
public class FlexPackaging_DT_CTR extends BaseTestController {
    String nodeDTR;
    String nodeDTP;
    CommonUtils commonUtils = new CommonUtils(prop);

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
        return "OT";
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
        nodeDTR = prop.getProperty("data.nodeDTR");
        nodeDTP = prop.getProperty("data.nodeDTP");
    }

    @Test(timeOut = 300000, groups = { "FlexDT" })
    public void Flex_Sample_Test() {
        LoggerHelper.setTestName("Legacy DT- Flex Packaging Sample Test");
        launch.launchPos(nodeOT);
        order.selectProduct("", "1", "_BIG_MAC", "", "");
        payment.takeOutTotalAmount();
        screen.generateExpectedProdWithPackaging("1", "Big Mac", "6.60", "Reusable", "TAKEOUT", "Box RU", "Sandwich");
        screen.validateSalesPanel();
        screen.handleReceiptPopup("No");
        screen.storeOrder();
        launch.launchPos(nodeCS);
        launch.recallOrder();
        screen.handleReceiptPopup("No");
        payment.exactCash();
        kvs.validateMFYOrder("Big Mac", "REUSABLE", "MFY1", "OT");
        kvs.serveKVSNextOrder();
        launch.launchPos(nodeDTR);
        kvs.validateKVSNextOrder("Big Mac", "Reusable", "DTR","Paid");
        kvs.serveOrder("DTR");
        launch.launchPos(nodeDTP);
        kvs.validateKVSNextOrder("Big Mac", "Reusable", "DTP","Complete");
        kvs.serveOrder("DTP");


    }

    @Test(timeOut = 300000,groups = {"FlexDT"})
    public void CTR_T98662_GATRT_17996_Validate_end_to_end_scenario_on_Drive_Thru_when_packaging_fee_is_enabled_for_the_product() {
        LoggerHelper.setTestName("CTR_T98666_GATRT_17992_Validate_end_to_end_scenario_on_Drive_Thru_when_packaging_fee_is_enabled_for_the_product");
            launch.launchPos(nodeOT);
            order.selectProduct("", "1", "_BIG_MAC", "", "");
            customization.selectGrillItem("Onion", "PLUS");
            payment.takeOutTotalAmount();
            screen.generateExpectedProdWithPackaging("1", "Big Mac,Extra Onion", "6.60,", "Reusable", "TAKEOUT", "Box RU", "Sandwich");
            screen.validateSalesPanel();
            screen.handleReceiptPopup("No");
            screen.storeOrder();
            launch.launchPos("DTR");
            kvs.validateKVSNextOrder("Big Mac,Extra Onion", "Reusable", "DTR", "Stored");
            launch.launchPos("DTP");
            kvs.validateKVSNextOrder("Big Mac,Extra Onion", "Reusable", "DTP", "Stored");
            launch.launchPos(nodeCS);
            launch.recallOrder();
            screen.handleReceiptPopup("No");
            payment.exactCash();
            kvs.validateMFYOrder("Big Mac", "REUSABLE", "MFY1", "OT");
            kvs.serveKVSNextOrder();
            launch.launchPos("DTR");
            kvs.validateKVSNextOrder("Big Mac", "Reusable", "DTR", "Paid");
            kvs.serveOrder("DTR");
            launch.launchPos("DTP");
            kvs.validateKVSNextOrder("Big Mac", "Reusable", "DTP", "Complete");
            kvs.serveOrder("DTP");


        }
    }