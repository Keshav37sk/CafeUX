package SesameCTR.SesameLegacyCTR;

import SesameCTR.BaseTestController;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

/**
 * Sample legacy test under sesame_legacy_tests package. Uses BaseTestController
 * with market=ireland_legacy so all Keywords route through ComponentRegistry to
 * legacy factory implementations.
 */
public class FlexPackaging_FC_CTR extends BaseTestController {
	String nodeFC;
	String nodeMFY1;
	String nodeFCX;
	String nodeORB;

	@Override
	protected String getMarket() {
		return "ireland_legacy";
	}

	@Override
	protected String getReportName() {
		return "Ireland Flex packaging Sample Test ";
	}

	@Override
	protected String getReportFileName() {
		return "Ireland Flex packaging-Sample-Test";
	}

	@Override
	protected String getCleanupMode() {
		return "FC";
	}

	/**
	 * Extends the parent @BeforeSuite to also preload the packaging-fee catalog
	 * from product-db.xml once for the entire FlexPackaging suite. All test methods
	 * in this class share the cached data — no repeated XML parsing.
	 */
	@BeforeSuite(alwaysRun = true)
	@Parameters({ "market" })
	@Override
	public void setupEnv(@Optional("__DEFAULT_MARKET__") String marketParam) {
		super.setupEnv(marketParam);
		CommonUtils.preloadPackagingFeeCatalog();
	}

	@BeforeTest(alwaysRun = true)
	public void setupTestData() {
		super.loadTestData();
		nodeFC = prop.getProperty("data.nodeFC");
		nodeMFY1 = prop.getProperty("data.nodeMFY1");
		nodeFCX = prop.getProperty("data.nodeFCX");
		nodeORB = prop.getProperty("data.nodeORB");
	}

    @Test(timeOut = 300000, groups = { "Flex" })
	public void Flex_Sample_Test_Salad() {
		LoggerHelper.setTestName("Legacy FC- Flex Packaging Sample Test");
		launch.launchPos(nodeFC);
		order.selectProduct("", "1", "Side_Salad_", "", "");
		// if there are any extra items/multiple items on sales panel, we can specify in productDisplayName with comma separated values and price as well. If price is zero, just blank value needs to be updated.
		screen.generateExpectedProdWithPackaging("1", "Side Salad,balsam dressing", "2.90,", "BYO", "TAKEOUT", "Box BYO", "Sandwich");
//        order.selectProduct("", "1", "Nuggets_Range", "", "_6_NUGGETS_");
//        order.selectSaladChoice("Mayo_Free");  // Free condiment
//        order.selectProduct("", "1", "Latte", "", "");
//        screen.generateExpectedProdWithPackaging("1", "x6 Nuggets,Mayo Dip", "4.00,", "SingleUse", "TAKEOUT", "BOX SU", "Sandwich");
//        screen.generateExpectedProdWithPackaging("1", "Reg Latte", "3.40", "SingleUse", "TAKEOUT", "M DRINK SU", "Drinks");
        screen.validateSalesPanel();
        screen.calculateTaxWithPackaging("Side Salad", "BYO", "TAKEOUT", "Sandwich");
        payment.takeOutTotalAmount();
        screen.handleReceiptPopup("Yes");
		payment.exactCash();
		screen.reprintReceipt();
		screen.validateTax();
		// Use MFY load balancing validation - will check MFY1, MFY2, etc. based on properties
//		kvs.validateMFYOrder("Side Salad", "BYO", "MFY1", "FC");
//		kvs.serveKVSNextOrder();
//		launch.launchPos(nodeFCX);
//		kvs.validateKVSNextOrder("Side Salad", "BYO", "FCX");
//		kvs.serveKVSNextOrder();
	}

    @Test(timeOut = 300000, groups = { "Flex" })
	public void CTR_T98683_GATRT_18018_Validate_end_to_end_scenario_for_REUSABLE_packaging_fee_for_Hamburger_with_TAX_configured() {
		LoggerHelper.setTestName(
				"CTR_T98683_GATRT_18018_Validate_end_to_end_scenario_for_REUSABLE_packaging_fee_for_Hamburger_with_TAX_configured");
		launch.launchPos(nodeFC);
		screen.clickOnEatInToggleButton();
		order.selectProduct("", "1", "HAM_BURGER", "", "");
		payment.takeOutTotalAmount();
		screen.generateExpectedProdWithPackaging("1", "Hamburger", "1.90", "Reusable", "TAKEOUT", "Box RU", "Sandwich");
		screen.validateSalesPanel();
		screen.handleReceiptPopup("No");
		payment.exactCash();
		// Use MFY load balancing validation - will check MFY1, MFY2, etc. based on properties
		kvs.validateMFYOrder("Hamburger", "REUSABLE", "MFY1", "FC");
		kvs.serveKVSNextOrder();
		launch.launchPos(nodeFCX);
		kvs.validateKVSNextOrder("Hamburger", "REUSABLE", "FCX", "Paid");
		kvs.serveKVSNextOrder();
	}

