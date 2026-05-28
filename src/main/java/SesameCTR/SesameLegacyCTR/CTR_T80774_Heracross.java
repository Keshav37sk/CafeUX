package SesameCTR.SesameLegacyCTR;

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
import sesame_legacy_library.POSActionsFactoryLegacy;

import java.util.Properties;

/**
 * @deprecated
 */
public class CTR_T80774_Heracross {
    Properties prop;
    PlaywrightManager playwrightManager;
    String market = "US_Legacy";  // Changed to US_Legacy since this is a legacy test

    @BeforeSuite(alwaysRun = true)
    public void setupEnv() {
        prop = PropertiesFactory.loadProperties(market);
        // Layer legacy-specific locators on top — these keys are absent from us.properties/global.properties
        try (FileInputStream fis = new FileInputStream("src/main/resources/configProperties/us_legacy.properties")) {
            Properties legacyProps = new Properties();
            legacyProps.load(fis);
            prop.putAll(legacyProps);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load legacy properties file.", e);
        }
        playwrightManager = PlaywrightManager.getInstance();
        playwrightManager.startPlaywrightSession(market);  // Pass market parameter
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
            POSActionBaseLegacy FCPage = POSActionsFactoryLegacy.getInstance(prop, market, "FC");
            FCPage.cleanUp("FC");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void finishSuite() {
        LoggerHelper.generateReport();
    }

    @Test(groups = {"Heracross"} , invocationCount = 10)
    public void CTR_T80774_Heracross() {
        LoggerHelper.setTestName("CTR-T80774 Heracross");
        POSActionBaseLegacy FCPage = POSActionsFactoryLegacy.getInstance(prop, market, "FC");
        POSActionBaseLegacy kvsPage = POSActionsFactoryLegacy.getInstance(prop, market, "KVS");
        POSActionBaseLegacy fcxPage = POSActionsFactoryLegacy.getInstance(prop, market, "FCX");
        POSActionBaseLegacy orbPage = POSActionsFactoryLegacy.getInstance(prop, market, "ORB");
        FCPage.launchURL("FC");
        kvsPage.launchURL("MFY1");
        fcxPage.launchURL("FCX");
        orbPage.launchURL("ORB");
        FCPage.selectMeal("Lunch_Lunch2", "Medium", "Big_Mac", "Coke");
        FCPage.validateSalesPaneLAll("1 Big Mac 8.69, 1 M Coke, 1 M BV Surcharge 0.32, 1 Big Mac, 1 M Fry");
        FCPage.clearChoice("M Coke");
        FCPage.verifySmartReminder();
        FCPage.selectDrink("Sprite");
        FCPage.validateSalesPaneLAll("1Big Mac 8.69, 1 M Sprite, 1 M BV Surcharge 0.32, 1 Big Mac, 1 M Fry");
        FCPage.selectProduct("","","QTR_Cheese", "", "");
        FCPage.selectProduct("Drink","","_Milk","","");
        FCPage.selectProduct("McCafe","","MED_ICED","","LIQUID_SUGAR_");
        FCPage.selectProduct("Dessert_Dessert2","","Vanilla_Cone","","");
        FCPage.validateSalesPaneLAll("1 M Iced Coffee 2.50, 1 M ICf Surcharge 0.12, 1 Choc Cone 0.59, 1 Milk 0.99, 1 Big Mac 8.69, 1 M Sprite, 1 M BV Surcharge 0.32, 1 Big Mac, 1 M Fry, 1 Qtr Cheese 5.49");
        FCPage.selectProduct("McCafe","100","_FRAPPE","","");
        FCPage.handleHiloHalo();
        FCPage.selectProduct("","100","Mocha_Flavor","","");
        FCPage.validateSalesPaneLAll("1 M Iced Coffee 2.50, 1 M ICf Surcharge 0.12, 100 S Mocha Frappe 329.00, 1 Choc Cone 0.59, 1 Milk 0.99, 1 Big Mac 8.69, 1 M Sprite, 1 M BV Surcharge 0.32, 1 Big Mac, 1 M Fry, 1 Qtr Cheese 5.49");
        FCPage.takeOutTotal();
        FCPage.managerAuthentication("pos.managerIDMsg", "pos.managerPwdMsg");
        FCPage.selectExactCash();
        FCPage.managerAuthentication("pos.managerIDMsg", "pos.managerPwdMsg");
//        FCPage.printerPopup("no");
        FCPage.skimPopup();
        kvsPage.kvsValidateGeneralInformation("FC", "MFY1", "Paid");
        kvsPage.kvsValidateGeneralInformation("FC", "FCX1", "Paid");
        orbPage.validateORB("orb", "InProgress");
        kvsPage.serveOrder("kvs");
        kvsPage.serveOrder("fcx");
        kvsPage.miniOrbValidation("MiniOrb");
    }

}
