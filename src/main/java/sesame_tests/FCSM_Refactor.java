package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class FCSM_Refactor extends BaseTest {

	String market = "US-PostMVP";
	@Override
    protected String getReportName() {
        return "FC Smoke Automation - Refactored";
    }

    @Override
    protected String getReportFileName() {
        return "FC Smoke-Auto-Refactored";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";  // Change to "FC" if your tests primarily use Front Counter
    }

    @Test(groups = {"smoke"})
    public void CTR_T100431_GATRT_15354_TakeoutOrder() {
        LoggerHelper.setTestName("CTR-T100431 GATRT-15354 FC - Take out Order");
        launch.launchURL("FC");
        payment.selectTakeout();
        order.selectProduct("Big Mac");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

	@Test(groups = { "smoke" })
	public void CTR_T100224_GATRT_15335_Modify_After_Total_FC() {
		LoggerHelper.setTestName("CTR-T100224 GATRT-15335 FC - Modify/change order After Total");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        launch.launchURL("FC");
        order.selectProduct("Big Mac");
        order.clickMakeAMeal();
        order.selectValidDrinkForMeal("Coke");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        order.selectProduct("Big Mac");
        order.clickMakeAMeal();
        order.selectValidDrinkForMeal("Coke");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "Lunch", "1");
        order.clickMakeAMeal();
        order.selectValidDrinkForMeal("Coke");
        order.selectFirstItemFromOrderList();
        order.clickRemoveMealButton();
        authentication.callManagerAuthentication("authenticationHALOHILO");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100448_GATRT_15359_Void_Item() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100448 GATRT-15359 FC - Void item");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        launch.launchURL("FC");
        order.selectProduct("Big Mac");
        order.selectProduct("Quarter Pounder with Cheese");
		order.selectProductFromOrderItemList("Big Mac");
        voidItem.voidItem("Big Mac");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100278_GATRT_15347_NoTax_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100278 GATRT-15347 No Tax OrderAction");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.clickOnNoTax();
        payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100223_GATRT_15334_Order_For_Breakfast_With_And_Without_Customization_FC() {
		LoggerHelper.setTestName("CTR-T100223_GATRT-15334_FC - Order for Breakfast Items with and without customizations");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectDaypart("Breakfast");
        order.selectProduct("Egg McMuffin", "Sandwiches");
		order.clickAddAndSelectButter();
        order.selectProduct("Sausage McMuffin with Egg", "Sandwiches");
		payment.eatInOrder("10");
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100226_GATRT_15336_Make_Change_Meal() {
		LoggerHelper.setTestName("CTR-T100226 GATRT-15336 FC - Make/Change Meal");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
		payment.selectTakeout();
        order.selectProduct("Big Mac");
        order.clickMakeAMeal();
        order.selectValidDrinkForMeal("Coke");
        payment.selectContinueToPaymentFC(false);
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100263_GATRT_15341_RMHC_Donation() {
		LoggerHelper.setTestName("CTR-T100263 GATRT-15341 FC - RMHC donation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
		payment.selectTakeout();
        order.selectProduct("Big Mac");
        payment.selectContinueToPaymentFC(true);
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100221_GATRT_15332_Eat_In_With_Table_Service_FC() {
		LoggerHelper.setTestName("CTR-T100221 GATRT-15332 FC - Eat in with Table service");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac");
		payment.eatInOrder("10");
		payment.payWithCashAmount();
		//page.extractSalesPanelData();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100436_GATRT_15355_Eat_In_Order_Without_Table_Service_FC() {
		LoggerHelper.setTestName("CTR-T100436 GATRT-15355 FC - Eat in Order without Table service");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac");
		payment.eatInWithoutTableService();
		payment.payWithCashAmount();
		//page.extractSalesPanelData();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100287_GATRT_15351_FC_Tendering_Options_Validation_Cash() {
		LoggerHelper.setTestName("CTR-T100287 GATRT-15351 FC-Tendering Options Validation: Cash");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
        order.selectProduct("Big Mac", "Sandwiches");
		payment.eatInOrder("5");
		payment.payWithDollarCash("10");
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100277_GATRT_15346_CrewMeal_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100277 GATRT-15346 FC - Crew Meal");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.clickOnCrewMeal();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100228_GATRT_15337_ManagerMeal_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100228 GATRT-15337 FC - Performing Manager Meal Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.clickOnManagerMeal();
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100267_GATRT_15343_McCafe_With_Without_Customization() {
		LoggerHelper.setTestName("CTR-T100267 GATRT-15343 FC - Order McCafe items with and without customizations");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Premium Roast Coffee", "McCafé");
		customization.selectCustomization("Item","Add", "ADD", "Cream", "Sugar");
        order.selectProduct("Decaf Coffee", "McCafé");
		payment.eatInOrder("05");
		payment.payWithCashAmount();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100291_GATRT_15353_RemoveItem_Atleast1Item_Message_Validation_FC() {
		LoggerHelper.setTestName("CTR-T100291 GATRT-15353 FC - Messages on the pop up windows on POS should be aligned in the center.");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
		payment.selectTakeout();
        order.selectProduct("Big Mac", "Sandwiches");
		order.clickRemoveItemAndValidateMessage();
        payment.selectContinueToPaymentFC(false);
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100290_GATRT_15352_FC_Tendering_Options_Validation_HALO_HILO() {
		LoggerHelper.setTestName("CTR-T100290 GATRT-15352 FC-Tendering Options Validation HALO/HILO");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
		order.selectDaypart("Lunch");
		order.selectCategory("Sandwiches");
		order.productQuantity("55");
        order.selectBigMac();
		authentication.callManagerAuthentication("authenticationHALOHILO");
		authentication.callManagerAuthentication("authenticationHALOHILO");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
		authentication.callManagerAuthentication("basicAuthentication");
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100231_GATRT_15338_Promo_Item_Validation_FC() {
		LoggerHelper.setTestName("CTR_T100231 GATRT-15338 FC - Promo Item Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Quarter Pounder with Cheese");
		screen.clickOrderHeaderMenuButton();
		promoItem.clickPromoItemsButton();
		promoItem.selectFirstPromoItemList();
		promoItem.validatePromoPriceTag();
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100284_GATRT_15468_Coupon_Validation_FC() {
		LoggerHelper.setTestName("CTR-T100284 GATRT-15468 Coupon Validation - FC");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
		payment.selectTakeout();
        order.selectProduct("Big Mac", "Sandwiches");
        payment.selectContinueToPaymentFC(false);
		payment.addCoupon("Coupon A");
		payment.cashierButton();
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100285_FC_Amount_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100285 FC-Amount Discount Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.addAmountOrPercentDiscount("Fixed_1");
		payment.cashierButton();
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
		// Custom amount discount
        order.selectProduct("Big Mac");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.addAmountOrPercentDiscount("Cash_Custom", "50");
		payment.cashierButton();
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100232_GATRT_15339_FC_Percent_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100232 GATRT-15339 FC - % Discount Validation");
		// First order with 10% discount
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.addAmountOrPercentDiscount("Percent_10");
		payment.cashierButton();
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
		// Second order with custom percent discount
        order.selectProduct("Big Mac");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.addAmountOrPercentDiscount("Percent_Custom", "50");
		payment.cashierButton();
		payment.payWithExactCash();
		navigate.navigateToOrderTakingFC();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100266_GATRT_15342_FC_Order_Lunch_Or_Dinner_Items_With_And_Without_Customizations() {
		LoggerHelper.setTestName("CTR-T100266 GATRT-15342 FC - Order lunch/dinner items with and without customizations");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
        order.selectProduct("Big Mac");
		customization.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce", "Pickle");
        order.selectProduct("Quarter Pounder with Cheese");
		payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
		payment.payWithCashAmount("1246");
		//page.extractSalesPanelData();
	}

    //Need to Check and fix KVS realted tc hence commenting the testcase for now
//	@Test(groups = { "smoke" }, priority = -1)
//	public void CTR_T100235_GATRT_15474_FC_ORB_Monitor_Display_bumping() throws InterruptedException {
//		LoggerHelper.setTestName("CTR-T100235 GATRT-15474 FC - ORB Monitor Display/bumping");
//		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
//		launch.launchURL("FC");
//		order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
//		payment.selectTakeout();
//        payment.selectContinueToPaymentFC(false);
//		payment.payWithExactCash();
//		navigate.navigateToOrderTakingFC();
//		kvs.kvsValidateGeneralInformation("FC", "MFY1", "Paid");
//		kvs.serveOrder("kvs");
//		kvs.kvsValidateGeneralInformation("FC", "FCX", "Paid");
//		kvs.serveOrder("fcx");
//		kvs.validateMainORB("ORB", "nowserving");
//		launch.launchURL("FC");
//		navigate.navigateToOrderTakingFC();
//	}

    //Product Outage Test Case ,Product Code 383 , McCrispy Meal
	@Test(groups = { "smoke" })
	public void CTR_T100233_GATRT_15340_FC_Product_Outage_Validation() {
		LoggerHelper.setTestName("CTR T100233 GATRT-15340 FC Product Outage Validation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("FC");
		order.validateProductOutage();
	}
}
