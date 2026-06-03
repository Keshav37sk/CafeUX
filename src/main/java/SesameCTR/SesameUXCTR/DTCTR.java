package SesameCTR.SesameUXCTR;

import SesameCTR.BaseTestController;

import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class DTCTR extends BaseTestController {
    String lane1;

    @Override
    protected String getMarket() {
        return "US-PostMVP";
    }

    @Override
    protected String getReportName() {
        return "DT CTR Automation";
    }

    @Override
    protected String getReportFileName() {
        return "DT CTR Automation";
    }

    @Override
    protected String getCleanupMode() {
        return "OT";
    }// Change to "FC" if your tests primarily use Front Counter}

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
        lane1 = prop.getProperty("data.lane1");// just for reference have added it at test level to check
    }

    @Test(groups = {"functional"})
    public void CTR_T107611_GATRT_17078_Validate_RemovePromotionButtonOnTenderScreenWhenNoPromotionApplied() {
        LoggerHelper.setTestName("CTR_T107611 GATRT_17078 [SES-29294]-DT_Validate 'Remove Promotion' button displayed on Tender screen even when no promotion is applied");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        ORDER.orderAnySingleSandwich(); // BBI-T8988
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(false);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PROMOTION.validateAndClickRemovePromotionButton(); // BBI-T9369
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107618_GATRT_17084_Validate_RemovePromotionButtonOnTenderScreenWhenPromotionApplied() {
        LoggerHelper.setTestName("CTR-T107618 GATRT_17084 [SES-29294]-DT_Validate 'Remove Promotion' button displayed on Tender screen after applying promotion");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        ORDER.applyPromotionalDealsAndSelectSandwichBigMac(); // BBI-T9085
        PROMOTION.validateSalesPanelWhenPromotionApplied(); // BBI-T8994
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(false);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PROMOTION.validateAndClickRemovePromotionButtonWhenPromotionIsApplied();// BBI-T9363
        PROMOTION.validateSalesPanelWhenPromotionIsRemovedViaTenderScreen(); // BBI-T9621
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107688_GATRT_17085_Validate_Screen_When_Deselects_Multi_Order() {
        LoggerHelper.setTestName("CTR-T107688 - GATRT-17085 : [SES-31567]-DT_To Validate correctly update the screen when deselects Multi-Order");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        ORDER.orderAnySingleSandwich(); // BBI-T8988
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(false);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        SCREEN.validateRecallScreen(prop.getProperty("data.bigMac")); // BBI-T9097
        SCREEN.validateModelAfterInsertOrderButtonClicked(); // BBI-T9381
        SCREEN.validateMultiOrderButtonViaInsertOrderPopup(); // BBI-T9382
        // TODO: need to add BBI-T9383 once development completed
    }

    @Test(groups = {"functional"})
    public void CTR_T107598_GATRT_17058_validate_DrinkSizeChangeAndCustomizationOnOrder() {
        LoggerHelper.setTestName("CTR_T107598 GATRT_17058 [SES-29302]-DT_To validate change drink size and customization get applied to order");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        ORDER.orderAnySingleDrink(prop.getProperty("data.coke"), prop.getProperty("data.light"), prop.getProperty("data.LIGHT"), prop.getProperty("data.ice")); // BBI-T9023
        ORDER.validateDrinkSizeSelection(prop.getProperty("data.coke"), prop.getProperty("data.large"), prop.getProperty("data.large"), prop.getProperty("data.largeCoke"),prop.getProperty("data.add"), prop.getProperty("data.ADD"), prop.getProperty("data.lemon")); //BBI-T9357
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(true);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107601_GATRT_17062_Validate_UpdatedWelcomeMessageInDisplayedOnDefaultOrderTakingScreen() {
        LoggerHelper.setTestName("CTR-T107601 GATRT-17062 [SES-31106]-DT_Validate Updated welcome message in displayed on default order taking screen");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        SCREEN.validateWelcomeTextMessageOnOrderTakingScreen(); //BBI-T9364
    }

    @Test(groups = {"functional"})
    public void CTR_T107604_GATRT_17067_Validate_RMHDisplayedInsteadOfRMHCInTC() {
        LoggerHelper.setTestName("CTR-T107604-[SES-31175]-DT_Validate RMH Displayed instead of RMHC in FC");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        ORDER.orderAnySingleSandwich();//BBI-T8988
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        SCREEN.validateRMHCRoundUpButtonIsVisible();//BBI-T9403
        PAYMENT.validateSubmitOrder(false);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107793_GATRT_17091_Validate_user_cannot_Edit_Round_Up_donation_remains_when_editing_an_order() {
        LoggerHelper.setTestName("CTR-T107793 - GATRT-17091 : [SES-31142]-DT_Validate user can't Edit Round Up donation remains when editing an order");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        CUSTOMIZATION.validateOrderSandwichForDTOTFlow(); //BBI-T9447
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(true);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(true); // BBI-T9001
        PAYMENT.validateClickOnEditOrderOnTenderMenuScreen(); //BBI-T9042
        ORDER.selectSandwichBigMac();
        PAYMENT.continueToPaymentOnCS();
        PAYMENT.validateRMHCDonationOnSalesPanel(); //BBI-T9421
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107792_GATRT_17090_Validate_RMHC_donation_remains_in_the_order_after_selecting_Edit_Order() {
        LoggerHelper.setTestName("CTR-T107792 - GATRT-17090 : [SES-31142]-DT_RMHC donation remains in the order after selecting Edit Order");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        CUSTOMIZATION.validateOrderSandwichForDTOTFlow(); //BBI-T9447
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(true);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(true); // BBI-T9001
        PAYMENT.validateClickOnEditOrderOnTenderMenuScreen(); //BBI-T9042
        PAYMENT.validateRMHCDonationOnSalesPanel(); //BBI-T9421
        PAYMENT.continueToPaymentOnCS();
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107791_GATRT_17077_Validate_Quantity_Stepper_is_not_displayed_for_RMHC_donation_lines() {
        LoggerHelper.setTestName("CTR-T107791 - GATRT-17077 : [SES-31142]-DT-Validate Quantity Stepper is not displayed for RMHC donation lines");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        CUSTOMIZATION.validateOrderSandwichForDTOTFlow(); //BBI-T9447
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.addRMHRoundUpAndValidate(true); //BBI-T8995
        PAYMENT.validateRMHQuantityStepperNotVisible(); //BBI-T9422
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(true); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107794_GATRT_17092_Validate_no_new_RMHC_line_is_created_during_Edit_Order() {
        LoggerHelper.setTestName("CTR-T107794 - GATRT-17092 : [SES-31142]-DT_Validate no new RMHC line is created during Edit Order");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        CUSTOMIZATION.validateOrderSandwichForDTOTFlow(); //BBI-T9447
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(true);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(true); // BBI-T9001
        PAYMENT.validateClickOnEditOrderOnTenderMenuScreen(); //BBI-T9042
        CUSTOMIZATION.validateQuantityStepperForRMHRoundUp(); //BBI-T9446
        PAYMENT.validateRMHCDonationOnSalesPanel(); //BBI-T9421
        PAYMENT.continueToPaymentOnCS();
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }


    @Test(groups = {"functional"})
    public void CTR_T107597_GATRT_17057_Happy_Meal_items_appear_as_expanded_when_they_show_three_or_fewer_meal_items() {
        LoggerHelper.setTestName("CTR-T107597 - GATRT-17057 : [SES-24291]-DT_Validate Happy Meal items appear as expanded when they show three or fewer meal items");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        ORDER.selectHamburgerHappyMeal(); //BBI-T9323
        CUSTOMIZATION.validateMealCustomizationScreen(); //BBI-T9320
        ORDER.validateHappyMealOrder(); //BBI-T9323
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(false);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107596_GATRT_17055_Meal_items_appear_as_expanded_when_they_show_three_or_fewer_meal_items() {
        LoggerHelper.setTestName("CTR-T107596 - GATRT-17055 : [SES-24291]-DT_Validate Meal items appear as expanded when they show three or fewer meal items");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        ORDER.selectSandwichBigMac();
        CUSTOMIZATION.validateMealCustomizationScreen(); //BBI-T9320
        ORDER.clickMakeAMeal();
        CUSTOMIZATION.validSelectDrinkButtonFromCustomizationPanel(); //BBI-T9322
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(false);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107688_GATRT_17085_Validate_CorrectlyUpdateTheScreenwhenDeselectsMultiOrder() {
        LoggerHelper.setTestName("CTR-T107688- GATRT-17085 [SES-31567]-DT_Validate correctly update the screen when deselects Multi-Order");
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        ORDER.orderAnySingleSandwich();//BBI-T8988
        PAYMENT.validateConfirmOrder(); // BBI-T9033
        PAYMENT.validateSubmitOrder(false);// BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        SCREEN.validateInsertOrderScreenOnRecallScreen(); //BBI-T9381
        SCREEN.validateMultiOrderButtonViaInsertOrderPopup(); //BBI-T9382
        SCREEN.validateMultiOrderDeselectionFromCustomizationPanel(); //BBI-T9383
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        PAYMENT.validateAndSelectContinueToPayment(false); // BBI-T9001
        PAYMENT.validateAndTenderWithExactCash(); // BBI-T9015
    }

    @Test(groups = {"functional"})
    public void CTR_T107788_GATRT_17070_ValidatingMobilePaidOrderRecallWithAnOfferAppliedAndOrderDetailsIsExpanded() {
        LoggerHelper.setTestName("CTR-T107788- GATRT-17070 [SES-29201]-DT_Validating mobile Paid order recall with an Offer applied and order details is expanded");
        MOBILEORDER.injectMobileOrder();
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        MOBILEORDER.enterMobileCodeAndSubmitOrder();
        MOBILEORDER.submitMobileOrderAndValidate();
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        SCREEN.expandBagOnOrderRecall(); //BBI-T9416
        SCREEN.validateItemsOnBagOnOrderRecall(); //BBI-T9417
        MOBILEORDER.finalizeMobileOrderPaymentDT(); //BBI-T9420
    }

    @Test(groups = {"functional"})
    public void CTR_T107787_GATRT_17068_ValidatingDTRecallOrderWithRewardApplied() {
        LoggerHelper.setTestName("CTR-T107787- GATRT-17068 [SES-29201]-DT_Validating DT recall order with a Reward applied");
        MOBILEORDER.injectMobileOrderForOffers();
        NAVIGATE.validateAndLaneSelection(nodeOT, lane1);// BBI-T9050
        MOBILEORDER.submitMobileOrderAndValidate();
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
        SCREEN.expandBagOnOrderRecall(); //BBI-T9416
        MOBILEORDER.ValidateRewardBadgeOfferIconOnMobileOrderRecall(); //BBI-T9412
        SCREEN.validateItemsOnBagOnOrderRecall(); //BBI-T9417
        MOBILEORDER.finalizeMobileOrderPaymentDT(); //BBI-T9420
    }
}