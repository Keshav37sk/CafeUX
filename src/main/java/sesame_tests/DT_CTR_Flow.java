package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;

public class DT_CTR_Flow extends BaseTest {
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
        navigate.validateAndLaneSelection("Lane 1","OT");// BBI-T9050
        screen.validateMenuCategories();//BBI-T9319
        order.orderAnySingleSandwich(); // BBI-T8988
        customization.validateCustomizationOnScreenForSandwich();
        payment.validateConfirmAndSubmitOrder(); // BBI-T9033 and BBI-T9055
        navigate.recallOrder("CS"); // BBI-T9039
        payment.validateAndSelectContinueToPayment(); // BBI-T9001
        promotion.validateAndClickRemovePromotionButtonWhenNoPromotionIsApplied(); // BBI-T9369
        payment.payWithExactCash(); // BBI-T9015
    }
}