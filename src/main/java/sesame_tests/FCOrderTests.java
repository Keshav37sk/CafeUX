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

    @AfterMethod(groups = {"sanity"})
    public void cleanTest() {
        LoggerHelper.info("Cleaning up tests");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.cleanUp();
    }

    @AfterSuite(groups = {"sanity"})
    public void finishSuite() {
        LoggerHelper.generateReport();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100431_TakeoutOrder() {
        LoggerHelper.setTestName("CTR-T100431 FC Takeout Order");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectTakeout();
        page.selectBigMac();
        page.selectContinueToPaymentFC();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100224_Modify_After_Total_FC() {
        LoggerHelper.setTestName("CTR-T100224 Modify After Total");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMacMeal();
        page.selectTakeout();
        page.selectContinueToPaymentFC();
        page.clickOrderHeaderMenuButton();
        page.clickEditOrderButton();
        page.selectQuarterPounderWithCheese();
        page.selectCoke();
        page.selectFirstItemFromOrderList();
        page.clickRemoveMealButton();
        page.managerAuthentication();
        page.selectContinueToPaymentFC();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100448_Void_Item() throws InterruptedException {
        LoggerHelper.setTestName("CTR-T100272 Void Item");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.selectQuarterPounderWithCheese();
        page.selectProductFromOrderItemList("Big Mac");
        page.voidItem("Big Mac");
        page.selectTakeout();
        page.selectContinueToPaymentFC();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100278_NoTax_OrderAction() throws InterruptedException {
        LoggerHelper.setTestName("CTR-T100278 No Tax OrderAction");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.selectTakeout();
        page.selectContinueToPaymentFC();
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
        page.selectEatIn();
        page.enterTableTag();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }

    @Test(groups = {"sanity"})
    public void CTR_T100232_DiscountValidation() {
        LoggerHelper.info("Starting CTR_T100232_DiscountValidation");
        // First order with 10% discount
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        page.launchURL("FC");
        page.selectBigMac();
        page.selectTakeout();
        page.selectContinueToPaymentFC();
        page.addDiscountIsAppliedWithPercentDiscountButton("Percent_10");
        page.cashierButton();
        page.selectExactCash();
        page.clickBackArrowButton();

        // Second order with custom percent discount
        page.selectBigMac();
        page.selectTakeout();
        page.selectContinueToPaymentFC();
        page.addDiscountIsAppliedWithPercentDiscountButton("Percent_Custom");
        page.cashierButton();
        page.selectExactCash();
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
        page.selectContinueToPaymentFC();
        page.payWithExactCash();
        page.navigateToOrderTakingFC();
    }
}



