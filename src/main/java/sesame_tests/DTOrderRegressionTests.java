package sesame_tests;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class DTOrderRegressionTests {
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
            LoggerHelper.createReport("DT Automation", "DT-Auto");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterMethod(groups = {"sanity"})
    public void cleanTest() {
        LoggerHelper.info("Cleaning up tests");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.cleanUp("OT");
    }

    @AfterSuite(groups = {"sanity"})
    public void finishSuite() {
        LoggerHelper.generateReport();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100222_DT_PlaceOrderWithOTCS() {
        LoggerHelper.setTestName("CTR-T100222 DT-PlaceOrderWithOTCS");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);

        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100442_Modify_After_Total() {
        LoggerHelper.setTestName("CTR-T100442 Modify-After-Total");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(true);

        page.navigateToOrderRecall();
        page.selectModifyOrderDT();
        page.selectQuarterPounderWithCheese();
        page.voidItem("Quarter Pounder with Cheese");
        page.continueToPayementAndConfirm(false);
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100508_Ordering_RMHC_RoundUP_DT() {
        LoggerHelper.setTestName("CTR-T100508 Ordering and RMHC RoundUP");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(true);

        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100445_Make_Change_Meal_Selection() {
        LoggerHelper.setTestName("CTR-T100445 Make Change Meal Selection");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.makeMeal();
        page.confirmAndSubmitOrder(true);

        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void RTSS_T491_Smart_Grill_Remove_Items() {
        LoggerHelper.setTestName("RTSS-T491");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.selectSelectCustomizedItems();
        page.confirmAndSubmitOrder(true);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100272_Void_Items() {
        LoggerHelper.setTestName("CTR-T100272 Void Items");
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
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100269_Multi_Order() {
        LoggerHelper.setTestName("CTR-T100269 Multi Order");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);
        page.selectLane("Lane 1");
        page.selectMultiOrder();
        page.selectQuarterPounderWithCheese();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.checkOrderIncludeSlashMultiOrder();
        page.navigateToOrderTakingDT();
    }


    @Test(groups = {"sanity"})
    public void CTR_T100475_NoTax_OrderAction() {
        LoggerHelper.setTestName("CTR-T100475 NoTax OrderAction");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.clickOnNoTax();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test
    public void CTR_T100280_Recall_On_DT_Order_From_Register__Recall() {
        LoggerHelper.setTestName("CTR-T100280 DT - Recall on DT Order from Register 13 (Image Recall/Recall)");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100487_DT_Tendering_Options_Validation_Cash() {
        LoggerHelper.setTestName("CTR-T100487 DT-Tendering Options Validation: Cash");
        LoggerHelper.info("Starting CTR_T100487 DT-Tendering Options Validation: Cash");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectDaypart("Lunch");
        page.selectCategory("Sandwiches");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);

        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100471_McCafe_With_Without_Customization() {
        LoggerHelper.setTestName("CTR-T100471 McCafe With Without Customization");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectPremiumRoastCoffee();
        page.selectCustomization("Add", "ADD", "Cream", "Sugar");
        page.selectDecafCafe();
        page.confirmAndSubmitOrder(true);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100490_RemoveItem_Atleast1Item_Message_Validation_DT() {
        LoggerHelper.setTestName("Starting CTR-T100291 Remove Item and Atleast 1 Item Message Validation");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.clickRemoveItemAndValidateMessage();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();

    }

    @Test(groups = {"sanity"})
    public void CTR_T100489_DT_Tendering_Options_Validation_HALO_HILO() {
        LoggerHelper.setTestName("CTR-T100489 DT-Tendering Options Validation HALO/HIL");
        LoggerHelper.info("Starting CTR_T100489 DT-Tendering Options Validation HALO/HILO");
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
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.selectExactCash();
        page.callManagerAuthentication("basicAuthentication");
        page.navigateToOrderTakingDT();
    }

    @Test(groups = { "sanity" })
    public void CTR_T100483_Coupon_Validation_DT() {
        LoggerHelper.setTestName("Starting CTR-T100483 Coupon Validation - DT");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.addCoupon("Coupon A");;
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = { "sanity" })
    public void CTR_T100449_Promo_Item_Validation_DT() {
        LoggerHelper.setTestName("Starting CTR-T100449,GATRT- 15360 Promo Item Validation - DT");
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
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100450_DT_Percent_Discount_Validation() {
        LoggerHelper.setTestName("CTR-T100450 DT -Percent Discount Validation");
        LoggerHelper.info("Starting CTR_T100450 DT -Percent Discount Validation");
        // First order with 10% discount
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.addAmountOrPercentDiscount("Percent_10");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();

        // Second order with custom percent discount
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.addAmountOrPercentDiscount("Percent_Custom","50");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100484_DT_Amount_Discount_Validation() {
        LoggerHelper.setTestName("CTR-T100484 DT -Amount Discount Validation");
        LoggerHelper.info("Starting CTR_T100484 DT -Amount Discount Validation");
        // First order with 10% discount
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.addAmountOrPercentDiscount("Percent_10");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();

        // Second order with custom percent discount
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.addAmountOrPercentDiscount("Percent_Custom","50");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test
    public void CTR_T100468_DT_Order_Lunch_Or_Dinner_Items_With_And_Without_Customizations() {
        LoggerHelper.setTestName("CTR-T100468 DT - Order lunch/dinner items with and without customizations");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectBigMac();
        page.selectCustomization("Add", "EXTRA","Mac Sauce","Pickle");
        page.selectQuarterPounderWithCheese();
        page.confirmAndSubmitOrder(true);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100439_Breakfast_Items_With_Without_Customization() {
        LoggerHelper.setTestName("CTR-T100439 Breakfast Items With Without Customization");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.selectDaypart("Breakfast");
        page.selectCategory("Sandwiches");
        page.selectEggMcMuffin();
        page.selectCustomization("Add", "EXTRA", "American Cheese", "Butter");
        page.selectCategory("Sandwiches");
        page.selectSausageMcMuffin();
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();
        page.clickBackArrowButton();
        page.navigateToOrderTakingDT();
    }

    @Test(groups = { "sanity" })
    public void CTR_T100252_DT_Mobile_Orders() throws IOException, InterruptedException {
        LoggerHelper.setTestName("Starting CTR-T100252 DT Mobile Orders");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.injectMobileOrder("storeOrder");
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.enterMobileCodeAndSubmitOrder();
        page.submitMobileOrderAndValidate();
        page.navigateToOrderRecall();
        page.finalizeMobileOrderPaymentDT();
        page.navigateToOrderTakingDT();

    }

    @Test(groups = {"sanity"})
    public void CTR_T85116_DT_Validate_Promo_Information_and_prices_in_Sale_Panel() {
        LoggerHelper.setTestName("CTR-T85116 DT - Validate Promo 2 Big Mac for $5");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("OT");
        page.selectLane("Lane 1");
        page.productQuantity("2");
        page.selectBigMac();
        page.promotionPriceSalesPanel();
        page.confirmAndSubmitOrder(false);
        page.submitOrderPopupMsg();
        page.navigateToOrderRecall();
        page.selectContinueToPaymentDT();
        page.payWithExactCash();

    }

    @Test(groups = {"sanity"})
    public void CTR_T85115_DT_Validate_Hilo_Halo_With_InvalidValid_managerAuthentication() {
        LoggerHelper.setTestName("CTR-T85115 DT Validate Hilo/Halo With Invalid & Valid Manager Authentication");
        LoggerHelper.info("Starting CTR_T85115 DT-Validation HALO/HILO With Invalid & Valid Manager Authentication");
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
        page.selectProduct("Ketchup Packet","Other","Lunch","30");
        page.confirmAndSubmitOrder(false);
        page.navigateToOrderRecall();
        cleanTest();
    }

}