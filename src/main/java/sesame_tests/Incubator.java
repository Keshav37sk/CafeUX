package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.*;
import sesame_library.OfferAction.OfferActionBase;
import sesame_library.OfferAction.OfferMainData;
import sesame_library.OfferAction.OfferMockData;
import sesame_library.OfferAction.OfferType;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Incubator test class for offer-related CTR tests.
 * Translated from cypost CTR-T86641-ModifyLoyaltyCustomerDisplayScenario1.cy.ts
 */
public class Incubator extends BaseTest {

    private OfferActionBase offerActions;
    private static final String REWARD_TWO_PRODUCT_SET = "MRKT-1029";

    @Override
    protected String getMarket() {
        return "US";
    }

    @Override
    protected String getReportName() {
        return "Incubator - Offer Tests";
    }

    @Override
    protected String getReportFileName() {
        return "Incubator-Offer-Tests";
    }

    @Override
    protected String getCleanupMode() {
        return "OT";
    }

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "initTestSessionContext")
    public void setupOffer() {
        offerActions = new OfferActionBase();
        offerActions.startMockServer();

        OfferMockData offerMock = createOfferMock();
        offerActions.enableOfferMockFor(offerMock);

        navigate.launchURL("OT");
        navigate.selectLane("Lane 1");
    }

    @AfterMethod(alwaysRun = true)
    public void teardownOffer() {
        if (offerActions != null) {
            offerActions.stopMockServer();
        }
    }

    /**
     * CTR-T86641 - Modify Loyalty customer name default value for POS display Scenario 1
     *
     * Translated from cypost: CTR-T86641-ModifyLoyaltyCustomerDisplayScenario1.cy.ts
     *
     * Original test flow:
     * 1. Start mock server and enable offer mock with REWARD type (promotion MRKT-1029)
     * 2. Enter random offer code on DT OT
     * 3. Place order to take-out on DT OT
     * 4. Validate order on COD
     * 5. Store order from DT
     * 6. Validate recalled order on sales panel with reward items
     * 7. Tender exact cash
     */
    @Test(timeOut = 300000, groups = {"Offers"})
    public void CTR_T86641_ModifyLoyaltyCustomerDisplayScenario1() {
        LoggerHelper.setTestName(
                "CTR-T86641 - Modify Loyalty customer name default value for POS display Scenario 1");

        // Enter random offer code via loyalty code entry (mock server intercepts backend calls)
        String offerCode = generateRandom4DigitCode();
        mobileOrder.enterLoyaltyCodeFromTenderScreen(offerCode);

        // Submit the order from DT OT
        payment.confirmAndSubmitOrder(false);

        // Navigate to CS to recall and continue payment
        navigate.launchURL("CS");
        payment.selectContinueToPaymentDT();

        // Tender with exact cash
        payment.payWithExactCash();
    }

    private OfferMockData createOfferMock() {
        OfferMainData offerMainData = new OfferMainData();
        offerMainData.setOfferType(OfferType.REWARD);
        offerMainData.setPromotionCode(REWARD_TWO_PRODUCT_SET);

        OfferMockData offerMock = new OfferMockData();
        offerMock.setOfferMainData(Arrays.asList(offerMainData));
        return offerMock;
    }

    private String generateRandom4DigitCode() {
        int code = ThreadLocalRandom.current().nextInt(1000, 10000);
        return String.valueOf(code);
    }
}
