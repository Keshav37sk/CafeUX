package sesame_tests;

import java.util.Properties;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class DTSmoke {
	Properties prop;
	PlaywrightManager playwrightManager;
	String market = "US";

	@BeforeSuite(groups = { "smoke" })
	@Parameters({ "market" })
	public void setupEnv(@Optional("US") String market) {
		try {
			LoggerHelper.info("Setting up environment for market"+market);
			this.market = market;
			prop = PropertiesFactory.loadProperties(market);
			playwrightManager = PlaywrightManager.getInstance();
			playwrightManager.startPlaywrightSession(market);  // Pass market parameter
			LoggerHelper.createReport("DT Smoke Automation", "DT-Smoke-Auto");
            POSActionsBase page = POSActionsFactory.getInstance(prop, market);
            page.closeCashDrawer("fc");
            page.closeCashDrawer("cs");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@AfterMethod(groups = { "smoke" })
	public void cleanTest() {
		LoggerHelper.info("Cleaning up tests");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.cleanUp("OT");
	}

	@AfterSuite(groups = { "smoke" })
	public void finishSuite() {
		LoggerHelper.generateReport();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100222_GATRT_15333_DT_PlaceOrderWithOTCS() {
		LoggerHelper.setTestName("CTR-T100222 GATRT-15333 DT - Place Order with OT/CS");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100442_GATRT_15357_Modify_After_Total() {
		LoggerHelper.setTestName("CTR-T100442 GATRT-15357 DT - Modify/change order After Total");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(true);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectModifyOrderDTOnOrderRecall();
		page.selectQuarterPounderWithCheese();
		page.voidItem("Quarter Pounder with Cheese");
		page.continueToPaymentAndConfirm(false);
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100508_GATRT_15369_Ordering_RMHC_RoundUP_DT() {
		LoggerHelper.setTestName("CTR-T100508 GATRT-15369 Ordering and RMHC RoundUP");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(true);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100445_GATRT_15358_Make_Change_Meal_Selection() {
		LoggerHelper.setTestName("CTR-T100445 GATRT-15358 DT - Make/Change Meal");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.makeMeal();
		page.confirmAndSubmitOrder(true);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

//	@Test(timeOut = 300000, groups = { "smoke" })
//	public void RTSS_T491_Smart_Grill_Remove_Items() {
//		LoggerHelper.setTestName("RTSS-T491");
//		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
//		page.launchURL("OT");
//		page.selectLane("Lane 1");
//		page.selectBigMac();
//		page.selectSelectCustomizedItems();
//		page.confirmAndSubmitOrder(true);
//      page.launchURL("CS");
//		//page.navigateToOrderRecall();
//		page.selectContinueToPaymentDT();
//		page.payWithExactCash();
//		// // page.navigateToOrderTakingDT();
//	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100272_GATRT_15345_Void_Items() {
		LoggerHelper.setTestName("CTR-T100272 GATRT-15345 DT - Voiding");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.selectCoke();
		page.clickRemoveItemButton();
		page.confirmAndSubmitOrder(true);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100269_GATRT_15344_Multi_Order() {
		LoggerHelper.setTestName("CTR-T100269 GATRT-15344 DT - Multi Order");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
		page.selectLane("Lane 1");
		page.selectMultiOrder();
		page.selectQuarterPounderWithCheese();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.checkOrderIncludeSlashMultiOrder();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100475_GATRT_15364_NoTax_OrderAction() {
		LoggerHelper.setTestName("CTR-T100475 GATRT-15364 NoTax OrderAction");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.clickOnNoTax();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100280_GATRT_15348_Recall_On_DT_Order_From_Register_Recall() {
		LoggerHelper.setTestName("CTR-T100280 GATRT-15348 DT - Recall on DT Order from Register 13 (Image Recall/Recall)");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100487_GATRT_15366_DT_Tendering_Options_Validation_Cash() {
		LoggerHelper.setTestName("CTR-T100487 GATRT-15366 DT-Tendering Options Validation: Cash");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectDaypart("Lunch");
		page.selectCategory("Sandwiches");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100471_GATRT_15363_McCafe_With_Without_Customization() {
		LoggerHelper.setTestName("CTR-T100471 GATRT-15363 McCafe With Without Customization");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectPremiumRoastCoffee();
		page.selectCustomization("Item", "Add", "ADD", "Cream", "Sugar");
		page.selectDecafCafe();
		page.confirmAndSubmitOrder(true);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100490_GATRT_15368_RemoveItem_Atleast1Item_Message_Validation_DT() {
		LoggerHelper.setTestName("CTR-T100490 GATRT-15368 Remove Item and Atleast 1 Item Message Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.clickRemoveItemAndValidateMessage();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();

	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100489_GATRT_15367_DT_Tendering_Options_Validation_HALO_HILO() {
		LoggerHelper.setTestName("CTR-T100489 GATRT-15367 DT-Tendering Options Validation HALO/HILO");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectDaypart("Lunch");
		page.selectCategory("Sandwiches");
		page.productQuantity("55");
		page.selectBigMac();
		page.callManagerAuthentication("authenticationHALOHILO");
		page.callManagerAuthentication("authenticationHALOHILO");
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.selectExactCash();
		page.callManagerAuthentication("basicAuthentication");
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100483_GATRT_15469_Coupon_Validation_DT() {
		LoggerHelper.setTestName("CTR-T100483 GATRT-15469 Coupon Validation - DT");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.addCoupon("Coupon A");
		page.cashierButton();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100449_GATRT_15360_Promo_Item_Validation_DT() {
		LoggerHelper.setTestName("CTR-T100449 GATRT-15360 Promo Item Validation - DT");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.selectQuarterPounderWithCheese();
		page.clickOrderHeaderMenuButton();
		page.clickPromoItemsButton();
		page.selectFirstPromoItemList();
		page.validatePromoPriceTag();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100450_GATRT_15361_DT_Percent_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100450 GATRT-15361 DT -Percent Discount Validation");
		// First order with 10% discount
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.addAmountOrPercentDiscount("Percent_10");
		page.cashierButton();
		page.payWithExactCash();
        page.launchURL("OT");
		// page.navigateToOrderTakingDT();

		// Second order with custom percent discount
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.addAmountOrPercentDiscount("Percent_Custom", "50");
		page.cashierButton();
		page.payWithExactCash();
//		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100484_GATRT_15365_DT_Amount_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100484 GATRT-15365 DT -Amount Discount Validation");
		// First order with 10% discount
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.addAmountOrPercentDiscount("Percent_10");
		page.cashierButton();
		page.payWithExactCash();
        page.launchURL("OT");
		// page.navigateToOrderTakingDT();

		// Second order with custom percent discount
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.addAmountOrPercentDiscount("Percent_Custom", "50");
		page.cashierButton();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100468_GATRT_15362_DT_Order_Lunch_Or_Dinner_Items_With_And_Without_Customizations() {
		LoggerHelper.setTestName("CTR-T100468 GATRT-15362 DT - Order lunch/dinner items with and without customizations");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce", "Pickle");
		page.selectQuarterPounderWithCheese();
		page.confirmAndSubmitOrder(true);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100439_GATRT_15356_Breakfast_Items_With_Without_Customization() {
		LoggerHelper.setTestName("CTR-T100439 GATRT-15356 Breakfast Items With Without Customization");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectDaypart("Breakfast");
		page.selectCategory("Sandwiches");
		page.selectEggMcMuffin();
		page.selectCustomization("Item", "Add", "EXTRA", "American Cheese", "Butter");
		page.selectCategory("Sandwiches");
		page.selectSausageMcMuffin();
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.selectContinueToPaymentDT();
		page.payWithExactCash();
		//page.clickBackArrowButton();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = {"smoke"}, priority = 1000)
	public void CTR_T100252_GATRT_15475_DT_Mobile_Orders() {
		LoggerHelper.setTestName("CTR-T100252 GATRT-15475 DT - Drive Thru Mobile Orders");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.injectMobileOrder("storeOrder","ProdInfo.xml");
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
		page.submitMobileOrderAndValidate();
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.finalizeMobileOrderPaymentDT();
		// page.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T85115_DT_Validate_Hilo_Halo_With_InvalidValid_managerAuthentication() {
		LoggerHelper.setTestName("CTR-T85115 DT Validate Hilo/Halo With Invalid & Valid Manager Authentication");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectDaypart("Lunch");
		page.productQuantity("16");
		page.selectCategory("Drinks");
		page.selectCoke();
		page.clickNumpadBackButton();
		page.selectLane("Lane 1");
		page.productQuantity("16");
		page.selectCategory("Drinks");
		page.selectCoke();
		page.handleHiloHalo();
		page.confirmAndSubmitOrder(false);
		page.selectLane("Lane 1");
		page.selectDaypart("Lunch");
		page.productQuantity("5");
		page.selectCategory("Chicken");
		page.selectChickenMcNuggets();
		page.clickNumpadBackButton();
		page.selectDaypart("Lunch");
		page.selectLane("Lane 1");
		page.productQuantity("5");
		page.selectCategory("Chicken");
		page.selectChickenMcNuggets();
		page.handleHiloHalo();
		page.selectProduct("Ketchup Packet", "Other", "Lunch", "30");
		page.confirmAndSubmitOrder(false);
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		cleanTest();
	}

	@Test(timeOut = 300000, groups = {"smoke"}, priority = 999)
	public void GATRT_16029_DT_Mobile_Orders_LinkedPayment() {
		LoggerHelper.setTestName("GATRT-16029 [SES-26823][AC2,AC#3 ][DT Linked Payment] Validate end to end order flow for Linked payment");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.injectMobileOrder("storeOrder","LinkedPaymentProdInfo.xml");
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.enterMobileCodeAndSubmitOrder("M Coke", false);
		page.submitMobileOrderAndValidate();
        page.launchURL("CS");
		//page.navigateToOrderRecall();
		page.finalizeMobileOrderPaymentDT();
		// page.navigateToOrderTakingDT();
	}
}

