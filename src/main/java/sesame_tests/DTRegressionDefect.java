package sesame_tests;

import FOEHelperMethods.FOERequestHelper;
import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class DTRegressionDefect extends BaseTest {
    @Override
    protected String getMarket() {
        return "US";
    }

    @Override
    protected String getReportName() {
        return "DT Regression Defect";
    }

    @Override
    protected String getReportFileName() {
        return "DT Regression Defect";
    }

    @Override
    protected String getCleanupMode() {
        return "OT";
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "PlacingOrder"})
    public void SES_34443_GATRT_17750_Validate_ChangeDrinkSizeOnSalesPanel() {
        LoggerHelper.setTestName("GATRT-17750 SES-34443 B33989 Validate user is able to change drink size on sales panel before submitting order");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Coke", "Drinks");
        order.selectProduct("Sprite", "Drinks");
        order.selectProduct("Minute Maid Orange Juice", "Drinks");
        order.selectProductFromOrderItemList("Coke");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Large", "Large", "Coke");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Small", "Small", "Coke");
        order.selectProductFromOrderItemList("Sprite");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Large", "Large", "Sprite");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "Customization1"})
    public void SES_32302_GATRT_17756_Validate_McCafe_customization_and_reset_on_DT() {
        LoggerHelper.setTestName("GATRT-17756 [SES-32302] [SesameNext][32410] On DT after adding customizations for McCafe products also asking to select the lane again");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectCategory("McCaf");
        order.selectProductWithoutSubProductORChoices("Latte");
        order.selectTempType("Hot");
        order.selectFlavor("Caramel Syrup");
        customization.selectCustomization("Item", "Add", "ADD", "Sugar");
        customization.clickResetButton();
        payment.confirmAndSubmitOrder(true);
        navigate.launchURL("CS");
        order.validateLaneSelectionPopupNotDisplayed();
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "PlacingOrder"})
    public void SES_31560_GATRT_17764_Validate_QuantityIndicatorClearedAfterLaneSelection() {
        LoggerHelper.setTestName("GATRT-17764 SES-31560 B32056 Validate quantity indicator is removed after lane selection on DTOT");
        navigate.launchURL("OT");
        order.productQuantity("3");
        order.selectBigMac();
        navigate.validateLaneSelectionPopUp();
        navigate.selectLaneFromPopUpWindow("Lane 1");
        order.selectProductFromOrderItemList("Big Mac");
        screen.validatePreselectedQuantityCleared(false);
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        order.selectProductFromOrderItemList("Quarter Pounder with Cheese");
        customization.validateProductCountUpdated("Quarter Pounder with Cheese", "1");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "Grill"})
    public void SES_28031_GATRT_17765_Validate_CustomizationGrillIngredientsDisplayed() {
        LoggerHelper.setTestName("GATRT-17765 SES-28031 SES-24425 Validate customization/grill ingredients are fully displayed for items on DTOT");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.validateCustomizationPanel("No", false, true, true, true);
        customization.validateCustomizationPanel("Light", true, true, true, true);
        customization.validateCustomizationPanel("Only", false, true, true, true);
        customization.validateCustomizationPanel("Add", true, true, true, true);
        customization.validateCustomizationPanel("Sub", false, true, true, true);
        order.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        customization.validateCustomizationPanel("No", false, true, true, true);
        customization.validateCustomizationPanel("Light", true, true, true, true);
        customization.validateCustomizationPanel("Add", true, true, true, true);
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "Payment"})
    public void CTR_T104766_GATRT_17717_Validate_User_Navigate_Back_To_Recall_Screen_Once_Order_Is_Tendered_Through_Crew_Meal() {
        LoggerHelper.setTestName("CTR-T104766 GATRT-17717 SES-30048 - POS DT - User should navigate back to order recall screen once order is tendered through CREW Meal discount");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.clickOnCrewMeal("DT");
        screen.validateNoOrdersOnOrderRecallScreen();
    }

    @Test(groups = {"DTRegressionDefect", "Popup"})
    public void CTR_T104863_GATRT_17720_Validate_Choice_Suggestion_Alert_Does_Not_Display_When_Two_Cookies_Have_Required_Chips() {
        LoggerHelper.setTestName("CTR-T104863 GATRT-17720 [SES-29993] - DT - When crew add a two cookies item and complete required chocolate chips still alert message should not display.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("2 Cookies","Sweets");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "Payment"})
    public void CTR_T104927_GATRT_17722_Validate_RMHC_Round_Up_Line_Displayed_In_Order_Details_When_Round_Up_Is_Applied() {
        LoggerHelper.setTestName("CTR-T104927 GATRT-17722 When RMHC round up from order taking then should display the RMHC line in the order details");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac");
        payment.confirmAndSubmitOrder(true);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        payment.validateRMHCDonationOnSalesPanel();
        payment.continueToPaymentCS();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "Screen"})
    public void SES_34363_GATRT_17751_While_Adding_Customization_Like_ONLY_Lettuce_Then_ONLY_Cheese_Is_Added() {
        LoggerHelper.setTestName("SES_34363_GATRT_17751_While_Adding_Customization_Like_ONLY_Lettuce_Then_ONLY_Cheese_Is_Added");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.selectCustomization("item", "Only", "ONLY", "Shredded Lettuce");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "Customization"})
    public void SES_34308_GATRT_17754_Validate_Previously_Selected_Light_Drink_Customization_Is_Removed_And_Not_Visible_After_Changing_Drink_Size() {
        LoggerHelper.setTestName("GATRT-17754 SES-34308 | [B33989] Previously selected Light drink customization is removed and not visible after changing drink size from Medium to Large.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Coke", "Drinks");
        order.validateDrinkSizeChanged("Medium Coke");
        customization.selectCustomization("Item", "Light", "LIGHT", "Ice");
        customization.selectDrinkSizeAndValidateOnSalesPanel("Large", "Large", "Coke");
        order.validateDrinkSizeChanged("Large Coke");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "Screen"})
    public void SES_32299_GATRT_17758_On_Tender_Screen_Blank_Discount_Screen_Is_Showing_When_Continue_Payment_Is_Selected() {
        LoggerHelper.setTestName("SES_32299_GATRT_17758 Validate on tender screen blank discount screen is showing when continue payment is selected");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("McChicken", "Sandwiches");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.payWithExactCash();
    }
    @Test(timeOut = 300000, groups = {"DTRegressionDefect", "PlacingOrder"})
    public void SES_34562_GATRT_17747_Validate_Customization_Panel_Is_Not_Displaying_For_Any_Product_When_Insert_Multi_Order_Is_Placed_After_Partial_Payment_Order() {
        LoggerHelper.setTestName("SES-34562 GATRT-17747 [B34386] Customization panel is not displaying for any product when insert multi order is placed after a partial payment order.");
        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
        order.selectProduct("Cheeseburger");
        payment.confirmAndSubmitOrder(false);
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();
        payment.validateCardPaymentPopupApproved("Approved","CS",false);
        payment.validateCardPaymentCompletion("CS", false);
        navigate.launchURL("CS");
        screen.clickOnInsertOrder("Multi Order");
        order.selectProduct("Big Mac", "Sandwiches");
        customization.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce");
        payment.continueToPaymentCS();
        payment.payWithExactCash();
    }


}
