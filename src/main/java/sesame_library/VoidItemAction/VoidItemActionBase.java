package sesame_library.VoidItemAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import posOperations.POSOperationsBase;
import posOperations.PosOperationFactory;
import posOperations.ReadSalesPanel;
import posOperations.SalesPanelInfo;

import java.util.Properties;

/**
 * Base class for Void Item Action operations.
 * Handles void/remove item operations, validation, and manager authentication.
 */
public class VoidItemActionBase {
    private static final Logger LOGGER = Logger.getLogger(VoidItemActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected String market;
    protected POSOperationsBase posOps;
    protected SalesPanelInfo panelInfo;

    /**
     * Constructs a new VoidItemActionBase instance.
     * @param prop Properties containing configuration and locator values.
     * @param market Market identifier (US, UK, CA, etc.)
     */
    public VoidItemActionBase(Properties prop, String market) {
        LOGGER.info("Initializing VoidItemActionBase");
        this.prop = prop;
        this.market = market;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.posOps = PosOperationFactory.getInstance(prop, market);
    }

    /**
     * Clicks the remove/void item button.
     */
    public void clickRemoveItemButton() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        String voidItems = "Voided Items";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Clicked on Remove Item");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(voidItems)), "Confirm Void Items Present", true, 0);
    }

    /**
     * Voids an item from the order without quantity verification.
     *
     * @param productName The name of the product to void
     */
    public void voidItem(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "void/Remove Item button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidedItemButton"))),
                "Selected " + productName + " From Order Item List");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.voidedItemInSalesPanel", productName))),
                "Voided " + productName + " From Order Item List", true, 0);
    }

    /**
     * Voids an item from the order with quantity verification (overloaded method).
     * Requires manager authentication and verifies the voided quantity.
     *
     * @param productName The name of the product to void
     * @param quantity    The quantity to void
     */
    public void voidItem(String productName, String quantity) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "void/Remove Item button");
        callManagerAuthentication("authenticationHALOHILO");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidedItemButton"))),
                "Selected " + productName + " From Order Item List");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.voidedItemInSalesPanel", productName))),
                "Voided " + productName + " From Order Item List", true, 0);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.voidedItemQuantityInSalesPanel", productName, quantity))),
                "Voided Quantity " + quantity + " for Product " + productName + " From Order Item List", true, 0);
    }

    /**
     * Validates that voided items are displayed correctly on the sales panel.
     */
    public void validateSalesPanelWithVoidItems() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidedItemButton"))), "Clicked on voided item button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.subTotalVoidedItems"))),
                "Confirm void Item subtotal is Zero", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidItemsList"))),
                "Confirm void Items list is updated with all removed Items", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTotal"))),
                "Confirm order Total is not included with all removed Items", true, 0);
    }

    /**
     * Validates that a voided item is not displayed on the recall screen.
     * @param productName The product name to check
     */
    public void validateVoidedItemNotDisplayedOnRecall(String productName) {
        commonUtils.waitForMilliseconds(3000);
        boolean isProductUnavailable = page.getByLocator(commonUtils.replaceParamValues("sesameUX.productUnavailableOnRecallScreen", productName)).isVisible();
        if (isProductUnavailable) {
            LoggerHelper.error("Product Unavailable is visible for " + productName + " on Recall screen");
        } else {
            LoggerHelper.info("Product Unavailable is not visible for " + productName + " On Recall screen");
        }
    }
    public void callManagerAuthentication(String functionality) {
        switch (functionality) {
            case "basicAuthentication":
                managerAuthentication("Please enter Manager Number to authorize this operation.", "Please enter Manager Password to authorize this operation.",true);
                break;
            case "authenticationHALOHILO":
                commonUtils.waitForMilliseconds(1000);
                String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mngIdMsg"))), "Manager Authentication Message");

                managerAuthentication(message, "Please enter Manager Password to authorize this operation.",true);
                break;
            case "authenticationPromoItem":
                commonUtils.waitForMilliseconds(1000);
                String promoMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthTitle"))), "Manager Authentication Message");
                managerAuthentication(promoMessage, "Please enter Manager Password to authorize this operation.",true);
                //click on ok button on promo item manager auth popup
                //ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okayButton"))), "Clicked on OK button on Promo Item Manager Authentication popup");
                break;
            case "authenticationPromoOrder":
                commonUtils.waitForMilliseconds(1000);
                String promoAuthMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthTitle"))), "Manager Authentication Message");
                managerAuthentication(promoAuthMessage, "Please enter Manager Password to authorize this operation.",true);
                break;
            case "authenticateInvalidCredentials":
                managerAuthentication("Please enter Manager Number to authorize this operation.", "Please enter Manager Password to authorize this operation.",false);
                break;
            default:
                throw new IllegalArgumentException("Invalid functionality: " + functionality);
        }
    }

    public void managerAuthentication(String UserNameMessage, String passwordMessage,boolean withValidCredentials) {
        String numpadButton = withValidCredentials
                ? prop.getProperty("sesameUX.managerAuthNumpad3")
                : prop.getProperty("sesameUX.managerAuthNumpad1"); // or any invalid number
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", UserNameMessage))),
                "Manager Number Authorize message", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(numpadButton)),
                "Clicked on Numpad button " + (withValidCredentials ? "3 (valid)" : "1 (invalid)"));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Clicked on Numpad button Enter");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", passwordMessage))),
                "Manager Password Authorize message", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(numpadButton)),
                "Clicked on Numpad button " + (withValidCredentials ? "3 (valid)" : "1 (invalid)"));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Clicked on Numpad button Enter");

    }

}

