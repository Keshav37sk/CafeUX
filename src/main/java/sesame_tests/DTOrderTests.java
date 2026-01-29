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

public class DTOrderTests {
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
	
//	@Test(groups = { "sanity" })
//	public void CTRT100222_DT_PlaceOrderWithOTCS() {
//		LoggerHelper.info("Starting CTR100222 Place Order");
//		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
//		page.launchURL("OT");
//		page.selectLane("Lane 1");
//		page.selectBigMac();
//		page.confirmAndSubmitOrder(true);
//
//		page.navigateToOrderRecall();
//		page.selectContinueToPaymentDT();
//		page.enableRMHC();
//		page.payWithExactCash();
//		page.navigateToOrderTaking();
//	}
//
//	@Test(groups = { "sanity" })
//	public void RTSS_T451_Modify_After_Total() {
//		LoggerHelper.info("Starting RTSS-T451 Modify After Total");
//		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
//		page.launchURL("OT");
//		page.selectLane("Lane 1");
//		page.selectBigMac();
//		page.selectCoke();
//		page.confirmAndSubmitOrder(true);
//
//		page.navigateToOrderRecall();
//		page.selectModifyOrderDT();
//		page.selectCoke();
//		page.continueToPayementAndConfirm(false);
//		page.navigateToOrderTaking();
//	}
//
//	@Test(groups = { "sanity" })
//	public void RTSS_T445_T489_Ordering_RMHC_RoundUP_DT() {
//		LoggerHelper.info("Starting RTSS-T445 & T489 Ordering and RMHC RoundUP");
//		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
//		page.launchURL("OT");
//		page.selectLane("Lane 1");
//		page.selectBigMac();
//		page.confirmAndSubmitOrder(true);
//
//		page.navigateToOrderRecall();
//		page.selectContinueToPaymentDT();
//		page.payWithExactCash();
//		page.navigateToOrderTaking();
//	}
//
//	@Test(groups = { "" })
//	public void RTSS_T453_Make_Meal_Selection() {
//		LoggerHelper.info("Starting RTSS-T453 Make Meal Selection");
//		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
//		page.launchURL("OT");
//		page.selectLane("Lane 1");
//		page.selectBigMacMeal();
//		page.confirmAndSubmitOrder(true);
//
//		page.navigateToOrderRecall();
//		page.selectContinueToPaymentDT();
//		page.payWithExactCash();
//		page.navigateToOrderTaking();
//	}
//
//	@Test(groups = { "sanity" })
//	public void RTSS_T491_Smart_Grill_Remove_Items() {
//		LoggerHelper.info("Starting RTSS-T491 Smart Grill Remove Items");
//		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
//		page.launchURL("OT");
//		page.selectLane("Lane 1");
//		page.selectBigMac();
//		page.selectSelectCustomizedItems();
//		page.confirmAndSubmitOrder(true);
//
//		page.navigateToOrderRecall();
//		page.selectContinueToPaymentDT();
//		page.payWithExactCash();
//		page.navigateToOrderTaking();
//	}

	@Test(groups = { "sanity" })
	public void RTSS_T546_Void_Items() {
		LoggerHelper.info("Starting RTSS-T546 Void Items");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.selectCoke();
		page.clickRemoveItemButton();
		page.confirmAndSubmitOrder(true);

		page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		page.navigateToOrderTaking();
	}

//		@Test(groups = { "sanity" })
//	public void RTSS_T543_Multi_Order() {
//		LoggerHelper.info("Starting RTSS-T543 Multi-Order");
//		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
//		page.launchURL("OT");
//		page.selectLane("Lane 1");
//		page.selectBigMac();
//		page.selectCoke();
//		page.confirmAndSubmitOrder(true);
//
//		page.selectLane("Lane 1");
//		page.selectMultiOrder();
//		page.selectCoke();
//		page.confirmAndSubmitOrder(false);

	// TODO need a different way to clean up multi-test
//		page.navigateToOrderRecall();
//		page.selectContinueToPaymentDT();
//		page.payWithExactCash();
//		page.navigateToOrderTaking();
//	}
}