    @Test(timeOut = 300000, groups = { "Flex" })
	public void CTR_T98684_GATRT_18019_Validate_end_to_end_scenario_for_SINGLEUSE_packaging_fee_for_dessert_with_Tax() {
		LoggerHelper.setTestName(
				"CTR_T98684_GATRT_18019_Validate_end_to_end_scenario_for_SINGLEUSE_packaging_fee_for_dessert_with_Tax");
		launch.launchPos(nodeFC);
		order.selectProduct("Desserts", "1", "APPLE_PIE", "", "");
		payment.takeOutTotalAmount();
		screen.generateExpectedProdWithPackaging("1", "apple pie", "2.30", "SingleUse", "EATIN", "Box SU", "Desserts");
		screen.validateSalesPanel();
		screen.handleReceiptPopup("No");
		payment.exactCash();
		// Use MFY load balancing validation - will check MFY1, MFY2, etc. based on properties
		kvs.validateMFYOrder("Apple Pie", "SINGLEUSE", "MFY1", "FC");
		kvs.serveKVSNextOrder();
		launch.launchPos(nodeFCX);
		kvs.validateKVSNextOrder("Apple Pie", "SINGLEUSE", "FCX", "Paid");
		kvs.serveKVSNextOrder();
	}

    @Test(timeOut = 300000, groups = { "Flex" })
	public void CTR_T98682_GATRT_18017_Validate_end_to_end_scenario_for_BYO_packaging_fee_for_Salad() {
		LoggerHelper.setTestName("CTR_T98682_GATRT_18017_Validate_end_to_end_scenario_for_BYO_packaging_fee_for_Salad");
		launch.launchPos(nodeFC);
		order.selectProduct("", "1", "_SALAD", "", "Chk_Salad_Cri");
		order.selectSaladChoice("No_Dressing");
		payment.takeOutTotalAmount();
		screen.generateExpectedProdWithPackaging("1", "Crisp Chk Salad, No Dressing", "6.20", "BYO", "EATIN", "BOX BYO", "Sandwich");
		screen.validateSalesPanel();
		screen.handleReceiptPopup("No");
		payment.exactCash();
		kvs.validateMFYOrder("Crisp Chk Salad", "BYO", "MFY1", "FC");
		kvs.serveKVSNextOrder();
		launch.launchPos(nodeFCX);
		kvs.validateKVSNextOrder("Crisp Chk Salad", "BYO", "FCX", "Paid");
		kvs.serveKVSNextOrder();
	}

    @Test(timeOut = 300000, groups = { "Flex" })
	public void CTR_T98676_GATRT_18011_Validate_end_to_end_scenario_for_SINGLEUSE_packaging_fee_for_Medium_Latte_with_Tax_Configuration() {
		LoggerHelper.setTestName(
				"CTR_T98676_GATRT_18011_Validate_end_to_end_scenario_for_SINGLEUSE_packaging_fee_for_Medium_Latte_with_Tax_Configuration");
		launch.launchPos(nodeFC);
		order.selectProduct("", "1", "FANTA", "", "");
		payment.takeOutTotalAmount();
		screen.generateExpectedProdWithPackaging("1", "M FANTA", "3.70", "SingleUse", "EATIN", "M DRINK SU", "Drinks");
		screen.validateSalesPanel();
		screen.handleReceiptPopup("No");
		payment.exactCash();
		launch.launchPos(nodeDLV);
		kvs.validateKVSNextOrder("M Fanta", "SINGLEUSE", "DLV", "Paid");
		kvs.serveKVSNextOrder();
	}

    @Test(timeOut = 300000, groups = { "Flex" })
	public void CTR_T98673_GATRT_18008_Validate_end_to_end_scenario_for_singleUse_packaging_fee_for_Medium_Bigmac_with_Tax_Configuration() {
		LoggerHelper.setTestName(
				"CTR_T98673_GATRT_18008_Validate_end_to_end_scenario_for_singleUse_packaging_fee_for_Medium_Bigmac_with_Tax_Configuration");
		launch.launchPos(nodeFC);
		order.selectProduct("", "1", "_BIG_MAC", "", "");
		customization.selectGrillItem("Big Mac Sauce", "ONLY");
		payment.takeOutTotalAmount();
		screen.generateExpectedProdWithPackaging("1", "BIG MAC, Only Big Mac Sauce", "6.60,", "BYO", "TAKEOUT", "Box BYO", "Sandwich");
		screen.validateSalesPanel();
		screen.handleReceiptPopup("No");
		payment.exactCash();
		launch.launchPos(nodeMFY1);
		kvs.validateMFYOrder("Big Mac,Only Big Mac Sauce", "BYO", "MFY1", "FC");
		kvs.serveKVSNextOrder();
		launch.launchPos(nodeFCX);
		kvs.validateKVSNextOrder("Big Mac,Only Big Mac Sauce", "BYO", "FCX", "Paid");
		kvs.serveKVSNextOrder();
	}

