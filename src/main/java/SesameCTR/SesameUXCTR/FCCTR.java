package SesameCTR.SesameUXCTR;

import SesameCTR.BaseTestController;
import helperMethods.LoggerHelper;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;



public class FCCTR extends BaseTestController {

    @Override
    protected String getMarket() {
        return "US-PostMVP";
    }

    @Override
    protected String getReportName() {
        return "FC CTR Automation";
    }

    @Override
    protected String getReportFileName() {
        return "FC CTR-Automation";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";  // Change to "FC" if your tests primarily use Front Counter
    }

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        super.loadTestData();
    }

    @Test(groups = {"functional"})
    public void CTR_T107600_GATRT_17061_Validate_UpdatedWelcomeMessageInDisplayedOnDefaultOrderTakingScreen() {
        LoggerHelper.setTestName("CTR-T107600 GATRT-17061 [SES-31106]-FC_Validate Updated welcome message in displayed on default order taking screen");
        NAVIGATE.validateFCHomeScreen("FC"); //BBI-T9318
        SCREEN.validateWelcomeTextMessageOnOrderTakingScreen(); //BBI-T9364
    }

    @Test(groups = {"functional"})
    public void CTR_T107605_GATRT_17069_Validate_RMHDisplayedInsteadOfRMHCInFC() {
        runOnlyForPostMvp("CTR_T107605_GATRT_17069_Validate_RMHDisplayedInsteadOfRMHCInFC");
        LoggerHelper.setTestName("CTR-T107605-[SES-31175]-FC_Validate RMH Displayed instead of RMHC in FC");
        NAVIGATE.validateFCHomeScreen("FC"); //BBI-T9318
        ORDER.orderAnySingleSandwich();//BBI-T8988
        PAYMENT.validateTakeOutButton();//BBI-T9000
        PAYMENT.validateAndSelectContinueToPayment(false);//BBI-T9001
        SCREEN.ValidateRMHDisplayInsteadOfRMHCRoundUpButtonsAndPopUp();//BBI-T9749
        PAYMENT.validateAndTenderWithExactCash();//BBI-T9015
    }
}
