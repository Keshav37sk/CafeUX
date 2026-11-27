package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

public class FCRegressionDefect extends BaseTest {
    @Override
    protected String getMarket() {
        return "US-PostMVP";
    }

    @Override
    protected String getReportName() {
        return "FC Regression Defect";
    }

    @Override
    protected String getReportFileName() {
        return "FC Regression Defect";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void SES_34931_Validate_Order_Not_Finishing_Without_Complete_Payment() {
        LoggerHelper.setTestName("GATRT-17742 SES-34931  B34764 Validate orders are not finishing without complete payment when paid less than the total amount");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac Meal");
        order.selectProduct("Coke");
        payment.selectTakeout();
        payment.clickContinueToPaymentButtonFC();
        payment.clickPresetCashButton("5");
        payment.validateChangeDuePopupDisplayed(false);
        payment.validateTenderScreenStillActive();
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void SES_34909_B34588_Validate_No_Change_Due_Popup_Displayed_For_Gift_Card_Exact_Cash_Payment() {
        LoggerHelper.setTestName("GATRT 17743 SES-34909 [B34588] Validate No Change Due popup is displayed when a gift card order is placed using exact cash");
        navigate.launchURL("FC");
        order.selectProduct("Giftcard $5", "Other");
        payment.selectTakeout();
        payment.clickContinueToPaymentButtonFC();
        payment.clickPresetCashButton("10");
        payment.handleGiftCardPopups(true);
        navigate.closeCashDrawer();
        payment.handleGiftCardPopups(true);
        navigate.navigateToOrderTakingFC();
        order.selectProduct("Giftcard $5", "Other");
        payment.selectTakeout();
        payment.clickContinueToPaymentButtonFC();
        payment.payWithExactCash();
        payment.handleGiftCardPopups(true);
        navigate.closeCashDrawer();
        payment.handleGiftCardPopups(true);
        payment.validateChangeDuePopupDisplayed(false);
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void SES_34551_Validate_Partial_Payment_Order_Completion() {
        LoggerHelper.setTestName("GATRT-17748 [SES-34551] B33989 - Validate user should be able to complete the order with partial payment");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac");
        order.selectProduct("Big Mac");
        order.selectProduct("Quarter Pounder with Cheese");
        payment.selectTakeout();
        payment.clickContinueToPaymentButtonFC();
        payment.clickPresetCashButton("10");
        payment.validateChangeDuePopupDisplayed(false);
        payment.validatePartialPaymentBehavior();
        payment.validateTenderScreenStillActive();
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Screen"})
    public void SES_31811_GATRT_17759_Validate_Tag_ID_Zero_Error_Message_Displayed() {
        LoggerHelper.setTestName("GATRT-17759 SES-31811 B32056 Validate error message 'Tag ID should be greater than 0' is displayed on Sesame UI when entering 0 as Tag ID");
        navigate.launchURL("FC");
        order.selectBigMac();
        payment.selectEatIn();
        screen.clickOnSelectTableTag();
        navigate.enterNumberOnNumPad("0");
        screen.validateErrorWhenZeroEnteredOnTableTagSelection();
        payment.handleTableTagIdErrorAndRetry("10");
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "PlacingOrder"})
    public void SES_31681_GATRT_17760_Validate_Sauce_Quantity_Display_For_Multiple_Same_Products() {
        LoggerHelper.setTestName("GATRT-17760_[SES-26979][SES-31681][B32056] Validate sauce quantities display correctly when same sauce options are selected for multiple same products");
        navigate.launchURL("FC");
        order.selectDaypart("Lunch");
        order.selectCategory("Chicken");
        order.productQuantity("3");
        order.selectProductWithoutSubProductORChoices("4 pc. Chicken McNuggets");
        // Select Honey Mustard sauce for each of the 3 nugget orders
        order.sauceHoneyMustardPacket();
        order.sauceHoneyMustardPacket();
        order.sauceHoneyMustardPacket();
        // Validate sauce quantity displays correctly on Sales Panel (should show "3 Honey Must Cup", not "1 Honey Must Cup")
        screen.validateCondimentOnSalesPanel("3 Honey Must Cup");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        screen.validateTenderScreenDisplayed();
        // Validate sauce quantity displays correctly on tender screen as well
        screen.validateCondimentOnSalesPanel("3 Honey Must Cup");
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Screen"})
    public void CTR_T86956_GATRT_17710_Front_Counter_Eat_In_And_Table_Tag_Scenario1() {
        LoggerHelper.setTestName("CTR-T86956_GATRT-17710_Front Counter Eat In & Table Tag - Scenario 1");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        payment.eatInOrder("10");
        navigate.navigateBackToOrderEditing();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Promo"})
    public void CTR_T87638_GATRT_17713_Validate_Remove_Promo_Functionality_For_Single_Item() {
        LoggerHelper.setTestName("CTR-T87638 - GATRT-17713 : [SES-27968][AC#1]Validate remove promo item functionality for single item");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(3);
        order.selectAndValidatePromoItem("Hamburger");
        order.validateSelectedPromoItemOnSalesPanel("1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.selectAndValidatePromoItem("Hamburger");
        promotion.promotionNotApplied("1", "Hamburger");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void CTR_T111417_GATRT_177355_Validate_Submit_button_screen_is_not_displayed() {
        LoggerHelper.setTestName("CTR-111417 GATRT-17735 [SES-33788] - Validate Submit button screen is not displayed when user clicks on Edit Order button");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Coke", "Drinks");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        screen.validateOrderTakingScreenWithProduct("Big Mac");
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void CTR_T106489_GATRT_17730_Validate_Delivery_options_should_not_display_on_tender_screen() {
        LoggerHelper.setTestName("CTR-106489 GATRT-17730 Validate Delivery options should not be displayed on tender screen");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        order.selectProduct("Coke", "Drinks");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        screen.validateDeliveryOptionsNotDisplayedOnTenderScreen();
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(groups = {"FCRegressionDefect", "Customization"})
    public void CTR_T111266_GATRT_17732_Validate_User_Should_Be_Able_To_Change_Size_Of_Non_Customizable_Items_On_Sales_Panel() {
        LoggerHelper.setTestName("CTR-T111266 GATRT-17732 [SES-33225] - Validate user should be able to change size of non-customizable items on sales panel");
        navigate.launchURL("FC");
        order.selectProduct("2 Apple Pies", "Sweets");
        order.selectSweetSize("2 Pack");
        customization.validateCustomizationNotDisplayed();
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Promo"})
    public void CTR_T87641_GATRT_17715_Validate_Remove_Promo_Functionality_For_Multiple_Items() {
        LoggerHelper.setTestName("CTR-T87641 - GATRT-17715 : [SES-27968][AC#2]Validate remove promo item functionality when removing promo for multiple items");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        order.selectProduct("Cheeseburger", "Sandwiches", "Lunch", "1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(4);
        order.selectItemsForPromo("Cheeseburger", "Hamburger");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.selectItemsForPromo("Cheeseburger", "Hamburger");
        promotion.promotionNotApplied("1", "Hamburger");
        promotion.promotionNotApplied("1", "Cheeseburger");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Promo"})
    public void CTR_T87632_GATRT_17711_Validate_Apply_Promo_For_Single_Quantity_Item_In_Sales_Panel() {
        LoggerHelper.setTestName("CTR-T87632 - GATRT-17711 : [SES-28215][AC#1,AC#2,AC#4] Validate Flow for Applying a Promo to a Single-Quantity Item in the Sales Panel of Sesame Next");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(2);
        order.selectAndValidatePromoItem("Hamburger");
        order.validateSelectedPromoItemOnSalesPanel("1");
        screen.validatePromoPopupMessage();
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Payment"})
    public void CTR_T106356_GATRT_17729_Validate_RMHC_Round_Up_Button_Is_Not_Displayed_On_Continue_To_Payment_For_NonLinked_Payment_Order() {
        LoggerHelper.setTestName("CTR-106356 GATRT-17729 When clicking in Continue to Payment, from the FC with non linked payment order, should not display the RMHC Round Up button");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        screen.validateNoRMHCRoundUpForNonLinkedPayment();
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "PlacingOrder"})
    public void CTR_T104961_GATRT_17723_Validate_Drink_Filtering_By_Category_In_Select_Meal_Drink_Section() {
        LoggerHelper.setTestName("CTR-T104961 GATRT-17723 [SES-29977] Drinks should be filtered by category in the Select Meal Drink section");
        navigate.launchURL("FC");
        order.selectMealWithoutChoice("Double Quarter Pounder with Cheese Meal");
        screen.validateDrinkCategories();
        order.selectValidDrinkForMeal("Vanilla Shake");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Screen"})
    public void CTR_T106135_GATRT_17727_Validate_Drinks_Without_Size_Is_Displaying_On_Menu_Page_On_POS() {
        LoggerHelper.setTestName("CTR-T106135 GATRT-17727 [SES-28421]- Next - Validate if Drinks without size is displaying on menu page on POS");
        navigate.launchURL("FC");
        screen.validateDrinksWithoutSize();
        order.selectProduct("Coke");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Screen"})
    public void CTR_T106492_GATRT_17731_Validate_Panels_Close_When_Clicking_On_Blurred_Area() {
        LoggerHelper.setTestName("CTR-106492 GATRT-17731 Validate panels close when clicking on blurred area");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        screen.clickOrderHeaderMenuButton();
        screen.clickOnBlurredArea("RIGHT");
        screen.clickSideNavMenuButton();
        screen.clickOnBlurredArea("LEFT");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Promo"})
    public void CTR_T87633_GATRT_17712_Validate_Promo_Flow_For_Items_With_Quantity_Greater_Than_One() {
        LoggerHelper.setTestName("CTR-T87633 - GATRT-17712 :[SES-28287][AC#1,AC#2,AC#3]Validate Promo Flow for Items with Quantity Greater than One");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        order.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "Lunch", "1");
        screen.clickOrderHeaderMenuButton();
        order.clickPromoItemsButton();
        order.validatePromoItemModel(3);
        order.selectItemsForPromo("Big Mac", "Hamburger");
        payment.selectTakeout();
        screen.validatePromoPopupMessage();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect","Customization"})
    public void CTR_T106133_GATRT_17725_Validate_Grill_Customization_Work_Properly_When_Some_Items_Are_In_Outage() {
        LoggerHelper.setTestName("CTR-T106133 - GATRT-17725 Validate if Grill Customizations work properly when some items are in Outage");
        navigate.launchURL("FC");
        screen.validateGrayedOutProduct("McCrispy Meal");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.selectCustomization("Item", "Add", "EXTRA", "Pickle");
        screen.validateGrayedOutCondiments("Tartar Sauce");
        customization.validateCustomizationOptionsOnCustomizationPanel();
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }


    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "PlacingOrder"})
    public void GATRT_17752_SES_34361_Validate_Drink_Selection_Is_Displaying_As_A_Default_Action_When_Crew_Member_Selects_Any_Value_Meal() {
        LoggerHelper.setTestName("GATRT-17752 SES-34361 B33989 Validate Drink selection is displaying as a default action when crew member selects any value meal");
        navigate.launchURL("FC");
        order.selectMealWithoutChoice("Big Mac Meal");
        order.validateDrinkSelectionPanelDisplayed();
        order.selectValidDrinkForMeal("Coke");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect", "Screen"})
    public void SES_32299_GATRT_17758_On_Tender_Screen_Blank_Discount_Screen_Is_Showing_When_Continue_Payment_Is_Selected() {
        LoggerHelper.setTestName("SES_32299_GATRT_17758 Validate on tender screen blank discount screen is showing when continue payment is selected");
        navigate.launchURL("FC");
        order.selectProduct("McChicken", "Sandwiches");
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"FCRegressionDefect","Customization"})
    public void SES_32338_GATRT_17755_Customization_Panel_Is_Not_Showing_All_The_Options() {
        LoggerHelper.setTestName("SES_32338_GATRT_17755_Customization_Panel_Is_Not_Showing_All_The_Options");
        navigate.launchURL("FC");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.validateCustomizationPanel("No", false, true, true, true);
        customization.validateCustomizationPanel("Light", true, true, true, true);
        customization.validateCustomizationPanel("Only", false, true, true, true);
        customization.validateCustomizationPanel("Add", true, true, true, true);
        customization.validateCustomizationPanel("Sub", false, true, true, true);
        customization.validateCustomizationOptionsOnCustomizationPanel();
        order.selectProduct("Coke", "Drinks");
        customization.validateCustomizationPanel("No", false, false, true, false);
        payment.selectTakeout();
        payment.selectContinueToPaymentFC(false);
        payment.payWithExactCash();
        navigate.navigateToOrderTakingFC();
    }
}