package sesame_legacy_tests;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import mcd.mobile.config.ExecutionParameters;
import java.io.FileInputStream;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;
import sesame_legacy_library.POSActionBaseLegacy;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

import java.util.Properties;

public class CTR_T80774_Heracross {
    Properties prop;
    PlaywrightManager playwrightManager;
    String market = "US";

    @BeforeSuite(alwaysRun = true)
    public void setupEnv() {
        prop = PropertiesFactory.loadProperties(market);
        // Layer legacy-specific locators on top — these keys are absent from us.properties/global.properties
        try (FileInputStream fis = new FileInputStream("src/main/resources/configProperties/us_legacy.properties.properties")) {
            Properties legacyProps = new Properties();
            legacyProps.load(fis);
            prop.putAll(legacyProps);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load legacy properties file.", e);
        }
        playwrightManager = PlaywrightManager.getInstance();
        playwrightManager.startPlaywrightSession();
        if (PlaywrightManager.getInstance().getPage() == null) {
            throw new IllegalStateException("Playwright session failed to start — page is null. Check Chromium path and browser configuration.");
        }
        LoggerHelper.createReport("FC Functional Automation", "FC-Func-Auto");
        ExecutionParameters.aiLocatorHandling = false;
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

    @Test(groups = {"Heracross"}, invocationCount = 10)
    public void CTR_T80774_Heracross() {
        LoggerHelper.setTestName("CTR-T80774 Heracross");
        POSActionsBase page = POSActionsFactory.getInstance(prop, market);
        POSActionBaseLegacy pos = new POSActionBaseLegacy(prop, market);
        page.launchURL("FC");
        pos.selectMeal("Lunch_Lunch2", "Medium", "Big_Mac", "Coke");
        pos.validateSalesPaneLAll("1 Big Mac 8.69, 1 M Coke, 1 M BV Surcharge 0.32, 1 Big Mac, 1 M Fry");
        pos.clearChoice("M Coke");
        pos.verifySmartReminder();
        pos.selectDrink("Sprite");
        pos.validateSalesPaneLAll("1Big Mac 8.69, 1 M Sprite, 1 M BV Surcharge 0.32, 1 Big Mac, 1 M Fry");
        pos.selectProduct("","","QTR_Cheese", "", "");
        pos.selectProduct("Drink","","_Milk","","");
        pos.selectProduct("McCafe","","MED_ICED","","LIQUID_SUGAR_");
        pos.selectProduct("Dessert_Dessert2","","Choc_Cone","","");
        pos.validateSalesPaneLAll("1 M Iced Coffee 2.50, 1 M ICf Surcharge 0.12, 1 Choc Cone 0.59, 1 Milk 0.99, 1 Big Mac 8.69, 1 M Sprite, 1 M BV Surcharge 0.32, 1 Big Mac, 1 M Fry, 1 Qtr Cheese 5.49");
        pos.selectProduct("McCafe","100","_FRAPPE","","");
        pos.handleHiloHalo();
        pos.selectProduct("","100","Mocha_Flavor","","");
        pos.validateSalesPaneLAll("1 M Iced Coffee 2.50, 1 M ICf Surcharge 0.12, 100 S Mocha Frappe 329.00, 1 Choc Cone 0.59, 1 Milk 0.99, 1 Big Mac 8.69, 1 M Sprite, 1 M BV Surcharge 0.32, 1 Big Mac, 1 M Fry, 1 Qtr Cheese 5.49");
        pos.takeOutTotal();
        pos.managerAuthentication("pos.managerIDMsg", "pos.managerPwdMsg");
        pos.selectExactCash();
        pos.managerAuthentication("pos.managerIDMsg", "pos.managerPwdMsg");
        //pos.printerPopup("no");
        pos.skimPopup();
        pos.kvsValidateGeneralInformation("FC", "MFY1", "Paid");
        pos.kvsValidateGeneralInformation("FC", "FCX1", "Paid");
        pos.validateORB("orb", "InProgress");
        pos.serveOrder("kvs");
        pos.serveOrder("fcx");
        pos.miniOrbValidation("MiniOrb");
    }

}
