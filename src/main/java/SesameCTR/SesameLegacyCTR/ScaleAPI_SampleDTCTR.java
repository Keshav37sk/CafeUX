package SesameCTR.SesameLegacyCTR;

import Scale_API.readLogFile.ScaleIntegrationFlow;
import SesameCTR.BaseTestController;
import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

/**
 * Sample legacy test under sesame_legacy_tests package.
 * Uses BaseTestController with market=US_Legacy so all Keywords
 * route through ComponentRegistry to legacy factory implementations.
 */
public class ScaleAPI_SampleDTCTR extends BaseTestController {
    String nodeFC;
    String nodeOT;
    String nodeCS;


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
        nodeOT = prop.getProperty("data.nodeOT");
        nodeCS = prop.getProperty("data.nodeCS");
    }

     @Test(groups = {"legacy-sample"})
     public void Legacy_DT_PlaceSimpleOrder() {
         LoggerHelper.setTestName("Legacy DT - Place a simple order ");
         launch.launchPos(nodeOT);
         order.selectCODButton("COD_1");
         order.selectProduct("Lunch_Lunch2","","Big_Mac", "", "");
         order.selectProduct("Drink","","_Milk","","");
         order.selectProduct("Dessert_Dessert2","","Vanilla_Cone","","");
         payment.takeOutTotalAmount();
         order.selectStoreOrder();

         launch.launchPos(nodeCS);
         launch.recallOrder();
         payment.exactCash();
         ScaleIntegrationFlow.main(new String[0]);
     }

    @Test(groups = {"legacy-meal sample"})
    public void Legacy_DT_PlaceMealOrder() {
        LoggerHelper.setTestName("Legacy DT - Place a simple order ");
        launch.launchPos(nodeOT);
        order.selectCODButton("COD_1");
        order.selectMeal("Lunch_Lunch2", "Medium", "Big_Mac", "Coke");
        order.selectProduct("Drink","","APPLE_JUICE","","");
        order.selectProduct("Dessert_Dessert2","","Vanilla_Cone","","");
        order.selectProduct("Breakfst_Breakfst2","2","Egg_McMuffin_1", "", "");
        payment.takeOutTotalAmount();
        order.selectStoreOrder();

        launch.launchPos(nodeCS);
        launch.recallOrder();
        payment.exactCash();
        ScaleIntegrationFlow.main(new String[0]);
    }
}
