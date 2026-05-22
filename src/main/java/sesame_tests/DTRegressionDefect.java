package sesame_tests;

import FOEHelperMethods.FOERequestHelper;
import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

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
        order.selectCategory("McCafé");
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
}
