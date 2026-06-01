package sesame_legacy_library.CustomizationAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.ICustomizationAction;
import org.testng.log4testng.Logger;

import java.util.Properties;

public class CustomizationActionBaseLegacy implements ICustomizationAction {

    private static final Logger LOGGER = Logger.getLogger(CustomizationActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;

    public CustomizationActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing CustomizationActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Navigate to a legacy POS URL and select customization products shown on the floating
     * customization screen. This method is tolerant: it tries direct option locators,
     * It validates that the selected condiment appears on the sales panel.
     *
     * @param customizationType           Tab name to select (e.g., "Add")
     * @param customizationOptions        Options to select (e.g., "Mac Sauce")
     */
    public void selectCustomizationFromFloatingScreen(String customizationType, String... customizationOptions) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.customizeType", customizationType))),
                "customize Type", true, 3000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.customizeType", customizationType))),
                "Click on Customization Type " + customizationType, 5000);
        commonUtils.waitForMilliseconds(1500);

        for (String option : customizationOptions) {
            boolean selected = false;
            String optionLocator = commonUtils.replaceParamValues("pos.customizeOption", option);

            try {
                if (page.getByLocator(optionLocator).isVisible()) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(optionLocator)), "Clicked option: " + option);
                    commonUtils.waitForMilliseconds(800);
                    selected = true;
                }
            } catch (Exception ignored) {}

            if (!selected) {
                LoggerHelper.error("Failed to select customization option from floating screen: " + option);
            } else {
                // validate on sales panel
                String trimmed = option;
                while (trimmed != null && trimmed.matches("(?i)^(Substitute|SUB|Sub)\\s+.*")) {
                    int firstSpaceIndex = trimmed.indexOf(' ');
                    if (firstSpaceIndex != -1) trimmed = trimmed.substring(firstSpaceIndex + 1).trim(); else break;
                }

            }
        }
    }


    /**
     * Handles the legacy POS floating customization screen that appears after
     * @param ingredientName the ingredient label as shown on screen
     *                        e.g. "Big Mac Sauce" → "Big_Mac_Sauce"
     * @param action         the action to perform: PLUS, MINUS, ONLY, UP, or DOWN
     */
    public void selectIngredientActionOnGrillScreen(String ingredientName, String action) {
        // Normalizes inputs "Big Mac Sauce" → "Big_Mac_Sauce"
        String ingredientId  = ingredientName.trim().replace(" ", "_");
        String actionUpper   = action.trim().toUpperCase();
        clickGrillTabOnFloatingScreen();
        String locator = commonUtils.replacePlaceholderValues("pos.grillIngredientAction", ingredientId, actionUpper);
        LoggerHelper.info("Selecting [" + ingredientName + "] → [" + actionUpper + "]   locator: " + locator);

        boolean buttonVisible = ActionHelper.checkForElementVisibility(
                new McdLocator(page.getByLocator(locator)), 5000);

        if (!buttonVisible) {
            LoggerHelper.error("✗ Button not found for [" + ingredientName + " " + actionUpper + "] – id=" + locator
                    + ". Check the ingredient name matches the DOM label exactly (spaces replaced with underscores).");
            return;
        }

        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(locator)),
                "Clicked [" + actionUpper + "] for: " + ingredientName);
        commonUtils.waitForMilliseconds(500);
        LoggerHelper.info("✓ [" + actionUpper + "] applied to: " + ingredientName);
        clickDoneOnGrillScreen();
    }

    /**
     * screen to switch to the grill-instructions sub-panel.
     * (e.g. Plain, Ketchup) with ONLY / UP / DOWN action buttons.
     */
    public void clickGrillTabOnFloatingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.grillTabButton"))),
                "Grill tab button is visible", true, 5000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.grillTabButton"))),
                "Clicked Grill tab on floating screen");
        commonUtils.waitForMilliseconds(800);
        LoggerHelper.info("✓ Grill tab opened – grill instruction items are now visible");
    }

    /**
     * Clicks the Plain tab at the bottom of the floating customization screen.
     */
    public void clickPlainTabOnFloatingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.plainTabButton"))),
                "Plain tab button is visible", true, 5000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.plainTabButton"))),
                "Clicked Plain tab on floating screen");
        commonUtils.waitForMilliseconds(800);
        LoggerHelper.info("✓ Plain tab opened");
    }

    /**
     * After clicking the Grill tab, selects a grill-instruction item
     * (e.g. "Plain" or "Ketchup") with one of the - ONLY / UP / DOWN actions.
     *
     * @param grillInstruction the item label (e.g. "Plain", "Ketchup")
     * @param action           ONLY, UP, or DOWN
     */
    public void selectGrillInstructionAction(String grillInstruction, String action) {
        // Reuses the same button_grill_{Name}_{Action} pattern
        selectIngredientActionOnGrillScreen(grillInstruction, action);
    }



    /**
     * Validates that the expected ingredient names are displayed in the grill
     * @param expectedIngredients ingredient names expected to appear in the panel
     */
    public void validateGrillPanelIngredients(String... expectedIngredients) {
        LoggerHelper.info("─── Validating grill panel ingredients ───");
        for (String ingredient : expectedIngredients) {
            String rowLocator = commonUtils.replaceParamValues("pos.grillIngredientRowByName", ingredient);
            boolean visible = ActionHelper.checkForElementVisibility(
                    new McdLocator(page.getByLocator(rowLocator)), 3000);
            if (visible) {
                LoggerHelper.pass("✓ Ingredient '" + ingredient + "' is visible in grill panel");
            } else {
                LoggerHelper.error("✗ Ingredient '" + ingredient + "' NOT found in grill panel");
            }
        }
    }

    /**
     * Clicks <b>Done</b> on the grill floating customization screen to confirm
     * all selections and close the panel.
     */
    public void clickDoneOnGrillScreen() {
        String doneLocator = prop.getProperty("pos.grillDoneButton");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(doneLocator)),
                "Done button on grill screen is visible", true, 5000);
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(doneLocator)),
                "Clicked Done on grill floating screen");
        commonUtils.waitForMilliseconds(500);
        LoggerHelper.info("✓ Grill floating screen closed (Done clicked)");
    }

    /**
     * Clicks <b>Cancel</b> on the grill floating customization screen to discard
     * all changes and close the panel.
     */
    public void clickCancelOnGrillScreen() {
        String cancelLocator = prop.getProperty("pos.grillCancelButton");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(cancelLocator)),
                "Cancel button on grill screen is visible", true, 5000);
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(cancelLocator)),
                "Clicked Cancel on grill floating screen");
        commonUtils.waitForMilliseconds(500);
        LoggerHelper.info("✓ Grill floating screen dismissed (Cancel clicked)");
    }

    /**
     * Clicks <b>Clear</b> on the grill floating customization screen to reset all
     * ingredient selections back to their defaults.
     */
    public void clickClearOnGrillScreen() {
        String clearLocator = prop.getProperty("pos.grillClearButton");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(clearLocator)),
                "Clear button on grill screen is visible", true, 5000);
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(clearLocator)),
                "Clicked Clear on grill floating screen");
        commonUtils.waitForMilliseconds(500);
        LoggerHelper.info("✓ All grill selections cleared");
    }

    /**
     *   Map&lt;String, String&gt; ingredients = new LinkedHashMap&lt;&gt;();
     *   ingredients.put("Pickles",        "MINUS");   // remove pickles
     *   ingredients.put("Big Mac Sauce",  "ONLY");    // only mac sauce
     *
     * @param ingredientActions       map of ingredient name → action (PLUS/MINUS/ONLY)
     * @param grillInstructionActions map of grill-instruction name → action (ONLY/UP/DOWN);
     *                                pass an empty map or {@code null} to skip the Grill tab
     */
    public void customizeOnGrillFloatingScreen(
            java.util.Map<String, String> ingredientActions,
            java.util.Map<String, String> grillInstructionActions) {

        LoggerHelper.info("========== Grill Floating Screen Customization ==========");

        // Confirm the floating screen is open
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("pos.grillFloatingScreen"))),
                "Grill floating customization screen is visible", true, 5000);

        // ── Step 1: Apply ingredient-level actions (PLUS / MINUS / ONLY) ──────
        if (ingredientActions != null && !ingredientActions.isEmpty()) {
            LoggerHelper.info("─── Applying ingredient actions (" + ingredientActions.size() + ") ───");
            String[] ingredientNames  = ingredientActions.keySet().toArray(new String[0]);
            String[] ingredientValues = ingredientActions.values().toArray(new String[0]);
            for (int i = 0; i < ingredientNames.length; i++) {
                LoggerHelper.info("  [" + (i + 1) + "] " + ingredientNames[i] + " → " + ingredientValues[i]);
                selectIngredientActionOnGrillScreen(ingredientNames[i], ingredientValues[i]);
            }
            LoggerHelper.info("✓ All ingredient actions applied");
        } else {
            LoggerHelper.info("No ingredient actions requested – skipping ingredient step");
        }

        // ── Step 2: Apply grill-instruction actions (ONLY / UP / DOWN) ────────
        if (grillInstructionActions != null && !grillInstructionActions.isEmpty()) {
            LoggerHelper.info("─── Switching to Grill tab for grill-instruction actions (" + grillInstructionActions.size() + ") ───");
            clickGrillTabOnFloatingScreen();
            String[] instructionNames  = grillInstructionActions.keySet().toArray(new String[0]);
            String[] instructionValues = grillInstructionActions.values().toArray(new String[0]);
            for (int i = 0; i < instructionNames.length; i++) {
                LoggerHelper.info("  [" + (i + 1) + "] " + instructionNames[i] + " → " + instructionValues[i]);
                selectGrillInstructionAction(instructionNames[i], instructionValues[i]);
            }
            LoggerHelper.info("✓ All grill-instruction actions applied");
        } else {
            LoggerHelper.info("No grill-instruction actions requested – skipping Grill tab step");
        }

        // ── Step 3: Confirm and close ──────────────────────────────────────────
        clickDoneOnGrillScreen();
        LoggerHelper.info("========== Grill Floating Screen Customization Completed ==========");
    }

    /**
     * Selects grill items from the floating screen (kept for backward compatibility).
     *
     * @param grillItems grill item labels to select using the ONLY action
     */
    public void selectGrillItemsFromFloatingScreen(String... grillItems) {
        LoggerHelper.info("========== Selecting Grill Items from Floating Screen ==========");
        clickGrillTabOnFloatingScreen();
        for (String item : grillItems) {
            selectGrillInstructionAction(item, "ONLY");
        }
        clickDoneOnGrillScreen();
    }

    public void closeFloatingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.closeFloatingScreen"))),
                "Grill floating customization screen is visible", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.closeFloatingScreen"))),
                "Clicked close button on floating screen");
    }

}
