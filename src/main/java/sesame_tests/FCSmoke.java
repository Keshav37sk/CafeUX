package sesame_tests;

import java.util.Properties;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import mcd.mobile.config.ExecutionParameters;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class FCSmoke {
	Properties prop;
	PlaywrightManager playwrightManager;
	String market = "US";

	@BeforeSuite(groups = { "smoke" })
	public void setupEnv() {
		try {
			prop = PropertiesFactory.loadProperties(market);
			playwrightManager = PlaywrightManager.getInstance();
			playwrightManager.startPlaywrightSession(market);  // Pass market parameter
			LoggerHelper.createReport("FC Smoke Automation", "FC-Smoke-Auto");
			ExecutionParameters.aiLocatorHandling = false;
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
        page.cleanUp("FC");
    }

    @AfterSuite(groups = { "smoke" })
    public void finishSuite() {
        LoggerHelper.generateReport();
    }

    @Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100431_GATRT_15354_TakeoutOrder() {
		LoggerHelper.setTestName("CTR-T100431 GATRT-15354 FC - Take out Order");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
        page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100224_GATRT_15335_Modify_After_Total_FC() {
		LoggerHelper.setTestName("CTR-T100224 GATRT-15335 FC - Modify/change order After Total");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMacMeal();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.clickOrderHeaderMenuButton();
		page.clickEditOrderButton();
		page.selectBigMacMeal();
		page.selectQuarterPounderWithCheese();
		page.makeMeal();
		page.selectFirstItemFromOrderList();
		page.clickRemoveMealButton();
		page.callManagerAuthentication("authenticationHALOHILO");
        page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100448_GATRT_15359_Void_Item() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100448 GATRT-15359 FC - Void item");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectQuarterPounderWithCheese();
		page.selectProductFromOrderItemList("Big Mac");
		page.voidItem("Big Mac");
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100278_GATRT_15347_NoTax_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100278 GATRT-15347 No Tax OrderAction");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.clickOnNoTax();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100223_GATRT_15334_Order_For_Breakfast_With_And_Without_Customization_FC() {
		LoggerHelper.setTestName("CTR-T100223_GATRT-15334_FC - Order for Breakfast Items with and without customizations");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBreakfastMenu();
		page.selectEggMcMuffin();
		page.clickAddAndSelectButter();
		page.selectSausageMcMuffin();
		page.eatInOrder("10");
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100226_GATRT_15336_Make_Change_Meal() {
		LoggerHelper.setTestName("CTR-T100226 GATRT-15336 FC - Make/Change Meal");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
		page.makeMeal();
        page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100263_GATRT_15341_RMHC_Donation() {
		LoggerHelper.setTestName("CTR-T100263 GATRT-15341 FC - RMHC donation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
        page.selectContinueToPaymentFC(true);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100221_GATRT_15332_Eat_In_With_Table_Service_FC() {
		LoggerHelper.setTestName("CTR-T100221 GATRT-15332 FC - Eat in with Table service");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.eatInOrder("10");
		page.payWithCashAmount();
		//page.extractSalesPanelData();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100436_GATRT_15355_Eat_In_Order_Without_Table_Service_FC() {
		LoggerHelper.setTestName("CTR-T100436 GATRT-15355 FC - Eat in Order without Table service");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.eatInWithoutTableService();
		page.payWithCashAmount();
		//page.extractSalesPanelData();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100287_GATRT_15351_FC_Tendering_Options_Validation_Cash() {
		LoggerHelper.setTestName("CTR-T100287 GATRT-15351 FC-Tendering Options Validation: Cash");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectDaypart("Lunch");
		page.selectCategory("Sandwiches");
		page.selectBigMac();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
		page.selectDaypart("Lunch");
		page.selectCategory("Sandwiches");
		page.selectBigMac();
		page.eatInOrder("5");
		page.payWithDollarCash("10");
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100277_GATRT_15346_CrewMeal_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100277 GATRT-15346 FC - Crew Meal");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.clickOnCrewMeal();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100228_GATRT_15337_ManagerMeal_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100228 GATRT-15337 FC - Performing Manager Meal Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.clickOnManagerMeal();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100267_GATRT_15343_McCafe_With_Without_Customization() {
		LoggerHelper.setTestName("CTR-T100267 GATRT-15343 FC - Order McCafe items with and without customizations");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectPremiumRoastCoffee();
		page.selectCustomization("Item","Add", "ADD", "Cream", "Sugar");
		page.selectDecafCafe();
		page.eatInOrder("05");
		page.payWithCashAmount();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100291_GATRT_15353_RemoveItem_Atleast1Item_Message_Validation_FC() {
		LoggerHelper.setTestName("CTR-T100291 GATRT-15353 FC - Messages on the pop up windows on POS should be aligned in the center.");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
		page.clickRemoveItemAndValidateMessage();
        page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100290_GATRT_15352_FC_Tendering_Options_Validation_HALO_HILO() {
		LoggerHelper.setTestName("CTR-T100290 GATRT-15352 FC-Tendering Options Validation HALO/HILO");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectDaypart("Lunch");
		page.selectCategory("Sandwiches");
		page.productQuantity("55");
		page.selectBigMac();
		page.callManagerAuthentication("authenticationHALOHILO");
		page.callManagerAuthentication("authenticationHALOHILO");
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.selectExactCash();
		page.callManagerAuthentication("basicAuthentication");
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100231_GATRT_15338_Promo_Item_Validation_FC() {
		LoggerHelper.setTestName("CTR_T100231 GATRT-15338 FC - Promo Item Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectQuarterPounderWithCheese();
		page.clickOrderHeaderMenuButton();
		page.clickPromoItemsButton();
		page.selectFirstPromoItemList();
		page.validatePromoPriceTag();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100284_GATRT_15468_Coupon_Validation_FC() {
		LoggerHelper.setTestName("CTR-T100284 GATRT-15468 Coupon Validation - FC");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
        page.selectContinueToPaymentFC(false);
		page.addCoupon("Coupon A");
		page.cashierButton();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100285_FC_Amount_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100285 FC-Amount Discount Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectDaypart("Lunch");
		page.selectCategory("Sandwiches");
		page.selectBigMac();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Fixed_1");
		page.cashierButton();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
		// Custom amount discount
		page.selectBigMac();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Cash_Custom", "50");
		page.cashierButton();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100232_GATRT_15339_FC_Percent_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100232 GATRT-15339 FC - % Discount Validation");
		// First order with 10% discount
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Percent_10");
		page.cashierButton();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
		// Second order with custom percent discount
		page.selectBigMac();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Percent_Custom", "50");
		page.cashierButton();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100266_GATRT_15342_FC_Order_Lunch_Or_Dinner_Items_With_And_Without_Customizations() {
		LoggerHelper.setTestName("CTR-T100266 GATRT-15342 FC - Order lunch/dinner items with and without customizations");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce", "Pickle");
		page.selectQuarterPounderWithCheese();
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.payWithCashAmount("1246");
		//page.extractSalesPanelData();
	}

	@Test(timeOut = 300000, groups = { "smoke" }, priority = -1)
	public void CTR_T100235_GATRT_15474_FC_ORB_Monitor_Display_bumping() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100235 GATRT-15474 FC - ORB Monitor Display/bumping");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
		page.selectTakeout();
        page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
		page.kvsValidateGeneralInformation("FC", "MFY1", "Paid");
		page.serveOrder("kvs");
		page.kvsValidateGeneralInformation("FC", "FCX", "Paid");
		page.serveOrder("fcx");
		page.validateMainORB("ORB", "nowserving");
		page.launchURL("FC");
		page.navigateToOrderTakingFC();
	}

    //Product Outage Test Case ,Product Code 383 , McCrispy Meal
	@Test(timeOut = 300000, groups = { "smoke" })
	public void CTR_T100233_GATRT_15340_FC_Product_Outage_Validation() {
		LoggerHelper.setTestName("CTR T100233 GATRT-15340 FC Product Outage Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.validateProductOutage();
	}
}