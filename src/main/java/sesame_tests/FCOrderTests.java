package sesame_tests;

import java.io.FileInputStream;
import java.util.Properties;

import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class FCOrderTests {
	String FILE_PATH = "src/main/resources/configProperties/us.properties";
	Properties prop = new Properties();
	PlaywrightManager playwrightManager;
	String market = "US";

	@BeforeSuite(groups = { "sanity" })
	public void setupEnv() {
		try {
			prop.load(new FileInputStream(FILE_PATH));
			playwrightManager = PlaywrightManager.getInstance();
			playwrightManager.startPlaywrightSession();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@AfterTest(groups = { "sanity" })
	public void cleanTest() {
		LoggerHelper.info("Cleaning up tests");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.cleanUp();
	}

	@Test(groups = { "sanity" })
	public void CTR_T100431_FC_TakeoutOrder() {
		LoggerHelper.info("Starting CTR-T100431 Place Take Out Order");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
		page.selectContinueToPaymentFC();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "sanity" })
	public void CTR_T100442_Modify_After_Total_FC() {
		LoggerHelper.info("Starting CTR-T100442 Modify After Total FC");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectCoke();
		page.selectTakeout();
		page.selectContinueToPaymentFC();
		//Go Back to modify order
		page.clickBackArrowButton();
		//Add additional Item
		page.selectBigMac();
		page.selectContinueToPaymentFC();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}
	@Test(groups = { "sanity" })
	public void  CTR_T100448_Void_Item() throws InterruptedException {
		LoggerHelper.info("Starting CTR-T100272 Void Items");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectQuarterPounderWithCheese();
		page.selectProductFromOrderItemList("Big Mac");
		page.voidItem("Big Mac");
		page.selectTakeout();
		page.selectContinueToPaymentFC();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "sanity" })
	public void  CTR_T100278_NoTax_OrderAction() throws InterruptedException {
		LoggerHelper.info("Starting CTR-T100278 No TaxOrder Action");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC();
		page.clickOnNoTax();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}
}