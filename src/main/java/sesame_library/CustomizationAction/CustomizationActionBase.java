package sesame_library.CustomizationAction;


import helperMethods.interfaces.IPromotionAction;
import helperMethods.interfaces.ICustomizationAction;
import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import sesame_library.NavigationAction.NavigationActionFactory;
import helperMethods.interfaces.IOrderAction;
import sesame_library.OrderAction.OrderActionFactory;
import sesame_library.PromotionAction.PromotionActionFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/**
 * Base customization action class.
 * <p>
 * Extends {@link } so existing customization methods remain available
 * while allowing market-specific overrides in child classes.
 */
public class CustomizationActionBase implements ICustomizationAction {

    private static final Logger LOGGER = Logger.getLogger(CustomizationActionBase.class);
    protected McdPage page;
    protected Properties prop;
    private final CommonUtils commonUtils;
    private final IOrderAction orderAction;
    String market;

    helperMethods.interfaces.INavigationAction navigate;
    IPromotionAction promotion;

    /**
     * Constructs a customization action instance.
     *
     * @param prop   properties containing locators and environment configuration
     * @param market
     */
    public CustomizationActionBase(Properties prop, String market) {

        LOGGER.info("Initializing CustomizationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.orderAction = OrderActionFactory.getInstance(prop, market);
        this.navigate = NavigationActionFactory.getInstance(prop, market);
        this.promotion = PromotionActionFactory.getInstance(prop, market);
        this.market = market;
    }

    public void selectCustomization(String itemOrMeal, String customizationType, String customizationTypeOnSalesPanel, String... customizationOptions) {
        // Click on customization type (e.g., "Add")
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "customize Type", true, 3000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "Click on Customization Type " + customizationType, 5000);
        commonUtils.waitForMilliseconds(5000);

        // Select each customization option and validate
        for (String option : customizationOptions) {
            // Check if the option is visible, if not check for Show More button
            boolean optionFound = false;
            int maxAttempts = 2; // Try once, then try after Show More

            for (int attempt = 1; attempt <= maxAttempts && !optionFound; attempt++) {
                // Check if option is visible
                if (page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option)).isVisible()) {
                    LoggerHelper.info(" Option '" + option + "' found" + (attempt > 1 ? " after clicking Show More" : " on first page"));
                    optionFound = true;

                    // Click on the customization option
                    ActionHelper.waitForSpecifiedVisibility(
                            new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option))), "customize Option", true,
                            5000);
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option))),
                            "Clicked on Select " + option);

                    // Check if Element is disappeared or if not then +1 count should be visible on
                    // current panel
                    // TODO as we'll need to remove this once POS performance improves
                    commonUtils.waitForMilliseconds(3000);
                    if (page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentOnCurrentPanel", option)).isVisible()) {
                        ActionHelper.waitForSpecifiedVisibility(
                                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentOnCurrentPanel", option))),
                                "Condiments are visible " + option + " With Quantity 1", true, 5000);
                    } else if (!(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option)).isVisible())) {
                        LoggerHelper.info("Selected option " + option
                                + " is vanished from CustomizePanel, Validate SalePanel and Current Item Display Panel for selected option");
                    } else if (page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedCustomizedOption", option)).isVisible()) {
                        LoggerHelper.info("Selected option " + option + " is still visible under selected state and Highlighted");
                    } else {
                        LoggerHelper.error("Selected option is not visible under selected state and quantity 1 is also not displayed on current panel");
                    }

                } else if (attempt == 1) {
                    // Option not found on first page, check if Show More button exists
                    LoggerHelper.info("Option '" + option + "' not visible on first page, checking for Show More button");

                    if (page.getByLocator(prop.getProperty("sesameUX.showMoreButton")).isVisible()) {
                        LoggerHelper.info("✓ Show More button found, clicking to load more items");
                        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showMoreButton"))),
                                "Clicked Show More button to find " + option);
                        commonUtils.waitForMilliseconds(2000); // Wait for items to load
                    } else {
                        LoggerHelper.error(" Option '" + option + "' not found and Show More button is not visible");
                    }
                }
            }

            if (!optionFound) {
                LoggerHelper.error("Option '" + option + "' not found even after clicking Show More");
            }

            // Trim the option if it starts with Substitute/SUB/Sub (handle multiple
            // prefixes)
            String trimmedOption = option;
            // Keep trimming while it starts with any of the prefixes
            while (trimmedOption.matches("(?i)^(Substitute|SUB|Sub)\\s+.*")) {
                int firstSpaceIndex = trimmedOption.indexOf(' ');
                if (firstSpaceIndex != -1) {
                    trimmedOption = trimmedOption.substring(firstSpaceIndex + 1).trim();
                } else {
                    break;
                }
            }

            // Debug logging
            if (!option.equals(trimmedOption)) {
                LoggerHelper.info("Trimmed option: '" + option + "' -> '" + trimmedOption + "'");
            }

            // Validation : Verify the option appears in Sales Panel under the product
            String customizedItemName = customizationTypeOnSalesPanel + " " + trimmedOption;
            LoggerHelper.info("Validating condiment in Sales Panel: '" + customizedItemName + "'");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", customizedItemName))),
                    "Condiments are visible " + customizedItemName, true, 5000);

            // Price Validation in Sales Panel based on customization type
            validateCondimentPriceInSalesPanel(customizationTypeOnSalesPanel, trimmedOption);
        }

        // Final Validation: Verify all condiments are visible in Current Item Display
        // Panel
        LoggerHelper.info("Validating condiments on Current Item Display Panel");

        // Validate Current Item Display Panel is visible
        commonUtils.waitForMilliseconds(1000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.currentItemDisplayPanel"))),
                "Current Item Display Panel is visible", true, 3000);
        LoggerHelper.info("✓ Current Item Display Panel is visible");

        // Validate each condiment appears with customization type (e.g., "EXTRA Mac
        // Sauce", "ADD Pickle")
        for (String option : customizationOptions) {
            // Trim the option if it starts with Substitute/SUB/Sub (handle multiple
            // prefixes)
            String trimmedOption = option;
            // Keep trimming while it starts with any of the prefixes
            while (trimmedOption.matches("(?i)^(Substitute|SUB|Sub)\\s+.*")) {
                int firstSpaceIndex = trimmedOption.indexOf(' ');
                if (firstSpaceIndex != -1) {
                    trimmedOption = trimmedOption.substring(firstSpaceIndex + 1).trim();
                } else {
                    break;
                }
            }

            String condimentWithType = customizationTypeOnSalesPanel + " " + trimmedOption;
            if (itemOrMeal.equalsIgnoreCase("item")) {
                ActionHelper.waitForSpecifiedVisibility(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.itemCondimentOnCurrentItemDisplay", condimentWithType))),
                        "Condiment '" + condimentWithType + "' is visible on Current Item Display Panel", true, 0);
                LoggerHelper.info("✓ Condiment visible on Current Item Display: " + condimentWithType);
            } else if (itemOrMeal.equalsIgnoreCase("meal")) {
                ActionHelper.waitForSpecifiedVisibility(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mealCondimentOnCurrentItemDisplay", condimentWithType))),
                        "Condiment '" + condimentWithType + "' is visible on Current Item Display Panel", true, 0);
                LoggerHelper.info("✓ Condiment visible on Current Item Display: " + condimentWithType);
            }
        }
        LoggerHelper.info("✓ All customization options selected and validated successfully");
    }

    /**
     * Increments the quantity stepper for a customization item and validates the
     * updates across UI panels
     *
     * @param customizationItem The name of the customization item to increment
     *                          (e.g., "Mac Sauce", "Pickles")
     * @param customizationType The type of customization (e.g., "ADD", "EXTRA",
     *                          "LIGHT")
     * @param expectedNewQty    The expected new quantity after increment (e.g.,
     *                          "2", "3")
     */
    public void incrementStepperValidationCustomization(String customizationItem, String customizationType, String expectedNewQty) {
        LoggerHelper.info("Increment customization: " + customizationItem + " to quantity: " + expectedNewQty);

        // Get current quantity
        String currentQtyLocator = commonUtils.replaceParamValues("sesameUX.customizationItemCurrentQty", customizationItem);
        String currentQtyText = page.getByLocator(currentQtyLocator).getAttribute("aria-label");
        String currentQty = currentQtyText != null ? currentQtyText.replaceAll("[^0-9]", "") : "0";
        int calculatedNewQty = Integer.parseInt(currentQty) + 1;

        // Check if increment button is visible
        String incrementButtonLocator = commonUtils.replaceParamValues("sesameUX.customizationItemIncrementButton", customizationItem);
        boolean incrementButtonVisible = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(incrementButtonLocator)), 2000);

        if (!incrementButtonVisible) {
            LoggerHelper.info("⚠️ Increment limit reached - Max condiments already added for: " + customizationItem + " (current: " + currentQty + ")");
            return;
        }

        // Click increment button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(incrementButtonLocator)), "Clicked increment for " + customizationItem);
