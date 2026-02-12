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

    @BeforeSuite(groups = {"sanity"})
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
		page.cleanUp("FC");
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
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "sanity" })
	public void  CTR_T100224_Modify_After_Total_FC() {
		LoggerHelper.setTestName("CTR-T100224 Modify After Total");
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
		page.selectContinueToPaymentFC(false);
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
		page.selectContinueToPaymentFC(false);
		page.clickOnNoTax();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

    @Test(groups = {"sanity"})
    public void CTR_T100223_Order_For_Breakfast_With_And_Without_Customization_FC() {
        LoggerHelper.setTestName("CTR-T100223,GATRT-15334, FC - Order for Breakfast Items with and without customizations");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBreakfastMenu();
        page.selectEggMcMuffin();
        page.clickAddAndSelectButter();
        page.selectSausageMcMuffinWithEgg();
        page.eatInOrder("10");
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

	@Test(groups = { "sanity" })
	public void CTR_T100226_Make_Change_Meal() {
		LoggerHelper.setTestName("CTR-T100226 Make Change Meal Selection");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
		page.makeMeal();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "sanity" })
	public void CTR_T100263_RMHC_Donation() {
		LoggerHelper.setTestName("Starting CTR-T100263 RMHC Donation");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectTakeout();
		page.selectBigMac();
		page.selectContinueToPaymentFC(true);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test
	public void CTR_T100221_Eat_In_With_Table_Service_FC() {
		LoggerHelper.setTestName("CTR-T100221 FC - Eat in with Table service");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.eatInOrder("10");
		page.payWithCashAmount();
		page.extractSalesPanelData();
	}

	@Test
	public void CTR_T100436_Eat_In_Order_Without_Table_Service_FC() {
		LoggerHelper.setTestName("CTR-T100221 FC - Eat in Order without Table service");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.eatInWithoutTableService();
		page.payWithCashAmount();
		page.extractSalesPanelData();
	}

    @Test(groups = { "sanity" })
    public void CTR_T100287_FC_Tendering_Options_Validation_Cash() {
        LoggerHelper.setTestName("CTR-T100287 FC-Tendering Options Validation: Cash");
        LoggerHelper.info("Starting CTR_T100287 FC-Tendering Options Validation: Cash");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectCategory("Sandwiches");
        page.selectBigMac();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.clickBackArrowButton();
        page.selectDaypart("Lunch");
        page.selectCategory("Sandwiches");
        page.selectBigMac();
        page.eatInOrder("5");
        page.payWithDollarCash("10");
        page.clickBackArrowButton();
    }

	@Test(groups = { "sanity" })
	public void  CTR_T100277_CrewMeal_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100277 Crew Meal Order Action");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.clickOnCrewMeal();
	}

	@Test(groups = { "sanity" })
	public void  CTR_T100228_ManagerMeal_OrderAction() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100228 Manager Meal Order Action");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.clickOnManagerMeal();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "sanity" })
	public void CTR_T100267_McCafe_With_Without_Customization() {
		LoggerHelper.setTestName("CTR-T100471 McCafe With Without Customization");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectPremiumRoastCoffee();
		page.selectCustomization("Add", "ADD","Cream","Sugar");
		page.selectDecafCafe();
		page.eatInOrder("05");
		page.payWithCashAmount();
	}

    @Test(groups = { "sanity" })
    public void CTR_T100291_RemoveItem_Atleast1Item_Message_Validation_FC() {
        LoggerHelper.setTestName("Starting CTR-T100291 Remove Item and Atleast 1 Item Message Validation");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectTakeout();
        page.selectBigMac();
        page.clickRemoveItemAndValidateMessage();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(groups = { "sanity" })
    public void CTR_T100290_FC_Tendering_Options_Validation_HALO_HILO() {
        LoggerHelper.setTestName("CTR-T100290 FC-Tendering Options Validation HALO/HILO");
        LoggerHelper.info("Starting CTR_T100290 FC-Tendering Options Validation HALO/HILO");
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
        page.clickBackArrowButton();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100231_Promo_Item_Validation_FC() {
        LoggerHelper.setTestName("CTR_T100231,GATRT-15338,Promo_Item_Validation_FC");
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

    @Test(groups = { "sanity" })
    public void CTR_T100284_Coupon_Validation_FC() {
        LoggerHelper.setTestName("Starting CTR-T100284 Coupon Validation - FC");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectTakeout();
        page.selectBigMac();
        page.selectContinueToPaymentFC(false);
        page.addCoupon("Coupon A");;
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

	@Test(groups = { "sanity" })
	public void CTR_T100285_FC_Amount_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100285 FC-Amount Discount Validation");
		LoggerHelper.info("Starting CTR-T100285 FC-Amount Discount Validation");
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
		page.clickBackArrowButton();
		//Custom amount discount
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Cash_Custom","50");
		page.cashierButton();
		page.payWithExactCash();
		page.clickBackArrowButton();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "sanity" })
	public void CTR_T100232_FC_Percent_Discount_Validation() {
		LoggerHelper.setTestName("CTR_T100232 FC Percent Discount Validation");
		LoggerHelper.info("Starting CTR_T100232 FC Percent Discount Validation");
		// First order with 10% discount
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Percent_10");
		page.cashierButton();
		page.payWithExactCash();
		page.clickBackArrowButton();
		// Second order with custom percent discount
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Percent_Custom","50");
		page.cashierButton();
		page.payWithExactCash();
		page.clickBackArrowButton();
		page.navigateToOrderTakingFC();
	}

	@Test
	public void CTR_T100266_FC_Order_Lunch_Or_Dinner_Items_With_And_Without_Customizations() {
		LoggerHelper.setTestName("CTR-T100266 FC - Order lunch/dinner items with and without customizations");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectCustomization("Add", "EXTRA","Mac Sauce","Pickle");
		page.selectQuarterPounderWithCheese();
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithCashAmount("1246");
		page.extractSalesPanelData();
	}

	@Test(groups = {"sanity"})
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
