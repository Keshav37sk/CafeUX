package sesame_legacy_library.CustomizationAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * Legacy wrapper providing high-level keywords for customization flows on the
 */
public class CustomizationKeywordsLegacy {
    private static final Logger LOGGER = Logger.getLogger(CustomizationKeywordsLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected CustomizationActionBaseLegacy customizationAction;

    public CustomizationKeywordsLegacy(Properties prop, String market) {
        LOGGER.info("Initializing CustomizationKeywordsLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
        this.customizationAction = CustomizationActionFactoryLegacy.getInstance(prop, market);
    }


    /**
     * Select customization options from floating screen (delegates to the action).
     * Existing customization (Add/No/Light/Only/Sub tabs)
     */
    public void selectCustomization(String customizationType, String... customizationOptions) {
        LoggerHelper.info("Selecting customization (floating) - Type: " + customizationType + ", Options: " + String.join(",", customizationOptions));
        customizationAction.selectCustomizationFromFloatingScreen(customizationType, customizationOptions);
        LoggerHelper.pass("Customization selection from floating screen completed");
    }

    /**
     *  Applies a single action to one ingredient on the grill floating screen.
     *  Grill Floating Screen keywords
     *  PLUS, MINUS, ONLY
     *  customization.selectIngredientAction("Pickles", "MINUS");
     *  customization.selectIngredientAction("Big Mac Sauce", "ONLY");
     */
    public void selectGrillItem(String ingredientName, String action) {
        LoggerHelper.info("Ingredient action: [" + ingredientName + "] → [" + action + "]");
        customizationAction.selectIngredientActionOnGrillScreen(ingredientName, action);
        LoggerHelper.pass("✓ [" + action + "] applied to ingredient: " + ingredientName);
    }

    /**
     * Clicks the <b>Grill tab at the bottom of the floating screen to reveal
     * grill-instruction items (Plain, Ketchup, …) with ONLY / UP / DOWN actions.
     */
    public void clickGrillTab() {
        LoggerHelper.info("Clicking Grill tab on floating screen");
        customizationAction.clickGrillTabOnFloatingScreen();
        LoggerHelper.pass("✓ Grill tab opened");
    }

    /**
     * Clicks the <b>Plain tab at the bottom of the floating screen.
     */
    public void clickPlainTab() {
        LoggerHelper.info("Clicking Plain tab on floating screen");
        customizationAction.clickPlainTabOnFloatingScreen();
        LoggerHelper.pass("✓ Plain tab opened");
    }

    /**
     * After the Grill tab is open, selects a grill-instruction item with an action.
     *   customization.clickGrillTab();
     *   customization.selectGrillInstruction("Plain",   "ONLY");
     *   customization.selectGrillInstruction("Ketchup", "UP");
     */
    public void selectGrillInstruction(String grillInstruction, String action) {
        LoggerHelper.info("Grill instruction action: [" + grillInstruction + "] → [" + action + "]");
        customizationAction.selectGrillInstructionAction(grillInstruction, action);
        LoggerHelper.pass("✓ [" + action + "] applied to grill instruction: " + grillInstruction);
    }

    /**
     * Clicks <b>Done to confirm all selections and close the grill floating screen.
     */
    public void clickDoneOnGrillScreen() {
        LoggerHelper.info("Clicking Done on grill floating screen");
        customizationAction.clickDoneOnGrillScreen();
        LoggerHelper.pass("✓ Grill floating screen closed (Done)");
    }

    /**
     * Clicks Cancel to discard changes and close the grill floating screen.
     */
    public void clickCancelOnGrillScreen() {
        LoggerHelper.info("Clicking Cancel on grill floating screen");
        customizationAction.clickCancelOnGrillScreen();
        LoggerHelper.pass("✓ Grill floating screen dismissed (Cancel)");
    }

    /**
     * Clicks Clear to reset all ingredient selections on the grill floating screen.
     */
    public void clickClearOnGrillScreen() {
        LoggerHelper.info("Clicking Clear on grill floating screen");
        customizationAction.clickClearOnGrillScreen();
        LoggerHelper.pass("✓ Grill selections cleared");
    }

    /**
     * Full convenience keyword for the most common customization flow:
     * apply ingredient changes + optionally set grill instructions + click Done.
     *   Map&lt;String, String&gt; ingredients = new LinkedHashMap&lt;&gt;();
     *   ingredients.put("Pickles",        "MINUS");
     *   ingredients.put("Big Mac Sauce",  "ONLY");
     *   grillInstructions.put("Plain", "ONLY");
     *   customization.customizeOnGrillScreen(ingredients, grillInstructions);
     *
     * @param ingredientActions       ingredient name → PLUS / MINUS / ONLY
     * @param grillInstructionActions grill item name → ONLY / UP / DOWN
     *                                (pass {@code null} or empty map to skip the Grill tab)
     */
    public void customizeOnGrillScreen(
            java.util.Map<String, String> ingredientActions,
            java.util.Map<String, String> grillInstructionActions) {
        LoggerHelper.info("Full grill floating screen customization");
        customizationAction.customizeOnGrillFloatingScreen(ingredientActions, grillInstructionActions);
        LoggerHelper.pass("✓ Grill floating screen customization completed");
    }

    /**
     * Shortcut: clicks the Grill tab, selects each provided grill item with ONLY,
     * then clicks Done.
     *   customization.selectGrillItems("Plain", "Ketchup");
     */
    public void selectGrillItems(String... grillItems) {
        LoggerHelper.info("Selecting grill items: " + String.join(", ", grillItems));
        customizationAction.selectGrillItemsFromFloatingScreen(grillItems);
        LoggerHelper.pass("✓ Grill item selection completed");
    }

    /**
     * Validates that the expected ingredients are displayed in the grill panel
     *   customization.validateGrillIngredients("Beef", "Pickles", "Lettuce", "Onion", "Big Mac Sauce", "Cheese");
     */
    public void validateGrillIngredients(String... expectedIngredients) {
        LoggerHelper.info("Validating grill panel ingredients: " + String.join(", ", expectedIngredients));
        customizationAction.validateGrillPanelIngredients(expectedIngredients);
        LoggerHelper.pass("✓ Grill panel ingredient validation completed");
    }

}
