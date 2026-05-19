package SesameCTR.SesameLegacyCTR;

import SesameCTR.BaseTestController;
import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

/**
 * Sample legacy test under sesame_legacy_tests package.
 * Uses BaseTestController with market=US_Legacy so all Keywords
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

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
        nodeFC = prop.getProperty("data.nodeFC");
        nodeMFY1 = prop.getProperty("data.nodeMFY1");
        nodeFCX = prop.getProperty("data.nodeFCX");
        nodeORB = prop.getProperty("data.nodeORB");
    }

    @Test(groups = {"legacy-sample"})
    public void Legacy_FC_ValidateHomeScreen() {
        LoggerHelper.setTestName("Legacy FC - Validate Home Screen");
        launch.launchPos(nodeFC);
        order.selectProduct("", "1", "_BIG_MAC", "", "");
        screen.validateProductsOnSalesPanel("1 Big Mac 6.60, 1 Box BYO -1.00");
        payment.takeOutTotalAmount();
        screen.handleReceiptPopup("No");
        payment.exactCash();
        launch.launchPos(nodeMFY1);
        launch.launchPos(nodeFCX);


    }
}
