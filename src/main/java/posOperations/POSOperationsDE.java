package posOperations;

import java.util.Properties;

import org.testng.log4testng.Logger;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.PlaywrightManager;

/**
 * Unified class to control both Front Counter and Drive Thru operations.
 */
public class POSOperationsDE extends POSOperationsBase {
    private static final Logger LOGGER = Logger.getLogger(POSOperationsBase.class);
    McdPage page;
    private final Properties prop;

    /**
     * Constructor that initializes the property file
     * @param prop Property object
     */
    public POSOperationsDE(Properties prop) {
        super(prop);
        LOGGER.info("Initializing POSOperations");
        this.page = PlaywrightManager.getInstance().getPage();
        this.prop = prop;
    }

    /**
     * Navigate to Manager Menu - Overridden for DE Market.
     * Clicks through crew menu to reach manager menu.
     * Performs manager authentication.
     */
    @Override
    public void gotoManagerMenu() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.specialFunction"))), "Crew Menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerButton"))), "Manager Menu");
        managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
    }

    /**
     * Handle TSE error - Overridden for DE Market.
     * Handles TSE error pop-up and confirms return process.
     */
    @Override
    public void handleTSEErrorPopUp() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("pos.popUpOKBtn"))), "TSE Error Pop Up OK Button",3000);
        managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("pos.printPreviewReturnBtn"))), "Print Preview Return Button",3000);
    }
}
