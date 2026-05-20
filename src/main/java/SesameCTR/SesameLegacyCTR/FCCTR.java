package SesameCTR.SesameLegacyCTR;

import SesameCTR.BaseTestController;
import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

/**
 * Sample legacy test under sesame_legacy_tests package.
 * Uses BaseTestController with market=US_Legacy so all Keywords
 * route through ComponentRegistry to legacy factory implementations.
 */
public class FCCTR extends BaseTestController {
    String nodeFC;
    String nodeMFY1;
    String nodeFCX;
    String nodeORB;

    @Override
    protected String getMarket() {
        return "US_Legacy";
    }

    @Override
    protected String getReportName() {
        return "Legacy Sample Test - US_Legacy";
    }

    @Override
    protected String getReportFileName() {
        return "Legacy-Sample-Test";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";
    }

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
        nodeFC = prop.getProperty("data.nodeFC");
        nodeMFY1 = prop.getProperty("data.nodeMFY1");
        nodeMFY2= prop.getProperty("data.nodeMFY2");
        nodeFCX = prop.getProperty("data.nodeFCX");
        nodeORB = prop.getProperty("data.nodeORB");
    }

    @Test(groups = {"legacy-sample"})
    public void Legacy_FC_ValidateHomeScreen() {
        LoggerHelper.setTestName("Legacy FC - Validate Home Screen");
        launch.launchPos(nodeFC);
        kvs.launchKvsFromSalesPanel();
        launch.launchPos(nodeFCX);
        launch.launchPos(nodeORB);
        order.selectMeal("Lunch_Lunch2", "Medium", "Big_Mac", "Coke");
        screen.validateProductsOnSalesPanel("1 big mac 8.49, 1 m coke, 1 big mac, 1 m fry");
        order.clearChoice("m coke");
        screen.smartReminder();
        order.selectDrink("Sprite");
        screen.validateProductsOnSalesPanel("1 big mac 8.49, 1 m sprite, 1 big mac, 1 m fry");
        order.selectProduct("","","QTR_Cheese", "", "");
        order.selectProduct("Drink","","_Milk","","");
        order.selectProduct("McCafe","","MED_ICED","","LIQUID_SUGAR_");
        order.selectProduct("Dessert_Dessert2","","Vanilla_Cone","","");
        screen.validateProductsOnSalesPanel("1 m iced coffee 2.50, 1 cone 1.00, 1 milk 1.19, 1 big mac 8.49, 1 m sprite, 1 big mac, 1 m fry, 1 qtr cheese 5.79");
        order.selectProduct("McCafe","100","_FRAPPE","","");
        payment.hiloHalo();
        order.selectProduct("","100","Mocha_Flavor","","");
        screen.validateProductsOnSalesPanel("1 m iced coffee 2.50, 100 s mocha frappe 299.00, 1 cone 1.00, 1 milk 1.19, 1 big mac 8.49, 1 m sprite, 1 big mac, 1 m fry, 1 qtr cheese 5.79");
        payment.takeOutTotalAmount();
        payment.managerAuth("pos.managerIDMsg", "pos.managerPwdMsg");
        payment.exactCash();
        payment.managerAuth("pos.managerIDMsg", "pos.managerPwdMsg");
        launch.handleSkimPopup();
        kvs.validateKVSGeneralInformation("FC", "MFY1", "Paid");
        kvs.validateKVSGeneralInformation("FC", "FCX1", "Paid");
        kvs.ORBValidation("orb", "InProgress");
        kvs.serveOrder("kvs");
        //launch.launchPos(nodeFCX);
        kvs.serveOrder("fcx");
        //launch.launchPos(nodeORB);
        kvs.orbMiniValidation("MiniOrb");

    }
}
