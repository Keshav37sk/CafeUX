package posOperations;

import java.util.Map;
import java.util.Properties;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.PlaywrightManager;

public class POSValidation {
    McdPage page;
    Properties prop;
    private final POSOperationsBase posOps;

    /**
     * Constructor for POSValidation class
     * @param prop Properties object containing configuration
     */
    public POSValidation(Properties prop) {
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        ;
        this.posOps = new POSOperationsBase(prop);
    }

    /**
     * Description: Checks validation of order by spot number and data records using
     * web manager service
     * @param spotNumber  requires spotNumber as String
     * @param dataRecords requires data record in map to check validation
     */
    public void checkOrderValidation(String spotNumber, Map<String, Object> dataRecords) {
        // TODO

    }

    /**
     * BBI-T143
     * @param offerName
     * @return
     */
    public boolean verifyAppliedOfferName(String offerName) {

        return false;
    }

    /**
     * BBI-T185
     * Validate HILO or HALO pop up based on the message displayed.
     * Retrieves the message from the numpad and validates either HILO or HALO based on the content of the message.
     * Logs the validation process.
     */
    public void validateHILOHALO() {
        String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("pos.numpadMsg"))), "Numpad Message");
//        reportAssert(true,"Message is: " + message, page.screenshot());
//        String expectedQtyMsg = prop.getProperty("pos.highQtyMsgExp");
//        String expectedAmtMsg = prop.getProperty("pos.highAmtMsgExp");
//        // Check if the message contains specific keywords to determine which validation to perform
//        if (message.contains("products") || message.contains(expectedQtyMsg)) {
//            reportAssert(true,"Validating HILO", page.screenshot());
//            posOps.validateHILO();
//            validateHILOHALO();
//        } else if (message.contains("$") || message.contains(expectedAmtMsg)) {
//            reportAssert(true,"Validating HALO", page.screenshot());
//            posOps.validateHALO();
//        } else {
//            reportAssert(false,"Pop up not displayed", page.screenshot());
//        }
    }
}