    @Test(timeOut = 300000, groups = { "Flex" })
	public void CTR_T98661_GATRT_17995_Validate_end_to_end_scenario_on_Front_Counter_when_packaging_fee_is_enabled_for_the_product() {
		LoggerHelper.setTestName(
				"CTR_T98661_GATRT_17995_Validate_end_to_end_scenario_on_Front_Counter_when_packaging_fee_is_enabled_for_the_product");
		launch.launchPos(nodeFC);
		order.selectProduct("", "1", "_BIG_MAC", "", "");
		customization.selectGrillItem("Onion", "PLUS");
		payment.takeOutTotalAmount();
		screen.generateExpectedProdWithPackaging("1", "BIG MAC,Extra Onion", "6.60,", "BYO", "TAKEOUT", "Box BYO", "Sandwich");
		screen.validateSalesPanel();
		screen.handleReceiptPopup("No");
		payment.exactCash();
		launch.launchPos(nodeMFY1);
		kvs.validateMFYOrder("Big Mac,Extra Onion", "BYO", "MFY1", "FC");
		kvs.serveKVSNextOrder();
		launch.launchPos(nodeFCX);
		kvs.validateKVSNextOrder("Big Mac,Extra Onion", "BYO", "FCX", "Paid");
		kvs.serveKVSNextOrder();
	}

    @Test(timeOut = 300000, groups = { "Flex" })
	public void CTR_T98678_GATRT_18017_Validate_end_to_end_scenario_for_SINGLEUSE_packaging_fee_for_CheesBurger() {
		LoggerHelper.setTestName("CTR_T98678_GATRT_18017_Validate_end_to_end_scenario_for_SINGLEUSE_packaging_fee_for_CheesBurger");
		launch.launchPos(nodeFC);
		order.selectProduct("", "1", "CHEESE_BURGER_", "", "");
		customization.selectGrillItem("Ketchup", "ONLY");
		payment.takeOutTotalAmount();
		screen.generateExpectedProdWithPackaging("1", "Cheeseburger,ONLY Ketchup", "2.30", "SingleUse",  "TAKEOUT", "BOX SU", "Sandwich");
		screen.validateSalesPanel();
		screen.handleReceiptPopup("No");
		payment.exactCash();
		launch.launchPos(nodeMFY1);
		kvs.validateMFYOrder("Cheeseburger,ONLY Ketchup", "SINGLEUSE", "MFY1","FC");
		kvs.serveKVSNextOrder();
		launch.launchPos(nodeFCX);
		kvs.validateKVSNextOrder("Cheeseburger,ONLY Ketchup", "SINGLEUSE", "FCX", "Paid");
		kvs.serveKVSNextOrder();
	}

    @Test(timeOut = 300000, groups = { "Flex" })
    public void CTR_T98692_GATRT_18027_Validate_end_to_end_scenario_for_single_packaging_fee_validate_UI_STLD_Cash_xml_customer_receipt_KVS() {
        LoggerHelper.setTestName(
                "CTR_T98692_GATRT_18027_Validate_end_to_end_scenario_for_single_packaging_fee_validate_UI_STLD_Cash_xml_customer_receipt_KVS");
        launch.launchPos(nodeFC);
        order.selectProduct("", "1", "Nuggets_Range", "", "_6_NUGGETS_");
        order.selectSaladChoice("Mayo_Free");
        order.selectProduct("", "1", "Latte", "", "");
        payment.takeOutTotalAmount();
        screen.generateExpectedProdWithPackaging("1", "x6 Nuggets, Mayo Dip", "4.00,", "SINGLEUSE", "TAKEOUT", "Box SU", "Sandwich");
        screen.generateExpectedProdWithPackaging("1", "Reg Latte", "3.40,", "SINGLEUSE", "TAKEOUT", "M Drink SU", "Drinks");
        screen.validateSalesPanel();
        screen.handleReceiptPopup("No");
        payment.exactCash();
        launch.launchPos(nodeMFY1);
        kvs.validateMFYOrder("x6 Nuggets", "SINGLEUSE", "MFY1", "FC");
        kvs.serveKVSNextOrder();
        launch.launchPos(nodeFCX);
        kvs.validateKVSNextOrder("x6 Nuggets", "SINGLEUSE", "FCX","Paid");
        kvs.serveKVSNextOrder();
    }

