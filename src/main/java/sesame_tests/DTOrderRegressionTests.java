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

public class DTOrderRegressionTests {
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
            LoggerHelper.createReport("DT Automation", "DT-Auto");
            ExecutionParameters.aiLocatorHandling = false;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

	@AfterMethod
	public void cleanTest() {
		LoggerHelper.info("Cleaning up tests");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.cleanUp("DT");
	}

	@AfterSuite
	public void finishSuite() {
		LoggerHelper.generateReport();
	}

	@Test(groups = {"regression"})
	public void CTR_T84435_Sesame_Next_UI_validate_POS_DT() {
		LoggerHelper.setTestName("CTR_T84435,GATRT-15550 Sesame Next UI validate POS DT");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectQuarterPounderWithCheese();
		page.makeMeal();
		page.selectBigMac();
		page.selectBigMac();
		page.selectCustomization("Add", "EXTRA", "Mac Sauce", "Pickle");
		page.selectChickenMenu();
		page.productQuantity("10");
		page.selectChickenNuggetsMenu();
		page.callManagerAuthentication("authenticationHALOHILO");
		page.productQuantity("20");
		page.sauceHoneyMustardPacket();
		page.selectHappyMeal();
		page.selectHamburgerHappyMeal();
		page.selectToyButton();
		page.selectChocolateMilk();
		page.confirmAndSubmitOrder(true);
		page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		page.navigateToOrderTakingDT();
	}
}
