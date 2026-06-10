package sesame_tests;
import helperMethods.LoggerHelper;
import org.testng.annotations.*;


import java.util.Arrays;
import java.util.List;

public class DTFunctional_Refactor extends BaseTest {

    @Override
    protected String getMarket() {
        return "US-PostMVP";
    }

    @Override
    protected String getReportName() {
        return "DT Functional Automation - Refactored";
    }

    @Override
    protected String getReportFileName() {
        return "DT-Functional-Refactored";
    }

    @Override
    protected String getCleanupMode() {
        return super.getCleanupMode();
    }

    // ============================================================
    // SCREEN VALIDATION TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"Screen"}, priority = -1)
    public void CTR_T86351_GATRT_15592_Validate_PreviousOrder_notToBeDisplayed_ifOrderNotPlacedForBusinessDay() {
        LoggerHelper.setTestName(
                "CTR-T86351- GATRT-15592 - [SES-23998] POS DT - Validate Previous Order component not be displayed when order not placed since the lab is opened for that particular business day");
        navigate.launchURL("OT");
        screen.validatePreviousOrderComponentNotDisplayed();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T85119_Verify_LeftSidePanel() {
        LoggerHelper.setTestName("[SES-21287]_CTR-T85119_GATRT-15563_POS_DT_Validate UI Preferences: Left Side Panel");
        navigate.launchURL("OT");
        screen.validateLeftSidePanel();
        screen.defaultSideLabel();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87050_validates_that_mobilerecall_displayed_once_selected_LaneFirst_POS_DT() {
        LoggerHelper.setTestName(
                "CTR-T87050,GATRT-15689, SES-26022 Validate that mobile recall screen displayed once you selected Lane first then clicks on Mobile recall orders");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        screen.LoyaltyCode();
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    // ============================================================
    // BASIC ORDER FLOW TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"Halohilo"})
    public void CTR_T84435_Sesame_Next_UI_validate_POS_DT() {
        LoggerHelper.setTestName("CTR_T84435 GATRT-15550 Sesame Next UI validate POS DT");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Quarter Pounder with Cheese");
        order.clickMakeAMeal();
        order.selectDrink();
        order.selectBigMac();
        order.selectBigMac();
        customization.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce", "Pickle");
        order.selectChickenMenu();
        order.productQuantity("10");
        order.selectChickenNuggetsMenu();
        navigate.callManagerAuthentication("authenticationHALOHILO");
        order.productQuantity("20");
        order.sauceHoneyMustardPacket();
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        order.selectToyButton();
        order.selectChocolateMilk();
        payment.confirmAndSubmitOrder(true);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T84477_validate_Single_item_large_drink_POS_DT() {
        LoggerHelper.setTestName("CTR_T84477 GATRT-15551 Validate single item large drink POS DT");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectSize("L");
        order.selectProduct("Minute Maid Orange Juice", "Drinks");
        payment.confirmAndSubmitOrder(true);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T85080_Validate_Meal_and_make_a_meal_POS_DT() {
        LoggerHelper.setTestName("CTR-T85080-DT - Validate Meal and Make a Meal at POS DT");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac Meal");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        order.clickMakeAMeal();
        order.selectCoke();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T85087_validate_McCafe_and_short_cut_quantity_POS_DT() {
        LoggerHelper.setTestName("CTR_T85087,GATRT-15558 Validate McCafe and short cut quantity POS DT");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectCategory("McCaf");
        order.selectProductWithoutSubProductORChoices("Latte");
        order.selectFlavor("French Vanilla Syrup");
        order.selectTempType("Cold");
        order.selectProductWithoutSubProductORChoices("Mocha");
        order.selectTempType("Hot");
        order.selectFlavor("Plain");
        order.selectFlavor("Whipped Cream");
        order.productQuantity("5");
        order.selectProductWithoutSubProductORChoices("Americano");
        payment.confirmAndSubmitOrder(true);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T85179_Validate_Happy_meal_clear_choice_and_bottle_deposit() {
        LoggerHelper.setTestName("CTR-T85179 - Validate Happy meal clear choice and bottle deposit at POS DT");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        order.selectToyButton();
        order.selectCoke();
        order.removeDrink();
        order.selectHappyMealDrink("DASANI Bottled Water", "Bottled");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T85117_GATRT_15561_DT_Validate_UI_Preferences_Show_Price() {
        LoggerHelper.setTestName("CTR-T85117 GATRT-15561 [SES-21287] Validate UI Preferences: Show Price");
        navigate.launchURL("OT");
        navigate.navigateToPagePreferences();
        payment.showPriceToggle("ON");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Lunch");
        order.selectCategory("Sandwiches");
        order.selectProduct("Big Mac", "Sandwiches");
        screen.validateAllProductPrices();
        order.selectProduct("Coke", "Drinks");
        screen.validateAllProductPrices();
        payment.confirmAndSubmitOrder(false);
        navigate.navigateToPagePreferences();
        payment.showPriceToggle("OFF");
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    // ============================================================
    // CUSTOMIZATION & GRILL TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T85895_GATRT_15566_Validate_Add_Extra_Grill_InSaperate_list() {
        LoggerHelper.setTestName("CTR-T85895 GATRT-15566 [SES-23105] Validate_Add_Extra_Grill_InSeparate_list");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        customization.validateCustomizationPanel("Add", false, true, true, true);
        customization.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce");
        customization.selectCustomization("Item", "Add", "ADD", "Slivered Onions");
        order.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        customization.selectCustomization("Item", "Add", "ADD", "2 Half Strips Bacon");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86831_GATRT_15623_Verify_NoGrillComponent() {
        LoggerHelper.setTestName(
                "CTR-T86831_GATRT-15623_[SES-25993][AC#10,AC#11] Grill Customization-DT Order: Validate the customization panel when NO option is elected from customization panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        customization.validateCustomizationPanel("No", false, true, true, true);
        customization.selectCustomization("Item", "No", "NO", "Mac Sauce", "Salt");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86833_GATRT_15625_Verify_SubGrillComponent() {
        LoggerHelper.setTestName(
                "CTR-T86833_GATRT-15625_[SES-25993][AC#12,AC#13]Grill Customization-DT Order: Validate the customization panel when Sub option is elected from customization panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        customization.validateCustomizationPanel("Sub", false, true, true, true);
        customization.selectCustomization("Item", "Sub", "SUB", "Substitute Regular Bun", "Substitute Mayonnaise");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86835_GATRT_15627_Verify_ShowMore_Add_GrillComponent() {
        LoggerHelper.setTestName(
                "CTR-T86835_GATRT-15627_[SES-25993][AC#14][DT Order]Grill Customization-: Validate toggling between grilling instruction pages using Show More button");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Premium Roast Coffee","McCaf");
        customization.validateCustomizationPanel("Add", true, false, true, false);
        customization.selectCustomization("Item", "Add", "ADD", "Cream", "Sugar");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T86442_GATRT_15602_validate_customization_panel_when_ordering_a_McCafe_Latte() {
        LoggerHelper.setTestName(
                "CTR-T86442 GATRT-15602 [SES-24128] Validate that size options are displayed on the customization panel when ordering a McCafe Latte.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectCategory("McCaf");
        order.selectProductWithoutSubProductORChoices("Latte");
        order.selectTempType("Hot");
        order.selectFlavor("Caramel Syrup");
        customization.selectCustomization("Item", "Add", "ADD", "Sugar");
        payment.confirmAndSubmitOrder(true);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T86865_GATRT_15636_Validate_customization_section_for_McCafe_item() {
        LoggerHelper.setTestName("CTR-T86865 GATRT-15636 [SES-24114] Validate customization section for McCafe item");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectCategory("McCaf");
        order.selectProductWithoutSubProductORChoices("Macchiato");
        order.missingItemAlert();
        order.selectTempType("Cold");
        order.selectFlavor("Caramel Syrup");
        customization.selectCustomization("Item", "Add", "EXTRA", "Caramel Syrup");
        payment.confirmAndSubmitOrder(true);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T86978_GATRT_15658_Validate_Edit_Customization_OrderTaking_Screen_POS_DT() {
        LoggerHelper.setTestName(
                "CTR-T86978-GATRT-15658-[SES-26081][Order Recall][Issue Fixed][Customization]-Validate that crew should be able to edit customization for items on order taking screen");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.validateCustomizationPanel("Add", true, true, true, true);
        payment.confirmOrder(false);
        screen.selectModifyOrderDTOnOrderTakingScreen();
        customization.selectCustomization("Item", "Light", "LIGHT", "Mac Sauce");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T86973_GATRT_15657_Validate_Edit_Customization_OrderRecall_Screen_POS_DT() {
        LoggerHelper.setTestName(
                "CTR-T86973-GATRT-15657-[SES-26081][Order Recall][Issue Fixed][Customization]-Validate that crew should be able to edit customization for items when editing any order from recall page");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.validateCustomizationPanel("Add", true, true, true, true);
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        screen.selectModifyOrderDTOnOrderRecall();
        customization.selectCustomization("Item", "Light", "LIGHT", "Mac Sauce");
        screen.extractSalesPanelData();
        payment.continueToPaymentAndConfirm(false);
    }

    // ============================================================
    // PROMOTION TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T85116_GATRT_15560_DT_Validate_Promo_Information_and_prices_in_Sale_Panel() {
        LoggerHelper.setTestName("CTR-T85116 GATRT-15560 [SES-21287] DT - Validate Promo 2 Big Mac for $5");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "2");
        promotion.promotionPriceSalesPanel("2", "Big Mac");
        payment.confirmAndSubmitOrder(false);
        screen.submitOrderPopupMsg();
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87007_GATRT_15671_Validate_promotion_grouping_when_multiple_qualifying_items_are_selected() {
        LoggerHelper.setTestName("CTR-T87007 GATRT-15671 [SES-22343] Validate promotion grouping when multiple qualifying items are selected");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Big Mac", "Sandwiches", "", "4");
        promotion.validateMcPickPromotionStructure("McPick 2 for $5");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87009_GATRT_15673_Verify_customization_For_Promotion() {
        LoggerHelper
                .setTestName("CTR-T87009_GATRT-15673_[SES-22343][AC#5][McPick 2 for $5][DT Order]Validate promotion McPick 2 for $5 when item is customized");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        customization.selectCustomization("Item", "No", "NO", "Pickle");
        order.selectProduct("Big Mac");
        promotion.validateMcPickPromotionWithCustomization("McPick 2 for $5", "NO Pickle", "Big Mac", 2);
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    // ============================================================
    // POPUP & ALERT TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86850_GATRT_15630_Validate_Choice_Suggestion_Alert() {
        LoggerHelper.setTestName("CTR-T86850 GATRT-15630 [SES-24526][AC#1] - Next - Validate choice suggestions alert is displayed for Desert item");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("1 Cookie","Sweets");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86891_validates_that_an_alert_is_displayed_with_suggestive_choice_POS_DT() {
        LoggerHelper.setTestName(
                "CTR_T86891_GATRT-15641_SES-24503 Validates that an alert is displayed with a suggestive choice - smart reminder logic for missing McCafe item");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectCategory("McCaf");
        order.selectProductWithoutSubProductORChoices("Latte");
        order.missingItemAlert();
        order.selectTempType("Cold");
        order.selectFlavor("French Vanilla Syrup");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86455_GATRT_15606_Validate_Choice_Suggestion_Alert_for_McNuggets() {
        LoggerHelper
                .setTestName("CTR-T86455 GATRT-15606 [SES-24503][AC#3]Validate that alert message should be displayed when choice is missing for McNuggets");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("10 pc. Chicken McNuggets");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    // ============================================================
    // PAYMENT & COUPON TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86984_GATRT_15661_DT_Coupon_A() {
        LoggerHelper.setTestName("CTR-T86984-GATRT-15661-[SES-24606] - Next - POS DT - Validate Coupon A");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Hot Fudge Sundae", "Sweets");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.addCoupon("Coupon A");
        payment.addCoupon("Coupon A");
        payment.cashierButton();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86126_GATRT_15570_DT_Coupon_B() {
        LoggerHelper.setTestName("CTR-T86126-GATRT-15570- [SES-24606] - Next - POS DT - Validate Coupon B");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.addCoupon("Coupon B");
        payment.addCoupon("Coupon B");
        payment.cashierButton();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86942_GATRT_15649_DT_Coupon_C() {
        LoggerHelper.setTestName("CTR-T86942-GATRT-15649-[SES-24606] - Next - POS DT - Validate Coupon C");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Big Mac Meal");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.addCoupon("Coupon C");
        payment.addCoupon("Coupon C");
        payment.cashierButton();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86981_GATRT_15659_DT_Coupon_D() {
        LoggerHelper.setTestName("CTR-T86981-GATRT-15659-[SES-24606] - Next - POS DT - Validate Coupon D");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac Meal");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.addCoupon("Coupon D");
        payment.addCoupon("Coupon D");
        payment.cashierButton();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86983_GATRT_15660_DT_Coupon_E() {
        LoggerHelper.setTestName("CTR-T86983-GATRT-15660-[SES-24606] - Next - POS DT - Validate Coupon E");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "2");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.addCoupon("Coupon E");
        payment.addCoupon("Coupon E");
        payment.cashierButton();
        payment.payWithExactCash();
    }

    // ============================================================
    // ORDER RECALL & EDITING TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T85917_GATRT_15569_DT_Validate_Non_paid_order_through_order_recall_screen() {
        LoggerHelper.setTestName("CTR-T85917 GATRT-15569 [SES-20925] DT - Validate Edit Non-Paid Order through Order Recall screen");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        screen.orderRecallScreenUIValidation();
        screen.selectModifyOrderDTOnOrderRecall();
        payment.continueToPaymentAndConfirm(false);
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void GATRT_16001_Validate_Return_Back_To_Order_Recall_Screen() {
        LoggerHelper.setTestName("GATRT-16001_[SES-31318][SNext|Order Recall|GLO] - Bug - Fail to return back to order recall screen from Tender screen");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        navigate.clickBackArrowButton();
        screen.orderRecallScreenUIValidation();
        payment.selectContinueToPaymentDT();
    }

    // ============================================================
    // MANAGER AUTHENTICATION TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"Halohilo"})
    public void CTR_T85115_GATRT_15559_DT_Validate_Hilo_Halo_With_InvalidValid_managerAuthentication() {
        LoggerHelper.setTestName("CTR-T85115 GATRT-15559 [SES-21287] Validate Hilo/Halo With Invalid & Valid Manager Authentication");
        navigate.launchURL("OT");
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
        order.selectDaypart("Lunch");
        order.productQuantity("5");
        order.selectCategory("Chicken");
        order.selectChickenMcNuggets();
        screen.clickNumpadBackButton();
        order.selectDaypart("Lunch");
        navigate.selectLane("Lane 1");
        order.productQuantity("5");
        order.selectCategory("Chicken");
        order.selectChickenMcNuggets();
        payment.handleHiloHalo();
        order.selectProduct("Ketchup Packet", "Other", "Lunch", "30");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
    }

    @Test(timeOut = 300000, groups = {"Halohilo"})
    public void CTR_T99169_Validate_system_should_retain_quantity_selected_before_lane_assignment_POS_DT() {
        LoggerHelper.setTestName("CTR-T99169-DT ,GATRT- 15815 Validate system should retain the quantity selected before lane assignment POS DT");
        navigate.launchURL("OT");
        order.productQuantity("10");
        order.selectBigMac();
        navigate.validateLaneSelectionPopUp();
        navigate.selectLaneFromPopUpWindow("Lane 1");
        navigate.callManagerAuthentication("authenticationHALOHILO");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
    }

    // ============================================================
    // KVS (KITCHEN VIDEO SYSTEM) TESTS
    // ============================================================

    @Test(timeOut = 300000, priority = -1, groups = {"PlacingOrder"})
    public void CTR_T100253_GATRT_15476_DTR_DTP_Validation_DT() {
        LoggerHelper.setTestName("CTR-T100253 GATRT-15476 DT expo and presenter should not show \"Grilled\"");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        customization.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce", "Pickle");
        order.selectCategory("McCaf");
        order.selectProduct("Premium Roast Coffee");
        customization.selectCustomization("Item", "Add", "ADD", "Cream", "Sugar");
        order.selectProduct("Apple Pie", "Sweets");
        order.selectSweetSize("2 Pack");
        payment.confirmAndSubmitOrder(false);
        kvs.kvsValidateGeneralInformation("OT", "DTR", "Stored");
        kvs.kvsValidateGeneralInformation("OT", "DTP", "Stored");
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        kvs.kvsValidateGeneralInformation("OT", "MFY1", "Paid");
        kvs.serveOrder("kvs");
        kvs.kvsValidateGeneralInformation("OT", "DTR", "Paid");
        kvs.serveOrder("dtr");
        kvs.kvsValidateGeneralInformation("OT", "DTP", "Paid");
        kvs.serveOrder("dtp");
    }

    // ============================================================
    // PRODUCT CHOICE TESTS
    // ============================================================

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86847_GATRT_15629_Validate_Product_Choices_Quantity() {
        LoggerHelper.setTestName(
                "CTR-T86847-GATRT-15629 [SES-24526][AC#1,#2&#3] - Next - Validate quantity of the required selection choices is displayed on Customization and sales panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("13 Cookie Tote","Sweets");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }


    // ============================================================
    // MIGRATED MISSING CTR TESTS FROM DTFunctional.java
    // ============================================================

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86264_GATRT_15586_Validate_remove_Item_with_preselected_Quantity() {
        LoggerHelper.setTestName(
                "CTR-T86264_GATRT-15586_[SES-23510] [AC#6]- Next - POS DT - Validate crew member is able to clear preselected quantity by clicking Remove Item button");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "Lunch", "7");
        order.selectProductFromOrderItemList("Quarter Pounder with Cheese");
        order.voidItem("Quarter Pounder with Cheese", "1");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T95964_RemoveSauceFrom10PCNuggets() {
        LoggerHelper
                .setTestName("CTR-T95964_GATRT-15809 Validate Crew should be able to remove sauce from 10PC chicken McNuggets when ordered with Big Mac meal");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Lunch");
        order.selectProduct("Big Mac Meal");
        order.selectChickenMenu();
        order.selectChickenNuggetsMenu();
        order.sauceHoneyMustardPacket();
        order.selectProductFromOrderItemList("10 pc. Chicken McNuggets");
        order.removeHoneyMustardSauceAndValidate();
        order.selectProductFromOrderItemList("10 pc. Chicken McNuggets");
        order.sauceHoneyMustardPacket();
        order.selectNoSauceOption();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T86438_GATRT_15598_Validate_That_Only_Customization_Is_Cleared_When_Crew_Member_Clicks_Clear() {
        LoggerHelper.setTestName(
                "GATRT-15598 - CTR-T86438 [SES-24056][AC#1]-Validate that Only customization is cleared, when Crew member clicks on Clear from meal customized panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.makeMeal();
        order.clearSelectedChoice();
        order.completeMissingMealItems("Coke");
        customization.navigateToCustomizationSceen("Big Mac");
        customization.selectCustomization("Meal", "Only", "ONLY", "American Cheese");
        customization.clickResetButton();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T86147_GATRT_15576_Validate_That_User_Should_Be_Able_To_Clear_Selection() {
        LoggerHelper.setTestName("GATRT-15576 - CTR-T86147 [SES-22030][AC#1] Validate that user should be able to clear the selection choice from value meal");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.makeMeal();
        order.clearSelectedChoice();
        order.completeMissingMealItems("Coke");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T87057_GATRT_15692_Validate_Customization_Increment_Stepper() {
        LoggerHelper.setTestName("CTR_T87057_GATRT-15692_[SES-27756][AC#2] - Next - POS DT - Validate quantity increment using stepper");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        customization.selectCustomization("Item", "Add", "ADD", "3 Half Strips Bacon");
        customization.incrementStepperValidationCustomization("3 Half Strips Bacon", "ADD", "2");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T87058_GATRT_15693_Validate_Customization_Decrement_Stepper() {
        LoggerHelper.setTestName("CTR_T87058_GATRT-15693_[SES-27756][AC#3] - Next - POS DT - Validate quantity decrement using stepper");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        customization.selectCustomization("Item", "Add", "ADD", "3 Half Strips Bacon");
        customization.decrementStepperValidationCustomization("3 Half Strips Bacon", "ADD");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T86774_GATRT_15617_DT_Validate_layout_for_Ontotal_promotion_in_Sale_Panel() {
        LoggerHelper.setTestName("CTR-T86774 - GATRT-15617 - SES-25790 -POS DT-Validate layout for 'On Total' promotions");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.productQuantity("3");
        order.selectProduct("Big Mac");
        promotion.promotionOnSalesPanel("2");
        promotion.promotionNotApplied("1", "Big Mac");
        payment.confirmAndSubmitOrder(false);
        screen.submitOrderPopupMsg();
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T86267_POS_DT_Validate_UI_Preferences_HighContrast() {
        LoggerHelper.setTestName("[SES-23900]_CTR-T86267_GATRT-15588_POS_DT_Validate_UI_Preferences_HighContrast");
        navigate.launchURL("OT");
        screen.validateHighContrast();
        screen.defaultHighContrast();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T86266_POS_DT_Validate_UI_Preferences_LargeText() {
        LoggerHelper.setTestName("[SES-23900]_CTR-T86267_GATRT-15587_POS_DT_Validate_UI_Preferences_LargeText");
        navigate.launchURL("OT");
        screen.validateLargeText();
        screen.defaultLargeText();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86752_GATRT_15610_DT_Validate_No_Tax() {
        LoggerHelper.setTestName("CTR_T86752_GATRT_15610_DT_Validate_No_Tax");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac Meal");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.addAmountOrPercentDiscount("cash-custom", "10");
        payment.cashierButton();
        payment.clickOnNoTax();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization"})
    public void CTR_T86145_GATRT_15574_DT_Removed_Customized_Item() {
        LoggerHelper.setTestName("CTR_T86145_GATRT_15574_DT_Removed_Customized_Item");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Cheeseburger");
        order.selectProduct("Quarter Pounder with Cheese");
        customization.selectCustomization("Item", "Add", "EXTRA", "American Cheese", "Pickle");
        customization.selectCustomization("Item", "Light", "LIGHT", "Mac Sauce");
        order.selectProduct("Vanilla Shake","Sweets");
        customization.selectCustomization("Item", "Add", "EXTRA", "Whipped Cream");
        customization.selectCustomization("Item", "Add", "ADD", "Pink Whipped Cream");
        order.selectProductFromOrderItemList("Quarter Pounder with Cheese");
        order.voidItem("Quarter Pounder with Cheese");
        order.selectProductFromOrderItemList("Vanilla Shake");
        order.voidItem("Vanilla Shake");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.addAmountOrPercentDiscount("cash-custom", "10");
        payment.cashierButton();
        payment.clickOnNoTax();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T86350_GATRT_15591_Validate_Previous_Order_Preview() {
        LoggerHelper.setTestName("CTR_T86350 GATRT-15591_Validate Previous Order Preview");
        LoggerHelper.info("CTR-T86350 GATRT-15591 [SES-23998] Validate Previous Order Preview");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac Meal", "Meals", "Lunch", "1");
        order.selectProduct("Big Mac Meal", "Meals", "Lunch", "1");
        order.selectProduct("Big Mac Meal", "Meals", "Lunch", "1");
        order.selectProduct("Big Mac Meal", "Meals", "Lunch", "1");
        order.selectProduct("Big Mac Meal", "Meals", "Lunch", "1");
        order.selectProduct("Coke", "Drinks", "Lunch", "4");
        payment.confirmAndSubmitOrder(false);
        screen.validatePreviousOrderInfo();
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        order.selectProduct("McChicken", "Sandwiches", "Lunch", "1");
        screen.validateSubmitMultiOrderButtonOnSalesPanelFooter();
        screen.validateMultiOrderSubmissionAlert();
        navigate.launchURL("CS");
        screen.checkOrderIncludeSlashMultiOrder();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T95963_GATRT_15808_Order_InProgress_Message_Validation() {
        LoggerHelper.setTestName(
                "CTR-T95963-GATRT-15808 [SES-28055][ Validate error message ' There is an order InProgress. You must first store or tender the order' should be displayed When the crew tries to recall an order while another order is in progress");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        screen.selectModifyOrderDTOnOrderRecall();
        navigate.navigateToOrderRecallAndValidateMessage("There is an order in progress. You must first store or tender the order.");
        payment.continueToPaymentCS();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T102537_GATRT_15821_Selecting_Add_During_Grilling_Should_Not_Shift_Cursor_Back_To_No() {
        LoggerHelper.setTestName("CTR-T102537 ,GATRT 15821 [SES-30148] - Selecting Add during grilling should not shift the cursor back to No");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Lunch");
        order.selectProduct("Double Cheeseburger");
        customization.selectAddButtonInCustomizationPanel();
        customization.selectCustomization("Item", "Add", "EXTRA", "Ketchup");
        customization.validateAddButtonRemainsSelected();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T86182_GATRT_15577_Validate_crew_member_is_able_to_update_product_quantity_using_Customization_Panel() {
        LoggerHelper.setTestName("CTR_T86182_GATRT-15577_Validate crew member is able to update product quantity using Customization Panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Vanilla Shake", "Sweets");
        order.productQuantity("7");
        customization.clickOnQuantityStepper();
        order.selectCategory("McCaf");
        order.selectProductWithoutSubProductORChoices("Mocha");
        order.selectTempType("Hot");
        order.selectFlavor("Plain");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T86760_GATRT_15615_validate_Redirect_to_Order_Taking_on_Edit_Order_from_Tender_Menu() {
        LoggerHelper.setTestName(
                "CTR_T86760 GATRT-15615 [SES-23996][AC#2][Edit Order]-Validate that system should redirect the cashier to the Order Taking screen for that order when selecting edit order from tender menu");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        order.selectProduct("Minute Maid Orange Juice", "Drinks");
        payment.continueToPaymentAndConfirm(false);
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86456_GATRT_15607_Validate_smart_reminder_alert_missing_for_happy_meal() {
        LoggerHelper.setTestName(
                "CTR-T86456 GATRT-15607 [SES-24503][AC#4] Validate that smart reminder alert message should be displayed when a choice is missing for happy meal");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        order.missingItemAlertForHappyMeal();
        order.selectToyButton();
        order.selectHappyMealDrink("DASANI Bottled Water","Bottled");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T86450_GATRT_15604_Validate_Size_Option_SalesPanel_CustomizationPanel() {
        LoggerHelper.setTestName("CTR-T86450 GATRT-15604 [SES-24128][AC#1]-Validate that size options should be display for customized items on sales panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Latte", "McCaf");
        customization.validateSizesOnCustomizationPanel();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Halohilo"})
    public void CTR_T86786_GATRT_15618_DT_Validate_HALO_Limit_Implementation() {
        LoggerHelper.setTestName("CTR-T86786 GATRT-15618 [SES-23915]- Next - POS DT - Validate HALO Limit Implementation");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Lunch");
        order.selectCategory("Sandwiches");
        order.productQuantity("20");
        order.selectBigMac();
        navigate.callManagerAuthentication("authenticationHALOHILO");
        navigate.callManagerAuthentication("authenticationHALOHILO");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithHiloHaloCashAmount("");
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T86194_GATRT_15581_Validate_crew_member_is_able_to_clear_preselected_quantity_by_clicking_MyM_Mobile_Order() {
        LoggerHelper.setTestName("CTR_T86194_GATRT-15581_Validate_crew_member_is_able_to_clear_preselected_quantity_by_clicking_MyM_Mobile_Order()");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        screen.quantitySelector();
        screen.validatePreselectedQuantityCleared(false);
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87006_GATRT_15670_Validate_Promotion_should_be_removed_when_item_quantity_for_qualified_promotion_is_reduced() {
        LoggerHelper
                .setTestName("CTR-T87006 GATRT-15670 [SES-22343] Validate Promotion should be removed when item quantity for qualified promotion is reduced");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Big Mac");
        promotion.validateMcPickPromotionStructure("McPick 2 for $5");
        promotion.validateReduceThePromoQuantity();
        promotion.promotionNotApplied("1", "Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T87279_GATRT_15774_Validate_Roundup_Amount_on_Order_Total() {
        LoggerHelper.setTestName(
                "CTR-T87279 - GATRT-15774 - [SES-28183] DT - Verify the preset button displays the correct rounded-up amount based on the order total.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac Meal");
        order.selectProduct("Quarter Pounder with Cheese Meal");
        order.selectProduct("Bacon Quarter Pounder with Cheese Meal");
        order.selectProduct("Hamburger");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithOrderTotalRoundUp();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86966_GATRT_15650_DT_Validate_that_crew_is_able_to_apply_$1_Gift_Certificate_successfully() {
        LoggerHelper.setTestName("CTR_T86966 GATRT-15650 [SES-24566][AC#1][DT Order]-Validate that crew is able to apply $1 Gift Certificate successfully");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$1");
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T102624_GATRT_16190_Validate_Two_Different_Snack_Wraps() {
        LoggerHelper.setTestName(
                "CTR-T102624 GATRT-16190 [SesameNext] - Two different Snack wraps should get added when user selects 2 Mix & Match Snack Wrap Meal");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectCategory("Meals");
        order.selectMealWithoutChoice("2 Mix & Match Snack Wrap Meal");
        customization.validateCustomizationPanel("No", false, true, true, false);
        order.selectValidDrinkForMeal("Coke");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T104587_GATRT_16222_Validate_Switch_Drinks_Size() {
        LoggerHelper.setTestName("CTR-T104587 GATRT-16222 [SES-27425] - Validate that user should be able to switch drinks size");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectCategory("Drinks");
        order.selectProduct("Coke");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Small", "Small", "Coke");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Large", "Large", "Coke");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Child", "Extra Small", "Coke");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Senior", "Senior", "Coke");
        order.selectCategory("McCaf");
        order.selectProductWithoutSubProductORChoices("Latte");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Medium", "Medium", "Latte");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Large", "Large", "Latte");
        order.selectTempType("Cold");
        order.selectFlavor("French Vanilla Syrup");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86972_GATRT_15656_Validate_Gift_Certificate_Compatible_With_Other_Discount() {
        LoggerHelper.setTestName("CTR-T86972 - GATRT-15656 : [SES-24566][DT Order] Validate that Gift Certificate is compatible with other discounts");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$5");
        payment.validateGiftCertificateSelected("PD $5 Gift Book", "-$5.00");
        payment.addAmountOrPercentDiscount("percent-custom", "5");
        payment.cashierButton();
        payment.validateOrderTotalValueUpdated();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86971_GATRT_15655_Validate_Gift_Certificate_Removed_Modifying_Order() {
        LoggerHelper.setTestName("CTR-T86971 - GATRT-15655 : [SES-24566][DT Order]-Validate that Gift Certificate is removed after modifying order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        navigate.closeCashDrawer();
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$5");
        payment.validateGiftCertificateSelected("PD $5 Gift Book", "-$5.00");
        payment.validateOrderTotalValueUpdated();
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        payment.validateGiftCertificateNotPresentOnSalesPanel("PD $5 Gift Book");
        payment.confirmOrder(false);
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86141_Validate_smart_remainder_alert_floating_screen_display_submiting_Happy_meal_with_missing_items() {
        LoggerHelper.setTestName(
                "CTR-T86141_GATRT-15571_SES-22030_Validate that Smart reminder should display when crew member submitting a happy meal with missing items");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        screen.validateSmartRemainderAlertFloatingScreen();
        order.selectToyButton();
        order.selectHappyMealDrink("DASANI Bottled Water","Bottled");
        payment.confirmAndSubmitOrder(false);
        screen.submitOrderPopupMsg();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen"},priority = 1)
    public void CTR_T86349_GATRT_15590_Validate_MainMenu_Buttons_When_Order_Is_Active() {
        LoggerHelper.setTestName("CTR-T86349 GATRT-15590 [SES-23016]- Next - POS DT - Validate Main Menu buttons when order is active");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.validateMainMenuButtonWithPromoOrderBtn();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86967_GATRT_15651_DT_Validate_that_crew_is_able_to_apply_$5_Gift_Certificate_successfully() {
        LoggerHelper.setTestName("CTR_T86967 GATRT-15651 [SES-24566][AC#2][DT Order]-Validate that crew is able to apply $5 Gift Certificate successfully");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$5");
        payment.payWithExactCash();
        //payment.validateGiftCertificate("PD $5 Gift Book", "-$5.00");
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T85120_GATRT_15564_DT_Validate_UI_Preferences_Disable_Show_Images() {
        LoggerHelper.setTestName("CTR-T85120,GATRT-15564 ,[SES-21287] - Next - POS DT - Validate UI Preferences: Disable Show Images");
        navigate.launchURL("OT");
        navigate.navigateToPagePreferences();
        screen.showImagesToggle(false);
        screen.validateImagesDisplayedOnProductsGrid(false);
        navigate.navigateToPagePreferences();
        screen.showImagesToggle(true);
        screen.validateImagesDisplayedOnProductsGrid(true);
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86755_GATRT_15612_POSDT_Validate_cancel_order_payment_through_Credit_Debit_card() {
        LoggerHelper.setTestName("CTR-T86755-GATRT-15612-[SES-24243] - Next - POS DT - Validate cancel order payment through Credit/Debit card");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectValidDrinkForMeal("Coke");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.validateCardPaymentPopup();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86968_GATRT_15652_DT_Validate_that_crew_is_able_to_apply_multiple_Gift_Certificates_successfully() {
        LoggerHelper.setTestName(
                "CTR_T86968 GATRT-15652 [SES-24566][AC#3][DT Order]-Validate that crew should be able to apply multiple Gift Certificates successfully");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        navigate.closeCashDrawer();
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$1");
        payment.applyGiftCertificate("$1");
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T87049_GATRT_15688_validate_lane_selection_popup_should_be_displayed_before_accessing_mobile_recall_page() {
        LoggerHelper.setTestName(
                "CTR-T87049,GATRT-15688 [SES-26022][AC#2][Mobile Order]-Validate that lane selection popup should be displayed before accessing the mobile recall page");
        navigate.launchURL("OT");
        mobileOrder.clickEnterMobileOrLoyaltyCodeButton();
        navigate.validateLaneSelectionPopUp();
        navigate.selectLaneFromPopUpWindow("Lane 1");
        mobileOrder.closeLoyaltyCodePopup();
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86449_GATRT_15603_DT_validates_that_an_alert_is_displayed_with_suggestive_choice_for_dessert_item() {
        LoggerHelper.setTestName(
                "CTR-T86449 GATRT-15603 [SES-24503][AC#1]-Validates that an alert is displayed with a suggestive choice - smart reminder logic for missing dessert item.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("1 Cookie","Sweets");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T87070_GATRT_15824_Validate_Lane_Requested_OnClick_MyM_Button() {
        LoggerHelper.setTestName("CTR-T87070 GATRT-15824 [SES-26022][Mobile Order]-Validate the lane is requested when clicking on the â€˜MyMâ€™ button");
        navigate.launchURL("OT");
        navigate.navigateToOrderTakingDT();
        mobileOrder.clickMyMMenuButton();
        navigate.validateMyMButtonMobileOrderFunctionality("Lane1");
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T87172_GATRT_15740_DT_Mobile_Cancel_button_takes_to_Mobile_order_recall_screen() {
        LoggerHelper.setTestName("CTR-T87172_GATRT-15740_[SES-25946]_Validate that selecting Cancel button or X takes back to mobile order recall screen");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.validateCancelOrderOnRecallOrderPage();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87145_GATRT_15726_Validate_Promo_Item_Functionality() {
        LoggerHelper.setTestName("CTR-T87145 - GATRT-15726 : [SES-25806][DT Order] Validate promo item functionality");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(2);
        order.selectFirstPromoItemList();
        order.validatePromoPriceTag();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen"},priority = 1)
    public void CTR_T86186_GATRT_15578_Validate_crew_member_is_able_to_clear_preselected_quantity_by_clicking_Preselected_Quantity_Input() {
        LoggerHelper.setTestName(
                "CTR-T86186_GATRT-15578_[SES-23510]_Validate_crew_member_is_able_to_clear_preselected_quantity_by_clicking_Preselected Quantity Input");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        screen.removalOfPresetQuantity();
        screen.validatePreselectedQuantityCleared(false);
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T102620_GATRT_16189_DT_Should_store_order_and_go_back_on_back_click() {
        LoggerHelper.setTestName("CTR-T102620 GATRT-16189 [SES-27134]- Next - POS DT - Should store order and go back on 'back click'");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.orderRecallScreenUIValidation();
        payment.selectContinueToPaymentDT();
        navigate.clickBackArrowButton();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86751_GATRT_15609_DT_Next_Verify_Two_Discounts_Are_Not_Applied_In_Same_Order() {
        LoggerHelper.setTestName("CTR-T86751 GATRT-15609 [SES-24668]- Next - POS DT - Validate 2 discounts are not applied in the same order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.orderRecallScreenUIValidation();
        payment.selectContinueToPaymentDT();
        payment.addAmountOrPercentDiscount("fixed-3");
        payment.validateDiscountDisableButton("fixed-5");
        payment.cashierButton();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T86436_GATRT_15596_Validate_click_anywhere_on_item_row_navigates_to_edit_page() {
        LoggerHelper.setTestName("CTR-T86436 GATRT-15596 [SES-24056]- Validate that pressing anywhere on an item row navigates to the edit page.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        screen.validateItemRowClickNavigatesToEditPage("Big Mac");
        order.selectProduct("Coke", "Drinks");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T100517_POS_DT_Validate_Count_Of_Removed_Products_Not_Reflected_In_Previous_Order() {
        LoggerHelper.setTestName(
                "CTR-T100517 [SES-25900] ,GATRT-16184  Next - POS DT - Validate count of removed products is not reflected in Previous Order preview");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Coke", "Drinks");
        order.selectProduct("Vanilla Shake", "Sweets");
        order.selectProductFromOrderItemList("Vanilla Shake");
        order.voidItem("Vanilla Shake");
        order.selectProductFromOrderItemList("Coke");
        order.voidItem("Coke");
        payment.confirmAndSubmitOrder(false);
        screen.validatePreviousOrderCount("1");
        screen.validatePreviousOrderProductNotDisplayed("Coke");
        screen.validatePreviousOrderProductNotDisplayed("Vanilla Shake");
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T100312_GATRT_16176_Edit_Order_Button_On_DT_Cashier_Tender_Screen_Returns_To_Order_Taking() {
        LoggerHelper.setTestName(
                "CTR-T100312 [SES-29850] GATRT-16176 When edit order button is selected on DT cashier tender screen it should return to order taking screen");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        screen.validateOrderTakingScreenWithProduct("Big Mac");
        payment.continueToPaymentAndConfirm(false);
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T87114_GATRT_15716_Validate_Refresh_button_functionality_on_mobile_order_recall_page() {
        LoggerHelper.setTestName("CTR-T87114_GATRT-15716_[SES-25962]_Validate Refresh button functionality on mobile order recall page");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.validateRefreshIconOnMobileOrder();
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        mobileOrder.validateCancelOrderOnRecallOrderPage();
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86909_GATRT_15644_Validate_Manager_Authentication_When_Reduction_Limit_Reached() {
        LoggerHelper.setTestName(
                "CTR-T86909-GATRT-15644 - [SES-26664][AC#1][DT Order]-A Manager Authentication popup appears with a message: â€œReduction limit reached. Manager authorization required. â€when remove item after reaching reduction limit");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Hamburger");
        order.selectProduct("Cheeseburger");
        order.selectProduct("Quarter Pounder with Cheese");
        order.selectProduct("Quarter Pounder Hamburger", "Sandwiches");
        order.selectProductFromOrderItemList("Big Mac");
        order.voidItem("Big Mac");
        order.selectProductFromOrderItemList("Hamburger");
        order.voidItem("Hamburger");
        order.selectProductFromOrderItemList("Cheeseburger");
        order.voidItem("Cheeseburger");
        order.selectProductFromOrderItemList("Quarter Pounder with Cheese");
        navigate.validateRemoveItemWithManagerAuth();
        order.validateSalesPanelWithVoidItems();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T102970_GATRT_16193_DT_Quantity_Reduced_Stepper_Same_Items() {
        LoggerHelper.setTestName(
                "CTR-T102970-GATRT-16193 - Validate quantity is reduced using quantity stepper when there are items added on sales panel with same name");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectValidDrinkForMeal("Root Beer");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectValidDrinkForMeal("Diet Coke");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectValidDrinkForMeal("Fanta Orange");
        customization.clickQuantityStepper("Big Mac Meal", "increment", "2");
        order.selectValidDrinkForMeal("Fanta Orange");
        customization.validateProductCountUpdated("Big Mac Meal", "2");
        customization.clickQuantityStepper("Big Mac Meal", "decrement", "1");
        customization.validateProductCountUpdated("Big Mac Meal", "1");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T86144_GATRT_15573_Validate_That_User_Should_Be_Able_To_Clear_Selection_HappyMeal() {
        LoggerHelper.setTestName("GATRT-15573 - CTR-T86144 [SES-22030][AC#1] Validate that user should be able to clear the selection choice from happy meal");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        order.selectToyButton();
        order.selectChocolateMilk();
        payment.confirmOrder(false);
        screen.selectModifyOrderDTOnOrderTakingScreen();
        order.clearHappyMealSelection();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87008_Validate_quantity_increase_stepper_is_disabled_when_promotion_limit_is_reached() {
        LoggerHelper.setTestName("[SES-22343]_CTR_T87008_GATRT-15672_DT_Validate_quantity_increase_stepper_is_disabled_when_promotion_limit_is_reached");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "2");
        promotion.validateMcPickPromotion("McPick 2 for $5", "Big Mac", 2);
        screen.validateDisabledQuantityStepper();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87037_Verify_promotion_is_applied_when_the_qualifying_items_ordered_and_confirmed() {
        LoggerHelper.setTestName(
                "[SES-25790]_CTR-T87037_GATRT-15682_DT_Verify that the McPick 2 for $5 promotion is applied when the qualifying items are ordered and the order is confirmed.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Filet-O-Fish", "Chicken", "Lunch", "1");
        promotion.validateMcPickPromotion("McPick 2 for $5", "Big Mac", 1);
        promotion.validateMcPickPromotion("McPick 2 for $5", "Filet-O-Fish", 1);
        screen.validateDisabledQuantityStepper();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86969_GATRT_15653_DT_Verify_that_if_a_Gift_Certificate_exceeds_the_subtotal_or_due_amount_the_system_returns_the_correct_change() {
        LoggerHelper.setTestName(
                "CTR_T86969 GATRT-15653 [SES-24566][AC#4 ,AC#5][DT Order]-Validate that when the crew applies a Gift Certificate that exceeds the subtotal or due amount, the system correctly returns change based on the tender type and rounds the change to the nearest valid amount.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        navigate.closeCashDrawer(); //For this flow after cash drawer close its continuepamentbutton is visible for flow
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$5");
        payment.applyGiftCertificate("$5");
        payment.validateAutoSubmittedOrderExceedingValue();
        navigate.launchURL("OT");
        navigate.navigateToOrderTakingDT();
        navigate.clickOnPreviousOrder();
        screen.validatePreviousOrderChange("$5.29");
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86138_GATRT_16118_DT_Validate_Smart_Reminder_for_Missing_Item_Value_Meal() {
        LoggerHelper.setTestName(
                "CTR-T86138 GATRT-16118 [SES-22030][AC#1]-Validate that Smart reminder should display when crew member submitting a value meal with missing items");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.clickMakeAMeal();
        screen.validateSmartReminderAlertForMissingChoice();
        order.selectCoke();
        payment.confirmAndSubmitOrder(false);
        screen.submitOrderPopupMsg();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen"},priority = 2)
    public void CTR_T86193_Validate_crew_member_is_able_to_clear_preselected_quantity_by_clicking_main_menu_button() {
        LoggerHelper.setTestName("CTR_T86193_GATRT-15580_Validate_crew_member_is_able_to_clear_preselected_quantity_by_clicking_main_menu_button");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        navigate.mainMenuBackButtonFunctionality();
        screen.validatePreselectedQuantityCleared(false);
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87147_GATRT_15728_Validate_Manager_Authorization_Popup_For_Promo_Limit() {
        LoggerHelper.setTestName(
                "CTR-T87147 GATRT-15728 [SES-25806][DT Order] Validate manager authorization popup should be triggered when promo limit is exceeded");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(3);
        order.selectAndValidatePromoItem("Big Mac");
        order.validateSelectedPromoItemOnSalesPanel("1");
        order.promotionItemOnSalesPanel("1", "Big Mac");
        order.validatePromoPriceTag();
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.selectAndValidatePromoItem("Quarter Pounder with Cheese");
        navigate.callManagerAuthentication("authenticationPromoItem");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T99152_GATRT_16159_DT_Breakfast_screen_should_stay_after_or_before_selecting_the_lane() {
        LoggerHelper.setTestName("CTR_T99152 GATRT-16159 [SES-28551]POS DT - Breakfast screen should stay after or before selecting the lane");
        navigate.launchURL("OT");
        screen.validateBreakfastScreenOnselectingLane();
        order.selectProduct("Egg McMuffin", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T86759_GATRT_15614_Validate_edit_order_option_should_be_available_on_tender_menu_for_unpaid_order() {
        LoggerHelper.setTestName("CTR-T86759_GATRT-15614_[SES-23996]_Validate_edit_order_option_should_be_available_on_tender_menu_for_unpaid_order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Hamburger", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        screen.clickOrderHeaderMenuButton();
        payment.validateEditOrderOptionOnTenderMenu();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T86761_GATRT_15616_Validate_edit_order_UI_Screen() {
        LoggerHelper.setTestName("CTR-T86761_GATRT-15616_[SES-23996]_Validate_edit_order_UI_Screen");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Hamburger", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        screen.clickOrderHeaderMenuButton();
        screen.validateEditOrderUI();
        // payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86862_GATRT_15634_Verify_that_a_valid_drink_selected_with_a_Value_Meal_is_grouped_and_not_charged_separately() {
        LoggerHelper.setTestName(
                "CTR-T86862 GATRT-15634 [SES-22530] - Verify that a valid drink selected with a Value Meal is grouped and not charged separately.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac Meal", "Meals", "Lunch", "1");
        order.selectProduct("Minute Maid Orange Juice", "Drinks");
        order.selectProduct("Big Mac Meal", "Meals", "Lunch", "1");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87146_GATRT_15727_Validate_clicking_promo_marked_item_again_removes_its_promo_status() {
        LoggerHelper.setTestName(
                "CTR-T87146 GATRT-15727 [SES-25806][DT Order] Validate clicking a promo-marked item again removes its promo status, restores original price, and updates order total.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(3);
        order.selectAndValidatePromoItem("Big Mac");
        order.validateSelectedPromoItemOnSalesPanel("1");
        order.promotionItemOnSalesPanel("1", "Big Mac");
        order.validatePromoPriceTag();
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemUnmarkingUpdatesPrice("1", "Big Mac");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T85897_GATRT_15567_Validate_Void_Items_Section() {
        LoggerHelper.setTestName("CTR-T85897-GATRT-15567 - [SES-23980] - Next - POS DT - Validate voided items section on Sesame Next UI");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Coke", "Drinks");
        order.selectProduct("Vanilla Shake", "Sweets");
        order.voidItem("Vanilla Shake");
        order.selectProductFromOrderItemList("Coke");
        order.voidItem("Coke");
        order.validateSalesPanelWithVoidItems();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        order.validateVoidedItemNotDisplayedOnRecall("Vanilla Shake");
        order.validateVoidedItemNotDisplayedOnRecall("Coke");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Customization"})
    public void CTR_T104390_GATRT_16207_Validate_Bag_Details_On_Recall_Screen() {
        LoggerHelper.setTestName(
                "CTR-T104390-GATRT-16207 - [SES-21287] - Next - POS DT - Validates Large size, item Customization having additional price, make and break the meal, and Surcharge fees on recall screen");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectValidDrinkForMeal("Coke");
        customization.selectProductFromCustomizationPanel("Big Mac");
        customization.selectCustomization("Meal", "Add", "EXTRA", "American Cheese");
        customization.selectCustomization("Meal", "Add", "EXTRA", "Shredded Lettuce");
        customization.selectCustomization("Meal", "Add", "ADD", "3 Half Strips Bacon");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.expandBagOnOrderRecall();
        screen.validateItemsOnBagOnOrderRecall("Big Mac Meal, Big Mac, M Coke, American Cheese, Shredded Lettuce, 3 Half Strips Bacon");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T86800_GATRT_16147_Validate_Preset_Amount_on_Order_Total() {
        LoggerHelper.setTestName("CTR-T86800- GATRT-16147 - [SES-24051][PresetAmount]Validate that preset amount for $5, $10,$20, $50, or$ Next dollar amount cash amount buttons on cashier panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.validatePresetCashAmountButtons();
        payment.payWithOrderTotalRoundUp();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86867_GATRT_16149_POS_DT_Validate_when_apply_Preset_Discount() {
        LoggerHelper.setTestName("CTR-T86867 GATRT-16149 [SES-22530] -POS DT- Validate when apply Preset Discount");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.orderRecallScreenUIValidation();
        payment.selectContinueToPaymentDT();
        payment.clickDiscountButton();
        payment.tenderScreenDiscountUI();
        payment.addAmountOrPercentDiscount("percent-10");
        payment.cashierButton();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"}, priority = 1000)
    public void CTR_T87091_GATRT_15704_DT_invalid_loyalty_code_on_mobile_order_recall_search_text_box() {
        LoggerHelper.setTestName("CTR_T87091_GATRT_15704_[SES-26652]_Validate Message: â€˜Invalid code. Please try again.â€™ should be displayed when entering invalid loyalty code on mobile order recall search text box");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.clickEnterMobileLoyaltyCodeButton();
        mobileOrder.enterInvalidLoyaltyCode("1234", true);
        mobileOrder.validateInvalidLoyaltyCodeErrorMessage();
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        mobileOrder.validateCancelOrderOnRecallOrderPage();
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

	@Test(timeOut = 300000, groups = {"Screen1"})
	public void CTR_T86146_GATRT_15575_Validate_that_Selection_Required_button_should_navigate_to_the_required_selection_of_the_selected_item_or_bundle_or_the_item_nearest_to_the_top_of_the_sales_panel() {
		LoggerHelper.setTestName("CTR-T86146 GATRT-15575 [SES-22030][AC#1] Validate that Selection Required button should navigate to the required selection of the selected item/bundle or the item nearest to the top of the sales panel");
		navigate.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectHappyMeal();
		order.selectHamburgerHappyMeal();
		customization.validateSelectionsRequired();
		order.selectToyButton();
        order.selectHappyMealDrink("DASANI Bottled Water","Bottled");
		payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
		//navigate.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// navigate.navigateToOrderTakingDT();
	}

	@Test(timeOut = 300000, groups = { "Customization" })
	public void CTR_T86440_GATRT_15600_Validate_that_selecting_a_size_on_the_bundle_review_page_updates_only_the_size_of_the_associated_items_without_changing_the_overall_meal_size() {
		LoggerHelper.setTestName("CTR-T86440 - GATRT-15600 - [SES-24056][AC#1&2]-Validate that selecting a size on the bundle review page updates only the size of the associated items, without changing the overall meal size");
		navigate.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac", "Sandwiches");
		order.makeMeal();
		order.clearSelectedChoice();
		order.selectProduct("Coke","Drinks");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Medium", "Medium", "Coke");
        order.validateOrderLineItems(Arrays.asList("Big Mac", "Medium Coke", "Medium French Fries"));
        customization.selectDrinkSizeAndValidateOnSalesPanel("Large", "Large", "Coke");
//		page.selectDrinkSize("Large");
		order.selectFriesSize("Large");
        order.validateOrderLineItems(Arrays.asList("Big Mac", "Large Coke", "Large French Fries"));
		payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
		//navigate.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// navigate.navigateToOrderTakingDT();
	}

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T86437_GATRT_15597_POS_DT_Validate_that_clicking_on_the_meal_header_navigates_to_bundle_review_page() {
        LoggerHelper.setTestName("CTR-T86437_GATRT-15597_POS_DT_Validate_that_clicking_on_the_meal_header_navigates_to_bundle_review_page");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Lunch");
        order.selectProduct("Big Mac", "Sandwiches");
        order.clickMakeAMeal();
        order.selectDrink();
        screen.validateBundleReviewPageOfMealHeader("Big Mac Meal");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86756_GATRT_15613_POS_DT_Validate_unsuccessful_order_payment_through_debit_or_credit_card() {
        LoggerHelper.setTestName("CTR-T86756_GATRT-15613_POS_DT_Validate_unsuccessful_order_payment_through_debit_or_credit_card");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Lunch");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectValidDrinkForMeal("Coke");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.validateCardPaymentPopup();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Payment" })
    public void CTR_T86866_GATRT_16148_POS_DT_Validate_when_apply_Custom_Amount_Discount() {
        LoggerHelper.setTestName("CTR-T86866 GATRT-16148 [SES-24667] POS DT - Validate when apply Custom Amount Discount");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.orderRecallScreenUIValidation();
        payment.selectContinueToPaymentDT();
        payment.clickDiscountButton();
        payment.tenderScreenDiscountUI();
        payment.addAmountOrPercentDiscount("percent-custom", "7");
        payment.cashierButton();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Customization"})
    public void CTR_T102538_GATRT_16187_POS_DT_Validate_if_alignment_of_product_item_customization_list_and_total_is_proper_on_order_recall_screen() {
        LoggerHelper.setTestName("CTR-T102538 GATRT-16187 [SES-30144] - POS DT - Validate if alignment of product item, customization list and total is proper on order recall screen");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Coke", "Drinks");
        customization.validatedRemoveItemButtonIsEnabled();
        payment.confirmAndSubmitOrder(false);
        screen.submitOrderPopupMsg();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Customization1" })
    public void CTR_T99293_GATRT_16165_DT_Validate_Product_Name_Displayed_After_Removing_Customizations() {
        LoggerHelper.setTestName("CTR-T99293 - [SES-24640] - GATRT-16165 Next - Validate Product name should be displayed instead of qty stepper when removing all customizations.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProductWithoutSubProductORChoices("10 pc. Chicken McNuggets");
        order.sauceHoneyMustardPacket();
        customization.validateMinusButtonDisabledWhenQuantityZero();
        order.selectProduct("Ketchup Packet", "Other", "Lunch", "2");
        order.selectCategory("McCaf");
        order.selectProduct("Premium Roast Coffee");
        customization.selectCustomization("Item", "Add", "ADD", "Cream");
        customization.removeCustomizationAndValidateStepperRemoved("Cream");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.expandBagOnOrderRecall();
        screen.validateItemsOnBagOnOrderRecall("10 McNuggets, 2 Ketchup Packet, S Premium Roast");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

	@Test(timeOut = 300000, groups = {"Mobile"})
	public void  CTR_T87063_GATRT_15698_Verify_that_order_which_is_recalled_and_completed_cannot_be_recalled_again() {
		LoggerHelper.setTestName("CTR_T87063_GATRT_15698_[SES-25964]_Verify_that_order_which_is_recalled_and_completed_cannot_be_recalled_again");
		mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
		navigate.launchURL("OT");
		navigate.selectLane("Lane 1");
		mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
		mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
		//navigate.navigateToOrderRecall();
		mobileOrder.validateCancelOrderOnRecallOrderPage();
		mobileOrder.finalizeMobileOrderPaymentDT();
        navigate.launchURL("OT");
        navigate.navigateToOrderTakingDT();
		navigate.selectLane("Lane 1");
		mobileOrder.clickEnterMobileLoyaltyCodeButton();
		mobileOrder.validateRecalledMobileOrder();
		mobileOrder.closeLoyaltyCodePopup();
	}

	@Test(timeOut = 300000, groups = {"PlacingOrder1"})
	public void  CTR_T86197_GATRT_15584_Validate_that_bottle_deposit_amount_should_increase_if_increasing_the_quantity_of_eligible_items() {
		LoggerHelper.setTestName("CTR_T86197_GATRT_15584_[SES-22049]_Validate that bottle deposit amount should increase if increasing the quantity of eligible items");
		navigate.launchURL("OT");
		navigate.selectLane("Lane 1");
		order.selectProduct("Big Mac", "Sandwiches");
		order.selectCategory("Drinks");
		order.selectProduct("DASANI Bottled Water");
		order.getProductPriceAfterDrinkSelectionAndValidate();
		order.productQuantity("2");
		customization.clickOnQuantityStepper();
		order.getProductPriceAfterDrinkSelectionAndValidate();
		payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
		//navigate.navigateToOrderRecall();
		payment.selectContinueToPaymentDT();
		payment.payWithExactCash();
		// navigate.navigateToOrderTakingDT();
	}

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T87105_GATRT_15713_Validate_System_Show_Invalid_Loyalty() {
        LoggerHelper.setTestName("CTR-T87105 - GATRT-15713 : [SES-24059] Validate that system shows error for invalid loyalty code and does not proceed");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        mobileOrder.clickMyMMenuButton();
        mobileOrder.validateLoyaltyMobileOrderModel(false,false);
        mobileOrder.enterLoyaltyCodeFromTenderScreen("1234");
        mobileOrder.validateLoyaltyMobileOrderModel(true,false);
        screen.closeLoyaltyCodePopupFromTenderScreen();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Popup" })
    public void CTR_T87148_GATRT_15729_Validate_Invalid_Message_Displayed_Trying_Promo_With_Single_Item() {
        LoggerHelper.setTestName("CTR-T87148 - GATRT-15729 : [SES-25806][DT Order]Validate invalid action message should be displayed when trying to promo order with single item");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(1);
        order.selectFirstPromoItemList();
        order.validateInvalidActionPromoPopupAndClickOk();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Customization"})
    public void  CTR_T86196_GATRT_15583_Validate_that_correct_bottle_deposit_amount_should_be_display_on_sales_panel_for_items_which_are_eligible_for_deposit_fee() {
        LoggerHelper.setTestName("CTR_T86196_GATRT_15583_Validate that correct bottle deposit amount should be display on sales panel for items which are eligible for deposit fee");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectCategory("Drinks");
        order.selectProduct("DASANI Bottled Water");
        order.getProductPriceAfterDrinkSelectionAndValidate();
        customization.validateCustomizationNotDisplayed();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T99155_Validate_SubCategories_Displayed_Under_TopLevel_Categories() {
        LoggerHelper.setTestName("CTR-T99155,GATRT 16160 Validate all sub-categories are displayed below their top level category");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        screen.validateMenuCategoriesAndSubCategories();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T86534_Validate_RMHC_Donation_Prompt_On_Order_Recall() {
        LoggerHelper.setTestName("CTR-T86534 ,GATRT 16130 Validate RMHC donation prompt reappears with additional donation options on order recall from DT");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(true);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.validateRMHCDonationPromptAndOptions();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T86533_GATRT_16129_Validate_Void_RMHC_Donation_Line() {
        LoggerHelper.setTestName("CTR-T86533 ,GATRT 16129 Validate donation line item can be voided after adding RMHC donation to order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmOrder(true);
        payment.validateRMHCDonationOnSalesPanel();
        screen.selectModifyOrderDTOnOrderTakingScreen();
        order.selectProductFromOrderItemList("Donation");
        order.voidItem("Donation");
        order.validateSalesPanelWithVoidItems();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Customization"})
    public void CTR_T85899_GATRT_16105_Validate_reset_button_clears_selected_grill_items_and_restores_default_item() {
        LoggerHelper.setTestName("CTR-T85899_GATRT-16105_[SES-23105][AC#2 and AC#1]- Validate Reset button should clear all the selected grill items and restore the item with default");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.selectCustomization("Item", "Add", "ADD", "3 Half Strips Bacon");
        customization.selectCustomization("Item", "Add", "EXTRA",  "Pickle");
        customization.clickResetButton();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "PlacingOrder1" })
    public void CTR_T86902_GATRT_15643_DT_Verify_No_Reminder_Alert_When_Valid_Drink_Selected_For_Value_Meal() {
        LoggerHelper.setTestName("CTR-T86902 GATRT-15643 [SES-22530][AC#2] - Next - POS DT - Verify that no reminder alert is displayed when a valid drink is selected for a Value Meal");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac Meal", "Meals", "Lunch", "1");
        order.selectProduct("Minute Maid Orange Juice", "Drinks");
        order.selectProduct("DASANI Bottled Water", "Drinks");
        order.selectProduct("Premium Roast Coffee", "McCaf");
        order.selectProduct("Hot Fudge Sundae", "Sweets");
        order.validateNoReminderAlertDisplayed();
        payment.confirmAndSubmitOrder(false);
        screen.submitOrderPopupMsg();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Customization"})
    public void CTR_T86121_GATRT_16114_Validate_Customization_Section_Hidden_When_No_Grill_Options() {
        LoggerHelper.setTestName("CTR-T86121 ,GATRT-16114 [SES-21506][AC#1]-Validate that customization section should be hidden when no grill options are available");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("DASANI Bottled Water", "Drinks");
        order.selectProduct("Tangy BBQ Dipping Sauce", "Other", "Lunch", "1");
        customization.validateCustomizationNotDisplayed();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T86798_GATRT_15619_Validate_the_order_displayed_on_the_Order_Recall_screen_after_being_stored() {
        LoggerHelper.setTestName(
                "CTR-T86798-GATRT-15619_[SES-26012][AC#1]_[Order Recall]Next_Validate quantity of the required selection choices is displayed on Customization and sales panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Hamburger");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.validateOrderDetailsOnRecallScreen("Big Mac, Hamburger");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void  CTR_T87061_GATRT_15696_Verify_That_Clicking_Confirm_Order_Displays_The_Order_Summary() {
        LoggerHelper.setTestName("CTR-T87061 GATRT_15696 [SES-25964] Verify that clicking Confirm Order displays the order summary.");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.validateCancelOrderOnRecallOrderPage();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86139_GATRT_16119_Validate_Error_Message_When_Removing_Only_Item_From_Sales_Panel() {
        LoggerHelper.setTestName("CTR-T86139 ,GATRT-16119 [SES-23795] [AC#1]- Next - POS DT - Validate error message when crew member tries to remove only item from sales panel");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.clickRemoveItemAndValidateMessage();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T99290_GATRT_16164_POS_DT_Validate_When_multi_order_is_selected_on_DTOT_it_is_asking_for_lane_to_be_selected_again() {
        LoggerHelper.setTestName("CTR-T99290 GATRT-16164 [SES-29816] -POS DT - When multi-order is selected on DTOT it is asking for lane to be selected again.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        screen.validateMultiOrderStateOff();
        screen.selectMultiOrder();
        screen.validateMultiOrderStateOn();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T99346_GATRT_16166_POS_DT_Validate_DisplayOfSubsetItemsWithMoreItemsIndicatorWhenExpandingLargeRecalledOrder() {
        LoggerHelper.setTestName("CTR-T99346 GATRT-16166 [SES-29846] - Next - Display subset of items and More items indicator when expanding a large recalled order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "Lunch", "1");
        order.selectProduct("Bacon Quarter Pounder with Cheese", "Sandwiches", "Lunch", "1");
        order.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        order.selectProduct("Cheeseburger", "Sandwiches", "Lunch", "1");
        order.selectProduct("Bacon Cheeseburger", "Sandwiches", "Lunch", "1");
        order.selectProduct("McDouble", "Sandwiches", "Lunch", "1");
        order.selectProduct("McChicken", "Sandwiches", "Lunch", "1");
        order.selectProduct("Daily Double", "Sandwiches", "Lunch", "1");
        order.selectProduct("Coke", "Drinks", "Lunch", "1");
        order.selectProduct("Diet Coke", "Drinks", "Lunch", "1");
        order.selectProduct("Sprite", "Drinks", "Lunch", "1");
        order.selectProduct("Root Beer", "Drinks", "Lunch", "1");
        order.selectProduct("Fanta Orange", "Drinks", "Lunch", "1");
        order.selectProduct("Lemonade", "Drinks", "Lunch", "1");
        order.selectProduct("Water", "Drinks", "Lunch", "1");
        order.selectProduct("Hot Tea", "Drinks", "Lunch", "1");
        order.selectProduct("Lemon", "Other", "Lunch", "1");
        order.selectProduct("Ketchup Packet", "Other", "Lunch", "1");
        order.selectProduct("Coffee Stirrer", "Other", "Lunch", "1");
        order.selectProduct("Sugar Packet", "Other", "Lunch", "1");
        order.selectProduct("Spicy Buffalo", "Other", "Lunch", "1");
        order.selectProduct("Grape Jam", "Other", "Lunch", "1");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        screen.expandBagOnOrderRecall();
        screen.validateBagDetailsMoreItemsISDisplayed();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T87101_GATRT_15710_Verify_Clicking_Loyalty_Icon_Open_And_Close_Correctly() {
        LoggerHelper.setTestName("CTR-T87101 - GATRT-15710 : [SES-24059] Verify that clicking the Loyalty icon opens the modal and it closes correctly");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        mobileOrder.clickMyMMenuButton();
        mobileOrder.validateLoyaltyMobileOrderModel(false, false);
        mobileOrder.clickOnLoyaltyMobileOrderOverlay();
        mobileOrder.validateLoyaltyMobileOrderModel(false, false);
        screen.closeLoyaltyCodePopupFromTenderScreen();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87141_GATRT_15725_DT_Validate_Promo_Item_Mode_Blocks_Sales_Menu_And_Disables_Apply_Promo() {
        LoggerHelper.setTestName("CTR-T87141 GATRT-15725 [SES-25806] DT - Validate that clicking 'Promo Item' in the Order Menu switches the system to Promo Item mode and disables Main Sales Menu interactions");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "Lunch", "1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(2);
        order.selectFirstPromoItemList();
        order.validateSelectedPromoItemOnSalesPanel("1");
        order.promotionItemOnSalesPanel("1", "Big Mac");
        order.validatePromoPriceTag();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T87116_GATRT_15718_Validate_completing_mobile_order_as_Multi_order() {
        LoggerHelper.setTestName("CTR-T87116_GATRT-15718_[SES-25965]_Validate completing mobile order as Multi-order");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        screen.selectMultiOrder();
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.validateCancelOrderOnRecallOrderPage();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void  CTR_T87062_GATRT_15697_Verify_That_Clicking_Submit_Order_Recalls_The_Mobile_Order_And_Displays_Success_Messages() {
        LoggerHelper.setTestName("CTR-T87062 GATRT_15697 [SES-25964] Verify that clicking Submit Order recalls the mobile order and displays success messages.");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        mobileOrder.validateMobileOrderSubmittedMsg();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.validateCancelOrderOnRecallOrderPage();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T99992_GATRT_16171_Validate_BigMac_And_Breakfast_Customization_With_Two_Different_Grill_Groups() {
        LoggerHelper.setTestName("CTR-T99992 [SES-23591]  GATRT 16171 Next - POS DT - Validate the user is able to customize a Big Mac and Breakfast Sandwich  with two different grill groups");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.validateCustomizationPanel("No", false, true, true, true);
        customization.selectCustomization("Item", "No", "NO", "Pickle");
        customization.selectCustomization("Item", "Add", "EXTRA", "American Cheese");
        order.selectDaypart("Breakfast");
        order.selectProduct("Egg McMuffin", "Sandwiches");
        customization.validateCustomizationPanel("No", false, false, true, true);
        customization.selectCustomization("Item", "No", "NO", "Butter");
        customization.selectCustomization("Item", "Add", "EXTRA", "Round Egg");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T86439_GATRT_15599_Customize_Meal() {
        LoggerHelper.setTestName("CTR-T86439 GATRT-15599 [SES-24056][AC#2]Validate that the user is able to customize a meal and successfully submit the order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.clickMakeAMeal();
        screen.validateSmartReminderAlertForMissingChoice();
        order.selectCoke();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T104378_GATRT_16202_DT_Mobile_Order_Not_Showing_On_FC() {
        LoggerHelper.setTestName("CTR-T104378 GATRT-16202 [SES-28550]Validate that DT paid mobile order should not show on staging area on FC register");
        mobileOrder.injectMobileOrder("storeOrder","ProdInfo_CTR_T104378.xml");
        navigate.launchURL("FC");
        mobileOrder.validateDTOrderNotRoutedToFC();
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("S Root Beer", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Screen1" })
    public void CTR_T102969_GATRT_16192_Validate_putting_one_product_of_specific_size_into_outage_does_not_affect_the_products_other_dimensions() {
        LoggerHelper.setTestName("CTR-T102969 - GATRT-16192 : Validate putting one product of specific size into outage does not affect the product's other dimensions");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        screen.validateGrayedOutProduct("McCrispy Meal");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87005_GATRT_15669_On_the_fly_promotion_McPick_2_for_$5_should_be_applied_When_item_Quantity_Matches_Condition() {
        LoggerHelper.setTestName("CTR-T87005 GATRT-15669 [SES-22343] On the fly promotion McPick 2 for $5 should be applied When item Quantity Matches Condition");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Big Mac");
        promotion.validateMcPickPromotionStructure("McPick 2 for $5");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }
    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T99178_GATRT_16162_Sesame_Not_Allow_To_Recall_Order_In_Progress() {
        LoggerHelper.setTestName("CTR-T99178 - GATRT-16162 : [SES-29816] - Next - Sesame should not allow to recall the mobile order when order is in progress");
        mobileOrder.injectMobileOrder("storeOrder","ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        navigate.clickOnMyMButtonAndRefreshButton();
        screen.validateErrorMessageOrderInProgressAndClickOk();
        mobileOrder.clickMyMMenuButton();
        mobileOrder.clickOnMobileCodeOnLoyaltyModel();
        screen.validateErrorMessageOrderInProgressAndClickOk();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        navigate.launchURL("OT");
        navigate.navigateToOrderTakingDT();
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T87115_GATRT_15717_Validate_Mobile_Recall_Code_Screen_Open_Correctly() {
        LoggerHelper.setTestName("CTR-T87115 - GATRT-15717 : [ses-26014][DT] Validate Mobile Order Recall & Code Entry screen should open correctly after lane selection and button click");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        mobileOrder.clickMyMMenuButton();
        navigate.validateLaneSelectionPopUp();
        navigate.clickCloseLaneSelectionPopUpButton();
        mobileOrder.clickEnterMobileOrLoyaltyCodeButton();
        navigate.clickCloseLaneSelectionPopUpButton();
        navigate.selectLane("Lane 1");
        mobileOrder.clickMyMMenuButton();
        mobileOrder.closeLoyaltyCodePopup();
        navigate.selectLane("Lane 2");
        mobileOrder.clickMyMMenuButton();
        mobileOrder.closeLoyaltyCodePopup();
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T86195_GATRT_15582_Replace_Choices_For_Meal() {
        LoggerHelper.setTestName("CTR-T86195 GATRT-15582 [SES-23252][AC#2]-Validate that crew member should be able to update /change side items for value meal using replace button(Side choice button in current POS)");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac Meal");
        order.clickOnReplaceButtonForSides();
        order.selectSubProductORChoices();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T87245_GATRT_15758_Validate_Finalized_Order_Popup_Is_Closed_When_Choosing_Close_Option_From_Modal_Screen() {
        LoggerHelper.setTestName("CTR-T87245 GATRT-15758 [SES-26825][AC#1] Validate finalized order popup is closed when choosing close option from modal screen");
        mobileOrder.injectMobileOrder("storeOrder","LinkedPaymentProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 2");
        mobileOrder.enterMobileCodeAndSubmitOrder("M Coke", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.validateCancelOrderOnRecallOrderPage();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Payment" })
    public void CTR_T86127_GATRT_16116_POS_DT_Validate_when_apply_Custom_Discount() {
        LoggerHelper.setTestName("CTR-T86127 GATRT-16116 [SES-24640]  POS DT - Validate when apply Custom % Discount");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.orderRecallScreenUIValidation();
        payment.selectContinueToPaymentDT();
        payment.clickDiscountButton();
        payment.tenderScreenDiscountUI();
        payment.addAmountOrPercentDiscount("percent-10");
        payment.cashierButton();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T87270_GATRT_15765_Validate_Finalized_Order_Popup_Is_Closed_When_Clicking_On_X_On_The_Finalize_Order_Modal() {
        LoggerHelper.setTestName("CTR-T87270 GATRT_15765 [SES-26825][AC#2] Validate finalized order popup is closed when clicking on â€˜Xâ€™ on the Finalize Order modal");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.validateByClickingOnXButtonOnRecallOrderPage();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T104347_GATRT_16201_Validate_that_Delivery_order_are_not_routing_to_FCorDT_MyM_order_recall_screen() {
        LoggerHelper.setTestName("CTR-T104347_GATRT-16201_Validate that Delivery order are not routing to FC/DT MyM order recall screen");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfoDeliveryOrder.xml");
        navigate.launchURL("OT");
        mobileOrder.clickEnterMobileOrLoyaltyCodeButton();
        navigate.validateLaneSelectionPopUp();
        navigate.selectLaneFromPopUpWindow("Lane 1");
        mobileOrder.validateRecalledMobileOrder();
        screen.closeLoyaltyCodePopupFromTenderScreen();
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T99348_GATRT_16167_DT_Mobile_Order_Code_Displays_Order_Summary() {
        LoggerHelper.setTestName("CTR-T99348 GATRT-16167 [SES-29445] - Next - POS DT - Validate mobile order code displays order summary");
        mobileOrder.injectMobileOrder("storeOrder","ProdInfo.xml");
        navigate.launchURL("FC");
        mobileOrder.validateDTOrderNotRoutedToFC();
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T100309_GATRT_16174_DT_OfferDetails_Should_Display_When_Injected_Order_WithOffer()  {
        LoggerHelper.setTestName("CTR-T100309 GATRT-16174 [SES-29376] - Offer details and available items should be displayed on OT staging area when order has offer and all available items");
        mobileOrder.injectMobileOrder("storeOrder","ProdInfo_CTR_T104378.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("S Root Beer", true);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T100342_GATRT_15819_Validate_zero_price_offer_applied_for_GMA_reward_orders_at_DT_CS() {
        LoggerHelper.setTestName("CTR-T100342_GATRT-15819_[SES-25962]_Validate zero-price offer applied for GMA reward orders at DT CS");
        mobileOrder.injectMobileOrder("storeOrder", "Zero_Price_CTR_T100342.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.validateRefreshIconOnMobileOrder();
        mobileOrder.enterMobileCodeAndSubmitOrder("1 S Root Beer",true);
        mobileOrder.submitMobileOrderAndValidate();
        mobileOrder.validateZeroPriceOfferApplied("McPlay FREE any size Soft Drink, no purchase necessary Offer Description: Valid 1x/day");
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        mobileOrder.finalizeMobileOrderPaymentDT();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Customization"})
    public void CTR_T85902_GATRT_16107_Validate_Reset_Button_Disabled_Until_Customization_Completed() {
        LoggerHelper.setTestName("CTR-T85902 GATRT-16107 [SES-23105][AC#1,AC#2] Validate that reset button should be disabled until customization is completed");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        screen.validateResetButtonDisabled();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T85911_GATRT_16108_Validate_Selected_Item_Should_Retain_After_Lane_Confirmation() {
        LoggerHelper.setTestName("CTR-T85911 GATRT-16108 [SES-23916] - Next - POS DT - Validate selected item is retained after lane confirmation");
        navigate.launchURL("OT");
        order.selectBigMac();
        navigate.validateLaneSelectionPopUp();
        navigate.selectLaneFromPopUpWindow("Lane 1");
        order.selectProduct("Quarter Pounder with Cheese");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        navigate.launchURL("OT");
        navigate.validateLaneNotSelected();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T87093_GATRT_15705_Validate_Mobile_Order_Preview_Is_Displayed_With_Order_Details_On_Mobile_Order_Screen_Single_Column() {
        LoggerHelper.setTestName("CTR-T87093 GATRT-15705 [SES-26060][AC#1] Validate mobile order preview is displayed with order details on the Mobile Order screen - Single Column");
        mobileOrder.injectMobileOrder("storeOrder","ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.clickOnMyMAndSubmitOrder("Qtr Cheese");
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T85914_SES_23291_Validate_Categories_Displayed_Based_On_Selected_Day_Part() {
        LoggerHelper.setTestName("CTR-T85914 [SES-23291]- Validate that categories are displayed based on the selected day part and the products configured for that day part");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Breakfast");
        screen.validateDaypartDisplayed("Breakfast");
        order.validateCategoryVisible("Drinks", true);
        order.validateCategoryVisible("Dessert", false);
        order.selectDaypart("Lunch");
        screen.validateDaypartDisplayed("Lunch");
        order.validateProductCountConsistencyBetweenDayparts("Breakfast", "Lunch");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
//        navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
//        navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T99041_GATRT_16153_Validate_Selecting_Item_Quantities_Using_Quantity_Shortcut_Bar() {
        LoggerHelper.setTestName("CTR-T99041 [SES-27249] GATRT-16153 - Next - POS DT - Validate selecting item quantities using the Quantity shortcut bar");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.productQuantity("2");
        order.selectBigMac();
        order.validateQuantityResetAfterProductSelection();
        order.productQuantity("3");
        order.selectQuarterPounderWithCheese();
        order.validateQuantityResetAfterProductSelection();
        order.selectProductFromOrderItemList("Big Mac");
        customization.validateProductCountUpdated("Big Mac", "2");
        order.validateQuantityResetAfterProductSelection();
        order.selectProductFromOrderItemList("Quarter Pounder with Cheese");
        customization.validateProductCountUpdated("Quarter Pounder with Cheese", "3");
        order.validateQuantityResetAfterProductSelection();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Screen1" })
    public void CTR_T86477_GATRT_15608_Validate_that_pressing_anywhere_on_an_item_row_navigates_to_the_editpage_for_that_item_and_displays_the_Customize_section() {
        LoggerHelper.setTestName("CTR-T86477 GATRT-15608 [SES-24056]  Validate that pressing anywhere on an item row navigates to the edit page for that item and displays the Customize section");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.validateCustomizeSectionDisplayed();
        order.clickMakeAMeal();
        screen.validateSmartReminderAlertForMissingChoice();
        order.selectCoke();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = { "PlacingOrder1" })
    public void CTR_T86143_GATRT_15572_Validate_Remove_Multiple_Items() {
        LoggerHelper.setTestName("CTR-T86143 GATRT-15572 [SES-23795] [AC#3]- Next - POS DT - Validate crew member is able to remove multiple items individually");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.clickMakeAMeal();
        //TODO: Testcases Steps need to be updated in CTR according to Postmvp
        //customization.validateCustomizeSectionDisplayed();
        screen.validateSmartReminderAlertForMissingChoice();
        order.selectCoke();
        order.selectProduct("Vanilla Shake");
        //TODO: Step 4 mentioned About Surcharge Validation but Functionality is yet to implement
        order.selectProductFromOrderItemList("Vanilla Shake");
        order.voidItem("Vanilla Shake");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        order.selectProductFromOrderItemList("Big Mac");
        order.voidItem("Big Mac");
        order.validateSalesPanelWithVoidItems();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
//        navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
//        navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T102498_GATRT_16186_DT_OfferDetails_Should_Display_When_Injected_Order_WithOffer()  {
        LoggerHelper.setTestName("CTR-T102498 GATRT-16186 [SES-20926] - Validate offer details and product prices display correctly on Order Recall screen");
        mobileOrder.injectMobileOrder("storeOrder","CTR_102498_ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("S Root Beer", true);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
//        navigate.navigateToOrderRecall();
        mobileOrder.finalizeMobileOrderPaymentDT();
//        navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Customization" }, priority = 1000)
    public void CTR_T86476_GATRT_16122_Validate_Edit_recalled_order_through_Tender_screen() {
        LoggerHelper.setTestName("CTR-T86476 - GATRT-16122 - [SES-24045]-Validate Edit recalled order through Tender screen");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.makeMeal();
        order.clearSelectedChoice();
        order.selectProduct("Coke","Drinks");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Medium", "Medium", "Coke");
        order.validateOrderLineItems(Arrays.asList("Big Mac", "Medium Coke", "Medium French Fries"));
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
//        navigate.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        order.removeMealItemFromChoice("Medium Coke");
        order.selectProduct("Sprite", "Drinks");
        payment.continueToPaymentAndConfirm(false);
//        navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Screen1" })
    public void CTR_T85915_GATRT_16111_Validate_the_Category_Display_When_All_Products_Are_in_Outage_State() {
        LoggerHelper.setTestName("CTR-T85915 - GATRT-16111 : Validate the Category Display When All Products Are in Outage State");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectDaypart("Breakfast");
        screen.validateGrayedOutProduct("Sausage McMuffin with Egg");
        order.selectDaypart("Lunch");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void  CTR_T99151_GATRT_16158_Previous_order_details_should_not_be_displayed_on_the_submit_order_when_it_is_not_a_multi_order() {
        LoggerHelper.setTestName("CTR-T99151 GATRT_16158 [SES-29906] - Next - Previous order details should not be displayed on the submit order when it is not a multi-order");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.verifyPreviousOrderDisplayOnMobileOrderScreen();
        navigate.launchURL("CS");
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void  CTR_T99049_GATRT_16155_Refresh_button_links_should_work_as_expected_when_entering_characters_into_the_search_box_and_attempt_to_refresh_the_list() {
        LoggerHelper.setTestName("CTR-T99049 GATRT_16155 [SES-29906] - [SES-29881] - Next - Refresh button/links should work as expected when entering characters into the search box and attempt to refresh the list");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1"); //Steps-1
        mobileOrder.verifyLoyaltyCodeScenarios();
        mobileOrder.verifyPreviousOrderDisplayOnMobileOrderScreen();
        navigate.launchURL("CS");
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T86863_GATRT_15635_Validate_that_meal_is_added_automatically_when_size_is_selected_previously() {
        LoggerHelper.setTestName("CTR-T86863 GATRT-15635 [SES-24317][AC#1]-Validate that meal is added automatically when size is selected previously");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectSize("L");
        order.selectProduct("Big Mac");
        order.selectDrinkSize("Large");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void  CTR_T87165_GATRT_15738_Verify_that_tapping_the_summary_in_the_dialog_expands_bag_details() {
        LoggerHelper.setTestName("CTR_T87165_GATRT_15738_Verify_that_tapping_the_summary_in_the_dialog_expands_bag_details");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo_Customize.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("SauEgg McMuffin", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        screen.expandBagOnOrderRecall();
        screen.validateItemsOnBagOnOrderRecall("Sausage Egg McMuffin, Sausage, American Cheese, Round Egg");
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T86140_GATRT_16120_Validate_Crew_Member_Is_Able_To_Remove_Single_Item_From_Order() {
        LoggerHelper.setTestName("CTR-T86140 GATRT-16120 [SES-23795] [AC#2]- Next - POS DT - Validate crew member is able to remove single item from an order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Coke", "Drinks");
        customization.validatedRemoveItemButtonIsEnabled();
        order.selectProductFromOrderItemList("Coke");
        order.voidItem("Coke");
        order.validateSalesPanelWithVoidItems();
        order.clickRemoveItemAndValidateMessage();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        order.validateVoidedItemNotDisplayedOnRecall("Coke");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86191_GATRT_15579_Validate_Crew_Member_Able_To_Remove_Product_After_Reaching_Daily_Reduction_Limit() {
        LoggerHelper.setTestName("CTR-T86191-GATRT-15579 - [SES-23795][AC#5] - Next - POS DT - Validate crew member is able to remove product after reaching daily reduction limit");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        order.selectProduct("Cheeseburger", "Sandwiches");
        order.selectProduct("Coke", "Drinks");
        order.selectProduct("Hamburger", "Sandwiches");
        order.selectProductFromOrderItemList("Big Mac");
        order.voidItem("Big Mac");
        order.selectProductFromOrderItemList("Quarter Pounder with Cheese");
        order.voidItem("Quarter Pounder with Cheese");
        order.selectProductFromOrderItemList("Cheeseburger");
        order.voidItem("Cheeseburger");
        navigate.validateRemoveItemWithManagerAuth();
        order.validateSalesPanelWithVoidItems();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T87059_GATRT_15694_Validate_Sales_Panel_Reflects_Correct_Quantity_When_Switching_Between_Items() {
        LoggerHelper.setTestName("CTR-T87059 GATRT-15694 [SES-27756][AC#4] - Next - POS DT - Validate sales panel reflects correct quantity when switching between multiple items");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Premium Roast Coffee", "McCaf");
        customization.selectCustomizationWithQuantity("Add", "ADD", "4", "Cream");
        order.validateQuantityResetAfterProductSelection();
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "2");
        order.selectProduct("Cheeseburger", "Sandwiches", "Lunch", "4");
        order.selectProductFromOrderItemList("Premium Roast Coffee");
        customization.validateCurrentItemOnCustomizationPanel("Premium Roast Coffee");
        customization.validateProductCountUpdated("Premium Roast Coffee", "1");
        order.selectProductFromOrderItemList("Big Mac");
        customization.validateCurrentItemOnCustomizationPanel("Big Mac");
        customization.validateProductCountUpdated("Big Mac", "2");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization1"})
    public void CTR_T87051_GATRT_15690_Validate_Selected_Quantity_Reflected_From_Control_Bar() {
        LoggerHelper.setTestName("CTR-T87051 GATRT-15690 [SES-27756][AC#1] - Next - POS DT - Validate selected quantity is reflected from Control bar");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Premium Roast Coffee", "McCaf");
        order.productQuantity("4");
        customization.selectCustomization("Item", "Add", "ADD 4", "Cream");
        order.validateQuantityResetAfterProductSelection();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, priority = -1,groups = {"PlacingOrder1"})
    public void CTR_T104380_GATRT_16204_Validation_Swap_Text_On_KVS() {
        LoggerHelper.setTestName("CTR-T104380 GATRT-16204 [SES-28163]Validate Swap text should display on the KVS cell when a second order is paid first out of two orders.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        payment.confirmAndSubmitOrder(false);
        navigate.selectLane("Lane 1");
        order.selectProduct("Cheeseburger", "Sandwiches", "Lunch", "1");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        kvs.validateRecallSecondOrderFirst(2);
        kvs.kvsValidateGeneralInformation("OT", "DTR", "Paid");
        kvs.validateSwapTextForMultipleRecalls( "OT", "DTR","Swap");
        //TODO: Re-enable the server order configuration after the connectivity issue is fixed.
       //kvs.serveOrder("dtr");
        kvs.kvsValidateGeneralInformation("OT", "DTP", "Paid");
        //TODO: Re-enable the server order configuration after the connectivity issue is fixed.
       // kvs.serveOrder("dtp");
        //navigate.launchURL("OT");
        //navigate.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T86821_GATRT_15620_Validate_Mobile_Order_Preview_Is_Displayed_On_The_Mobile_Order_Screen_Single_Column(){
        LoggerHelper.setTestName("CTR-T86821 GATRT-15620 [SES-26060][AC#1][Mobile Order]- Validates mobile order preview is displayed on the Mobile Order screen - Single Column");
        mobileOrder.injectMobileOrder("storeOrder","ProdInfo.xml");
        navigate.launchURL("OT");
        mobileOrder.validateEnterMobileCodeWhenNoActiveOrder();
        navigate.selectLane("Lane 2");
        mobileOrder.clickOnMyMAndSubmitOrder("Qtr Cheese");
        mobileOrder.submitMobileOrderAndValidate();
        mobileOrder.validateMobileOrderSubmittedMsg();
        navigate.launchURL("CS");
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T87085_GATRT_15701_Validate_Crew_Able_Enter_Mobile_Code() {
        LoggerHelper.setTestName("CTR-T87085 - GATRT-15701 : [SES-26652][Mobile Order]-Validate crew should be able to enter mobile order code on mobile recall page through keyboard");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

    @Test(timeOut = 300000, groups = {"Mobile"})
    public void CTR_T87064_GATRT_15699_Verify_Submit_Mobile_Order_Displays_Success_Messages_In_Dark_Mode() {
        LoggerHelper.setTestName("CTR-T87064 - GATRT-15699 : [SES-25964] Verify that clicking Submit Order recalls the mobile order and displays success messages. [Dark Mode]");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        screen.validateDarkTheme();
        navigate.navigateToDTOrderTakingFromPagePreference();
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        mobileOrder.finalizeMobileOrderPaymentDT();
        navigate.navigateToPagePreferences();
        screen.defaultTheme();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T85918_GATRT_16113_Next_POS_DT_Validate_Finalize_Paid_Order() {
        LoggerHelper.setTestName("CTR-T85918 GATRT-16113 [SES-20925] - Next - POS DT - Validate Finalize Paid Order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        screen.submitOrderPopupMsg();
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T103051_GATRT_16194_Validate_Removing_Items_With_Stepper_Decrease_Current_Item() {
        LoggerHelper.setTestName("CTR-T103051 - GATRT-16194 : [SES-30076]- Next - When removing items with quantity stepper should decrease only the current item");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectValidDrinkForMeal("Coke");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectValidDrinkForMeal("Root Beer");
        customization.clickQuantityStepper("Big Mac Meal", "increment", "2");
        order.selectValidDrinkForMeal("Root Beer");
        customization.validateProductCountUpdated("Big Mac Meal", "2");
        customization.clickQuantityStepper("Big Mac Meal", "decrement", "1");
        customization.validateProductCountUpdated("Big Mac Meal", "1");
        order.validateOrderLineItems(Arrays.asList("Big Mac Meal", "Medium Coke", "Medium French Fries"));
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = { "PlacingOrder1" })
    public void CTR_T85901_GATRT_16106_Validate_Multi_Order_Insertion() {
        LoggerHelper.setTestName("CTR-T85901 - GATRT-16106 - [SES-20925]-Next POS DT- Validate Multiorder Insertion");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        //navigate.navigateToOrderRecall();
        screen.clickOnInsertOrder("Multi Order");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.continueToPaymentCS();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = { "Mobile" })
    public void CTR_T87111_GATRT_15714_Validate_Mobile_Order_Screen_And_Available_Mobile_Order_Display() {
        LoggerHelper.setTestName("CTR-T87111 - GATRT-15714 : [SES-25962] Validate that on Sesame next mobile order recall screen, available mobile orders at the restaurant are listed in the left column of the modal");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.clickMyMMenuButton();
        mobileOrder.validateLoyaltyMobileOrderModel(false,false);
        screen.closeLoyaltyCodePopupFromTenderScreen();
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.launchURL("CS");
        mobileOrder.finalizeMobileOrderPaymentDT();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T85194_GATRT_16104_Next_POS_DT_Validate_Recall_Order() {
        LoggerHelper.setTestName("CTR-T85194 - GATRT-16104 [SES-20925] - Next - POS DT - Validate Recall Order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        screen.submitOrderPopupMsg();
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86851_GATRT_15631_Verify_that_an_invalid_drink_choice_for_a_Lunch_Value_Meal_is_charged_separately() {
        LoggerHelper.setTestName("CTR-T86851 GATRT-15631 [SES-22530][AC#1] - Next - Verify that an invalid drink choice for a Lunch Value Meal is charged separately");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.selectCategory("Drinks");
        order.selectProduct("Premium Roast Coffee");
        order.validateDrinkIsChargedSeparately();
        order.selectProductFromOrderItemList("Big Mac");
        order.selectValidDrinkForMeal("Coke");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86830_GATRT_15622_Validate_Happy_Meal_Coke_Extra_Small_Size_Selected_And_Complete_Order() {
        LoggerHelper.setTestName("CTR-T86830 GATRT-15622 [SES-24533] - Validate Happy Meal Coke is Extra Small size and complete order with toy selection");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        order.selectToyButton();
        order.selectHappyMealDrink("Coke", "Fountain");
        order.validateOrderLineItems(List.of("Extra Small Coke"));
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T99987_GATRT_16170_Validate_Smart_Reminder_Flavor_Selection_Message_For_Cappuccino() {
        LoggerHelper.setTestName("CTR-T99987 - GATRT-16170 [SES-30438] - Next - POS DT - Validate smart reminder flavor selection message is being displayed for cappuccino");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectCategory("McCaf");
        order.selectProductWithoutSubProductORChoices("Cappuccino");
        screen.validateMissingIcon();
        order.selectFlavor("Plain");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T85916_GATRT_16112_Validate_Order_Insertion() {
        LoggerHelper.setTestName("CTR-T85916 - GATRT-16112 -[SES-20925]-Next POS DT-Validate Order Insertion");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        screen.clickOnInsertOrder("Standard Order");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.continueToPaymentCS();
        navigate.clickBackArrowButton();
        order.selectProduct("Cheeseburger", "Sandwiches");
        payment.continueToPaymentCS();
        payment.payWithExactCash();
        screen.validateOrderRecallScreenForInsertedOrder();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = { "Screen1" })
    public void CTR_T86451_GATRT_16121_Validate_NoOrdersInQueue_OnOrderRecallScreen() {
        LoggerHelper.setTestName("CTR-T86451 - GATRT-16121 - [SES-23934][AC#1] - Next - POS DT - Validate message on Order recall screen when there is no order to recall");
        navigate.launchURL("CS");
        navigate.navigateToOrderRecall();
        screen.validateNoOrdersOnOrderRecallScreen();
    }

    @Test(groups = {"Screen"})
    public void  CTR_T99010_GATRT_15812_Validate_Orders_should_not_be_showing_as_multiorder_unless_multi_order_button_is_selected_If_first_order_is_DT_mobile_order() {
        LoggerHelper.setTestName("CTR-T99010 GATRT_15812 [SES-28290][IssueCoverage]Validate Orders should not be showing as multiorder unless multi order button is selected If first order is DT mobile order");
        mobileOrder.injectMobileOrder("storeOrder", "ProdInfo.xml");         // Placing Mobile Order #1
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        mobileOrder.enterMobileCodeAndSubmitOrder("Qtr Cheese", false);
        mobileOrder.submitMobileOrderAndValidate();
        navigate.selectLane("Lane 1");       // Placing regular order #2
        order.selectProduct("13 Cookie Tote", "Sweets");
        payment.confirmAndSubmitOrder(false);
        navigate.selectLane("Lane 1");         // Placing regular order #3
        order.selectProduct("Hot Fudge Sundae", "Sweets");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");       // recall orders on CS and validate orders on Recall screen and KVS
        screen.checkOrderExcludeSlashMultiOrder();
        kvs.kvsValidateGeneralInformation("OT", "DTP", "Stored");
        kvs.checkKVSScreenForMultiOrder();
    }

    @Test(groups = {"Mobile"})
    public void CTR_T100464_GATRT_16181_Should_Not_Prompt_Lane_Selection_After_Clicking_Mobile_Loyalty_Button() {
        LoggerHelper.setTestName("CTR-T100464 - GATRT-16181 : [SES-29321] it should NOT prompt lane selection modal when clicking mobile loyalty buttons while inserting order in DT CS");
        navigate.launchURL("CS");
        screen.clickOnInsertOrder("Standard Order");
        mobileOrder.clickMyMMenuButton();
        mobileOrder.validateLoyaltyMobileOrderModel(false,false);
        screen.closeLoyaltyCodePopupFromTenderScreen();
        mobileOrder.clickEnterMobileLoyaltyCodeButton();
        mobileOrder.validateLoyaltyMobileOrderModel(false,false);
        screen.closeLoyaltyCodePopupFromTenderScreen();
        order.selectProduct("Big Mac", "Sandwiches");
        payment.continueToPaymentCS();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86830_GATRT_15622_Validate_Happy_Meal_Drink_Choices_Display_Extra_Small_By_Default() {
        LoggerHelper.setTestName("CTR-T86830 GATRT-15622 [SES-24533] - Validate Happy Meal Coke is Extra Small size and complete order with toy selection");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        order.selectToyButton();
        order.selectHappyMealDrink("Coke", "Fountain");
        order.validateOrderLineItems(List.of("Extra Small Coke"));
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87039_GATRT_15684_Verify_Cart_Group_Layout_Matches_Design_In_Light_And_Dark_Modes() {
        LoggerHelper.setTestName("CTR-T87039 GATRT-15684 [SES-25790] - Ensure that the Cart Group layout matches the design in both Light and Dark modes");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        promotion.validateMcPickPromotionStructure("McPick 2 for $5");
        screen.validateDarkTheme();
        navigate.navigateToDTOrderTakingFromPagePreference();
        promotion.validateMcPickPromotionStructure("McPick 2 for $5");
        navigate.navigateToPagePreferences();
        screen.defaultTheme();
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T103881_GATRT_16196_Should_Display_PR_$n_Gift_Cert_AS_Per_POS_Naming_Convention() {
        LoggerHelper.setTestName("CTR-T103881 - GATRT-16196 : [SES-30074] - POS DT - Should display “PD $n Gift Cert.” on Gift certificate instead of “Cash Tendered $n” as per Legacy POS naming convention");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "4");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.applyGiftCertificate("$1");
        payment.validateGiftCertificateSelected("PD $1 Gift Certif.", "-$1.00");
        payment.applyGiftCertificate("$5");
        payment.validateGiftCertificateSelected("PD $5 Gift Book", "-$5.00");
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T104141_GATRT_16197_Validate_Choices_ShouldNot_Display_Size() {
        LoggerHelper.setTestName("CTR-T104141-GATRT-16197 [SES-30060]- Next - Choices should not display size detail");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectMealWithoutChoice("Big Mac Meal");
        screen.validateDrinksChoicesDisplayed();
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T104520_GATRT_16219_Validate_Promo_Item_Functionality_With_$0_Item() {
        LoggerHelper.setTestName("CTR-T104520_GATRT_16219_Validate promo item functionality with $0 item");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Hamburger", "Sandwiches", "", "1");
        order.selectProduct("Bacon Quarter Pounder with Cheese", "Sandwiches", "Lunch", "1");
        order.selectProduct("Coffee Stirrer", "Other", "", "1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.selectAndValidatePromoItem("Big Mac");
        order.validateSelectedPromoItemOnSalesPanel("1");
        order.promotionItemOnSalesPanel("1", "Big Mac");
        order.validatePromoPriceTag();
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.selectAndValidatePromoItem("Hamburger");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.selectAndValidatePromoItem("Bacon Quarter Pounder with Cheese");
        navigate.callManagerAuthentication("authenticationPromoOrder");
        order.validatePromoItemWithZeroPricePopup();
        navigate.launchURL("OT");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.selectAndValidatePromoItem("Hamburger");
        payment.confirmAndSubmitOrder(false);
        payment.validateSubmitOrderStatusOnPopup();
        navigate.launchURL("CS");
        //page.navigateToOrderRecall();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
        // page.navigateToOrderTakingDT();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T86262_GATRT_15585_Validate_Clearing_Preset_Quantity_on_Order_Menu() {
        LoggerHelper.setTestName("CTR-T86262- GATRT-15585 - [SES-23510] [AC#5]- Next - POS DT - Validate crew member is able to clear preselected quantity by clicking Order Menu button");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.productQuantity("7");
        navigate.navigateToOrderTakingDT();
        screen.validatePreselectedQuantityCleared(false);
    }
}

