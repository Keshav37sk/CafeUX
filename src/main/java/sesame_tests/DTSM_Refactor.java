package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class DTSM_Refactor extends BaseTest {
    @Override
    protected String getReportName() {
        return "DT Smoke Automation - Refactored";
    }

    @Override
    protected String getReportFileName() {
        return "DT Smoke-Auto-Refactored";
    }

    @Override
    protected String getCleanupMode() {
        return "OT";
    }// Change to "FC" if your tests primarily use Front Counter}

    @Test(groups = {"smoke"})
    public void CTR_T100222_GATRT_15333_DT_PlaceOrderWithOTCS() {
        LoggerHelper.setTestName("CTR-T100222 GATRT-15333 DT - Place Order with OT/CS");
        launch.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        launch.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

	@Test(groups = { "smoke" })
	public void CTR_T100442_GATRT_15357_Modify_After_Total() {
		LoggerHelper.setTestName("CTR-T100442 GATRT-15357 DT - Modify/change order After Total");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		screen.selectModifyOrderDTOnOrderRecall();
		order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "Lunch", "1");
		voidItem.voidItem("Quarter Pounder with Cheese");
		payment.continueToPaymentCS();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100508_GATRT_15369_Ordering_RMHC_RoundUP_DT() {
		LoggerHelper.setTestName("CTR-T100508 GATRT-15369 Ordering and RMHC RoundUP");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100445_GATRT_15358_Make_Change_Meal_Selection() {
		LoggerHelper.setTestName("CTR-T100445 GATRT-15358 DT - Make/Change Meal");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		order.clickMakeAMeal();
		order.selectDrinkForMeal("Coke");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

//	@Test(groups = { "smoke" })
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

	@Test(groups = { "smoke" })
	public void CTR_T100272_GATRT_15345_Void_Items() {
		LoggerHelper.setTestName("CTR-T100272 GATRT-15345 DT - Voiding");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		order.selectProduct("Coke", "Drinks", "Lunch", "1");
		voidItem.clickRemoveItemButton();
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100269_GATRT_15344_Multi_Order() {
		LoggerHelper.setTestName("CTR-T100269 GATRT-15344 DT - Multi Order");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
        navigate.selectLane("Lane 1");
		screen.selectMultiOrder();
		order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		screen.checkOrderIncludeSlashMultiOrder();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100475_GATRT_15364_NoTax_OrderAction() {
		LoggerHelper.setTestName("CTR-T100475 GATRT-15364 NoTax OrderAction");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.clickOnNoTax();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100280_GATRT_15348_Recall_On_DT_Order_From_Register_Recall() {
		LoggerHelper.setTestName("CTR-T100280 GATRT-15348 DT - Recall on DT Order from Register 13 (Image Recall/Recall)");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100487_GATRT_15366_DT_Tendering_Options_Validation_Cash() {
		LoggerHelper.setTestName("CTR-T100487 GATRT-15366 DT-Tendering Options Validation: Cash");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac", "Drinks", "Lunch", "1");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100471_GATRT_15363_McCafe_With_Without_Customization() {
		LoggerHelper.setTestName("CTR-T100471 GATRT-15363 McCafe With Without Customization");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Premium Roast Coffee", "McCafe");
		customization.selectCustomization("Item", "Add", "ADD", "Cream", "Sugar");
		order.selectProduct("Decaf Cafe", "McCafe");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100490_GATRT_15368_RemoveItem_Atleast1Item_Message_Validation_DT() {
		LoggerHelper.setTestName("CTR-T100490 GATRT-15368 Remove Item and Atleast 1 Item Message Validation");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		voidItem.clickRemoveItemButton();
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();

	}

	@Test(groups = { "smoke" })
	public void CTR_T100489_GATRT_15367_DT_Tendering_Options_Validation_HALO_HILO() {
		LoggerHelper.setTestName("CTR-T100489 GATRT-15367 DT-Tendering Options Validation HALO/HILO");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectDaypart("Lunch");
		order.selectCategory("Sandwiches");
		order.productQuantity("55");
		order.selectBigMac();
		authentication.callManagerAuthentication("authenticationHALOHILO");
		authentication.callManagerAuthentication("authenticationHALOHILO");
		payment.confirmAndSubmitOrder(false);
        launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		authentication.callManagerAuthentication("basicAuthentication");
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100483_GATRT_15469_Coupon_Validation_DT() {
		LoggerHelper.setTestName("CTR-T100483 GATRT-15469 Coupon Validation - DT");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.addCoupon("Coupon A");
		payment.cashierButton();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100449_GATRT_15360_Promo_Item_Validation_DT() {
		LoggerHelper.setTestName("CTR-T100449 GATRT-15360 Promo Item Validation - DT");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac", "Sandwiches");
		order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
		screen.clickOrderHeaderMenuButton();
		promoItem.clickPromoItemsButton();
		promoItem.selectFirstPromoItemList();
		promoItem.validatePromoPriceTag();
		payment.confirmAndSubmitOrder(false);
        launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100450_GATRT_15361_DT_Percent_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100450 GATRT-15361 DT -Percent Discount Validation");
		// First order with 10% discount
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
        launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.addAmountOrPercentDiscount("Percent_10");
		payment.cashierButton();
		payment.payWithExactCash();
        launch.launchURL("OT");
		// page.navigateToOrderTakingDT();

		// Second order with custom percent discount
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.addAmountOrPercentDiscount("Percent_Custom", "50");
		payment.cashierButton();
		payment.payWithExactCash();
//		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100484_GATRT_15365_DT_Amount_Discount_Validation() {
		LoggerHelper.setTestName("CTR-T100484 GATRT-15365 DT -Amount Discount Validation");
		// First order with 10% discount
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");;
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.addAmountOrPercentDiscount("Percent_10");
		payment.cashierButton();
		payment.payWithExactCash();
        launch.launchURL("OT");
		// page.navigateToOrderTakingDT();

		// Second order with custom percent discount
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		payment.confirmAndSubmitOrder(false);
		launch.launchURL("CS");;
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.addAmountOrPercentDiscount("Percent_Custom", "50");
		payment.cashierButton();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100468_GATRT_15362_DT_Order_Lunch_Or_Dinner_Items_With_And_Without_Customizations() {
		LoggerHelper.setTestName("CTR-T100468 GATRT-15362 DT - Order lunch/dinner items with and without customizations");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac");
		customization.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce", "Pickle");
		order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
		payment.confirmAndSubmitOrder(true);
        launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = { "smoke" })
	public void CTR_T100439_GATRT_15356_Breakfast_Items_With_Without_Customization() {
		LoggerHelper.setTestName("CTR-T100439 GATRT-15356 Breakfast Items With Without Customization");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Egg McMuffin", "Sandwiches", "Breakfast");
		customization.selectCustomization("Item", "Add", "EXTRA", "American Cheese", "Butter");
		order.selectProduct("Sausage McMuffin", "Sandwiches");
		payment.confirmAndSubmitOrder(false);
        launch.launchURL("CS");
		//page.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		//page.clickBackArrowButton();
		// page.navigateToOrderTakingDT();
	}

	@Test(groups = {"smoke"}, priority = 1000)
	public void CTR_T100252_GATRT_15475_DT_Mobile_Orders() {
		LoggerHelper.setTestName("CTR-T100252 GATRT-15475 DT - Drive Thru Mobile Orders");
		mobileOrder.injectMobileOrder("storeOrder","ProdInfo.xml");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
		mobileOrder.submitMobileOrderAndValidate();
        launch.launchURL("CS");
		//page.navigateToOrderRecall();
		mobileOrder.finalizeMobileOrderPaymentDT();
		// page.navigateToOrderTakingDT();
	}

    @Test(groups = { "smoke" })
    public void CTR_T85115_DT_Validate_Hilo_Halo_With_InvalidValid_managerAuthentication() {
        LoggerHelper.setTestName("CTR-T85115 DT Validate Hilo/Halo With Invalid & Valid Manager Authentication");
        launch.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Lunch");
        order.productQuantity("16");
        order.selectCategory("Drinks");
        order.selectCoke();
        screen.clickNumpadBackButton();
        navigate.selectLane("Lane 1");
        order.productQuantity("16");
        order.selectCategory("Drinks");
        order.selectCoke();
        payment.handleHiloHalo();
        payment.confirmAndSubmitOrder(false);
        navigate.selectLane("Lane 1");
        order.productQuantity("5");
        order.selectCategory("Chicken");
        order.selectChickenMcNuggets();
        screen.clickNumpadBackButton();
        navigate.selectLane("Lane 1");
        order.productQuantity("5");
        order.selectCategory("Chicken");
        order.selectChickenMcNuggets();
        payment.handleHiloHalo();
        order.selectProduct("Ketchup Packet", "Other", "Lunch", "30");
        payment.confirmAndSubmitOrder(false);
        launch.launchURL("CS");
        //page.navigateToOrderRecall();
        cleanTest();
    }

	@Test(groups = {"smoke"}, priority = 999)
	public void GATRT_16029_DT_Mobile_Orders_LinkedPayment() {
		LoggerHelper.setTestName("GATRT-16029 [SES-26823][AC2,AC#3 ][DT Linked Payment] Validate end to end order flow for Linked payment");
		mobileOrder.injectMobileOrder("storeOrder","LinkedPaymentProdInfo.xml");
		launch.launchURL("OT");
		navigate.selectLane("Lane 1");
		mobileOrder.enterMobileCodeAndSubmitOrder("M Coke", false);
		mobileOrder.submitMobileOrderAndValidate();
        launch.launchURL("CS");
		//page.navigateToOrderRecall();
		mobileOrder.finalizeMobileOrderPaymentDT();
		// page.navigateToOrderTakingDT();
	}
}
