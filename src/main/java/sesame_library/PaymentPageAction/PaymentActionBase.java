package sesame_library.PaymentPageAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import posOperations.ReadSalesPanel;
import posOperations.SalesPanelInfo;
import sesame_library.OrderAction.SubProductType;

import java.util.*;

/**
 * Base class for Order Action operations.
 * Handles product selection and order-related actions independently.
 */
public class PaymentActionBase {
    private static final Logger LOGGER = Logger.getLogger(PaymentActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    SalesPanelInfo panelInfo;

    /**
     * Constructs a new OrderActionBase instance.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public PaymentActionBase(Properties prop) {
        LOGGER.info("Initializing OrderActionBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Extracts sales panel data and maps it to a SalesPanelInfo object.
     * @return a SalesPanelInfo object containing the extracted sales panel data
     */

    public SalesPanelInfo extractSalesPanelData() {
        ReadSalesPanel panels = new ReadSalesPanel(page, prop);
        return panels.getMappedSalesPanelData("English");
    }

    /**
     * Validates the presence of the "Confirm Order" button and clicks it to proceed with the order confirmation.
     * Ensures that the button is visible before attempting to click it.
     */
    public void validateConfirmOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), "Confirm Order button is visible", true, 0);
    }

    /**
     * Clicks the "Confirm Order" button to proceed with the order confirmation.
     * Assumes that the button is already visible and ready for interaction.
     */
    public void clickOnConfirmOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), "Clicked on Confirm Order button");
    }

    /**
     * Selects the "Continue to Payment" option in the order confirmation step.
     * Handles the necessary interactions to proceed to the payment options.
     * @param enableRMHC a boolean indicating whether to enable RMHC round-up option
     */
    public void selectContinueToPaymentFC(boolean enableRMHC) {
        clickOnConfirmOrder();
        // In Laptop load 36.0.0.32410 ,seeing user should click on cashier button to
        // load the payment options in sales panel, hence added click action for cashier
        // button.
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))), "Cashier button is present",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierButton"))), "Clicked on Cashier button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("dt.exactCashButton"))), "Exact cash button is present", true,
                0);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (enableRMHC) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.rmhcroundup"))), "Click on RMHC rounup");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", "Donation"))),
                    "Confirm RMHC is selected", true, 1000);
        }
        panelInfo = extractSalesPanelData();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("dt.exactCashButton"))), "Exact cash button is present", true,
                0);
    }

    /**
     * Confirms the order and optionally enables the RMHC round-up option.
     * Validates the presence of the "Confirm Order" button, clicks it, and handles the RMHC round-up option if enabled.
     * Finally, it extracts the sales panel data and confirms the order again to proceed to the next step.
     * @param enableRMHC a boolean indicating whether to enable RMHC round-up option
     */
    public void confirmAndSubmitOrder(boolean enableRMHC) {
        clickOnConfirmOrder();
        validateConfirmOrder();
		if (enableRMHC) {
			ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.rmhcroundup"))), "Enable RMHC");
			ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.rmhcroundup"))), "Confirm RMHC is pressed", false,
					0);
		}
		panelInfo = extractSalesPanelData();
        clickOnConfirmOrder();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.lane1"))), "Confirm back to order taking menu", true, 0);
	}
}

