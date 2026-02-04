package sesame_tests;

import java.io.FileInputStream;
import java.util.Properties;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import mcd.mobile.config.ExecutionParameters;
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
			LoggerHelper.createReport("FC Automation", "FC-Auto");
			ExecutionParameters.aiLocatorHandling = false;
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@AfterMethod(groups = { "sanity" })
	public void cleanTest() {
		LoggerHelper.info("Cleaning up tests");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.cleanUp();
	}

	@AfterSuite(groups = { "sanity" })
	public void finishSuite() {
		LoggerHelper.generateReport();
	}

	@Test(groups = { "sanity" })
	public void CTR_T100431_TakeoutOrder() {
		LoggerHelper.setTestName("CTR-T100431 FC Takeout Order");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
		page.selectContinueToPaymentFC();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "sanity" })
	public void CTR_T100442_Modify_After_Total() {
		LoggerHelper.setTestName("CTR-T100442 Modify After Total");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectCoke();
		page.selectTakeout();
		page.selectContinueToPaymentFC();
		// Go Back to modify order
		page.clickBackArrowButton();
		// Add additional Item
		page.selectBigMac();
		page.selectContinueToPaymentFC();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "sanity" })
	public void CTR_T100448_Void_Item() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100272 Void Item");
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
	public void CTR_T100278_NoTax_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100278 No Tax OrderAction");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC();
		page.clickOnNoTax();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

    @Test(groups = { "sanity" })
    public void CTR_T100232_DiscountValidation() {
        LoggerHelper.info("Starting CTR_T100232_DiscountValidation");
        // First order with 10% discount
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.selectTakeout();
        page.selectContinueToPaymentFC();
        page.addDiscountIsAppliedWithPercentDiscountButton("Percent_10");
        page.cashierButton();
        page.selectExactCash();
        page.clickBackArrowButton();

        // Second order with custom percent discount
        page.selectBigMac();
        page.selectTakeout();
        page.selectContinueToPaymentFC();
        page.addDiscountIsAppliedWithPercentDiscountButton("Percent_Custom");
        page.cashierButton();
        page.selectExactCash();
        page.clickBackArrowButton();
    }

	@Test
	public void CTR_T100221_Eat_In_With_Table_Service_FC() {
		LoggerHelper.setTestName("CTR-T100221 FC - Eat in with Table service");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectSelectCustomizedItems();
		page.eatInOrder("10");
		page.payWithCashAmount("574");
		page.extractSalesPanelData();
	}

	@Test
	public void CTR_T100436_Eat_In_Order_Without_Table_Service_FC() {
		LoggerHelper.setTestName("CTR-T100221 FC - Eat in Order without Table service");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectSelectCustomizedItems();
		page.eatInWithoutTableService();
		page.payWithCashAmount("574");
		page.extractSalesPanelData();
	}
}
