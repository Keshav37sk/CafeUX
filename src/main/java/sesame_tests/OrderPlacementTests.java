package sesame_tests;

import java.io.FileInputStream;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import actions.McdPage;
import helperMethods.ActionHelper;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;
import sesame_library.PlaywrightManager;

public class OrderPlacementTests {
	String FILE_PATH = "src/main/resources/configProperties/us.properties";
	Logger log = LoggerFactory.getLogger(ActionHelper.class);

	Properties prop = new Properties();
	PlaywrightManager playwrightManager;
	McdPage page;
	String market = "US";

	@BeforeSuite
	public void setupEnv() {
		try {
			prop.load(new FileInputStream(FILE_PATH));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@BeforeTest
	public void setUp() {
		playwrightManager = PlaywrightManager.getInstance();
		playwrightManager.startPlaywrightSession();
		page = PlaywrightManager.getInstance().getPage();
	}

	@Test
	public void RTSS_T445_T489_Ordering_RMHC_RoundUP_DT() {
		log.info("Starting RTSS-T445 & T489 Ordering and RMHC RoundUP");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectCoke();
		page.confirmAndSubmitOrder(true);
	}

	@Test
	public void RTSS_T453_Make_Meal_Selection() {
		log.info("Starting RTSS-T453 Make Meal Selection");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMacMeal();
		page.confirmAndSubmitOrder(true);
	}

	@Test
	public void RTSS_T491_Smart_Grill_Remove_Items() {
		log.info("Starting RTSS-T491 Smart Grill Remove Items");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.selectSelectCustomizedItems();
		page.confirmAndSubmitOrder(true);
	}

	@Test
	public void RTSS_T546_Void_Items() {
		log.info("Starting RTSS-T546 Void Items");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.selectCoke();
		page.clickRemoveItemButton();
		page.confirmAndSubmitOrder(true);
	}

	@Test
	public void RTSS_T451_Modify_After_Total() {
		log.info("Starting RTSS-T451 Modify After Total");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.selectCoke();
		page.confirmAndSubmitOrder(true);

		page.navigateToOrderRecall();
		page.selectModifyOrderDT(1);
		page.selectCoke();
		page.continueToPayementAndConfirm(false);
		page.navigateToOrderTaking();
	}

	@Test
	public void RTSS_T543_Multi_Order() {
		log.info("Starting RTSS-T543 Multi-Order");
		POSActionsBase page = POSActionsFactory.getInstance(prop, market);
		page.launchURL("OT");
		page.selectLane("Lane 1");
		page.selectBigMac();
		page.selectCoke();
		page.confirmAndSubmitOrder(true);

		page.selectLane("Lane 1");
		page.selectMultiOrder();
		page.selectCoke();
		page.confirmAndSubmitOrder(false);

	}
}