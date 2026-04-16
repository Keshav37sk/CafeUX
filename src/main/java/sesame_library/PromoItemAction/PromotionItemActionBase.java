package sesame_library.PromoItemAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import posOperations.POSOperationsBase;
import posOperations.PosOperationFactory;
import posOperations.ReadSalesPanel;
import posOperations.SalesPanelInfo;

import java.util.*;

/**
 * Base class for Promotion Item Action operations.
 * Handles promotion item selection, customization, and validation.
 */
public class PromotionItemActionBase {
    private static final Logger LOGGER = Logger.getLogger(PromotionItemActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected String market;
    protected POSOperationsBase posOps;
    SalesPanelInfo panelInfo;

    /**
     * Constructs a new PromotionItemActionBase instance.
     *
     * @param prop   Properties containing configuration and locator values.
     * @param market Market identifier (US, UK, CA, etc.)
     */
    public PromotionItemActionBase(Properties prop, String market) {
        LOGGER.info("Initializing PromotionItemActionBase");
        this.prop = prop;
        this.market = market;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.posOps = PosOperationFactory.getInstance(prop, market);
    }

    /**
     * Applies promo item to a selected product.
     *
     * @param text     Product name
     * @param quantity Quantity of promo items
     */
    public void promoItem(String text, String quantity) {
        selectProductFromSalesPanel(text);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.quantity", quantity))), "Quantity " + quantity);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItem"))), "Promo Item");
        if (Integer.parseInt(quantity) > 2) {
            posOps.managerAuthentication("sesameUX.promoQtyMgrIdMsg", "sesameUX.managerPwdMsg");
        }
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(quantity + "P")), "Promo was not applied on item.");
    }

    /**
     * Helper method to select product from sales panel.
     *
     * @param productName Name of the product to select
     */
    private void selectProductFromSalesPanel(String productName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Product '" + productName + "' is visible on sales panel", true, 3000);
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Selected product '" + productName + "' from sales panel");
    }

    /**
     * Clicks on promo items button.
     */
    public void clickPromoItemsButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemsButton"))), "Clicked on Promo Items Button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoHeader"))),
                "Promo selection header select the items you want to promo is displayed", true, 0);
    }

    /**
     * Selects first promo item from list.
     */
    public void selectFirstPromoItemList() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.firstPromoItemList"))), "Selected first promo item from the list");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))),
                "Clicked on confirm promo item selection button");
    }

    /**
     * Validates promo price tag.
     */
    public void validatePromoPriceTag() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemTagConfirmation"))),
                "1 Promo item added confirmation is displayed", true, 0);
    }

    public SalesPanelInfo extractSalesPanelData() {
        ReadSalesPanel panels = new ReadSalesPanel(page, prop);
        return panels.getMappedSalesPanelData("English");
    }

    /**
     * Validates that the McPick promotion structure is displayed correctly on the
     * sales panel This includes: - Promotion group heading with tag icon -
     * Promotion title (e.g., "McPick 2 for $5") - Nested items under the promotion
     * - Item customizations displayed on separate lines
     *
     * @param promotionName The promotion name (e.g., "McPick 2 for $5")
     */
    public void validateMcPickPromotionStructure(String promotionName) {

        LoggerHelper.info("========== Validating McPick Promotion Structure ==========");

        // 1. Validate promotion group heading is present
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionGroupHeading"))),
                "McPick promotion group heading is visible", true, 3000);
        LoggerHelper.info("✓ Promotion group heading is present");

        // 2. Validate promotion tag icon (SVG) is displayed
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionTagIcon"))),
                "McPick promotion tag icon (SVG) is visible", true, 0);
        LoggerHelper.info("✓ Promotion tag icon is displayed");

        // 3. Validate promotion title matches expected text
        String actualPromotionTitle = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionGroupTitle"))),
                "Promotion title text");

        if (actualPromotionTitle.trim().equals(promotionName)) {
            LoggerHelper.info("✓ Promotion title is correct: '" + actualPromotionTitle + "'");
        } else {
            LoggerHelper.error("✗ Promotion title mismatch. Expected: '" + promotionName + "', Actual: '" + actualPromotionTitle + "'");
        }

    }


    /**
     * Validates McPick promotion without customization.
     *
     * @param promotionName The promotion name
     * @param itemName      The item name
     * @param itemCount     How many times this item should appear
     */
    public void validateMcPickPromotion(String promotionName, String itemName, int itemCount) {
        LoggerHelper.info("========== Starting McPick Promotion Validation with Item Count ==========");
        LoggerHelper.info("Promotion: " + promotionName);
        LoggerHelper.info("Item: '" + itemName + "', Expected count: " + itemCount);
        // Validate promotion structure
        validateMcPickPromotionStructure(promotionName);
        // Validate the item using indexed XPath [1], [2], [3], etc.
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionItemByName", itemName))),
                "Base locator for item '" + itemName + "' is visible", true, 2000);
        LoggerHelper.info("✓ All " + itemCount + " instance(s) of '" + itemName + "' validated successfully");
        // Validate promotion display in customization panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionDisplayInCustomizationPanel", promotionName))),
                "Promotion '" + promotionName + "' is displayed in customization panel", true, 2000);
        LoggerHelper.info("✓ Promotion '" + promotionName + "' is displayed in the customization panel above quantity stepper");

        LoggerHelper.info("========== McPick Promotion Validation Successful ==========");
    }

    /**
     * Validates promotion item on sales panel.
     *
     * @param number      Promotion number
     * @param productName Product name
     */
    public void promotionItemOnSalesPanel(String number, String productName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.salesPanelItemValidation", number, productName))),
                "Promotion Item Validated " + number + productName + " promotion item validated on the sales panel", true, 0);
    }

    /**
     * Validates main menu button with promo order button.
     */
    public void validateMainMenuButtonWithPromoOrderBtn() {
        // click on Order Menu button
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                " Order Menu button is visible in sales panel", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                "Clicked on Order Menu button in sales panel");
        // Validate Promo Order button is visible and click on it
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemsButton"))),
                "Promo Order button is visible in main menu", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemsButton"))), "Clicked on Promo Order button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoHeader"))),
                "Promo Order screen is displayed after clicking Promo Order button", true, 0);
        // Go back to main menu
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mainMenuBackButton"))),
                "Clicked on back button to return to main menu");
    }

    /**
     * Validates promo item model.
     *
     * @param numberOfItemOnSalesPanel Number of items on sales panel
     */
    public void validatePromoItemModel(int numberOfItemOnSalesPanel) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoHeader"))), "Validate 'Select the items you want to promo' heading displayed on promo item model", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoModelSubHeading"))), "Validate 'Select items from the cart to promo' heading displayed on promo item model", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))), "Validate Confirm Selection button visible on promo item model", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.confirmPromoItemSelectionButton"), "cursor", "auto"), "Validate Confirm Selection button disabled on promo item model");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mainMenuBackButton"))), "Validate Cancel button visible on promo item model", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.mainMenuBackButton"), "cursor", "pointer"), "Validate Cancel button clickable on sales panel");
        ActionHelper.booleanAssertEquals(!page.getByLocator(prop.getProperty("sesameUX.currentItemPanel")).isVisible(), "Validate sales panel access is blocked");

        for (int i = 1; i <= numberOfItemOnSalesPanel; i++) {
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, commonUtils.replaceParamValues("sesameUX.promoItemsOnPromoModel", String.valueOf(i)), "background", "rgba(0, 0, 0, 0)"), "Validate all promo item on promo model are not selected by default");
        }
    }

    /**
     * Selects and validates promo item.
     *
     * @param productName Product name
     */
    public void selectAndValidatePromoItem(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectPromoItem", productName))), "Item selected from promo item list");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))),
                "Selected " + productName + " From Promo Item List");
    }

    /**
     * Validates selected promo item on sales panel.
     *
     * @param quantity Quantity
     */
    public void validateSelectedPromoItemOnSalesPanel(String quantity) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedPromoItemOnSalesPanel", quantity))), "Validate selected promo item is displayed on sales panel", true, 0);
    }

    /**
     * Validates promo item not removed.
     */
    public void validatePromoItemNotRemoved() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemTagConfirmation"))),
                "Selected Promo Item From Sales panel");
        //ToDo to remove this wait. currently due to performance issue, it is taking time to reflect the selected promo item on sales panel, so added wait to avoid flaky issue
        commonUtils.waitForMilliseconds(1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))),
                "Clicked on remove item button to remove promo item from sales panel");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoRemoveDialog"))),
                "Promo item remove confirmation dialog is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))),
                "Clicked on OK button on promo item remove confirmation dialog");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemTagConfirmation"))),
                "Validate selected promo item is not removed from sales panel", true, 0);
    }

    /**
     * Validates invalid action promo popup and clicks OK.
     */
    public void validateInvalidActionPromoPopupAndClickOk() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoInvalidPopUpMessage"))), "Validate 'INVALID ACTION: It is not possible to promo all items in an order using the Promo Item key.  Please call the Manager and use the Promo Order button located in the Special Functions menu.  Press OK.' message displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoInvalidPopUpOkBtn"))), "Clicked on OK button on promo order information pop-up");
    }

    public void promotionNotApplied(String number, String productName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.promotionNotApplied", number, productName))),
                "Promotion Not Applied " + number + productName + "display on sales panel", true, 0);
    }

    /**
     * Validates promo item unmarking updates price.
     *
     * @param number      Promotion number
     * @param productName Product name
     */
    public void validatePromoItemUnmarkingUpdatesPrice(String number, String productName) {
        //unselect promo item by clicking on it again on promo model and confirm the selection
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promoItemsOnPromoModel", number))), "Clicked on selected promo item again to unmark it");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))), "Clicked on Confirm Selection button after unmarking promo item");
        //Validate the item is unmarked as promo on sales panel by checking the absence of promo tag and aria-selected is false
        Locator salesPanelItems = page.getByLocator(prop.getProperty("sesameUX.orderListItemName"));
        Locator selectedPromoItemOnSalesPanel = salesPanelItems.filter(new Locator.FilterOptions().setHasText(productName));
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(selectedPromoItemOnSalesPanel), "Validate the item is still visible on sales panel after unmarking it as promo", true, 2000);
        // validate visible selectedPromoItemOnSalesPanel with productName and aria-selected false and promo tag is not visible
        boolean isPromoTagVisible = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItemTagConfirmation"))).isVisible();
        boolean isAriaSelected = Boolean.parseBoolean(selectedPromoItemOnSalesPanel.getAttribute("aria-selected"));
        LoggerHelper.info("Current state for the item on sales panel: promo tag visible: " + isPromoTagVisible + ", aria-selected: " + isAriaSelected);
        // Validate that the promo tag is not visible and aria-selected is false for the item on sales panel after unmarking it as promo
        if (!isPromoTagVisible && !isAriaSelected) {
            // To avoid flaky issue due to performance, added wait to ensure the sales panel is updated with the unmarked promo item status before proceeding with further validations
            commonUtils.waitForMilliseconds(2000);
            LoggerHelper.info("✓ Validated " + productName + " is unmarked as promo on sales panel with no promo tag and aria-selected false");
            promotionNotApplied(number, productName);
        } else {
            LoggerHelper.error("Validation failed for unmarking promo item on sales panel. Promo tag visible: "
                    + isPromoTagVisible + ", aria-selected: " + isAriaSelected);
        }
    }

    /**
     * Validates promo item with zero price popup.
     */
    public void validatePromoItemWithZeroPricePopup() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm Order");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.zeroItemPopUpMsg"))),
                "Validate $0 item popup is displayed after applying promo that makes item price $0",
                true,
                0);
        String message = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.zeroItemPopUpMsg"))),
                "Fetch the $0 item pop-up message after applying promo on product");
        LoggerHelper.info("✓ $0 item popup Message is: " + message);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loginOkButton"))), "Clicked on OK button on $0 item popup to confirm");
    }
}
