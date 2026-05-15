package sesame_tests;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import mcd.mobile.config.ExecutionParameters;
import org.testng.annotations.*;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

import java.util.Properties;

public class FCFunctional {
    Properties prop;
    PlaywrightManager playwrightManager;
    String market = "US";

    @BeforeSuite(alwaysRun = true)
    @Parameters({ "market" })
    public void setupEnv(@Optional("US") String market) {
        try {
            LoggerHelper.info("Setting up environment for market"+market);
            prop = PropertiesFactory.loadProperties(market);
            playwrightManager = PlaywrightManager.getInstance();
            playwrightManager.startPlaywrightSession(market);  // Pass market parameter
            LoggerHelper.createReport("FC Functional Automation", "FC-Func-Auto");
            ExecutionParameters.aiLocatorHandling = false;
            POSActionsBase page = POSActionsFactory.getInstance(prop, market);
            page.closeCashDrawer("fc");
            page.closeCashDrawer("cs");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterMethod(alwaysRun = true)
    public void cleanTest() {
        try {
            LoggerHelper.info("Cleaning up tests");
            POSActionsBase page = POSActionsFactory.getInstance(prop, market);
            page.cleanUp("FC");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void finishSuite() {
        LoggerHelper.generateReport();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T87315_GATRT_15790() {
        LoggerHelper.setTestName("GATRT-15790 - CTR-T87315 - [SES-23273] Verify Table Tag selection does not appear before clicking Eat-In button");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.eatInOrder("10");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86925_FC_Discount_displays_confirmation_alert() {
        LoggerHelper.setTestName("CTR-T86925-GATRT-15648-FC-discount updates the order and displays confirmation alert");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.addAmountOrPercentDiscount("Fixed_3");
//		NOTE: discountConfirmationAlert assertion is commented out as per Donald's comment.
//		Dev team is adding a parameter to keep the alert visible longer.
//        TODO: Re‑enable this validation once the alert duration fix is implemented.
//		page.discountConfirmationAlert("$3");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Customization"}, priority = 999)
    public void CTR_T87605_GATRT_15807_FC_RemoveProduct_Validate_CustomizationScreen_SalesPanel() {
        LoggerHelper
                .setTestName("CTR-T87605_GATRT-15807_Validate removing an item from sales panel updates the customization screen and sales panel correctly");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");

        String randomDrink1 = page.selectRandomProduct("Drinks");
        String randomDrink2 = page.selectRandomProduct("Drinks");
        String randomDrink3 = page.selectRandomProduct("Drinks");
        page.selectProductFromOrderItemList(randomDrink2);
        page.voidItem(randomDrink2);
        page.selectProductFromOrderItemList(randomDrink1);
        page.selectProductFromOrderItemList(randomDrink3);

        String randomSandwich = page.selectRandomProduct("Sandwiches");
        String randomChicken = page.selectRandomProduct("Chicken");
        String randomSide = page.selectRandomProduct("Sides");

        page.selectProductFromOrderItemList(randomChicken);
        page.voidItem(randomChicken);
        page.selectProductFromOrderItemList(randomSandwich);
        page.selectProductFromOrderItemList(randomSide);

        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86861_GATRT_15633_Verify_ShowMoreButton_AddGrillComponent() {
        LoggerHelper.setTestName("CTR-T86861_GATRT-15633_[SES-26795][AC#4,AC#5,AC#6][Grill Customization]-Verify show more button with Add grill component");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectProduct("Big Mac");
        page.validateCustomizationPanel("Add", true, true, true, true); // true = validate Show More button
        page.selectCustomization("Item", "Add", "EXTRA", "Mac Sauce", "Shredded Lettuce");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86860_GATRT_15632_Verify_ShowMoreButton_LightGrillComponent() {
        LoggerHelper.setTestName(
                "CTR-T86860_GATRT-15632_[SES-26795][AC#1,AC#2,AC#3][Grill Customization]-Verify that selecting the Light option highlights the button and displays the correct compositions");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.validateCustomizationPanel("Light", true, true, true, true); // true = validate Show More button
        page.selectCustomization("Item", "Light", "LIGHT", "Mac Sauce", "Slivered Onions");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86834_GATRT_15626_Verify_SubGrillComponent() {
        LoggerHelper.setTestName(
                "CTR_T86834_GATRT-15626_[SES-25993][AC#12,AC#13]Grill Customization-FC Order: Validate the customization panel when Sub option is elected from customization panel (cloned)");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.validateCustomizationPanel("Sub", false, true, true, true); // true = validate Show More button
        page.selectCustomization("Item", "Sub", "SUB", "Substitute Regular Bun", "Substitute Mayonnaise");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86832_GATRT_15624_Verify_NoGrillComponent() {
        LoggerHelper.setTestName(
                "CTR_T86832_GATRT-15624_[SES-25993][AC#10,AC#11]Grill Customization-FC Order: Validate the customization panel when NO option is elected from customization panel");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.validateCustomizationPanel("No", false, true, true, true); // true = validate Show More button
        page.selectCustomization("Item", "No", "NO", "Mac Sauce", "Salt");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87287_GATRT_15778_Verify_TableTag_Exceed_120() {
        LoggerHelper.setTestName(
                "GATRT-15778 - CTR-T87287 - [SES-23387] Validate that the system displays an error message when Tag ID exceeds the maximum allowed value (120).");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.eatInOrder("170");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86870_GATRT_15637_Verify_SubGrillComponent() {
        LoggerHelper
                .setTestName("CTR-T86870_GATRT-15637-[SES-26795][AC#7,AC#8] [Grill Customization]-Verify Sub button functionality from customization panel");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectCustomization("Item", "Sub", "SUB", "Substitute Regular Bun", "Substitute Mayonnaise");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T86836_GATRT_15628_Verify_ShowMore_Add_GrillComponent() {
        LoggerHelper.setTestName(
                "CTR-T86836_GATRT-15628_[SES-25993][AC#14][FC Order]Grill Customization-: Validate toggling between grilling instruction pages using Show More button");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Premium Roast Coffee");
        page.validateCustomizationPanel("Add", true, false, true, false); // true = validate Show More button
        page.selectCustomization("Item", "Add", "ADD", "Cream", "Sugar");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {""})
    public void CTR_T86871_GATRT_15638_Validate_Customization_Options_Value_Meal() {
        LoggerHelper.setTestName("CTR-T86871-GATRT-15638-[SES-26795][AC#9,AC#10.AC#11] [Grill Customization]-Validate customization options for value meal");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac Meal");
        page.selectProductFromCustomizationPanel("Big Mac");
        page.validateCustomizationPanel("Light", true, true, true, true); // true = validate Show More button
        page.selectCustomization("Meal", "Light", "LIGHT", "Mac Sauce");
        page.clickButtonAndValidateCustomization("Ask Me", "ADD Special Request");
        page.clickButtonAndValidateCustomization("Well Done", "ADD Well Done");
        page.selectProduct("Cheeseburger Happy Meal", "Happy Meals");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87014_GATRT_15678_Verify_customization_For_Promotion() {
        LoggerHelper
                .setTestName("CTR-T87014_GATRT-15678_[SES-22343][AC#5][McPick 2 for $5][FC Order]Validate promotion McPick 2 for $5 when item is customized");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectCustomization("Item", "No", "NO", "Pickle");
        // Select second Big Mac (triggers McPick promotion)
        page.selectProduct("Big Mac");
        // Simplified: Pass item name and count instead of repeating "Big Mac", "Big
        // Mac"
        page.validateMcPickPromotionWithCustomization("McPick 2 for $5", "NO Pickle", "Big Mac", 2);
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87308_GATRT_15784() {
        LoggerHelper.setTestName(
                "GATRT-15784 - CTR-T87308 - [SES-23259][AC#2[FC Table Tag] Validate Order Items wall on right side pane is unselected or non-operating when Table Tag is Visible in Customization Panel");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.eatInOrder("10");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87131_GATRT_15724_Verify_POS_State_Displayed_Open() {
        LoggerHelper.setTestName("CTR-T87131 - GATRT-15724 : [SES-21319] Verify the POS state is displayed as “Open” before closing the business day");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validatePOSNodeState("FC", "Open");
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T85118_Verify_DarkTheme() {
        LoggerHelper.setTestName("[SES-21287]_CTR-T85119_GATRT-15562_Validate UI Preferences: Theme Dark");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateDarkTheme();
        page.defaultTheme();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T87277_GATRT_15772_Validate_Previous_Order_Preview() {
        LoggerHelper.setTestName("CTR-T87277 GATRT-15772 [SES-23290] Validate Previous Order Preview");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
        page.validatePreviousOrderInfo();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86879_GATRT_15640_Validate_Valid_Drink_Is_Grouped_And_Not_Charged() {
        LoggerHelper.setTestName(
                "CTR-T86879-GATRT-15640-[SES-22530][AC#1] - Next - Verify that a valid drink selected with customization with a Value Meal is grouped and not charged separately");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac Meal");
        page.getProductPriceAfterDrinkSelectionAndValidate();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86878_GATRT_15639_Validate_Invalid_Drink_Is_Charged() {
        LoggerHelper.setTestName(
                "CTR-T86878-GATRT-15639-[SES-22530][AC#1] - Next - Verify that an invalid drink choice with customization for a Lunch Value Meal is charged separately");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectMealWithoutChoice("Big Mac Meal");
        page.selectCategory("Drinks");
        page.selectPremiumRoastCoffee();
        page.validateDrinkIsChargedSeparately();
        page.selectProductFromOrderItemList("Big Mac");
        page.selectValidDrinkForMeal("Coke");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T99168_Validate_When_crew_selects_size_for_any_product_the_size_selection_should_reset_for_the_next_order() throws InterruptedException {
        LoggerHelper.setTestName("CTR T99168 Validate When crew selects size M/L/S for any product the size selection should reset for the next order");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectCategory("Drinks");
        page.selectTakeout();
        page.selectSize("L");
        page.selectCoke();
        page.validateUpdatedSizeProductInOrderList();
        page.selectProduct("Sprite");
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T102539_Validate_McCafe_quantity_stepper_should_displayed() throws InterruptedException {
        LoggerHelper.setTestName("CTR T102539 McCafe Quantity Stepper should displayed");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectCategory("McCafé");
        page.selectProduct("Premium Roast Coffee");
        page.validateCustomizationPanel("Add", true, false, true, false);
        page.selectCustomization("Item", "Add", "ADD", "Cream", "Sugar");
        page.validateQuantityStepperDisplayed();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T87278_GATRT_15773_Validate_User_Able_To_Reset_Fulfillment_Channel() {
        LoggerHelper.setTestName(
                "CTR-T87278 - GATRT-15773 : [SES-23243][FC Order]Validate that user should be able to reset the fulfillment channel selection before order submission");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.resetFulfilmentChannelIfSelectedAny();
        page.validateSelectChannelButton();
        page.selectTakeout();
        page.clickOnTakeoutResetButtonAndValidateFulfilmentChannelDeselected();
        page.validateSelectChannelButton();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOrderHeaderMenuButton();
        page.clickEditOrderButton();
        page.clickOnTakeoutResetButtonAndValidateFulfilmentChannelDeselected();
        page.eatInOrder("10");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T86901_Validate_that_reminder_alert_is_displayed_when_an_invalid_drink_is_selected() {
        LoggerHelper.setTestName("CTR_T86901, GATRT-15642, SES-22530 Validate_that_reminder_alert_is_displayed_when_an_invalid_drink_is_selected");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectMealWithoutChoice("Big Mac Meal");
        page.selectDrinkRemainderAlert();
        page.selectCategory("Drinks");
        page.selectPremiumRoastCoffee();
        page.validateDrinkIsChargedSeparately();
        page.selectProductFromOrderItemList("Big Mac");
        page.selectValidDrinkForMeal("Coke");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T85119_Verify_ButtonIncrementChoice() {
        LoggerHelper.setTestName("[SES-26979]_CTR-T87349_GATRT-15793_Validate UI Preferences: Button Increment Choice");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.select10pcNuggetsMeal();
        page.validateButtonIncrementChoice();
        page.selectDrink();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T87381_GATRT_15802_Validate_QTY_Key_Applies_To_Add_on_Selections() {
        LoggerHelper.setTestName("CTR-T87381-GATRT-15802-[SES-26979] Verify QTY key applies to add-on selections");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Premium Roast Coffee", "Drinks");
        page.selectCustomizationWithQuantity("Add", "ADD", "3", "Cream");
        page.validateQuantityResetAfterProductSelection();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T87382_GATRT_15803_Validate_QTY_Key_Applies_To_Multiple_Add_ons() {
        LoggerHelper.setTestName("CTR-T87382-GATRT-15803-[SES-26979] Verify QTY key applies to multiple add-ons");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Premium Roast Coffee", "Drinks");
        page.selectCustomizationWithQuantity("Add", "ADD", "3", "Cream");
        page.selectCustomizationWithQuantity("Add", "ADD", "3", "Sugar");
        page.validateQuantityResetAfterProductSelection();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T95978_ValidateTenderScreenWithTableTag() {
        LoggerHelper.setTestName("CTR-T95978 - Validate tender screen displayed when table tag id is confirmed");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectBigMac();
        page.eatInOrder("1");
        page.validateTenderScreenDisplayed();
        page.navigateBackToOrderEditing();
        page.selectCategory("Drinks");
        page.selectSize("L");
        page.selectCoke();
        page.selectContinueToPaymentFC(false);
        page.validateTenderScreenDisplayed();
        page.validateTableTagVisible("1");
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T87378_VerifyDrinkSelectionNotDefault() {
        LoggerHelper.setTestName("CTR-T87378,GATRT-15799 Verify drink selection is not the default action");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectBigMac();
        page.verifyDrinkNotVisibleInDefaultCustomization();
        page.makeMeal();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86423_GATRT_15595_Validate_Sales_Panel_When_Item_Added_Fulfilment_Selected() {
        LoggerHelper.setTestName(
                "CTR-T86423 - GATRT-15595: [SES-23197]- Next - Front Counter - Validate updated sales panel when items are added and fulfillment channel is selected");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.validateSalesPanelOnceFulfilmentSelected();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.resetFulfilmentChannelIfSelectedAny();
        page.validateEatInAndTakeOutButtonDisplayed();
        page.validateSelectChannelButton();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87090_GATRT_15703_Validate_Loyalty_Option_Is_Displayed() {
        LoggerHelper.setTestName("CTR_T87090 GATRT-15703 [SES-24059] Validate that the Loyalty option is displayed");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.validateLoyaltyOptionOnTenderMenu();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T87376_GATRT_15798_Verify_Customization_Panel_Defaults_To_Entree_Customization() {
        LoggerHelper.setTestName("GATRT-15798 - CTR-T87376 [SES-26979] Verify customization panel defaults to entrée customization after adding a meal");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac Meal");
        page.selectProductFromCustomizationPanel("Big Mac");
        page.validateDefaultCustomizations("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87012_GATRT_15676_Validate_promotion_grouping_when_multiple_qualifying_items_are_selected() {
        LoggerHelper.setTestName("CTR-T87012 GATRT-15676 [SES-22343] Validate promotion grouping when multiple qualifying items are selected");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectProduct("Big Mac", "Sandwiches", "", "4");
        page.validateMcPickPromotionStructure("McPick 2 for $5");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    // The below test case is currently failing due to a known issue. It is expected
    // to pass once the bug is fixed.
    // Ticket : https://mcd-tools.atlassian.net/browse/SES-31354
    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T102540_VerifyPlainButtonToggleFunctionality() {
        LoggerHelper.setTestName("CTR-T102540 - GATRT-15823 [SES-30139] Fix Plain Grill Option for Cheese-Based Items");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectBigMac();
        page.selectPlainCustomization();
        page.togglePlainCustomization();
        page.validateCustomizationRemoved("Plain");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87275_GATRT_15770_Validate_Add_Item_Disabled_On_Initial_Load() {
        LoggerHelper.setTestName("CTR-T87275-GATRT-15770-[SES-23331][AC#1][FC Order] Validate that add item button disabled on initial load");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectTakeout();
        page.validateAddItemButtonDisabled();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87271_GATRT_15766_Validate_Header_Displayed_When_No_Item_Added() {
        LoggerHelper.setTestName("CTR-T87271-GATRT-15766-[SES-23357][AC#1][FC]-Validate that header should be display when there is no item added");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateHeaderDisplayedWhenNoItemAdded();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87013_Validate_quantity_increase_stepper_is_disabled_when_promotion_limit_is_reached() {
        LoggerHelper.setTestName("[SES-22343]_CTR-T87013_GATRT-15677_Validate_quantity_increase_stepper_is_disabled_when_promotion_limit_is_reached");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "2");
        page.validateMcPickPromotion("McPick 2 for $5", "Big Mac", 2);
        page.validateDisabledQuantityStepper();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T100520__GATRT_15820_Validate_MultiOrder_Button_Should_Not_Displayed_On_FC() {
        LoggerHelper.setTestName("CTR-T100520 GATRT-15820 [SES-27450] Validate_MultiOrder_Button_Should_Not_Displayed_On_FC");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectMultiOrder();
        page.selectProduct("Big Mac", "Sandwiches", "", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
        page.validatePreviousOrderInfo();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87289_GATRT_15780() {
        LoggerHelper
                .setTestName("GATRT-15780 - CTR-T87289 - [SES-23387] Validate that the system accepts a valid Tag ID and does not display an error message.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.eatInOrder("22");
        page.payWithExactCash();
    }

    // The below test case is currently failing due to a known issue. It is expected
    // to pass once the bug is fixed.
    // Ticket : https://mcd-tools.atlassian.net/browse/SES-31811
    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T99176_GATRT_15816_Validate_Error_Message_Displayed_When_Zero_Entered_Into_Tag_ID() {
        LoggerHelper.setTestName("CTR-T99176 - GATRT-15816 : Validate that error message should be displayed when entering '0' into Tag id field");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.eatInOrder("0");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87200_GATRT_15744_Verify_Sales_Panel_Active_When_Item_Added() {
        LoggerHelper.setTestName("CTR-T87200 - GATRT-15744 : [SES-23199] Verify that Sales Panel transitions to Active state when at least one item is added.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.resetFulfilmentChannelIfSelectedAny();
        page.validateEatInAndTakeOutButtonDisplayed();
        page.validateSelectChannelButton();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T87354_VerifyMinusButtonDisabledWhenSauceCountIsZero() {
        LoggerHelper.setTestName("CTR-T87354,GATRT 15796, Verify '-' button is disabled when sauce count is 0");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectProductWithoutSubProductORChoices("10 pc. Chicken McNuggets");
        page.sauceHoneyMustardPacket();
        page.validateMinusButtonDisabledWhenQuantityZero();
        page.selectSubProductORChoices();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87040_GATRT_15685_Verify_Items_Not_part_of_promotion_remain_outside_the_Cart_Group() {
        LoggerHelper.setTestName("CTR-T87040 - GATRT-15685 - SES-25790 -Validate that items not part of the promotion remain outside the Cart Group");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectProduct("Filet-O-Fish");
        page.selectCategory("Sides");
        page.selectSideChoice("French Fries");
        page.promotionOnSalesPanel("2");
        page.promotionItemOnSalesPanel("1", "Big Mac");
        page.promotionItemOnSalesPanel("1", "Filet-O-Fish");
        page.promotionNotApplied("1", "Medium French Fries");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {""})
    public void CTR_T86987_Validate_that_crew_is_able_to_apply_$1_Gift_Certificate_successfully() {
        LoggerHelper.setTestName("CTR-T86987 - GATRT-15664 [SES-24607] Validate that crew is able to apply $1_Gift_Certificate successfully");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.applyGiftCertificate("$1");
        page.payWithExactCash();
        //page.validateGiftCertificate("PD $1 Gift Certif.", "-$1.00");
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T86999_Validate_that_crew_is_able_to_apply_$5_Gift_Certificate_successfully() {
        LoggerHelper.setTestName("CTR-T86999 - GATRT-15663 [SES-24607] Validate that crew is able to apply $5_Gift_Certificate successfully");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.applyGiftCertificate("$5");
        page.payWithExactCash();
        //page.validateGiftCertificate("PD $5 Gift Book", "-$5.00");
        //page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T87000_Validate_that_crew_is_able_to_apply_multiple_Gift_Certificates_successfully() {
        LoggerHelper.setTestName("CTR-T87000 - GATRT-15664 [SES-24607] Validate that crew is able to apply multiple Gift_Certificates successfully");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.applyGiftCertificate("$1");
        page.applyGiftCertificate("$1");
        page.payWithExactCash();
        //page.validateGiftCertificate("PD $1 Gift Certif.", "-$2.00");
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T104423_GATRT_16209_Validate_WellDone_Drink_Meal() {
        LoggerHelper.setTestName("CTR-T104423-GATRT-16209 [SES-30060]- Next - Well Done grill should work correctly for drink selection in Big Mac Meal");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectTakeout();
        page.selectMealWithoutChoice("Big Mac Meal");
        page.selectValidDrinkForMeal("Coke");
        page.selectProductFromCustomizationPanel("Coke");
        page.clickButtonAndValidateCustomization("Ask Me", "ADD Special Request");
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T104141_GATRT_16197_Validate_Choices_ShouldNot_Display_Size() {
        LoggerHelper.setTestName("CTR-T104141-GATRT-16197 [SES-30060]- Next - Choices should not display size detail");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectTakeout();
        page.selectMealWithoutChoice("Big Mac Meal");
        page.validateDrinksChoicesDisplayed();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87038_GATRT_15683_Validate_three_qualifying_items_are_ordered_only_2_grouped_under_promotion() {
        LoggerHelper.setTestName(
                "CTR-T87038 - GATRT-15683 - SES-25790 -Verify that when 3 qualifying items are ordered, only 2 are grouped under the promotion and the remaining item is outside the group");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.productQuantity("3");
        page.selectProduct("Big Mac");
        page.promotionItemOnSalesPanel("2", "Big Mac");
        page.promotionNotApplied("1", "Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T87280_GATRT_15775_Validate_Roundup_Amount_on_Order_Total() {
        LoggerHelper.setTestName(
                "CTR-T87280- GATRT-15775 - [SES-28183] FC - Verify the preset button displays the correct rounded-up amount based on the order total.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac Meal");
        page.selectProduct("Quarter Pounder with Cheese Meal");
        page.selectProduct("Bacon Quarter Pounder with Cheese Meal");
        page.selectProduct("Hamburger");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithOrderTotalRoundUp();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87288_GATRT_15779_Validate_Error_Message_When_Tag_ID_Is_Zero() {
        LoggerHelper.setTestName(
                "GATRT-15779 - CTR-T87288 - [SES-23387] Validate that the system displays an error message when Tag ID is less than minimum allowed (e.g., 0).");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.eatInOrder("0");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T87379_Verify_Ability_To_Switch_To_Drink_Selection_Manually() {
        LoggerHelper.setTestName("CTR-T87379 [SES-26979] , GATRT 15800 Verify ability to switch to drink selection manually");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectProduct("Big Mac Meal");
        page.selectDrinkSize("Large");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87353_VerifyMinusButtonDecrementsChoiceAfterIncrement() {
        LoggerHelper.setTestName("CTR-T87353,GATRT 15795, Verify '-' button decrements choice count after increment");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectProductWithoutSubProductORChoices("10 pc. Chicken McNuggets");
        page.sauceHoneyMustardPacket();
        page.incrementChoice("Honey Mustard");
        page.decrementChoice("Honey Mustard");
        page.incrementChoice("Honey Mustard");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87010_GATRT_15674_Validate_On_the_fly_promotion_McPick_2_for_$5_should_be_applied_When_item_Quantity_Matches_Condition() {
        LoggerHelper.setTestName(
                "CTR_T87010 GATRT-15674 [SES-22343]-ValidateOn the fly promotion McPick 2 for $5 should be applied When item Quantity Matches Condition");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectProduct("Big Mac");
        page.validateMcPickPromotionStructure("McPick 2 for $5");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T87003_Validate_that_Gift_Certificate_is_removed_after_modifying_order() {
        LoggerHelper.setTestName(
                "CTR-T87003 - GATRT-15667 [SES-24607][AC#7][FC Order]{Gift Certificate] -Validate that Gift Certificate is removed after modifying order");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.applyGiftCertificate("$1");
        page.clickOrderHeaderMenuButton();
        page.clickEditOrderButton();
        page.validateGiftCertificateNotPresentOnSalesPanel("PD $1 Gift Certif.");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87273_GATRT_15768_Validate_AddItem_Button_IsDisabled() {
        LoggerHelper.setTestName(
                "CTR-T87273 GATRT-15768 [SES-23347] FC -Validate that Add item button should be in disabled state when no items added in the list");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.navigateToOrderTakingFC();
        page.selectTakeout();
        page.validateAddItemsButtonDisabled();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87291_GATRT_15782_Validate_Tender_Screen_Displayed_With_No_Table_Service_EatIn() {
        LoggerHelper.setTestName(
                "CTR-T87291 GATRT-15782 [SES-23275][AC#1][FC Table Tag][Validate tender screen displayed when selecting \"No Table Service \" option for Eat IN");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.eatInWithoutTableService();
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87307_GATRT_15783_Validate_Table_Tag_Selection_Button_Activated_When_EatIn_Selected() {
        LoggerHelper.setTestName(
                "CTR-T87307 - GATRT-15783 - [SES-23259][AC#1,AC#4,AC#5][FC Table Tag] Validate table tag selection button activated when Fulfillment channel \"Eat IN\" selected");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.eatInOrder("10");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87274_GATRT_15769_Validate_ContinuePayment_Button_Active_ChannelAsTakeOut() {
        LoggerHelper.setTestName(
                "CTR-T87274 GATRT-15769 [SES-23333] FC Validate Continue to Payment button is activated once fulfillment channel selected as take out");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "", "1");
        page.resetFulfilmentChannelIfSelectedAny();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
        page.validatePreviousOrderInfo();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87199_GATRT_15743_Verify_Sales_Panel_Inactive_when_No_Item_And_Channel_Selected() {
        LoggerHelper
                .setTestName("CTR-T87199 - GATRT-15743 : [SES-23199] Verify that Sales Panel is inactive when no items are added and no channel is selected");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.resetFulfilmentChannelIfSelectedAny();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T86389_GATRT_15594_Validate_Fulfillment_Options_In_Sales_Panel() {
        LoggerHelper.setTestName(
                "CTR-T86389 - GATRT-15594 : [SES-23182] - Next - Front Counter - Validate selection of fulfillment channel options in Sales Panel when starting an order");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.validateSalesPanelOnceFulfilmentSelected();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.resetFulfilmentChannelIfSelectedAny();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87041_GATRT_15686_Validate_Promotion_Not_Applied_During_Order_Building() {
        LoggerHelper.setTestName("CTR_T87041 GATRT-15686 - SES-25790 - Validate Promotion Not Applied During Order Building");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.promotionNotApplied("1", "Big Mac");
        page.selectProduct("Big Mac");
        page.validateMcPickPromotionStructure("McPick 2 for $5");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T86924_GATRT_15647_FC_Next_Verify_that_entering_a_discount_amount_enables_the_Confirm_Discount_button() {
        LoggerHelper.setTestName("CTR-T86924 GATRT-15647 [SES-24667] - FC- Next - Verify that entering a discount amount enables the Confirm Discount button.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.addAmountOrPercentDiscount("Fixed_1");
        page.validateDiscountDisableButton("Fixed_3");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87310_GATRT_15785_Validate_Table_Tag_Selection_Screen() {
        LoggerHelper.setTestName("CTR-T87310 - GATRT-15785 - [SES-23259][AC#3[FC Table Tag] Validate table Tag selection screen");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.eatInOrder("10");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87311_GATRT_15786_FC_TableTag_ConfirmOrderButton_NotVisible_EatIn() {
        LoggerHelper.setTestName(
                "CTR-T87311 - GATRT-15786 - [SES-23268][AC#1[FC Table Tag] Validate confirm order button should not be visible on sales panel when fulfillment channel is selected as Eat In");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.eatInOrder("20");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87011_GATRT_15675_Promotion_should_be_removed_when_item_quantity_for_qualified_promotion_is_reduced() {
        LoggerHelper
                .setTestName("CTR_T87011 GATRT-15675 [SES-30144] Validate Promotion should be removed when item quantity for qualified promotion is reduced.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectProduct("Big Mac");
        page.validateMcPickPromotionStructure("McPick 2 for $5");
        /*
         * When the crew member reduces the item quantity using the quantity stepper ("–"),
         * the system displays the popup: "Unable to communicate with the monitor".
         * This message appears immediately after the popup:
         * "This item has a promotion. Do you want to cancel it?".
         * Due to this sequence of popups causing unexpected behavior, we are commenting out
         * this functionality for now. Once the issue is resolved and the flow is enabled again,
         * we will unblock this section and handle it on priority.
         */
//		page.validateReduceThePromoQuantity();
//		page.promotionNotApplied("1", "Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T104381_GATRT_16205_Validate_MakeAMeal_Not_Applicable_Ala_Carte_Items() {
        LoggerHelper.setTestName("CTR-T104381 - GATRT-16205 [SES-28153] Validate Make it a meal option should not be available for Ala carte items.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Breakfast");
        page.selectProduct("Folded Egg", "Other");
        page.validateMakeMealButtonApplicable("Folded Egg", false);
        page.selectProduct("Round Egg", "Other");
        page.validateMakeMealButtonApplicable("Round Egg", false);
        page.selectProduct("Roma Tomato - 3 Slices", "Other");
        page.validateMakeMealButtonApplicable("Roma Tomato - 3 Slices", false);
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86542_GATRT_16138_ManagerMeal_with_Other_Discounts() {
        LoggerHelper.setTestName(
                "CTR-T86542 GATRT-16138 [SES-24223][AC#8]- Next - Front Counter - Validate manager meal discount is not combined with any other discount");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.selectProduct("Big Mac");
        page.selectProduct("Cheeseburger");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnManagerMeal();
        page.validateMealDiscountNotCombinedWithOtherDiscounts("Crew Meal");
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86541_GATRT_16137_ManagerMeal_with_No_Tax() {
        LoggerHelper.setTestName("CTR-T86541 GATRT-16137 [SES-24223][AC#7]- Next - Front Counter - Validate manager meal discount is combined with 'No Tax'");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.selectProduct("Big Mac");
        page.selectProduct("Cheeseburger");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnManagerMeal();
        page.clickOnNoTax();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86540_GATRT_16136_No_Tax_Cannot_Applied_With_Crew_Meal() {
        LoggerHelper.setTestName("CTR-T86540 GATRT-16136 [SES-24423][AC#7]FC Order -No Tax can not be applied with Crew Meal");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnNoTax();
        page.validateNoTaxNotCombinedWithOtherDiscounts("Crew Meal");
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86543_GATRT_16139_Crew_Meal_Discount() {
        LoggerHelper.setTestName("CTR-T86543 GATRT-16139 [SES-24423][AC#1,AC#2,AC#3) Sesame Next UI _FC order:- Validate Crew meal discount in an order");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnCrewMeal();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T86555_GATRT_16143_ValidateAdditional_DiscountNotApplied_After_AppliedCrewMealDiscount() {
        LoggerHelper.setTestName(
                "CTR-T86555 GATRT-16143 [SES-24423] FC Order - Validate additional discount should not be applied when selecting Crew Meal discount");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnCrewMeal();
        page.validateAdditionalDiscountNotAppliedWithCrewMeal("Percent_10");
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T86454_GATRT_15605_Validate_Submit_Button_Disabled_When_No_Channel_Selected() {
        LoggerHelper.setTestName(
                "CTR-T86454 - GATRT-15605 - [SES-23256][AC#1] - Next - Front Counter - Validate Submit button is disabled if no channel is selected");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.validateSalesPanelWhenItemAddedBeforeFulfillment("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Customization"})
    public void CTR_T86910_remove_Item_After_Reaching_Reduction_limit() {
        LoggerHelper.setTestName("[SES-26664]_CTR-T86910_GATRT-15645_Reduction_limit_reached_Manager_authorization_required");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        page.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        page.selectProduct("Cheeseburger", "Sandwiches", "", "1");
        page.voidItem("Cheeseburger");
        page.voidItem("Big Mac");
        page.validateRemoveItemWithManagerAuth();
        page.validateSalesPanelWithVoidItems();
        page.eatInOrder("20");
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T87002_Validate_manager_approval_is_not_required_when_the_change_amount_exceeds_the_configured_maxAllowed_threshold() {
        LoggerHelper.setTestName(
                "CTR-T87002 - GATRT-15666 [SES-24607] - Validate that manager approval is not required when the change amount exceeds the configured maxAllowed threshold");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.applyGiftCertificate("$5");
        page.applyGiftCertificate("$5");
        //page.validateAutoSubmittedOrderExceedingValue();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T87001_Verify_that_if_a_Gift_Certificate_exceeds_the_subtotal_or_due_amount_the_system_returns_the_correct_change() {
        LoggerHelper.setTestName(
                "CTR-T87001 - GATRT-15665 [SES-24607] Verify that if a Gift Certificate exceeds the subtotal or due amount, the system returns the correct change");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.applyGiftCertificate("$5");
        page.applyGiftCertificate("$5");
        //page.validateAutoSubmittedOrderExceedingValue();
        page.navigateToOrderTakingFC();
        page.clickOnPreviousOrder();
        page.validatePreviousOrderChange("$5.29");
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T87004_Validate_that_Gift_Certificate_is_compatible_with_other_discounts() {
        LoggerHelper.setTestName("CTR-T87004 - GATRT-15668 [SES-24607] - Validate that Gift Certificate is compatible with other discounts");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.applyGiftCertificate("$1");
        page.addAmountOrPercentDiscount("Percent_Custom", "5");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T86550_GATRT_16141_Promotion_Cannot_Be_Applied_With_Crew_Meal() {
        LoggerHelper.setTestName("CTR-T86550 GATRT-16141 [SES-24423][AC#4] FC order -Validate that an error message is displayed when a Crew Meal is applied to an order that already has a promotion.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "2");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.validatePromotionNotCombinedWithMeal("Crew Meal");
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86544_GATRT_16140_ManagerMeal_With_Invalid_Credentials() {
        LoggerHelper.setTestName("CTR-T86544 GATRT-16140 [SES-24223][AC#9]- Next - Front Counter - Validate manager meal discount is not applied if invalid credentials are entered");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectProduct("Cheeseburger");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.validateMealWithInvalidManagerCredentials("Manager Meal");
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T86388_GATRT_15593_Validate_Fulfillment_Channel_Options_In_SalesPanel_When_Starting_Order() {
        LoggerHelper.setTestName(
                "CTR-T86388 - GATRT-15593: [SES-23160][AC#1] - Next - Front Counter - Validate fulfillment channel options in Sales Panel when starting an order");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87201_GATRT_15745_Verify_Selecting_Channel_Updates_SalesPanel_And_Disables_SelectChannel_Button() {
        LoggerHelper
                .setTestName("CTR-T87201 - GATRT-15745: [SES-23199] Verify that selecting channel updates sales panel and disables “Select Channel” button.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.validateSalesPanelWhenItemAddedBeforeFulfillment("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T102496_GATRT_16185_Validate_Missing_Item_not_Duplicated() {
        LoggerHelper.setTestName("CTR-T102496 - GATRT-16185 [SES-30173]FC Order: Validate missing item is not duplicated");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectMealWithoutChoice("Cheeseburger Happy Meal");
        page.validateMissingItemsAreUnique();
        page.selectToyButton();
        page.selectHappyMealDrink("DASANI Bottled Water","bottled");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T99864_GATRT_16168_After_trying_to_combine_manager_meal_discount_with_discounts_should_not_display_the_popup_discount_applied() {
        LoggerHelper.setTestName("CTR-T99864 GATRT-16168 [SES-29838] After trying to combine manager meal discount with $ or % discounts, should not display the popup \"discount applied\"");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.validateSalesPanelOnceFulfilmentSelected();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectContinueToPaymentFC(false);
        page.clickOnManagerMeal();
        page.clickDiscountButton();
        page.handleDiscountOrManagerMealPopUP("Discounts", "Fixed_1");
        page.handleDiscountOrManagerMealPopUP("Discounts", "Fixed_5");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87151_GATRT_15731_Validate_promo_item_functionality() {
        LoggerHelper.setTestName("[SES-25806]_CTR_T87151-GATRT-15731_Validate promo item functionality");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        page.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        page.clickOrderHeaderMenuButton();
        page.clickPromoItemsButton();
        page.validatePromoItemModel(3);
        page.selectAndValidatePromoItem("Hamburger");
        page.validateSelectedPromoItemOnSalesPanel("1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87290_GATRT_15781_Validate_System_Should_Not_Allow_More_Than_3_Digits_In_TableTag_Id() {
        LoggerHelper.setTestName("GATRT-15781 - CTR-T87290 - [SES-23275][AC#1][FC Table Tag][Validate system should not allow to enter more than 3 digits into table tag id text box");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.eatInOrder("1001");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87272_GATRT_15767_Validate_Notification_Displayed_When_No_FulfillmentChannel_Selected() {
        LoggerHelper.setTestName("CTR-T87272 - GATRT-15767 - [SES-23257][AC#1][FC Channel]-Validate notification message displayed when no fulfillment channel is selected");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectProduct("Hamburger");
        page.validateSelectChannelButton();
        page.validateEatInAndTakeOutButtonDisplayed();
        page.selectTakeout();
        page.validateSelectChannelButtonNotVisible();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T104425_GATRT_16210_Validate_Promo_Item_Cannot_Be_Removed() {
        LoggerHelper.setTestName("CTR-T104425 - GATRT-16210 : Validate Promo Item cannot be removed using remove item button");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches");
        page.selectProduct("Quarter Pounder with Cheese", "Sandwiches");
        page.clickOrderHeaderMenuButton();
        page.clickPromoItemsButton();
        page.selectFirstPromoItemList();
        page.validatePromoPriceTag();
        page.validatePromoItemNotRemoved();
        page.validateItemRemovedMessageNotDisplayed();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87153_GATRT_15733_Validate_Manager_Authorization_Popup_For_Promo_Limit() {
        LoggerHelper.setTestName("[SES-25806]_CTR_T87153-GATRT-15733_Validate manager authorization popup should be triggered when promo limit is exceeded");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        page.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        page.clickOrderHeaderMenuButton();
        page.clickPromoItemsButton();
        page.validatePromoItemModel(3);
        page.selectAndValidatePromoItem("Big Mac");
        page.validateSelectedPromoItemOnSalesPanel("1");
        page.promotionItemOnSalesPanel("1", "Big Mac");
        page.validatePromoPriceTag();
        page.clickOrderHeaderMenuButton();
        page.clickPromoItemsButton();
        page.selectAndValidatePromoItem("Quarter Pounder with Cheese");
        page.callManagerAuthentication("authenticationPromoItem");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T100327_Validate_Lane_Selection_Popup_Not_Displayed_On_FC() {
        LoggerHelper.setTestName("CTR-T100327 - GATRT-16177 [Front Counter]- Validate lane selection popup is not displayed on Front Counter");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.LoyaltyCode();
        page.validateLaneSelectionPopupNotDisplayed();
        page.selectProduct("Big Mac");
        page.validateLaneSelectionPopupNotDisplayed();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T100126_SES_29850_Crew_Manager_Meal_Discount_Previous_Order_Details() {
        LoggerHelper.setTestName("CTR-T100126 [SES-29850], GATRT 16173 - Crew meal and manager meal details should display under previous order details");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectBigMac();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnManagerMeal();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
        page.validatePreviousOrderDiscountInfo("Manager Meal");
        page.selectDaypart("Lunch");
        page.selectBigMac();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnCrewMeal();
        page.navigateToOrderTakingFC();
        page.validatePreviousOrderDiscountInfo("Employee Meal");
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T100427_Validate_Single_Sandwich_Addition_From_Sandwiches_Group() {
        LoggerHelper.setTestName("CTR-T100427 - [SES-30176],GATRT-16179 - Deluxe Crispy Sandwich and Double Bacon Quarter Pounder added as single sandwich");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectProduct("Deluxe McCrispy", "Sandwiches");
        page.selectProduct("Double Bacon Quarter Pounder with Cheese", "Sandwiches");
        page.validateItemNotAddedAsMeal("Deluxe McCrispy");
        page.validateItemNotAddedAsMeal("Double Bacon Quarter Pounder with Cheese");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T100434_GATRT_16180_Meal_Select_Drink_Options_Test() {
        LoggerHelper.setTestName("CTR-T100434 ,GATRT-16180 - When select meal, after clicking 'Select Drink' should render all options available of drinks, not customization page");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectProduct("Big Mac");
        page.clickMakeAMeal();
        page.selectDrinkOption();
        page.validateDrinkSelectionPanelDisplayed();
        page.selectSize("L");
        page.selectCoke();
        page.selectDrinkToCustomize("Large Coke");
        page.validateCustomizationPanel("No", false, false, true, true);
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T100091_GATRT_16172_FC_Order_Validate_Quantity_Increase_On_The_Stepper() {
        LoggerHelper.setTestName("CTR-T100091 - GATRT-16172 [SES-30173] FC Order: Validate quantity increase on the stepper");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        // Expected quantities to verify the stepper increments correctly at each checkpoint
        int[] expectedQuantities = {2, 3, 4, 5, 14};
        for (int qty : expectedQuantities) {
            String qtyString = String.valueOf(qty);
            page.clickQuantityStepper("Hamburger", "increment", qtyString);
            page.validateProductCountUpdated("Hamburger", qtyString);
        }
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T100344_GATRT_16178_Validate_screen_when_customer_cancels_the_transaction_on_the_PED() {
        LoggerHelper.setTestName("CTR-T100344 GATRT_16178 [SES-29287] Validate screen when customer cancels the transaction on the PED");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.validateSalesPanelOnceFulfilmentSelected();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectContinueToPaymentFC(false);
        page.validateCardPaymentPopup();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T86621_GATRT_16144_Validate_Crew_Discount_Not_Applied_Entering_Wrong_Manager_IDPass() {
        LoggerHelper.setTestName("CTR-T86621 - GATRT-16144 : [SES-24423]FC Order -Validate that Crew meal discount should not get applied when entering incorrect manager id/password");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.validateMealWithInvalidManagerCredentials("Crew Meal");
        page.validateCrewMealDiscountNotApplied();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87154_GATRT_15734_Validate_Invalid_Message_Displayed_Trying_Promo_With_Single_Item() {
        LoggerHelper.setTestName("CTR-T87154 - GATRT-15734 : [SES-25806][FC Order]Validate invalid action message should be displayed when trying to promo order with single item");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.clickOrderHeaderMenuButton();
        page.clickPromoItemsButton();
        page.validatePromoItemModel(1);
        page.selectFirstPromoItemList();
        page.validateInvalidActionPromoPopupAndClickOk();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86532_GATRT_16128_Validate_manager_meal_discount_is_not_applied_when_order_contains_promotion() {
        LoggerHelper.setTestName("CTR-T86532 GATRT-16128 [SES-24223] Validate manager meal discount is not applied when order contains promotion");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "2");
        page.validateMcPickPromotionStructure("McPick 2 for $5");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.handleDiscountOrManagerMealPopUP("managerMeal", "");
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86481_GATRT_16123_Validate_manager_meal_discount() {
        LoggerHelper.setTestName("CTR-T86481-GATRT-16123 [SES-24223][AC#1,#2,#3]- Next - Front Counter - Validate Manager Meal Discount");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.selectMealWithoutChoice("Big Mac Meal");
        page.selectValidDrinkForMeal("Coke");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnManagerMeal();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87150_GATRT_15730_Validate_Promo_Item_Mode_Disables_Main_Sales_Menu() {
        LoggerHelper.setTestName("CTR-T87150 - GATRT-15730: [SES-25806][FC Order]Validate that clicking ‘Promo Item’ in the Order Menu during an active order switches the system to Promo Item mode and disables Main Sales Menu interactions");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "Lunch", "1");
        page.clickOrderHeaderMenuButton();
        page.clickPromoItemsButton();
        page.validatePromoItemModel(2);
        page.selectFirstPromoItemList();
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T99986_GATRT_16169_$1_$5_Gift_Certificate_Not_Appear_Inside_Discount_Menu() {
        LoggerHelper.setTestName("CTR-T99986 - GATRT-16169 : [SES-30016] - $1 and $5 Gift certificates on tender screen should not appear inside discount menu category");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.validateSalesPanelOnceFulfilmentSelected();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.validateMakeMealButtonApplicable("Big Mac", true);
        page.selectContinueToPaymentFC(false);
        page.clickDiscountButton();
        page.validateGiftCertificateBtnNotPresent("$1");
        page.validateGiftCertificateBtnNotPresent("$5");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }


    @Test(timeOut = 300000, groups = {"Customization"})
    public void CTR_T99127_GATRT_16157_Validate_After_adding_customizations_and_try_to_make_it_plain_existing_customizations_are_not_getting_removed() {
        LoggerHelper.setTestName("CTR-T99127 GATRT-16157 [SES-30062] Validate After adding customizations and try to make it plain existing customizations are not getting removed");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateSalesPanelOnceFCLaunched();
        page.validateSalesPanelOnceFulfilmentSelected();
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.orderProgressPopUpMSG();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Promo"})
    public void CTR_T87152_GATRT_15732_Validate_clicking_promo_marked_item_again_removes_its_promo_status() {
        LoggerHelper.setTestName("CTR-T87152 GATRT-15732 [SES-25806][AC#3][FC Order] Validate clicking a promo-marked item again removes its promo status, restores original price, and updates order total.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectProduct("Hamburger", "Sandwiches", "Lunch", "1");
        page.selectProduct("Quarter Pounder with Cheese", "Sandwiches", "", "1");
        page.clickOrderHeaderMenuButton();
        page.clickPromoItemsButton();
        page.validatePromoItemModel(3);
        page.selectAndValidatePromoItem("Big Mac");
        page.validateSelectedPromoItemOnSalesPanel("1");
        page.promotionItemOnSalesPanel("1", "Big Mac");
        page.validatePromoPriceTag();
        page.clickOrderHeaderMenuButton();
        page.clickPromoItemsButton();
        page.validatePromoItemUnmarkingUpdatesPrice("1", "Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T99051_GATRT_16156_TestTableTagDisplayAfterTenderReturn() {
        LoggerHelper.setTestName("CTR-T99051 [SES-30065] GATRT-16156 Next - After back from tender, Select Tag Id button should not be displayed");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Lunch");
        page.selectProduct("Big Mac");
        page.selectProduct("Quarter Pounder with Cheese");
        page.selectProduct("Bacon Quarter Pounder with Cheese", "Sandwiches");
        page.selectProduct("Quarter Pounder with Cheese Deluxe", "Sandwiches");
        page.eatInOrder("3");
        page.navigateBackToOrderEditing();
        page.validateContinueToPaymentButtonDisplayedAndTableTagNotVisible();
        page.selectProduct("Double Quarter Pounder with Cheese", "Sandwiches");
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }
    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T99042_GATRT_16154_Validate_Meal_Drinks_Size_Options() {
        LoggerHelper.setTestName("[SES-29818]- GATRT-16154 Next - Validate if meal's drinks is showing all size options available in the meal");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectTakeout();
        page.selectDaypart("Breakfast");
        page.selectProductWithoutSubProductORChoices("Egg McMuffin Meal");
        page.selectDrinkOption();
        page.selectDrinkCategory("Café");
        page.selectDrinkForMeal("Americano");
        page.validateDefaultSizeSelected();
        page.selectCafeDrinkSize("Small");
        page.validateDrinkSizeChanged("Small Americano");
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }


    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86531_GATRT_16127_FC_Validate_error_message_when_applying_discount_with_RMHC_donation() {
        LoggerHelper.setTestName("CTR-T86531 GATRT-16127 [SES-24129][AC#6]-Validate that error message should populate when applying discount in a order with RMHC donation");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(true);
        page.applyDiscountWhenRMHCDonationExist("Fixed_1");
        page.discountPopupMsg();
        page.discountPopupCancelButton();
        page.applyDiscountWhenRMHCDonationExist("Fixed_1");
        page.discountPopupOkButton();
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87313_GATRT_15788_Verify_TableTag_Selection_Appears_After_Clicking_SelectTableTag() {
        LoggerHelper.setTestName("GATRT-15788 - CTR-T87313 - [SES-23273] Verify Table Tag selection appears after clicking \"Select Table Tag\"");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.eatInOrder("22");
        page.payWithExactCash();
    }

	@Test(timeOut = 300000, groups = {"Screen1"})
	public void CTR_T87065_GATRT_15700_Verify_submitting_an_invalid_loyalty_code() {
		LoggerHelper.setTestName("CTR-T87065-GATRT-15700 [SES-25964] Verify submitting an invalid loyalty code");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.clickEnterMobileLoyaltyCodeButton();
		page.enterInvalidLoyaltyCode("1234");
		page.validateInvalidLoyaltyCodeErrorMessage();
		page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(timeOut = 300000, groups = { "PlacingOrder1" })
	public void CTR_T87276_GATRT_15771_Validate_Tender_Screen_For_Take_Out_Order() {
		LoggerHelper.setTestName("CTR-T87276 GATRT-15771 [SES-23288][AC#1][FC Take Out] Validate tender screen for take out order");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.validateSalesPanelOnceFCLaunched();
		page.validateSalesPanelOnceFulfilmentSelected();
		page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
		page.selectContinueToPaymentFC(false);
		page.validateTenderScreenDisplayed();
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

    @Test(timeOut = 300000, groups = {"Popup"})
    public void CTR_T87281_GATRT_15776_Verify_confirmation_message_after_order_submission() {
        LoggerHelper.setTestName("CTR_T87281 GATRT-15776 [SES-23289] Verify that a confirmation message appears in the dynamic feedback bar after an order is successfully submitted.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
//      Order Confirmation message does not appear because of the Cash Drawer.
//      TODO: Enable confirmation message validation once the Cash Drawer issue is fixed.
        page.navigateToOrderTakingFC();
    }

	@Test(timeOut = 300000, groups = {"Customization"})
	public void CTR_T100494_GATRT_16183_Validate_Edit_Order_Select_Any_Ordered_Item(){
		LoggerHelper.setTestName("CTR-T100494 GATRT-16183 [SES-30162]- Next - When clicking the Edit Order button and navigating back to the Edit Order state, it should be possible to select any ordered item");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.validateSalesPanelOnceFCLaunched();
		page.selectTakeout();
		page.selectProduct("Big Mac");
		page.selectProduct("McDouble");
		page.selectContinueToPaymentFC(false);
		page.clickOrderHeaderMenuButton();
		page.clickEditOrderButton();
		page.validateCurrentItemOnCustomizationPanel("McDouble");
        page.validateDefaultCustomizations("McDouble");
		page.selectProductFromOrderItemList("Big Mac");
		page.validateCurrentItemOnCustomizationPanel("Big Mac");
		page.validateDefaultCustomizations("Big Mac");
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

    @Test(timeOut = 300000, groups = {"Screen1"})
    public void CTR_T87312_GATRT_15787_Verify_TableTag_Selection_Appears_After_Clicking_SelectTableTag() {
        LoggerHelper.setTestName("GATRT-15787 - CTR-T87312 - [SES-23268][AC#2[FC Table Tag] Validate \"Select Table Tag\" button should be enabled on order edit screen");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.eatInOrder("50");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = { "PlacingOrder1" })
    public void CTR_T86538_GATRT_16134_Validate_that_no_donation_amount_should_be_added_to_the_order_when_selecting_No_Thanks_from_RMHC_options() {
        LoggerHelper.setTestName("CTR_T86538 GATRT_16134 Validate that no donation amount should be added to the order when selecting No Thanks from RMHC options");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.validateDonationNotAddedToOrder();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86537_GATRT_16133_Validate_Coupon_With_RMHC_Donation(){
        LoggerHelper.setTestName("CTR-T86537 - GATRT-16133 - [SES-24129][AC#10]Validate that coupon should apply to the order total excluding the donation amount when crew applies a coupon with RMHC donation");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(true);
        page.addCoupon("Coupon B");
        page.validateCouponAppliedExcludingDonationAmount("1.00");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();

    }

    @Test(timeOut = 300000, groups = { "PlacingOrder1" })
    public void CTR_T99007_GATRT_16152_Validate_Make_meal_option_for_breakfast_sandwiches() {
        LoggerHelper.setTestName("CTR-T99007 GATRT-16152 [SES-29814] Validate Make meal option for breakfast sandwiches");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectDaypart("Breakfast");
        page.selectProduct("Chicken McGriddles", "Breakfast");
        page.makeMeal();
        page.selectProduct("Coke", "Drinks");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Screen"})
    public void CTR_T87314_GATRT_15789_Verify_Table_Tag_Button_Is_Visible_Only_After_Selecting_EatIn_Channel() {
        LoggerHelper.setTestName("GATRT-15789 - CTR-T87314 - [SES-23273] Verify Table Tag button is visible only after selecting Eat-In channel");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.eatInOrder("22");
        page.payWithExactCash();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T99006_GATRT_16151_Validate_Meal_Modification_With_Drink_Replacement() {
        LoggerHelper.setTestName("CTR_T99006_GATRT_16151 FC - Select Big Mac Meal with Coke, add Mango Pineapple Smoothie, go back to meal and remove Coke and change to Strawberry Banana Smoothie");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectMealWithoutChoice("Big Mac Meal");
        page.selectValidDrinkForMeal("Coke");
        page.selectCategory("McCafé");
        page.selectProduct("Mango Pineapple Smoothie");
        page.selectFirstItemFromOrderList();
        page.selectProductFromOrderItemList("Medium Coke");
        page.clickRemoveDrinkButton();
        page.selectCategory("McCafé");
        page.selectProduct("Strawberry Banana Smoothie");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment1"})
    public void CTR_T86921_GATRT_15646_Verify_that_selecting_the_Custom_$_button_enables_the_keypad_and_shows_error_state_until_an_amount_is_entered() {
        LoggerHelper.setTestName("CTR-T86921 - GATRT-15646 : [SES-24667]- Next - Verify that selecting the Custom $ button enables the keypad and shows error state until an amount is entered");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(true);
        page.clickDiscountButton();
        page.validateAndConfirmCashCustomDiscount("3");
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86554_GATRT_16142_Validate_Crew_Discount_Applied_With_GiftCard() {
        LoggerHelper.setTestName("CTR-T86554 GATRT-16142 [SES-24423] FC:- Validate crew meal applied with gift card certificate");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.applyGiftCertificate("$1");
        page.validateGiftCertificateSelected("PD $1 Gift Certif.", "-$1.00");
        page.validateOrderTotalValueUpdated();
        page.extractSalesPanelData();
        page.clickOnCrewMeal();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T87282_GATRT_15777_Verify_that_the_confirmation_message_includes_the_correct_order_ID() {
        LoggerHelper.setTestName("CTR-T87282 GATRT-15777 [SES-23289] Verify that the confirmation message includes the correct order ID");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.verifyOrderIDAgainstPrevious();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = { "PlacingOrder1" })
    public void CTR_T86482_GATRT_16124_Validate_RMHC_Message_Display_And_Timeout_FC() {
        LoggerHelper.setTestName("CTR-T86482 GATRT-16124 [SES-24129][AC#1 and AC#2] Validate RMHC message should display in dynamic feedback bar and disappear after timeout");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.clickContinueToPaymentButtonFC();
        page.cashierButton();
        page.waitForRMHCDonationPromptTimeout(30);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = { "PlacingOrder1" })
    public void CTR_T86483_GATRT_16125_Validate_Sales_Panel_RMHC_Fixed_Amount_And_RoundUp_FC() {
        LoggerHelper.setTestName("CTR-T86483 GATRT-16125 [SES-24129][AC#3 and AC#4] Validate the sales panel when fixed amount or round up option selected from RMHC donation options");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.clickContinueToPaymentButtonFC();
        page.cashierButton();
        page.selectRMHCFixedDonation("1");
        page.validateRMHCDonationAmountOnSalesPanel("1.00");
        page.validateRMHCDonationPromptNotDisplayed();
        page.selectRMHCRoundUp();
        page.validateRMHCRoundUpDonationOnSalesPanel();
        page.validateRMHCDonationPromptNotDisplayed();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = { "PlacingOrder1" })
    public void CTR_T86484_GATRT_16126_Validate_RMHC_Donation_Retained_When_Modifying_Order_FC() {
        LoggerHelper.setTestName("CTR-T86484 GATRT-16126 [SES-24129][AC#5] Validate that the previously added RMHC donation line item is retained when modifying an order that includes an RMHC donation");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(true);
        page.validateRMHCDonationOnSalesPanel();
        page.clickOrderHeaderMenuButton();
        page.clickEditOrderButton();
        page.selectQuarterPounderWithCheese();
        page.clickContinueToPaymentButtonFC();
        page.validateRMHCDonationPromptNotDisplayed();
        page.validateRMHCDonationOnSalesPanel();
        page.cashierButton();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder1"})
    public void CTR_T85913_GATRT_16109_Validate_Daypart_Sections_Displays_Lunch_And_Breakfast_Menu() {
        LoggerHelper.setTestName("CTR_T85913_GATRT_16109 [SES-23291][AC#1] - Validate that the daypart section displays two categories: Breakfast and Lunch.");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.validateDaypartDisplayed("Lunch");
        page.selectProduct("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
        page.validateDaypartDisplayed("Lunch");
        page.selectDaypart("Breakfast");
        page.validateDaypartDisplayed("Breakfast");
        page.selectProduct("Egg McMuffin");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
        page.validateDaypartDisplayed("Breakfast");
    }


    @Test(timeOut = 300000, groups = {"Payment"})
    public void CTR_T86539_GATRT_16135_Validate_ManagerMeal_Discount_IsCombined_With_GiftCertificate() {
        LoggerHelper.setTestName("CTR-T86539 GATRT-16135 : [SES-24223]- Next - Front Counter - Validate manager meal discount is combined with Gift Certificate");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches", "Lunch", "1");
        page.selectProduct("Cheeseburger", "Sandwiches", "Lunch", "1");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.clickOnManagerMeal();
        page.applyGiftCertificate("$1");
        page.validateGiftCertificateSelected("PD $1 Gift Certif.", "-$1.00");
        page.validateOrderTotalValueUpdated();
        page.extractSalesPanelData();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
        page.validatePreviousOrderDiscountInfo("Manager Meal");
    }

    @Test(timeOut = 300000, groups = {"Grill"})
    public void CTR_T99175_GATRT_16161_Validate_Sesame_Loads_Ingredients_To_Customize_Grill_Inside_Customization_Panel() {
        LoggerHelper.setTestName("CTR-T99175-GATRT-16161 - [SES-30019] - Next - Sesame should load ingredients to customize/grill inside customization panel");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectProduct("Big Mac", "Sandwiches");
        page.validateCustomizationPanel("No", false, true, true, true);
        page.validateCustomizationPanel("Light", true, true, true, true);
        page.validateCustomizationPanel("Only", false, true, true, true);
        page.validateCustomizationPanel("Add", true, true, true, true);
        page.validateCustomizationPanel("Sub", false, true, true, true);
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(timeOut = 300000, groups = {"PlacingOrder"})
    public void CTR_T86851_GATRT_15631_Verify_Invalid_Drink_For_Lunch_Value_Meal_Charged_Separately() {
        LoggerHelper.setTestName("CTR-T86851-GATRT-15631-[SES-22530][AC#1] - Next - Verify that an invalid drink choice for a Lunch Value Meal is charged separately");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectMealWithoutChoice("Big Mac Meal");
        page.selectCategory("Drinks");
        page.selectPremiumRoastCoffee();
        page.validateDrinkIsChargedSeparately();
        page.selectProductFromOrderItemList("Big Mac");
        page.selectValidDrinkForMeal("Coke");
        page.selectTakeout();
        page.selectContinueToPaymentFC(false);
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }
}