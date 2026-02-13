package sesame_tests;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import mcd.mobile.config.ExecutionParameters;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

import java.io.FileInputStream;
import java.util.Properties;

public class FCOrderRegressionTests {
    String FILE_PATH = "src/main/resources/configProperties/us.properties";
    Properties prop = new Properties();
    PlaywrightManager playwrightManager;
    String market = "US";

    @BeforeSuite
    public void setupEnv() {
        try {
            prop.load(new FileInputStream(FILE_PATH));
            playwrightManager = PlaywrightManager.getInstance();
            playwrightManager.startPlaywrightSession();
            LoggerHelper.createReport("FC Automation", "FC-Auto");
            ExecutionParameters.aiLocatorHandling = false;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

	@AfterMethod
	public void cleanTest() {
		LoggerHelper.info("Cleaning up tests");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.cleanUp("FC");
	}

	@AfterSuite
	public void finishSuite() {
		LoggerHelper.generateReport();
	}

	@Test(groups = {"regression"})
	public void CTR_T87315() {
		LoggerHelper.setTestName("CTR-T87315 - [SES-23273] Verify Table Tag selection does not appear before clicking Eat-In button");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.eatInOrder("10");
		page.payWithExactCash();
	}

	@Test(groups = {"regression"})
	public void CTR_T86925_FC_Discount_displays_confirmation_alert() {
		LoggerHelper.setTestName("CTR-T86925 FC-discount updates the order and displays confirmation alert");
		LoggerHelper.info("Starting CTR-T86925 FC-discount updates the order and displays confirmation alert");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Fixed_3");
		page.discountConfirmationAlert();
		page.cashierButton();
		page.payWithExactCash();
	}
}
