package SesameCTR.SesameUXCTR;

import SesameCTR.BaseTestController;
import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;


public class FCCTR extends BaseTestController {

    @Override
    protected String getMarket() {
        return "US-PostMVP";
    }

    @Override
    protected String getReportName() {
        return "FC CTR Automation";
    }

    @Override
    protected String getReportFileName() {
        return "FC CTR-Automation";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";  // Change to "FC" if your tests primarily use Front Counter
    }

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
    }

    @Test(groups = {"functional"})
    public void CTR_T107600_GATRT_17061_Validate_UpdatedWelcomeMessageInDisplayedOnDefaultOrderTakingScreen() {
        LoggerHelper.setTestName("CTR-T107600 GATRT-17061 [SES-31106]-FC_Validate Updated welcome message in displayed on default order taking screen");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        SCREEN.validateWelcomeTextMessageOnOrderTakingScreen(); //BBI-T9364
    }

    @Test(groups = {"functional"})
    public void CTR_T107605_GATRT_17069_Validate_RMHDisplayedInsteadOfRMHCInFC() {
        runOnlyForPostMvp("CTR_T107605_GATRT_17069_Validate_RMHDisplayedInsteadOfRMHCInFC");// Because RMH is for MVP Builds and RMHC for Store build
        LoggerHelper.setTestName("CTR-T107605-[SES-31175]-FC_Validate RMH Displayed instead of RMHC in FC");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.orderAnySingleSandwich();//BBI-T8988
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false);//BBI-T9001
        SCREEN.ValidateRMHDisplayInsteadOfRMHCRoundUpButtonsAndPopUp();//BBI-T9749
        PAYMENT.validateAndTenderWithExactCash();//BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107609_GATRT_17073_Validate_RemovePromotionButtonOnTenderScreenWhenNoPromotionApplied() {
        LoggerHelper.setTestName("CTR_T107609 GATRT_17073 [SES-29294]-FC_Validate 'Remove Promotion' button displayed on Tender screen even when no promotion is applied");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.orderAnySingleSandwich(); // BBI-T8988
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PROMOTION.validateAndClickRemovePromotionButton(); // BBI-T9369
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
        SCREEN.validateCustomerReceipt(); // BBI-T8982
    }

    @Test(groups = {"functional"})
    public void CTR_T107610_GATRT_17076_Validate_RemovePromotionButtonOnTenderScreenWhenPromotionApplied() {
        LoggerHelper.setTestName("CTR-T107610 GATRT_17076 [SES-29294]-FC_Validate 'Remove Promotion' button displayed on Tender screen after applying promotion");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.applyPromotionalDealsAndSelectSandwichBigMac(); // BBI-T9085
        PROMOTION.validateSalesPanelWhenPromotionApplied(); // BBI-T8994
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PROMOTION.validateAndClickRemovePromotionButtonWhenPromotionIsApplied();// BBI-T9363
        PROMOTION.validateSalesPanelWhenPromotionIsRemovedViaTenderScreen(); // BBI-T9621
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
        SCREEN.validateCustomerReceipt(); // BBI-T8982
    }

    @Test(groups = {"functional"})
    public void CTR_T107603_GATRT_17066_Validate_LoadingMessageForPaymentInProgressFC() {
        runOnlyForPostMvp("CTR_T107603_GATRT_17066_Validate_LoadingMessageForPaymentInProgressFC"); // Because Loading Alert is not coming for Store Builds
        LoggerHelper.setTestName("CTR-T107603-[SES-29454]-FC_Validates loading message for Payment in progress");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.orderAnySingleSandwich();//BBI-T8988
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false);//BBI-T9001
        PAYMENT.validatesLoadingMessagesForPaymentInProgressAfterClickingOnExactCash();//BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107614_GATRT_17080_Validate_ProductRemainSelectedEvenAfterIncreasingQuantityAndCustomization() {
        LoggerHelper.setTestName("CTR-T107614 GATRT_17080 [SES-30890]-FC_Validate Product remains selected even after increasing quantity and customization");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.orderAnySingleSandwich(); // BBI-T8988
        ORDER.selectSandwichCheeseburger();
        CUSTOMIZATION.increaseQuantityAndCustomizeSecondSandwich(); //BBI-T9461
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107595_GATRT_17052_Validate_HappyMealItemsAppearAsExpandedWhenTheyShowThreeOrFewerMealItems() {
        LoggerHelper.setTestName("CTR-T107595 GATRT_17052 [SES-24291]-FC_Validate the Happy Meal items appear as expanded when they show three  or fewer meal items");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.selectHamburgerHappyMeal(); //BBI-T9323
        CUSTOMIZATION.validateMealCustomizationScreen(); //BBI-T9320
        ORDER.validateHappyMealOrder(); //BBI-T9323
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107594_GATRT_17051_Validate_MealItemsAppearAsExpandedWhenTheyShowThreeOrFewerMealItems() {
        LoggerHelper.setTestName("CTR-T107594 GATRT_17051 [SES-24291]-FC_Validate the Meal items appear as expanded when they show three or fewer meal items");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.orderAnySingleSandwich(); // BBI-T8988
        CUSTOMIZATION.validateMealItemsWithSizes();
        CUSTOMIZATION.validateMealCustomizationScreen(); //BBI-T9320
        ORDER.clickMakeAMeal();
        CUSTOMIZATION.validSelectDrinkButtonFromCustomizationPanel(); //BBI-T9322
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107617_GATRT_17083_Validate_CheeseburgerGroupedWhenNoCustomizationInTwoCheeseburgerMeal() {
        LoggerHelper.setTestName("CTR-T107617 GATRT_17083 [SES-32542]-FC_Validate product 'Cheeseburger' are grouped when no customization is added to the '2 Cheeseburger Meal' (default)");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.selectSandwichCheeseburger();
        ORDER.selectSandwichCheeseburger();
        CUSTOMIZATION.validateMealItemsWithSizes();
        CUSTOMIZATION.validateMealCustomizationScreen(); //BBI-T9320
        ORDER.clickMakeAMeal();
        CUSTOMIZATION.validSelectDrinkButtonFromCustomizationPanel(); //BBI-T9322
        SCREEN.validateProductGroupedOnSalesPanel(); //[BBI-T9346] //[BBI-T9345]
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
        SCREEN.validateCustomerReceipt();
    }


    @Test(groups = {"functional"})
    public void CTR_T107616_GATRT_17082_Validate_CheeseburgerGroupedWhenSameCustomizationInTwoCheeseburgerMeal() {
        LoggerHelper.setTestName("CTR-T107616 GATRT_17082 [SES-32542]-FC_Validate Cheeseburger are grouped when the same customization is added to the '2 Cheeseburger Meal'");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.selectSandwichCheeseburger();
        ORDER.selectSandwichCheeseburger();
        CUSTOMIZATION.validateMealItemsWithSizes();
        CUSTOMIZATION.validateMealCustomizationScreen(); //BBI-T9320
        ORDER.clickMakeAMeal();
        CUSTOMIZATION.validSelectDrinkButtonFromCustomizationPanel(); //BBI-T9322
        CUSTOMIZATION.validateGrillCustomizeSandwichToAddOneCompositionItem(); //BBI-T8993]
        CUSTOMIZATION.validateCustomizationProductOnSalesPanel();
        SCREEN.validateProductGroupedOnSalesPanel(); //[BBI-T9346] //[BBI-T9345]
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
        SCREEN.validateCustomerReceipt();
    }

    @Test(groups = {"functional"})
    public void CTR_T107615_GATRT_17081_Validate_MissingMultipleChoicesNavigation() {
        LoggerHelper.setTestName("CTR-T107615 GATRT_17081 [SES-32107]-FC_ missing multiple choices navigation'");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.selectHamburgerHappyMeal(); //BBI-T9323
        CUSTOMIZATION.validateMealCustomizationScreen(); //BBI-T9320
        ORDER.validateHappyMealOrder(); //BBI-T9323
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107608_GATRT_17072_Validate_EnterButtonIsDisabledOnEnteringLessThanFourDigitsOfLoyaltyCode() {
        LoggerHelper.setTestName("CTR-T107608-GATRT_17072 [SES-28859]-FC-Validate Enter button is disabled on entering less than 4 digits ofLoyalty code");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        MOBILEORDER.validateEnterButtonDisabledForShortLoyaltyCode();
        MOBILEORDER.validateInvalidLoyaltyCodeErrorMessage();
    }

    @Test(groups = {"functional"})
    public void CTR_T107613_GATRT_17079_Validate_ValidateTheProductRemainsSelectedEvenAfterDecreasingQuantityAndCustomization() {
        LoggerHelper.setTestName("CTR-T107613 GATRT_17079 [SES-30890]-FC_ Validate the Product remains selected even after decreasing quantity and customization");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.validateMultipleProductsInOrder(); //BBI-T10518
        ORDER.orderAnySingleSandwich(); // BBI-T8988
        CUSTOMIZATION.validateQuantityStepperForDecrement(); //BBI-T9474
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107795_GATRT_17093_ValidateReturnListOfDiscountTablesOptions() {
        LoggerHelper.setTestName("CTR-T107795 GATRT_17093 [SES-31241]-FC_Validate Return list of DiscountTables options");
        NAVIGATE.validateFCHomeScreen(nodeFC); // BBI-T9318
        ORDER.orderAnySingleSandwich(); // BBI-T8988
        PAYMENT.validateTakeOutButton(); // BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateManagerMeal(); // BBI-T9005
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
        SCREEN.validatePreviousOrders(); // BBI-T9451
    }

    @Test(groups = {"functional"})
    public void CTR_T107796_GATRT_17094_Validate_AllowNoAndAddCustomizationsToDirectlyReplaceLightCustomizationApplied() {
        LoggerHelper.setTestName("CTR_T107796 GATRT-17094-[SES-31596]-FC_[SNext][NA][GLO]Validate Allow No and ADD customizations to directly replace LIGHT customization applied");
        NAVIGATE.validateFCHomeScreen(nodeFC); //BBI-T9318
        ORDER.orderAnySingleSandwich();//BBI-T8988
        CUSTOMIZATION.validateGrillCustomizationScreenWithLightOptionsForSandwich();// BBI-T9032
        CUSTOMIZATION.validateGrillCustomizationScreenWithNoOptionsForSandwich();// BBI-T9018, BBI-T9525
        CUSTOMIZATION.validateGrillCustomizeSandwichToAddOneCompositionItem();// BBI-T8993, BBI-T9525
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false);//BBI-T9001
        PAYMENT.validateAndTenderWithExactCash();//BBI-T9015
    }

}
