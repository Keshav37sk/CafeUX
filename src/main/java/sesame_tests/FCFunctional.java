package sesame_tests;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import mcd.mobile.config.ExecutionParameters;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

import java.io.FileInputStream;
import java.util.Properties;

public class FCFunctional {
    String FILE_PATH = "src/main/resources/configProperties/us.properties";
    Properties prop = new Properties();
    PlaywrightManager playwrightManager;
    String market = "US";

    @BeforeSuite(groups = {"functional"})
    public void setupEnv() {
        try {
            prop.load(new FileInputStream(FILE_PATH));
            playwrightManager = PlaywrightManager.getInstance();
            playwrightManager.startPlaywrightSession();
            LoggerHelper.createReport("FC Functional Automation", "FC-Func-Auto");
            ExecutionParameters.aiLocatorHandling = false;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

	@AfterMethod(groups = {"functional"})
	public void cleanTest() {
		LoggerHelper.info("Cleaning up tests");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.cleanUp("FC");
	}

	@AfterSuite(groups = {"functional"})
	public void finishSuite() {
		LoggerHelper.generateReport();
	}

	@Test(groups = {"functional"})
	public void CTR_T87315() {
		LoggerHelper.setTestName("CTR-T87315 - [SES-23273] Verify Table Tag selection does not appear before clicking Eat-In button");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.eatInOrder("10");
		page.payWithExactCash();
	}

	@Test(groups = {"functional"})
	public void CTR_T86925_FC_Discount_displays_confirmation_alert() {
		LoggerHelper.setTestName("CTR-T86925 FC-discount updates the order and displays confirmation alert");
		LoggerHelper.info("Starting CTR-T86925 FC-discount updates the order and displays confirmation alert");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.addAmountOrPercentDiscount("Fixed_3");
		page.discountConfirmationAlert();
		page.cashierButton();
		page.payWithExactCash();
	}

	@Test(groups = { "functional" })
	public void CTR_T87605_RemoveProduct_Validate_CustomizationScreen_SalesPanel() {
		LoggerHelper.setTestName("CTR_T87605_RemoveProduct_Validate_CustomizationScreen_SalesPanel");
		LoggerHelper.info("CTR_T87605_RemoveProduct_Validate_CustomizationScreen_SalesPanel");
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

	@Test(groups = {"functional"})
	public void CTR_T86861_Verify_ShowMoreButton_AddGrillComponent() {
		LoggerHelper.setTestName("CTR_T86861_Verify_ShowMoreButton_AddGrillComponent");
		LoggerHelper.info("CTR_T86861_GATRT-15633_Verify_ShowMoreButton_AddGrillComponent");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectProduct("Big Mac");
		page.validateCustomizationPanel("Add", true,true,true,true);  // true = validate Show More button
		page.selectCustomization("Add","EXTRA","Mac Sauce","Shredded Lettuce");
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = {"functional"})
	public void CTR_T86860_Verify_ShowMoreButton_LightGrillComponent() {
		LoggerHelper.setTestName("CTR_T86860_Verify_ShowMoreButton_LightGrillComponent");
		LoggerHelper.info("CTR_T86860_GATRT-15632_Verify_ShowMoreButton_LightGrillComponent");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectProduct("Big Mac");
		page.validateCustomizationPanel("Light", true,true,true,true);  // true = validate Show More button
		page.selectCustomization("Light","LIGHT","Mac Sauce","Slivered Onions");
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = {"functional"})
	public void CTR_T86834_Verify_SubGrillComponent() {
		LoggerHelper.setTestName("CTR_T86834_Verify_SubGrillComponent");
		LoggerHelper.info("CTR_T86834_GATRT-15626_Verify_SubGrillComponent");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectProduct("Big Mac");
		page.validateCustomizationPanel("Sub", false,true,true,true);  // true = validate Show More button
		page.selectCustomization("Sub","SUB","Substitute Regular Bun","Substitute Mayonnaise");
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = {"functional"})
	public void CTR_T86832_Verify_NoGrillComponent() {
		LoggerHelper.setTestName("CTR_T86832_Verify_NoGrillComponent");
		LoggerHelper.info("CTR_T86832_GATRT-15624_Verify_NoGrillComponent");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectProduct("Big Mac");
		page.validateCustomizationPanel("No", false,true,true,true);  // true = validate Show More button
		page.selectCustomization("No","NO","Mac Sauce","Salt");
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = {"functional"})
	public void CTR_T87287() {
		LoggerHelper.setTestName("CTR-T87287 - [SES-23387] Validate that the system displays an error message when Tag ID exceeds the maximum allowed value (120).");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectBigMac();
		page.eatInOrder("170");
        page.payWithExactCash();
	}

	@Test(groups = {"functional"})
	public void CTR_T86870_Verify_SubGrillComponent() {
		LoggerHelper.setTestName("CTR_T86870_Verify_SubGrillComponent");
		LoggerHelper.info("CTR_T86870_GATRT-15637_Verify_SubGrillComponent");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectProduct("Big Mac");
		page.selectCustomization("Sub","SUB","Substitute Regular Bun","Substitute Mayonnaise");
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}
	@Test(groups = {"functional"})
	public void CTR_T86836_Verify_ShowMore_Add_GrillComponent() {
		LoggerHelper.setTestName("CTR_T86836_Verify_ShowMore_Add_GrillComponent");
		LoggerHelper.info("CTR_T86836_GATRT-15628_Verify_ShowMore_Add_GrillComponent");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectProduct("Small Premium Roast Coffee");
		page.validateCustomizationPanel("Add", true,false,true,false);  // true = validate Show More button
		page.selectCustomization("Add","ADD","Cream","Sugar");
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
	}

	@Test(groups = { "functional" })
	public void CTR_T100235_FC_ORB_Monitor_Display_bumping() throws InterruptedException {
		LoggerHelper.setTestName("CTR-T100235 FC - ORB Monitor Display/bumping");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("FC");
		page.selectProduct("Big Mac","Sandwiches","Lunch","1");
		page.selectTakeout();
		page.selectContinueToPaymentFC(false);
		page.payWithExactCash();
		page.navigateToOrderTakingFC();
		page.kvsValidateGeneralInformation("MFY1","Paid");
		page.serveOrder("kvs");
		page.kvsValidateGeneralInformation("FCX","Paid");
		page.serveOrder("fcx");
		page.validateMainORB("ORB","nowserving");
		page.launchURL("FC");
		page.navigateToOrderTakingFC();
	}

    @Test(groups = { "functional" })
    public void CTR_T87278_Validate_User_Able_To_Reset_Fulfillment_Channel() {
        LoggerHelper.setTestName("CTR_T87278_Validate_User_Able_To_Reset_Fulfillment_Channel");
        LoggerHelper.info("CTR_T87278_GATRT-15773_Validate_User_Able_To_Reset_Fulfillment_Channel");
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
}