    @Test(timeOut = 300000, groups = {"Flex"})
    public void CTR_T98674_GATRT_18009_Validate_end_to_end_scenario_for_singleUse_packaging_fee_for_cheeseburger_with_Tax_Configuration() {
        LoggerHelper.setTestName("CTR_T98674_GATRT_18009_Validate_end_to_end_scenario_for_singleUse_packaging_fee_for_cheeseburger_with_Tax_Configuration");
        launch.launchPos(nodeFC);
        order.selectProduct("", "1", "CHEESE_BURGER_", "", "");
        customization.selectGrillItem("Ketchup", "ONLY");
        payment.takeOutTotalAmount();
        screen.generateExpectedProdWithPackaging("1", "cheeseburger,ONLY Ketchup ", "2.30,", "SingleUse", "TakeOut", "box su", "Sandwich");
        screen.validateSalesPanel();
        screen.handleReceiptPopup("No");
        payment.exactCash();
        launch.launchPos(nodeMFY1);
        kvs.validateMFYOrder("Cheeseburger,ONLY Ketchup", "SINGLEUSE", "MFY1","FC");
        kvs.serveKVSNextOrder();
        launch.launchPos(nodeFCX);
        kvs.validateKVSNextOrder("Cheeseburger,ONLY Ketchup", "SINGLEUSE", "FCX", "Paid");
        kvs.serveKVSNextOrder();
    }

    @Test(timeOut = 300000, groups = {"Flex"})
    public void CTR_T98675_GATRT_18010_Validate_end_to_end_scenario_for_REUSABLE_packaging_fee_for_fries_with_customization() {
        LoggerHelper.setTestName("CTR_T98675_GATRT_18010_Validate_end_to_end_scenario_for_REUSABLE_packaging_fee_for_fries_with_customization");
        launch.launchPos(nodeFC);
        screen.clickOnEatInToggleButton();
        order.selectProduct("", "1", "_SALAD", "", "Chk_Salad_Cri");
        order.selectSaladChoice("No_Dressing");
        screen.generateExpectedProdWithPackaging("1", "Crisp Chk Salad, No Dressing", "6.20,", "Reusable", "TAKEOUT", "Box RU", "Sandwich");
        customization.selectGrillItem("Lettuce", "ONLY");
        payment.takeOutTotalAmount();
        screen.handleReceiptPopup("No");
        payment.exactCash();
        launch.launchPos(nodeMFY1);
        kvs.validateMFYOrder("Crisp Chk Salad,ONLY Lettuce", "REUSABLE", "MFY1", "FC");
        kvs.serveKVSNextOrder();
        launch.launchPos(nodeFCX);
        kvs.validateKVSNextOrder("Crisp Chk Salad,ONLY Lettuce", "REUSABLE", "FCX", "Paid");
        kvs.serveKVSNextOrder();
    }

	@Test(timeOut = 300000, groups = { "Flex" })
	public void CTR_T98677_GATRT_18012_Validate_end_to_end_scenario_for_BYO_packaging_fee_for_Large_Coffee_with_Tax_Configuration() {
		LoggerHelper.setTestName("CTR_T98677_GATRT_18012_Validate_end_to_end_scenario_for_BYO_packaging_fee_(CUP)_for_Large_Coffee_with_Tax_Configuration");
		launch.launchPos(nodeFC);
		order.selectProduct("", "1", "_BIG_MAC", "", "");
		customization.selectGrillItem("Cheese","ONLY");
		screen.generateExpectedProdWithPackaging("1", "Big Mac, Only Cheese", "6.60,", "BYO", "TAKEOUT", "Box BYO", "Sandwich");
		screen.validateSalesPanel();
		screen.calculateTaxWithPackaging("Big Mac", "BYO", "TAKEOUT", "Sandwich");
		payment.takeOutTotalAmount();
		screen.handleReceiptPopup("Yes");
		payment.exactCash();
		launch.launchPos(nodeMFY1);
		kvs.validateMFYOrder("Big Mac, Only Cheese", "BYO", "MFY1", "FC");
		kvs.serveKVSNextOrder();
		launch.launchPos(nodeFCX);
		kvs.validateKVSNextOrder("Big Mac, Only Cheese", "BYO", "FCX", "Paid");
		kvs.serveKVSNextOrder();
	}
}
