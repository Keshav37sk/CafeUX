package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class DTCtrFlow extends BaseTestController {

    String nodeOT = prop.getProperty("data.nodeOT");
    String nodeCS = prop.getProperty("data.nodeCS");
    String lane1 = prop.getProperty("data.lane1");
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

    @Test(groups = {"functional"})
    public void CTR_T107611() {
        LoggerHelper.setTestName("CTR_T107611 [SES-29294]-DT_Validate 'Remove Promotion' button displayed on Tender screen even when no promotion is applied");

        NAVIGATE.validateAndLaneSelection(nodeOT , lane1);// BBI-T9050
        ORDER.orderAnySingleSandwich(); // BBI-T8988
        PAYMENT.validateConfirmAndSubmitOrder(); // BBI-T9033 and BBI-T9055
        NAVIGATE.recallOrder(nodeCS); // BBI-T9039
//        PAYMENT.validateAndSelectContinueToPayment(); // BBI-T9001
//        PROMOTION.validateAndClickRemovePromotionButtonWhenNoPromotionIsApplied(); // BBI-T9369
//        PAYMENT.payWithExactCash(); // BBI-T9015
    }
}