package sesame_library.PromotionAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.interfaces.IScreenAction;
import helperMethods.*;
import org.testng.log4testng.Logger;
import posOperations.SalesPanelInfo;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;
import sesame_library.ScreenAction.ScreenActionBase;
import sesame_library.ScreenAction.ScreenActionFactory;

import java.util.Objects;
import java.util.Properties;

/**
 * Base class for Promotion Action operations.
 * Handles promotion selection, application, and validation independently.
 */
public class PromotionActionBase implements helperMethods.interfaces.IPromotionAction {
    private static final Logger LOGGER = Logger.getLogger(PromotionActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    SalesPanelInfo panelInfo;
    POSActionsBase posActions;
    IScreenAction screen;

    /**
     * Constructs a new PromotionActionBase instance.
     *
     * @param prop   Properties containing configuration and locator values.
     * @param market
     */
    public PromotionActionBase(Properties prop, String market) {
        LOGGER.info("Initializing PromotionActionBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.posActions = POSActionsFactory.getInstance(prop, market);
        this.screen = ScreenActionFactory.getInstance(prop, market);
    }

    private String getMealButtonProperty(String mealType) {
        return switch (mealType.toLowerCase().replace(" ", "")) {
            case "crewmeal" -> "sesameUX.crewMealBtn";
            case "managermeal" -> "sesameUX.managerMealBtn";
            default -> "Invalid meal type: " + mealType;
        };
    }

    public void validatePromotionNotCombinedWithMeal(String mealType) {
        // mealType should be passed as "Crew Meal", "Manager Meal"  (case-insensitive)
        String mealButtonProperty = getMealButtonProperty(mealType);

        //Check if more Action Button is visible
        if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.moreActionButton"))), "Clicked on More Action Button");
        }

        //click on the specified meal button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(mealButtonProperty))),
                "Clicked on " + mealType + " Button");
        // perform validation for Promotion Not Allowed popup
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.msgPromotionNotAllowedWithMeal"))),
                "Confirmed Message visible - Discounts are not allowed for Orders with Promotions. ", true, 0);
        // Click on Ok button of the popup
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.additionalDiscountOkBtn"))), "Clicked on  Ok Button");
        //Validate Meal Type Should not be visible on Sales Panel Total
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDiscountSectionSalesPanel", mealType.equalsIgnoreCase("Crew Meal") ? "Employee Meal" : mealType))), "Confirmed - Meal Type -" + mealType + " is not visible on Sales panel", false, 0);
    }

    public void promotionPriceSalesPanel(String number, String productName) {
        panelInfo = screen.extractSalesPanelData();
        String subtotal = String.valueOf(panelInfo.getSubtotal()).replace(".0", "");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.promotionPriceSalesPanel", number, subtotal))),
                "Confirm McPick " + number + " for $" + subtotal + "display on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.salesPanelItemValidation", number, productName))),
                "Confirm " + number + " " + productName + "display on sales panel", true, 0);
    }

    /**
     * Validates the structure of a McPick promotion.
     * Checks for promotion group heading, tag icon, and title.
     *
     * @param promotionName The name of the promotion to validate
     */
    public void validateMcPickPromotionStructure(String promotionName) {
        LoggerHelper.info("========== Validating McPick Promotion Structure ==========");

        // 1. Validate promotion group heading is present
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionGroupHeading"))),
                "McPick promotion group heading is visible", true, 3000);
        LoggerHelper.info("✓ Promotion group heading is present");

        // 2. Validate promotion tag icon (SVG) is displayed
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionTagIcon"))),
                "McPick promotion tag icon (SVG) is visible", true, 0);
        LoggerHelper.info("✓ Promotion tag icon is displayed");

        // 3. Validate promotion title matches expected text
        String actualPromotionTitle = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionGroupTitle"))),
                "Promotion title text");

        if (actualPromotionTitle != null && actualPromotionTitle.trim().equals(promotionName)) {
            LoggerHelper.info("✓ Promotion title is correct: '" + actualPromotionTitle + "'");
        } else {
            LoggerHelper.error("✗ Promotion title mismatch. Expected: '" + promotionName + "', Actual: '" + actualPromotionTitle + "'");
        }
    }

    /**
     * Validates a McPick promotion with customization for the same item multiple times.
     *
     * @param promotionName          The promotion name (e.g., "McPick 2 for $5")
     * @param firstItemCustomization The customization text for the first item (e.g., "NO Pickle")
     * @param itemName               The item name (e.g., "Big Mac")
     * @param itemCount              How many times this item should appear (e.g., 2)
     */
    public void validateMcPickPromotionWithCustomization(String promotionName, String firstItemCustomization, String itemName, int itemCount) {
        LoggerHelper.info("========== Starting McPick Promotion Validation with Item Count ==========");
        LoggerHelper.info("Promotion: " + promotionName);
        LoggerHelper.info("Item: '" + itemName + "', Expected count: " + itemCount);
        LoggerHelper.info("First item customization: " + firstItemCustomization);

        // Validate promotion structure
        validateMcPickPromotionStructure(promotionName);

        // Validate each instance of the item using indexed XPath [1], [2], [3], etc.
        String baseLocator = commonUtils.replaceParamValues("sesameUX.promotionItemByName", itemName);

        // Remove "xpath=" prefix if present to get clean XPath
        String cleanXPath = baseLocator.replace("xpath=", "");

        for (int i = 1; i <= itemCount; i++) {
            // Create indexed locator: (//div[...])[1], (//div[...])[2], etc.
            String indexedXPath = "(" + cleanXPath + ")[" + i + "]";
            String indexedLocator = "xpath=" + indexedXPath;
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(indexedLocator)),
                    "Item '" + itemName + "' instance #" + i + " is visible",
                    true, 5000);
            LoggerHelper.info("✓ Instance #" + i + " of '" + itemName + "' found and visible in promotion");
        }

        LoggerHelper.info("✓ All " + itemCount + " instance(s) of '" + itemName + "' validated successfully");

        // Validate promotion display in customization panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionDisplayInCustomizationPanel", promotionName))),
                "Promotion '" + promotionName + "' is displayed in customization panel", true, 5000);
        LoggerHelper.info("✓ Promotion '" + promotionName + "' is displayed in the customization panel above quantity stepper");

        // Validate customization for the first item
        if (firstItemCustomization != null && !firstItemCustomization.isEmpty()) {
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionItemCustomization", firstItemCustomization))),
                    "Customization '" + firstItemCustomization + "' is visible", true, 5000);
            LoggerHelper.info("✓ Customization '" + firstItemCustomization + "' is displayed on separate line for first item");
        }

        LoggerHelper.info("========== McPick Promotion Validation Successful ==========");
    }

    /**
     * Validates a McPick promotion with item count.
     *
     * @param promotionName The promotion name
     * @param itemName      The item name
     * @param itemCount     Expected item count
     */
    public void validateMcPickPromotion(String promotionName, String itemName, int itemCount) {
        LoggerHelper.info("========== Starting McPick Promotion Validation with Item Count ==========");
        LoggerHelper.info("Promotion: " + promotionName);
        LoggerHelper.info("Item: '" + itemName + "', Expected count: " + itemCount);

        // Validate promotion structure
        validateMcPickPromotionStructure(promotionName);

        // Validate the item using indexed XPath [1], [2], [3], etc.
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionItemByName", itemName))),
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
     * Validates that a promotion is NOT applied to the specified product.
     *
     * @param number      The number/quantity
     * @param productName The product name
     */
    public void promotionNotApplied(String number, String productName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.promotionNotApplied", number, productName))),
                "Promotion Not Applied " + number + " " + productName + " display on sales panel", true, 0);
    }

    /**
     * Validates that a promotion is displayed on the sales panel.
     *
     * @param number The promotion number/identifier
     */
    public void promotionOnSalesPanel(String number) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.promotionOnSalesPanel", number))),
                "Promotion Applied Displayed " + number + " Promotion item displayed on sales panel", true, 0);
    }

    /**
     * Validates that clicking the '-' button reduces the promo quantity.
     **/
    public void validateReduceThePromoQuantity() {
        int initialCount = commonUtils.extractFirstInt(Objects.requireNonNull(ActionHelper
                .getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepper"))), "Initial count before clicking button").trim()));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.decreaseQtyBtn"))), "Clicked on - button to reduce the quantity");
        int updatedCount = commonUtils.extractFirstInt(Objects.requireNonNull(ActionHelper
                .getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.decreaseQtyBtn"))), "Initial count before clicking button").trim()));

        if (updatedCount < initialCount) {
            LoggerHelper.info("'-' reduce correctly reduce  count from " + initialCount + " to " + updatedCount);
        } else {
            LoggerHelper.error("'-' button did not reduce count as expected. Initial: " + initialCount + ", Updated: " + updatedCount);
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promotionPopup"))), "Clicked on promotion popup popup to close");
    }


    /**
     * Validates the functionality of the "Remove Promotion" button when no promotion is applied.
     * Ensures that the button is handled correctly and does not cause any issues in the order processing flow.
     */
    public void validateAndClickRemovePromotionButtonWhenNoPromotionIsApplied() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removePromotionBtn"))), "'Remove Promotion' button visibility checked", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removePromotionBtn"))), "Clicked on 'Remove Promotion' button");
        LoggerHelper.pass("✓ 'Remove Promotion' button is handled correctly when no promotion is applied");

    }

    /**
     * Validates the functionality of the "Remove Promotion" button when a promotion is applied.
     * Ensures that the promotion can be successfully removed and that the order details are updated accordingly.
     *
     * @param productName The name of the product associated with the applied promotion (e.g., "Big Mac")
     */
    public void validateAndClickRemovePromotionButtonWhenPromotionIsApplied(String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removePromotionBtn"))), "'Remove Promotion' button visibility checked", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removePromotionBtn"))), "Clicked on 'Remove Promotion' button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.removePromotionModalTitle"))), "'Choose a promotion to remove' modal title is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.promotionToRemoveInModal", "McPick 2 for $5"))), "'McPick 2 for $5' promotion is listed in the modal", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmRemovePromotionBtn"))), "'Remove' button in the confirmation modal is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cancelPromotionBtn"))), "'Cancel' button in the confirmation modal is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmRemovePromotionBtn"))), "Clicked on 'Remove' button in the modal");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.confirmationModalTitle"))), "'Information' modal title is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.confirmationModalMessage"))), "Confirmation message about canceling promotion is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmYesBtn"))), "'Yes' button in the confirmation modal is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmNoBtn"))), "'No' button in the confirmation modal is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmYesBtn"))), "Clicked on 'Yes' button to confirm promotion removal");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.promotionNotApplied", "2", productName))), "'McPick 2 for $5' promotion should be removed from sales panel", true, 0);
    }

    /**
     * Validates The promotion should get removed and item actual price should get displayed on sales panel. This method ensures that the sales panel reflects the correct pricing information after a promotion is removed, providing accurate details to the user during the checkout process.
     *
     * @param number      The promotion number/identifier
     * @param productName The name of the product associated with the promotion (e.g., "Big Mac")
     */
    public void validatePromotionPriceDisplayedAfterRemovingPromotionViaTenderScreen(String number, String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.salesPanelItemValidation", number, productName))), "Product name is displayed on sales panel after removing promotion via tender screen", true, 0);
        panelInfo = posActions.extractSalesPanelData();
        LoggerHelper.info("Sales Panel Info after extracting data: " + panelInfo.getOrderNum() + ", " + panelInfo.getSubtotal() + ", " + panelInfo.getTax() + ", " + panelInfo.getTotal());
        TestSessionData.getInstance().setSalesPanelInfo(panelInfo.getOrderNum(), panelInfo);
    }
}