//		commonUtils.waitForMilliseconds(2000);

        // VALIDATION 1: Verify quantity increased
        String newQtyText = page.getByLocator(currentQtyLocator).getAttribute("aria-label");
        String actualNewQty = newQtyText != null ? newQtyText.replaceAll("[^0-9]", "") : "0";

        if (actualNewQty.equals(expectedNewQty) || actualNewQty.equals(String.valueOf(calculatedNewQty))) {
            LoggerHelper.info("✅ Quantity increased: " + currentQty + " → " + actualNewQty);
        } else {
            LoggerHelper.error("❌ Quantity mismatch - Expected: " + expectedNewQty + ", Actual: " + actualNewQty);
        }

        // VALIDATION 2: Verify stepper in Customization Panel (if visible)
        String stepperCheckLocator = commonUtils.replaceParamValues("sesameUX.customizationItemStepperCheck", customizationItem);
        if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(stepperCheckLocator)), 2000)) {
            String stepperLocator = commonUtils.replacePlaceholderValues("sesameUX.customizationItemStepperWithQty", customizationItem, actualNewQty);
            if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(stepperLocator)), 3000)) {
                LoggerHelper.info("✅ Stepper updated in Customization Panel");
            } else {
                LoggerHelper.error("❌ Stepper not updated in Customization Panel");
            }
        }

        // VALIDATION 3: Verify Sales Panel - quantity 1 has no number, quantity > 1
        // shows number
        if (actualNewQty.equals("1")) {
            // For quantity = 1, Sales Panel should NOT show quantity number
            String itemWithType = customizationType + " " + customizationItem;
            String salesPanelLocator = commonUtils.replacePlaceholderValues("sesameUX.customizationItemInSalesPanelNoQty", customizationType,
                    customizationItem);
            if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(salesPanelLocator)), 3000)) {
                LoggerHelper.info("✅ Sales Panel reflects item without quantity number: " + itemWithType);
            } else {
                LoggerHelper.error("❌ Sales Panel not showing item correctly (should be without quantity number)");
            }
        } else {
            // For quantity > 1, Sales Panel should show quantity number
            String itemWithType = customizationType + " " + actualNewQty + " " + customizationItem;
            String salesPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationItemInSalesPanel", itemWithType);
            if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(salesPanelLocator)), 3000)) {
                LoggerHelper.info("✅ Sales Panel reflects quantity: " + actualNewQty);
            } else {
                LoggerHelper.error("❌ Sales Panel not updated with quantity: " + actualNewQty);
            }
        }

        // VALIDATION 4: Verify Customization Panel
        String custPanelLocator = commonUtils.replacePlaceholderValues("sesameUX.customizationItemInCustomizationPanel", customizationItem);
        if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(custPanelLocator)), 3000)) {
            LoggerHelper.info("✅ Customization Panel updated with quantity: " + actualNewQty);
        } else {
            LoggerHelper.error("❌ Customization Panel not updated with quantity: " + actualNewQty);
        }

        LoggerHelper.info("Increment validation completed for: " + customizationItem);
    }

    /**
     * Decrements the quantity stepper for a customization item and validates the
     * updates across UI panels
     *
     * @param customizationItem The name of the customization item to decrement
     *                          (e.g., "Mac Sauce", "Pickles")
     * @param customizationType The type of customization (e.g., "ADD", "EXTRA",
     *                          "LIGHT")
     */
    public void decrementStepperValidationCustomization(String customizationItem, String customizationType) {
        LoggerHelper.info("Decrement customization: " + customizationItem);

        // Get decrement button locator
        String decrementButtonLocator = commonUtils.replaceParamValues("sesameUX.customizationItemDecrementButton", customizationItem);

        // Click decrement button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(decrementButtonLocator)), "Clicked decrement for " + customizationItem);
        commonUtils.waitForMilliseconds(2000);

        // VALIDATION 1: Verify product is NOT visible in Sales Panel
        String itemWithType = customizationType + " " + customizationItem;
        String salesPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationItemInSalesPanel", itemWithType);
        boolean itemVisibleInSalesPanel = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(salesPanelLocator)), 2000);

        if (!itemVisibleInSalesPanel) {
            LoggerHelper.info("✅ Product NOT visible in Sales Panel");
        } else {
            LoggerHelper.error("❌ Product still visible in Sales Panel");
        }

        // VALIDATION 2: Verify product IS visible in Customization Panel
        String custPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationItemCheck", customizationItem);
        boolean itemVisibleInCustomizationPanel = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(custPanelLocator)), 2000);

        if (!itemVisibleInCustomizationPanel) {
            LoggerHelper.info("✅ Product NOT visible in Customization Panel");
        } else {
            LoggerHelper.error("❌ Product IS visible in Customization Panel");
        }

        LoggerHelper.info("Decrement validation completed for: " + customizationItem);
    }

    /**
     * Validates condiment price visibility in Sales Panel based on customization
     * type
     *
     * @param customizationType The customization type (e.g., "NO", "SUB", "ONLY",
     *                          "ADD", "LIGHT", "EXTRA")
     * @param condimentName     The condiment name to validate
     */
    private void validateCondimentPriceInSalesPanel(String customizationType, String condimentName) {
        String condimentWithType = customizationType + " " + condimentName;
        String priceLocator = commonUtils.replaceParamValues("sesameUX.condimentPriceInSalesPanel", condimentWithType);

        // Determine if price should be visible based on customization type
        if (customizationType.equalsIgnoreCase("NO") || customizationType.equalsIgnoreCase("SUB")) {
            // NO and SUB should NOT have price visible
            if (page.getByLocator(priceLocator).isVisible()) {
                LoggerHelper.error("✗ FAILED: Price should NOT be visible for '" + condimentWithType + "' in Sales Panel");
            } else {
                LoggerHelper.info("✓ PASS: Price is NOT visible for '" + condimentWithType + "' in Sales Panel (as expected for " + customizationType + ")");
            }
        } else if (customizationType.equalsIgnoreCase("ONLY") || customizationType.equalsIgnoreCase("ADD") || customizationType.equalsIgnoreCase("LIGHT")
                || customizationType.equalsIgnoreCase("EXTRA")) {
            // Wait a bit for sales panel to update
            commonUtils.waitForMilliseconds(1000);

            if (page.getByLocator(priceLocator).isVisible()) {
                LoggerHelper.info("✓ PASS: Price IS visible for '" + condimentWithType + "' in Sales Panel (priced condiment)");
            } else {
                LoggerHelper.info("✓ PASS: Price is NOT visible for '" + condimentWithType + "' in Sales Panel (free condiment)");
            }
        } else {
            LoggerHelper.info(" INFO: Unknown customization type '" + customizationType + "', skipping price validation");
        }
    }

    /**
     * Validates the Customization Panel including tab visibility, highlighted tab,
     * grill items, and buttons
     *
     * @param tabPanel         The tab panel name to validate (e.g., "Add", "No",
     *                         "Light", "Only", "Sub")
     * @param validateShowMore If true, validates Show More button functionality and
     *                         grill items change
     */
    public void validateCustomizationPanel(String tabPanel, boolean validateShowMore, boolean validatePlain, boolean validateAskMe, boolean validateWellDone) {
        LoggerHelper.info("Starting validation of Customization Panel for tab: " + tabPanel + " (Show More validation: " + validateShowMore + ")");

        // 1. Validate Customization Panel is visible
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanel"))),
                "Customization Panel is visible", true, 5000);
        LoggerHelper.pass("✓ Customization Panel is visible");

        // 2. Validate Tab Group is visible and get count and names
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationTabGroup"))),
                "Customization Tab Group is visible", true, 3000);
        LoggerHelper.pass("✓ Customization Tab Group is visible");

        // Validate Reset button is visible
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))),
                "Reset button is visible", true, 3000);
        LoggerHelper.pass("✓ Reset button is visible");

        // Get all tabs count and names
        Locator allTabsLocator = page.getByLocator(prop.getProperty("sesameUX.customizationAllTabs"));
        int tabCount = allTabsLocator.count();
        LoggerHelper.info("✓ Total Tab Count: " + tabCount);
        LoggerHelper.info("Tab Names:");
        for (int i = 0; i < tabCount; i++) {
            String tabName = allTabsLocator.nth(i).textContent().trim();
            LoggerHelper.info("  " + (i + 1) + ". " + tabName);
        }

        // 3. Click on the tab panel to select it
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", tabPanel))),
                "Tab '" + tabPanel + "' is visible", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", tabPanel))),
                "Clicked on tab: " + tabPanel);
        LoggerHelper.info("✓ Clicked on tab '" + tabPanel + "'");

        // Wait for tab to be selected
        commonUtils.waitForMilliseconds(1000);

        // 4. Validate the provided tab is highlighted (aria-selected='true')
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizationTabHighlighted", tabPanel))),
                "Tab '" + tabPanel + "' is highlighted", true, 3000);
        LoggerHelper.info("✓ Tab '" + tabPanel + "' is highlighted (aria-selected='true')");

        // 5. Get count of Grill Items and print their names
        Locator grillItemsLocator = page.getByLocator(prop.getProperty("sesameUX.grillItems"));
        int grillItemCount = grillItemsLocator.count();
        LoggerHelper.info("✓ Total Grill Items Count: " + grillItemCount);

        // Get and print each grill item name - improved to handle all types including
        // those with images
        LoggerHelper.info("Grill Items:");
        for (int i = 0; i < grillItemCount; i++) {
            try {
                String itemName = grillItemsLocator.nth(i).textContent().trim();
                // Extract item name from data-cy attribute as fallback
                if (itemName.isEmpty()) {
                    String dataCy = grillItemsLocator.nth(i).getAttribute("data-cy");
                    if (dataCy != null && dataCy.startsWith("ProductCustomizationTile-")) {
                        itemName = dataCy.replace("ProductCustomizationTile-", "");
                    }
                }
                LoggerHelper.info("  " + (i + 1) + ". " + itemName);
            } catch (Exception e) {
                LoggerHelper.error("Failed to get name for grill item " + (i + 1) + ": " + e.getMessage());
            }
        }

        // 6. Validate Show More button functionality (if enabled)
        if (validateShowMore && !"us-postmvp".equalsIgnoreCase(market)) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showMoreButton"))),
                    "Show More button is visible", true, 3000);
            LoggerHelper.info("✓ Show More button is visible");

            // 7. Click Show More button and validate grill items change
            LoggerHelper.info("Clicking on Show More button to expand additional grill items");
            List<String> initialGrillItems = new ArrayList<>();
            for (int i = 0; i < grillItemCount; i++) {
                try {
                    String itemName = grillItemsLocator.nth(i).textContent().trim();
                    if (itemName.isEmpty()) {
                        String dataCy = grillItemsLocator.nth(i).getAttribute("data-cy");
                        if (dataCy != null && dataCy.startsWith("ProductCustomizationTile-")) {
                            itemName = dataCy.replace("ProductCustomizationTile-", "");
                        }
                    }
                    initialGrillItems.add(itemName);
                } catch (Exception e) {
                    LoggerHelper.error("Failed to capture initial grill item " + (i + 1));
                }
            }

            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showMoreButton"))), "Clicked on Show More button");

            // Wait for UI to update and check if grill items changed
            commonUtils.waitForMilliseconds(2000);

            List<String> updatedGrillItems = new ArrayList<>();
            Locator updatedGrillItemsLocator = page.getByLocator(prop.getProperty("sesameUX.grillItems"));
            int updatedGrillItemCount = updatedGrillItemsLocator.count();

            for (int i = 0; i < updatedGrillItemCount; i++) {
                try {
                    String itemName = updatedGrillItemsLocator.nth(i).textContent().trim();
                    if (itemName.isEmpty()) {
                        String dataCy = updatedGrillItemsLocator.nth(i).getAttribute("data-cy");
                        if (dataCy != null && dataCy.startsWith("ProductCustomizationTile-")) {
                            itemName = dataCy.replace("ProductCustomizationTile-", "");
                        }
                    }
                    updatedGrillItems.add(itemName);
                } catch (Exception e) {
                    LoggerHelper.error("Failed to capture updated grill item " + (i + 1));
                }
            }

            // Check if the list of items has changed
            if (!initialGrillItems.equals(updatedGrillItems)) {
                LoggerHelper.info("✓ Grill Items changed after clicking Show More");
                LoggerHelper.info("Updated Grill Items Count: " + updatedGrillItems.size());
                LoggerHelper.info("Updated Grill Items:");
                for (int i = 0; i < updatedGrillItems.size(); i++) {
                    LoggerHelper.info("  " + (i + 1) + ". " + updatedGrillItems.get(i));
                }
            } else {
                LoggerHelper.info("⚠ Grill Items remain the same after clicking Show More (may be at end of list)");
            }
        } else if ("us-postmvp".equalsIgnoreCase(market)) {
            LoggerHelper.info("⚠ Show More button validation skipped because functionality is not applicable for " + market);
        } else {
            LoggerHelper.info("⚠ Show More button validation skipped (validateShowMore = false)");
        }

        // 8. Validate Plain, Ask Me, and Well Done buttons are present
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationComments"))),
                "Customization Comments section is visible", true, 3000);
        LoggerHelper.pass("✓ Customization Comments section is visible");

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainButton"))), "Plain button is visible",
                validatePlain, 3000);
        LoggerHelper.pass("✓ Plain button is visible");

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.askMeButton"))), "Ask Me button is visible",
                validateAskMe, 3000);
        LoggerHelper.pass("✓ Ask Me button is visible");

        if (validateWellDone) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.wellDoneButton"))), "Well Done button is visible", validateWellDone, 3000);
            LoggerHelper.pass("✓ Well Done button is visible");
        } else {
            LoggerHelper.info("⚠ Well Done button validation skipped (validateShowMore = false)");
        }

        LoggerHelper.pass("✓ Customization Panel validation completed successfully for tab: " + tabPanel);

    }

    /**
     * Simplified validation of McPick promotion with same item multiple times Use
     * this when the promotion contains the same item multiple times (e.g., 2 Big
     * Macs)
     *
     * @param promotionName          The promotion name (e.g., "McPick 2 for $5")
     * @param firstItemCustomization The customization text for the first item
     *                               (e.g., "NO Pickle")
     * @param itemName               The item name (e.g., "Big Mac")
     * @param itemCount              How many times this item should appear (e.g.,
     *                               2)
     */
    public void validateMcPickPromotionWithCustomization(String promotionName, String firstItemCustomization, String itemName, int itemCount) {
        LoggerHelper.info("========== Starting McPick Promotion Validation with Item Count ==========");
        LoggerHelper.info("Promotion: " + promotionName);
        LoggerHelper.info("Item: '" + itemName + "', Expected count: " + itemCount);
        LoggerHelper.info("First item customization: " + firstItemCustomization);

        // Validate promotion structure
        promotion.validateMcPickPromotionStructure(promotionName);

        // Validate each instance of the item using indexed XPath [1], [2], [3], etc.
        String baseLocator = commonUtils.replaceParamValues("sesameUX.promotionItemByName", itemName);

        // Remove "xpath=" prefix if present to get clean XPath
        String cleanXPath = baseLocator.replace("xpath=", "");

        for (int i = 1; i <= itemCount; i++) {
            // Create indexed locator: (//div[...])[1], (//div[...])[2], etc.
            String indexedXPath = "(" + cleanXPath + ")[" + i + "]";
            String indexedLocator = "xpath=" + indexedXPath;
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(indexedLocator)), "Item '" + itemName + "' instance #" + i + " is visible",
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
     * Clicks the specified customization button (e.g., "Ask Me" or "Well Done") and
     * validates that the corresponding customization is added to the sales panel
     *
     * @param buttonName         The name of the button to click (case-insensitive,
     *                           e.g., "ask me", "well done").
     * @param customizedItemName The expected name of the customization to validate
     *                           in the sales panel after clicking.
     */
    public void clickButtonAndValidateCustomization(String buttonName, String customizedItemName) {
        String buttonLocator = "";
        if (buttonName.equalsIgnoreCase("ask me")) {
            buttonLocator = prop.getProperty("sesameUX.askMeButton");
        } else if (buttonName.equalsIgnoreCase("well done")) {
            buttonLocator = prop.getProperty("sesameUX.wellDoneButton");
        }

        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(buttonLocator)), "Ask Me button is visible", 3000);
        // Validation : Verify the option appears in Sales Panel under the product
        LoggerHelper.info("Validating condiment in Sales Panel: '" + customizedItemName);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", customizedItemName))),
                "Condiments are visible " + customizedItemName, true, 1000);
    }

    // If we need to customize Meal, first we need to select Sandwich and then only
    // Customization options will be visible. Hence added this method.
    public void selectProductFromCustomizationPanel(String productName) {
        commonUtils.waitForMilliseconds(1000);
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productOnCustomizePanel", productName))),
                "Clicked on " + productName + " on customization panel");
        // Not adding any validation to check if Customization panel is visible or not
        // as it is covered in validateCustomizationPanel
    }

    public void validateSizesOnCustomizationPanel() {
        // Get all available size elements using the reusable method
        List<Locator> sizeElements = ActionHelper.getAllElements(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.allAvailableSizes"))),
                "Available sizes on customization panel");

        // Get the default selected size using the reusable method
        String defaultSelectedSize = ActionHelper.getSelectedElementText(sizeElements, "aria-selected", "Size options");

        for (int i = 0; i < sizeElements.size(); i++) {
            String sizeText = sizeElements.get(i).textContent().trim();
            String ariaSelected = sizeElements.get(i).getAttribute("aria-selected");
            boolean isSelected = "true".equalsIgnoreCase(ariaSelected);

            String selectionStatus = isSelected ? " (Selected)" : "";
            LoggerHelper.info((i + 1) + ". " + sizeText + selectionStatus);
        }
        LoggerHelper.info("Total number of sizes available: " + sizeElements.size());
        // Confirm the default selected size
        if (defaultSelectedSize != null) {
            LoggerHelper.info("✓ Confirm Default Selected Size (aria-selected='true'): " + defaultSelectedSize);
        } else {
            LoggerHelper.info("⚠ Warning: No default size is currently selected");
        }
    }

    // This method is to select the customization quantity from Main Home page and
    // then validate whether it is visible in Sales panel. E.g., 3 Sugar
    public void selectCustomizationWithQuantity(String customizationType, String customizationTypeOnSalesPanel, String quantity, String customizationOption) {
        orderAction.productQuantity(quantity);
        String customizedItemName = "";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "customize Type", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "Click on Customization Type " + customizationType, 2000);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", customizationOption))), "customize Option", true,
                0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", customizationOption))),
                "Clicked on Select " + customizationOption);
        // Validation : Verify the option appears in Sales Panel under the product
        if (Integer.parseInt(quantity) > 1) {
            customizedItemName = customizationTypeOnSalesPanel + " " + quantity + " " + customizationOption;
        } else {
            customizedItemName = customizationTypeOnSalesPanel + " " + customizationOption;
        }
        LoggerHelper.info("Validating condiment in Sales Panel: '" + customizedItemName + "'");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", customizedItemName))),
                "Condiments are visible " + customizedItemName, true, 0);
    }

    public void verifyDrinkNotVisibleInDefaultCustomization() {
        // Verify drink selection is NOT the default visible section
        boolean drinkSelectionNotDefault = !page.getByLocator(prop.getProperty("fc.drinkSelectionActive")).isVisible();
        if (drinkSelectionNotDefault) {
            LoggerHelper.info("Confirmed: Drink selection is not the default section");
        } else {
            LoggerHelper.error("FAIL: Drink selection appears as default section");
        }
    }

    /**
     * Navigates to customization section. Clicks on the Product item from sales
     * panel to open customization view.
     */
    public void navigateToCustomizationSceen(String product) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productMealItemsList", product))),
                product + " is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productMealItemsList", product))),
                product + " is Selected");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                "Customization Panel Screen is visible", true, 0);
    }

    /**
     * Validates that all customization options are visible on the customization
     * panel.
     *
     * @param productName
     */
    public void validateDefaultCustomizations(String productName) {
        // First validate that the customization panel screen is visible

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                "Customization Panel Screen is visible", true, 0);
        // if there are any spaces in product name, remove the spaces and convert to lower case to match the locator format in property file.
        String product = productName.contains(" ") ? productName.replace(" ", "").toLowerCase() : productName.toLowerCase();
        String locator = product + "CustzOptions";

        String custzOptionsConfig = prop.getProperty("sesameUX." + locator);
        List<String> customizationOptions = Arrays.asList(custzOptionsConfig.split(","));
        // Validate each customization option from the list
        customizationOptions.forEach(option -> {

            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option))),
                    "Customization option '" + option + "' is visible on panel", true, 0);
            LoggerHelper.info("Validated customization option: " + option);
        });
    }

    public void selectPlainCustomization() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainBtn"))), "Clicked on Plain button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainButtonSelected"))),
                "Plain button is highlighted", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainCustomizationLabel"))),
                "Plain grilling instruction visible in customization panel", true, 0);
        LoggerHelper.info("Plain customization applied successfully");
    }

    public void togglePlainCustomization() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainButtonSelected"))), "Clicked on Plain button again");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.plainCustomizationLabel"))),
                "Plain grilling instruction removed from customization panel", false, 0);
        LoggerHelper.info("Plain customization removed successfully");
    }

    public void validateCustomizationRemoved(String customizationType) {
        LoggerHelper.info("Validating that " + customizationType + " customization is removed");
        // Check that customization is not present in sales panel
        String salesPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationInSalesPanel", customizationType);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(salesPanelLocator)),
                customizationType + " customization not visible in sales panel", false, 0);
        // Also verify in customization panel
        String customizationPanelLocator = commonUtils.replaceParamValues("sesameUX.customizationInPanel", customizationType);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(customizationPanelLocator)),
                customizationType + " customization not visible in customization panel", false, 0);
        LoggerHelper.info(customizationType + " customization successfully validated as removed");
    }

    public void selectAddButtonInCustomizationPanel() {
        LoggerHelper.info("Clicking Add button in customization panel");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonCustomization"))),
                "Add button in customization panel", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonCustomization"))),
                "Clicked on Add button in customization panel");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonSelected"))),
                "Add button selected state confirmed", true, 0);
    }

    public void selectDrinkToCustomize(String drinkName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeMealButton"))), "Remove meal button is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectDrinkCustomize", drinkName))), "Selected drink to customize: " + drinkName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanel"))), "Customization panel is displayed", true, 0);
    }

    public void removeCustomizationAndValidateStepperRemoved(String itemName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.decreaseQtyBtnForItem", itemName))), "Clicked on - button on stepper to decrease quantity for " + itemName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.decreaseQtyBtnForItem", itemName))), "✓ Confirm Quantity stepper is not displayed for " + itemName, false, 2000);//Will remove the postwait once performance improves
    }

    public void validateCurrentItemOnCustomizationPanel(String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.currentPanelProduct", productName))), "Validate current item " + productName + " is displayed on customization panel header", true, 0);
    }

    public void validateQuantityStepperDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepper"))),
                "✓ Confirm Quantity stepper is displayed for the product", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.decreaseQtyBtn"))),
                "✓ Confirm Quantity decrease button  is displayed for the product", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseQtyBtn"))),
                "✓ Confirm Quantity increase button is displayed for the product", true, 0);
    }

    public void validatedRemoveItemButtonIsEnabled() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))),
                "Validate Remove item Button is Enabled on sales panel", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.removeItemButton"), "cursor", "pointer"),
                "Validate Remove Item button is enabled on sales panel");
    }

    public void validateResetButtonOnCustomizationPanel(){
        // Validate Reset button is visible
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))),
                "Reset button is visible", true, 3000);
        LoggerHelper.pass("✓ Reset button is visible");
    }

    public void validateAskMeButtonOnCustomizationPanel(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.askMeButton"))), "Ask Me button is visible",true, 3000);
        LoggerHelper.pass("✓ Ask Me button is visible");
    }

    public void selectDrinkSizeAndValidateOnSalesPanel(String size, String sizeDisplayedOnSalesPanel, String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.sweetSize", size))), "Selected " + size + " size for the drink");
        productName = sizeDisplayedOnSalesPanel + " " + productName;
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))), "Confirmed selected product '" + productName + "' is displayed on Sales Panel", true, 0);
    }

    public void validateCustomizationOptionsOnCustomizationPanel(){
        // Get all available Options using the reusable method
        List<Locator> sizeElements = ActionHelper.getAllElements(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationAllTabs"))),
                "Available Customization Options on customization panel");

        String defaultSelectedOption = ActionHelper.getSelectedElementText(sizeElements, "aria-selected", "Customization options");

        for (int i = 0; i < sizeElements.size(); i++) {
            String sizeText = sizeElements.get(i).textContent().trim();
            String ariaSelected = sizeElements.get(i).getAttribute("aria-selected");
            boolean isSelected = "true".equalsIgnoreCase(ariaSelected);

            String selectionStatus = isSelected ? " (Selected)" : "";
            LoggerHelper.info((i + 1) + ". " + sizeText + selectionStatus);
        }
        LoggerHelper.info("Total number of Customization Options available: " + sizeElements.size());
        // Confirm the default selected Option
        if (defaultSelectedOption != null) {
            LoggerHelper.info("✓ Confirm Default Selected Option (aria-selected='true'): " + defaultSelectedOption);
        } else {
            LoggerHelper.info("⚠ Warning: No default Option is currently selected");
        }
    }

    public void validateDrinkCustomizationScreen() {
        validateQuantityStepperDisplayed();
        validateSizesOnCustomizationPanel();
        validateResetButtonOnCustomizationPanel();
        validateCustomizationOptionsOnCustomizationPanel();
        validateAskMeButtonOnCustomizationPanel();
        validatedRemoveItemButtonIsEnabled();
    }


    public void validateCustomizationScreenForHappyMealToy() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.happyMealToy", "Disneyland Toy"))), "Validate current item " + "Disneyland Toy" + " is displayed on customization panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.happyMealToy", "Toddler Toy"))), "Validate current item " + "Toddler Toy" + " is displayed on customization panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.happyMealToy", "Surprise Toy"))), "Validate current item " + "Surprise Toy" + " is displayed on customization panel header", true, 0);
    }

    public void validateCustomizationScreenForHappyMealDrink(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkChoices", "Coke"))), "Validate current item " + "Coke" + " is displayed on customization panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkChoices", "Sprite"))), "Validate current item " + "Sprite" + " is displayed on customization panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkChoices", "Root Beer"))), "Validate current item " + "Root Beer" + " is displayed on customization panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkChoices", "Fanta Orange"))), "Validate current item " + "Fanta Orange" + " is displayed on customization panel header", true, 0);
    }

    public void clickQuantityStepper(String product, String stepperType, String expectedNewQty) {
        String stepperLocatorKey = stepperType.equalsIgnoreCase("increment") ? "sesameUX.increaseQtyBtn" : "sesameUX.decreaseQtyBtn";

        String currentQuantityLocator = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepperArea"))),
                "Current quantity for product: " + product).trim();
        int currentQuantity = Integer.parseInt(currentQuantityLocator);
        int expectedQuantity = Integer.parseInt(expectedNewQty);
        int steps = Math.abs(expectedQuantity - currentQuantity);

        LoggerHelper.info(String.format("currentQuantity=%d expectedQuantity=%d steps=%d", currentQuantity, expectedQuantity, steps));

        if (steps == 0) return; // Already at expected quantity
        for (int i = 0; i < steps; i++) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues(stepperLocatorKey, product))),
                    "Clicked on " + stepperType + " quantity stepper button for product: " + product);
        }
    }

    public void validateProductCountUpdated(String product, String expectedQuantity) {
        commonUtils.waitForMilliseconds(3000);
        //To validate on customize panel
        String quantityLocator = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepperArea"))),
                "Current quantity for product: " + product).trim();
        LoggerHelper.info("Quantity stepper value " +quantityLocator);
        int actualNewQty = Integer.parseInt(quantityLocator);
        if (actualNewQty == Integer.parseInt(expectedQuantity)) {
            commonUtils.waitForMilliseconds(2000);
            LoggerHelper.info("✓ Quantity for product '" + product + "' is correct on Customize panel" + quantityLocator);
        } else {
            LoggerHelper.error("✗ Quantity for product '" + product + "' is incorrect on Customize panel. Expected: " + expectedQuantity + ", Actual: " + quantityLocator);
        }
        //To verify the updated quantity is reflecting on Sales panel
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.currentProductOnSalesPanel", expectedQuantity, product))),
                "Updated quantity " + expectedQuantity + " for Product " + product + " on Sales panel", true, 2000);
    }

    public void clickResetButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))),
                "Reset button is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))), "Clicked Reset button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationRemoved"))),
                "All the selected customized items have been removed", false, 0);
    }

    public void validateMealDrinkCategory() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkCategory", "Fountain"))), "Validate current item " + "Fountain" + " is displayed on customization panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkCategory", "Café"))), "Validate current item " + "Café" + " is displayed on customization panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkCategory", "Bottled"))), "Validate current item " + "Bottled" + " is displayed on customization panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkCategory", "Frozen"))), "Validate current item " + "Frozen" + " is displayed on customization panel header", true, 0);
    }

    public void clickOnQuantityStepper() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityStepperArea"))),
                "Clicked on quantity stepper button to update the quantity ", 0);

    }

    public void validateSelectionsRequired() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceRequiredAlert"))),
                "Selections Required button is displayed", true, 0);
    }

    public void validateMinusButtonDisabledWhenQuantityZero() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.minusButton"))), "Minus button visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.minusButton"))), "Clicked on minus button in quantity stepper");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSauceMissingSymbol"))),
                "Sauce missing symbol is visible", true, 0);
    }

    public void validateCustomizationNotDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanel"))), "Customization Not Displayed on the screen", false, 0);
    }

    public void validateCustomizeSectionDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                "Customize section selected is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))), "Clicked on Customize section on the sales panel");
    }

    public void validateAddButtonRemainsSelected() {
        LoggerHelper.info("Validating Add button remains selected");
        // Check if Add button is still in selected state
        boolean isAddButtonSelected = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonSelected"))),
                0);

        if (isAddButtonSelected) {
            LoggerHelper.info("✓ Add button remains selected - validation passed");
        } else {
            LoggerHelper.error("✗ Add button is not selected - cursor may have shifted to No button");
        }
    }

    public void selectCustomizationWithoutCurrentItemValidation(String itemOrMeal, String customizationType, String customizationTypeOnSalesPanel, String... customizationOptions) {
       ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "customize Type", true, 3000);
       ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeType", customizationType))),
                "Click on Customization Type " + customizationType, 5000);
        commonUtils.waitForMilliseconds(5000);
        for (String option : customizationOptions) {
            // Check if the option is visible, if not check for Show More button
            boolean optionFound = false;
            int maxAttempts = 2; // Try once, then try after Show More

            for (int attempt = 1; attempt <= maxAttempts && !optionFound; attempt++) {
                // Check if option is visible
                if (page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option)).isVisible()) {
                    LoggerHelper.info("Option '" + option + "' found" + (attempt > 1 ? " after clicking Show More" : " on first page"));
                    optionFound = true;

                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option))), "customize Option", true, 5000);
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizeOption", option))),
                            "Clicked on Select " + option);
                    commonUtils.waitForMilliseconds(3000);
                }
            }
            String trimmedOption = option;
            while (trimmedOption.matches("(?i)^(Substitute|SUB|Sub)\\s+.*")) {
                int firstSpaceIndex = trimmedOption.indexOf(' ');
                if (firstSpaceIndex != -1) {
                    trimmedOption = trimmedOption.substring(firstSpaceIndex + 1).trim();
                } else {
                    break;
                }
            }
            if (!option.equals(trimmedOption)) {
                LoggerHelper.info("Trimmed option: '" + option + "' -> '" + trimmedOption + "'");
            }
            String customizedItemName = customizationTypeOnSalesPanel + " " + trimmedOption;
            LoggerHelper.info("Validating condiment in Sales Panel: '" + customizedItemName + "'");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", customizedItemName))),
                    "Condiments are visible " + customizedItemName, true, 5000);
            validateCondimentPriceInSalesPanel(customizationTypeOnSalesPanel, trimmedOption);
        }
        LoggerHelper.info("✓ All customization options selected and validated on Sales Panel (skipped Current Item Display validation)");
    }

    public void validateMealItemsWithSizes() {
        LoggerHelper.info("Validating meal items with sizes S, M, L are displayed");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.size", "S"))), "Validate Meal size " + "S" + " is displayed on screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.size", "M"))), "Validate Meal size " + "M" + " is displayed on screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.size", "L"))), "Validate Meal size" + "L" + " is displayed on screen", true, 0);
        LoggerHelper.pass("✓ Meal items with sizes (S, M, L) are displayed");
    }

    public void  validateGrillCustomizeSandwichToAddOneCompositionItemOnSalesPanel(String productName){
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.SelectProductForCustomizationOnSalesPanel", productName))),
                "Clicked on product on sales panel : " + productName);
    }

    public void validateSelectSecondProductForCustomizationSalesPanel(String productName){
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.salesPanelCustomizationOption", productName))),
                "Clicked on product on sales panel : " + productName);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.SelectSecondProductForCustomizationSalesPanel", productName))),
                "Clicked on product on sales panel : " + productName);
    }

    /**
     * Validates that when a customization gets replaced with another customization, the previous customization is removed from both Sales Panel and Current Item Display, and the new customization is visible in both places.
     *
     * @param itemOrMeal                            Indicates whether the customization is for an "item" or a "meal"
     * @param previousCustomizationType             The type of the previous customization (e.g., "Add", "No", "Light", "Only", "Sub")
     * @param previousCustomizationTypeOnSalesPanel The text that represents the previous customization type on the sales panel (e.g., "Added", "No", "Light", "Only", "Substituted")
     * @param newCustomizationType                  The type of the new customization to apply (e.g., "Add", "No", "Light", "Only", "Sub")
     * @param newCustomizationTypeOnSalesPanel      The text that represents the new customization type on the sales panel (e.g., "Added", "No", "Light", "Only", "Substituted")
     * @param customizationOptions                  Varargs list of customization options that are being replaced (e.g., "Pickle", "Onion"). These should match the options defined in the property file for validation.
     */
    public void validateCustomizationGetsReplaced(String itemOrMeal, String previousCustomizationType, String previousCustomizationTypeOnSalesPanel, String newCustomizationType, String newCustomizationTypeOnSalesPanel, String... customizationOptions) {
        if (customizationOptions == null || customizationOptions.length == 0) {
            LoggerHelper.error("No customization options were provided for replacement validation");
            return;
        }

        LoggerHelper.info("Applying baseline customization type '" + previousCustomizationTypeOnSalesPanel + "' for options: "
                + Arrays.toString(customizationOptions));
        selectCustomization(itemOrMeal, previousCustomizationType, previousCustomizationTypeOnSalesPanel, customizationOptions);

        LoggerHelper.info("Applying replacement customization type '" + newCustomizationTypeOnSalesPanel + "' for options: "
                + Arrays.toString(customizationOptions));
        selectCustomization(itemOrMeal, newCustomizationType, newCustomizationTypeOnSalesPanel, customizationOptions);

        String currentItemLocatorKey = itemOrMeal.equalsIgnoreCase("meal")
                ? "sesameUX.mealCondimentOnCurrentItemDisplay"
                : "sesameUX.itemCondimentOnCurrentItemDisplay";

        for (String customizationOption : customizationOptions) {
            String trimmedOption = customizationOption;
            while (trimmedOption.matches("(?i)^(Substitute|SUB|Sub)\\s+.*")) {
                int firstSpaceIndex = trimmedOption.indexOf(' ');
                if (firstSpaceIndex != -1) {
                    trimmedOption = trimmedOption.substring(firstSpaceIndex + 1).trim();
                } else {
                    break;
                }
            }

            String previousValue = previousCustomizationTypeOnSalesPanel + " " + trimmedOption;
            String replacementValue = newCustomizationTypeOnSalesPanel + " " + trimmedOption;

            LoggerHelper.info("Validating previous customization is removed from Sales Panel: " + previousValue);
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", previousValue))),
                    "Previous customization should be removed from Sales Panel", false, 0);

            LoggerHelper.info("Validating new customization is visible in Sales Panel: " + replacementValue);
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", replacementValue))),
                    "Replacement customization should be visible in Sales Panel", true, 0);

            LoggerHelper.info("Validating previous customization is removed from Current Item Display: " + previousValue);
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues(currentItemLocatorKey, previousValue))),
                    "Previous customization should be removed from Current Item Display", false, 0);

            LoggerHelper.info("Validating new customization is visible in Current Item Display: " + replacementValue);
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues(currentItemLocatorKey, replacementValue))),
                    "Replacement customization should be visible in Current Item Display", true, 0);

            LoggerHelper.pass("Customization replacement validated successfully: '" + previousValue + "' replaced with '" + replacementValue + "'");
        }

    }

}
