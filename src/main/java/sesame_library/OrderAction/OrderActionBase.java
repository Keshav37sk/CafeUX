package sesame_library.OrderAction;


import helperMethods.interfaces.IPromotionAction;
import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.INavigationAction;
import helperMethods.interfaces.IOrderAction;
import org.testng.log4testng.Logger;
import sesame_library.NavigationAction.NavigationActionFactory;
import sesame_library.PromotionAction.PromotionActionFactory;
//import sesame_library.SubProductType;

import java.util.*;

import static org.testng.Assert.assertEquals;

/**
 * Base class for Order Action operations.
 * Handles product selection and order-related actions independently.
 */
public class OrderActionBase implements IOrderAction {
    private static final Logger LOGGER = Logger.getLogger(OrderActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected String productPriceBeforeSelectingChoice;
    private final String market;
    INavigationAction navigate;
    IPromotionAction promotion;

    // Track selected products by category to avoid duplicates in random selection
    private Map<String, Set<String>> selectedProductsByCategory = new HashMap<>();

    /**
     * Constructs a new OrderActionBase instance.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public OrderActionBase(Properties prop, String market) {
        LOGGER.info("Initializing OrderActionBase");
        this.prop = prop;
        this.market = market;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.navigate = NavigationActionFactory.getInstance(prop, market);
        this.promotion = PromotionActionFactory.getInstance(prop, market);
    }

    /**
     * Lazily resolves NavigationAction to avoid constructor recursion with NavigationActionBase.
     */
    protected INavigationAction getNavigationAction() {
        if (navigate == null) {
            navigate = NavigationActionFactory.getInstance(prop, market);
        }
        return navigate;
    }

    /**
     * Selects a product by name.
     * Handles sub-product selections automatically if required.
     *
     * @param productName The name of the product to select
     */
    public void selectProduct(String productName) {
        String buttonId = "(//h2[text()='" + productName + "'])[1]";
        LoggerHelper.info("Looking for button with ID: " + buttonId);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(buttonId)),
                "Confirm button for product '" + productName + "' is present", true, 2000);
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(buttonId)),
                "Selected menu item: " + productName, 3000);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Confirmed selected product '" + productName + "' is displayed on Sales Panel", true, 3000);
        // If there are sub-product choices, select the first available option
        selectSubProductORChoices();
    }

    /**
     * Selects a product by name without handling sub-product or choice selections.
     * This method is used when we want to select a product but not proceed with sub-product choices.
     *
     * @param productName The name of the product to select
     */
    public void selectProductWithoutSubProductORChoices(String productName) {
        // TODO keeping inline Locator for Backup
        // String buttonId = " //div[@id='menu-options']//div[@id='button_" +
        // productName.replace(" ", "_").replace("'", "_").replace("/", "_") + "']";
        String buttonId = "(//h2[text()='" + productName + "'])[1]";
        LoggerHelper.info("Looking for button with ID: " + buttonId);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(buttonId)), "Confirm button for product '" + productName + "' is present",
                true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(buttonId)), "Selected menu item: " + productName, 0);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Confirmed selected product '" + productName + "' is displayed on Sales Panel", true, 0);
    }

    /**
     * Selects a product by name with optional parameters for dayPart, quantity, and size.
     *
     * @param productName  The name of the product to select
     * @param menuCategory The category where the product is located
     * @param dayPart      Day part to select (optional, can be null)
     * @param quantity     Quantity to select (optional, can be null)
     * @param size         Size to select (optional, can be null)
     */
    public void selectProduct(String productName, String menuCategory, String dayPart, String quantity, String size) {
        LoggerHelper.info("Attempting to select menu item: " + productName + " from category: " + menuCategory);
        // Select the category
        selectCategory(menuCategory);
        // Select daypart if provided
        if (dayPart != null && !dayPart.isEmpty()) {
            selectDaypart(dayPart);
        }
        // Select quantity if provided
        if (quantity != null && !quantity.isEmpty()) {
            productQuantity(quantity);
        }
        // Select size if provided
        if (size != null && !size.isEmpty()) {
            selectSize(size);
        }
        // Finally select the product by name
        selectProduct(productName);
    }

    /**
     * Selects a product with menu category only.
     */
    public void selectProduct(String productName, String menuCategory) {
        selectProduct(productName, menuCategory, null, null, null);
    }

    /**
     * Selects a product with menu category and dayPart.
     */
    public void selectProduct(String productName, String menuCategory, String dayPart) {
        selectProduct(productName, menuCategory, dayPart, null, null);
    }

    /**
     * Selects a product with menu category, dayPart, and quantity.
     */
    public void selectProduct(String productName, String menuCategory, String dayPart, String quantity) {
        selectProduct(productName, menuCategory, dayPart, quantity, null);
    }

    /**
     * Selects the category.
     */
    public void selectCategory(String category) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                "Confirm " + category + " button is present", true, 3000);
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                "Click on " + category + " Button");
    }

    /**
     * Selects the daypart.
     */
    public void selectDaypart(String daypart) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.lunch", daypart))),
                "Confirm " + daypart + " button is present", true, 1000);
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.lunch", daypart))),
                "Click on " + daypart + " Button");
    }

    /**
     * Sets the product quantity.
     */
    public void productQuantity(String number) {
        boolean clearinput = ActionHelper.checkForElementVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearInput"))), 1000);
        if (clearinput) {
            ActionHelper.waitAndClick(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.clearInput"))),
                    "Clicked on Clear Input button to clear the quantity input");
        } else {
            LoggerHelper.info("Product Quantity Input is already clear");
        }
        for (int i = 0; i < number.length(); i++) {
            char digit = number.charAt(i);
            ActionHelper.waitAndClick(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productQty", String.valueOf(digit)))),
                    "On the Quantity Shortcut menu selected quantity '" + String.valueOf(digit) + "'");
        }
    }

    /**
     * Selects the size for a product.
     */
    public void selectSize(String size) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.size", size))),
                "Confirm " + size + " Size button is present", true, 2000);
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.size", size))),
                "Click on " + size + " Size Button");
    }

    /**
     * Handles sub-product or choice selections automatically.
     * This method processes sauce, drink, toy, cookie, and flavor selections.
     */
    public void selectSubProductORChoices() {
        productPriceBeforeSelectingChoice = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.priceOnSalesPanel"))),
                "Price of the product");

        // Get the product quantity from sales panel
        String productQuantityStr = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityOnSalesPanel"))),
                "Quantity of the product");
        LoggerHelper.info("Product quantity before selecting sub-product: " + productQuantityStr);

        // Parse quantity to integer (remove any non-digit characters)
        int productQuantity = 1; // Default to 1 if parsing fails
        try {
            String quantityNumber = productQuantityStr.replaceAll("\\D+", ""); // Remove all non-digits
            if (!quantityNumber.isEmpty()) {
                productQuantity = Integer.parseInt(quantityNumber);
            }
        } catch (NumberFormatException e) {
            LoggerHelper.info("Unable to parse quantity, defaulting to 1. Error: " + e.getMessage());
        }

        LoggerHelper.info("Product quantity parsed: " + productQuantity);

        // Loop through each quantity and process sub-product choices
        for (int quantityIndex = 0; quantityIndex < productQuantity; quantityIndex++) {
            LoggerHelper.info("Processing sub-product selection for item " + (quantityIndex + 1) + " of " + productQuantity);

            // Check if selectSubProductText is visible - if not, break the loop
            if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
                LoggerHelper.info("No more sub-product selections required. Exiting loop.");
                break;
            }

            processSubProductSelection();
        }
    }

    /**
     * Helper method to process sub-product or choice selection.
     * Handles sauce, drink, toy, cookie, and flavor selections.
     */
    private void processSubProductSelection() {
        // Early exit if no sub-product text is visible
        if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            return;
        }

        String subProductText = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                "Sub product text on sales panel");
        LoggerHelper.info("Sub product text on sales panel: " + subProductText);

        // Find the appropriate sub-product type using enum
        SubProductType type = SubProductType.fromText(subProductText);
        if (type == null) {
            LoggerHelper.info("No handler found for sub-product text: " + subProductText);
            return;
        }

        LoggerHelper.info("Executing handler for type: " + type.name());

        // Execute the appropriate handler based on enum type
        switch (type) {
            case SAUCE:
                handleSauceSelection(subProductText);
                break;
            case DRINK_TEMP:
                handleDrinkTempSelection();
                break;
            case DRINK:
                handleDrinkSelection();
                break;
            case TOY:
                handleToySelection();
                break;
            case COOKIE:
                handleCookieSelection();
                break;
            case FLAVOR:
                handleFlavorSelection();
                break;
        }
    }

    /**
     * Helper method to handle sauce selection with random selection logic.
     */
    private void handleSauceSelection(String subProductText) {
        // Extract quantity from text (e.g., "Select 2 sauces" -> 2)
        int subProductQuantity = 1;
        String quantityStr = subProductText.replaceAll("\\D+", "");
        if (!quantityStr.isEmpty()) {
            subProductQuantity = Integer.parseInt(quantityStr);
        }

        // Validate Smart reminder message is visible on the choice popup
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choicePopupMsg"))),
                "Choice suggestion popup is visible", true, 0);

        // Get all available sauce options
        Locator sauceOptions = page.getByLocator("xpath=//div[contains(@data-cy,'order-item-selection')]");
        int totalSauces = sauceOptions.count();
        LoggerHelper.info("Total available sauces: " + totalSauces);
        LoggerHelper.info("Number of sauces to select: " + subProductQuantity);

        // Create list of available indices for random selection
        List<Integer> availableIndices = new ArrayList<>();
        for (int i = 0; i < totalSauces; i++) {
            availableIndices.add(i);
        }

        Random random = new Random();
        int selectedCount = 0;
        for (int i = 0; i < subProductQuantity && !availableIndices.isEmpty(); i++) {
            // Pick and remove a random index
            int randomIndex = availableIndices.remove(random.nextInt(availableIndices.size()));
            String selectedSauce = "xpath=(//div[contains(@data-cy,'order-item-selection')])[" + (randomIndex + 1) + "]";
            LoggerHelper.info("SelectSauce:" + selectedSauce);
            selectedCount++;
            String sauceName = ActionHelper.getText(new McdLocator(page.getByLocator(selectedSauce)),
                    "Selected Sauce name");
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(selectedSauce)),
                    "Selected sauce " + (i + 1) + " : " + sauceName, 5000);
            commonUtils.waitForMilliseconds(5000);

            // Check for nested sub-product selections (drink/toy after sauce)
            if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
                String nestedSubProductText = ActionHelper.getText(
                        new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                        "Nested sub product text");
                LoggerHelper.info("Nested sub-product detected: " + nestedSubProductText);

                if (nestedSubProductText.toLowerCase().contains("drink")) {
                    handleDrinkSelection();
                }
                if (nestedSubProductText.toLowerCase().contains("toy")) {
                    handleToyWithDrinkSelection();
                }
            }
        }
        LoggerHelper.info("Total sauces selected: " + selectedCount + " out of " + subProductQuantity + " required");
    }

    /**
     * Helper method to handle drink selection.
     */
    public void handleDrinkSelection() {
        // Try to click on Drink label first, then fallback to default button
        if (new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productOnCustomizePanel", "Drink"))).isVisible()) {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productOnCustomizePanel", "Drink"))),
                    "Clicked on Select Missing Drink label", 5000);
        } else {
            if (page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton")).isVisible()) {
                ActionHelper.waitAndClickOptionsTimeout(
                        new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                        "Clicked on Select Missing Drink button", 2000);
            } else {
                LoggerHelper.info("No specific Drink selection button found, but default button is also not visible. Skipping drink selection.");
            }
        }
        String drinkName = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Selected Drink name");
        // Select default first choice
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Selected Drink is : " + drinkName, 5000);
    }

    /**
     * Helper method to handle drink temperature and flavor selection.
     */
    private void handleDrinkTempSelection() {
        String drinkTemp = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultTempType"))),
                "Selected Drink Temperature");
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultTempType"))),
                "Clicked on Default drink temperature" + drinkTemp, 1000);

        // Check if flavor selection is available
        if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))).isVisible()) {
            String drinkFlavour = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))),
                    "Selected Drink flavour");
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))),
                    "Clicked on default Flavor button" + drinkFlavour, 1000);
        }
    }

    /**
     * Helper method to handle toy selection.
     */
    private void handleToySelection() {
        if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            return;
        }
        handleToyWithDrinkSelection();
    }

    /**
     * Helper method to handle toy selection which includes drink selection.
     */
    public void handleToyWithDrinkSelection() {
        // Try to click on specific "Select Toy" button first, then fallback to default
        if (new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Select Toy"))).isVisible()) {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Select Toy"))),
                    "Clicked on Select Toy button", 5000);
        } else {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                    "Clicked on Select Toy button (default)", 5000);
        }

        // Select the toy
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Selected Toy", 5000);

        // Select the drink that comes with the toy
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))),
                "Clicked on Select Missing drink button", 5000);
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Selected Drink", 5000);
    }

    /**
     * Helper method to handle cookie selection.
     */
    private void handleCookieSelection() {
        if (!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            return;
        }

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.ChoiceText", "Select Cookie"))),
                "Product Choices for Selecting Cookies is Visible", true, 2000);

        // Validate error SVG is present before selection on salesPanel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVGSalesPanel"))),
                "Error SVG element for product choice is present on Sales panel", true, 3000);

        // Validate error SVG is present before selection on Customization Panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVG"))),
                "Error SVG element for product choice is present on Customization Panel", true, 3000);

        // Validate Smart reminder message is visible on the choice popup
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choicePopupMsg"))),
                "Choice suggestion popup is visible", true, 0);

        // Extract cookie selection count (e.g., "0 of 13")
        Map<String, Integer> cookieCountData = extractCookieSelectionCount();
        int selectedCount = cookieCountData.get("selectedCount");
        int totalCount = cookieCountData.get("totalCount");

        LoggerHelper.info("Cookie selection status: " + selectedCount + " of " + totalCount + " cookies selected");
        String cookieName = ActionHelper.getText(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Cookie name label");
        // Click on Select Cookie button to open cookie selection
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "Clicked on Select Default Cookie button: " + cookieName, 3000);

        // Select cookies until the required count is reached
        for (int i = selectedCount; i < totalCount - 1; i++) {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseQuantityButton"))),
                    "Selected Cookie " + (i + 1) + " of " + totalCount, 2000);
            LoggerHelper.info("✓ Cookie " + (i + 1) + " of " + totalCount + " selected");
            commonUtils.waitForMilliseconds(300);
        }

        LoggerHelper.info("✓ All " + totalCount + " cookies have been selected");

        // Validate success SVG icon is visible after all cookies are selected
        validateSuccessIconAfterCookieSelection();

        // Validate error icon is no longer visible after all cookies are selected
        validateErrorIconBasedOnCookieCount();
    }

    /**
     * Helper method to handle flavor selection.
     */
    private void handleFlavorSelection() {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                "Clicked on select sub-product text", 1000);
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFlavor"))),
                "Clicked on default Flavor button", 1000);

        // Performance issue observed while selecting flavor option
        commonUtils.waitForMilliseconds(5000);

        // Check for drink temp type selection after flavor
        if (new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))).isVisible()) {
            String subProductText = ActionHelper.getText(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                    "Sub product text on sales panel");
            if (subProductText.toLowerCase().contains("drink temp type")) {
                ActionHelper.waitAndClickOptionsTimeout(
                        new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultTempType"))),
                        "Clicked on Default drink temperature", 1000);
            }
        }
    }

    /**
     * Extracts cookie selection count from the UI (e.g., "2 of 13").
     *
     * @return Map with "selectedCount" and "totalCount" keys
     */
    public Map<String, Integer> extractCookieSelectionCount() {
        Map<String, Integer> countData = new HashMap<>();

        try {
            // Get the text containing "X of Y"
            String countText = ActionHelper.getText(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cookieSelectionCount"))),
                    "Cookie selection count text");

            LoggerHelper.info("Cookie selection count text: " + countText);

            // Extract numbers using regex pattern "X of Y"
            String[] parts = countText.split(" of ");
            if (parts.length == 2) {
                int selectedCount = Integer.parseInt(parts[0].trim());
                int totalCount = Integer.parseInt(parts[1].trim());

                countData.put("selectedCount", selectedCount);
                countData.put("totalCount", totalCount);

                LoggerHelper.info("Selected: " + selectedCount + ", Total: " + totalCount);
            } else {
                LoggerHelper.error("Unable to parse cookie count from: " + countText);
                countData.put("selectedCount", 0);
                countData.put("totalCount", 0);
            }
        } catch (Exception e) {
            LoggerHelper.error("Error extracting cookie selection count: " + e.getMessage());
            countData.put("selectedCount", 0);
            countData.put("totalCount", 0);
        }

        return countData;
    }

    /**
     * Validates if error SVG icon should be visible based on cookie selection count.
     */
    public void validateErrorIconBasedOnCookieCount() {
        Map<String, Integer> countData = extractCookieSelectionCount();
        int selected = countData.get("selectedCount");
        int total = countData.get("totalCount");

        // Error icon should be visible ONLY if not all cookies are selected
        boolean shouldShowError = selected < total;

        try {
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVG"))),
                    "Error SVG icon visibility based on cookie count", shouldShowError, 3000);

            if (shouldShowError) {
                LoggerHelper.info("✓ Error icon correctly displayed (selected: " + selected + " of " + total + ")");
            } else {
                LoggerHelper.info("✓ Error icon correctly hidden (all cookies selected: " + selected + " of " + total + ")");
            }
        } catch (Exception e) {
            LoggerHelper.error("Error validating SVG icon visibility: " + e.getMessage());
        }
    }

    /**
     * Validates if success SVG icon is visible after all cookies are selected.
     */
    public void validateSuccessIconAfterCookieSelection() {
        try {
            Map<String, Integer> countData = extractCookieSelectionCount();
            int selected = countData.get("selectedCount");
            int total = countData.get("totalCount");

            // Success icon should be visible when all cookies are selected
            boolean shouldShowSuccess = selected == total;

            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionSuccessSVG"))),
                    "Success SVG icon (data-variant='success') visibility after cookie selection", shouldShowSuccess, 3000);

            if (shouldShowSuccess) {
                LoggerHelper.info("✓ Success icon correctly displayed (all cookies selected: " + selected + " of " + total + ")");
            } else {
                LoggerHelper.info("✗ Success icon should not be displayed yet (selected: " + selected + " of " + total + ")");
            }
        } catch (Exception e) {
            LoggerHelper.error("Error validating Success SVG icon visibility: " + e.getMessage());
        }
    }

    /**
     * Selects a random product from the specified menu category with optional parameters.
     * This method provides full flexibility for selecting random products with dayPart, quantity, and size.
     *
     * @param menuCategory The menu category (e.g., "Meals", "Sandwiches", "Drinks")
     * @param dayPart      Day part to select (optional, can be null)
     * @param quantity     Quantity to select (optional, can be null)
     * @param size         Size to select (optional, can be null)
     * @return The name of the randomly selected product
     */
    public String selectRandomProduct(String menuCategory, String dayPart, String quantity, String size) {
        // Normalize category name for consistent handling
        String normalizedCategory = menuCategory.trim();

        // STEP 1: Click on the category first to make items visible
        selectCategory(menuCategory);

        // STEP 2: Select the daypart to filter items (if applicable and not null)
        if (dayPart != null && !dayPart.isEmpty()) {
            selectDaypart(dayPart);
        }
        if (quantity != null && !quantity.isEmpty()) {
            productQuantity(quantity);
        }
        if (size != null && !size.isEmpty()) {
            selectSize(size);
        }

        // STEP 3: Now extract available items from the DOM (items are now visible)
        LoggerHelper.info("Step 2: Extracting available items from DOM");
        String selectedProduct = "";

        // Map common variations to standard category names and get random item
        if (normalizedCategory.equalsIgnoreCase("Sandwiches") || normalizedCategory.equalsIgnoreCase("Sandwich")) {
            selectedProduct = getRandomProductFromCategory("Sandwiches");
        } else if (normalizedCategory.equalsIgnoreCase("Chicken")) {
            selectedProduct = getRandomProductFromCategory("Chicken");
        } else if (normalizedCategory.equalsIgnoreCase("Meals") || normalizedCategory.equalsIgnoreCase("Meal")) {
            selectedProduct = getRandomProductFromCategory("Meals");
        } else if (normalizedCategory.equalsIgnoreCase("HappyMeals") || normalizedCategory.equalsIgnoreCase("Happy Meals")) {
            selectedProduct = getRandomProductFromCategory("Happy-Meals");
        } else if (normalizedCategory.equalsIgnoreCase("Sides") || normalizedCategory.equalsIgnoreCase("Side")) {
            selectedProduct = getRandomProductFromCategory("Sides");
        } else if (normalizedCategory.equalsIgnoreCase("Drinks") || normalizedCategory.equalsIgnoreCase("Drink")
                || normalizedCategory.equalsIgnoreCase("Beverages")) {
            selectedProduct = getRandomProductFromCategory("Drinks");
        } else if (normalizedCategory.equalsIgnoreCase("McCafé") || normalizedCategory.equalsIgnoreCase("McCafe")
                || normalizedCategory.equalsIgnoreCase("Coffee")) {
            selectedProduct = getRandomProductFromCategory("McCafé");
        } else if (normalizedCategory.equalsIgnoreCase("Sweets") || normalizedCategory.equalsIgnoreCase("Sweet")
                || normalizedCategory.equalsIgnoreCase("Desserts")) {
            selectedProduct = getRandomProductFromCategory("Sweets");
        } else if (normalizedCategory.equalsIgnoreCase("Other") || normalizedCategory.equalsIgnoreCase("Others")) {
            selectedProduct = getRandomProductFromCategory("Other");
        } else {
            LoggerHelper.info("Unknown menu category: " + menuCategory + ". Defaulting to Sandwiches.");
            selectedProduct = getRandomProductFromCategory("Sandwiches");
        }

        LoggerHelper.info("Step 3: Randomly selected item: " + selectedProduct + " from category: " + menuCategory);

        // STEP 4: Select the product by clicking on it using XPath selector
        String buttonId = selectedProduct.replace(" ", "_").replace("'", "_");
        LoggerHelper.info("Step 4: Clicking on product button with ID containing: " + buttonId);

        // Use XPath with contains for flexible matching but [1] to get only first result
        String xpathSelector = "//div[@id='menu-group-header-" + menuCategory.toLowerCase().replace(" ", "-")
                + "']//div[contains(@id,'" + buttonId + "')][contains(@data-cy,'button_product')][1]";
        LoggerHelper.info("Using XPath selector (first match only): " + xpathSelector);

        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(xpathSelector)),
                "Selected random " + menuCategory + " item: " + selectedProduct, 10000);

        // STEP 5: Validate the selected product appears on the Sales Panel
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", selectedProduct))),
                "Confirmed selected product '" + selectedProduct + "' is displayed on Sales Panel", true, 5000);

        // STEP 6: If there are sub-product choices (e.g., sauce, drink, toy), select those as well
        selectSubProductORChoices();

        return selectedProduct;
    }

    /**
     * Overloaded method: Selects a random product with only menu category.
     *
     * @param menuCategory The menu category (e.g., "Meals", "Sandwiches")
     * @return The name of the randomly selected product
     */
    public String selectRandomProduct(String menuCategory) {
        return selectRandomProduct(menuCategory, null, null, null);
    }

    /**
     * Overloaded method: Selects a random product with menu category and dayPart.
     *
     * @param menuCategory The menu category
     * @param dayPart      Day part to select
     * @return The name of the randomly selected product
     */
    public String selectRandomProduct(String menuCategory, String dayPart) {
        return selectRandomProduct(menuCategory, dayPart, null, null);
    }

    /**
     * Overloaded method: Selects a random product with menu category, dayPart, and quantity.
     *
     * @param menuCategory The menu category
     * @param dayPart      Day part to select
     * @param quantity     Quantity to select
     * @return The name of the randomly selected product
     */
    public String selectRandomProduct(String menuCategory, String dayPart, String quantity) {
        return selectRandomProduct(menuCategory, dayPart, quantity, null);
    }

    /**
     * Helper method to get a random product from a specific category.
     * Extracts product names from the DOM and selects one randomly while avoiding duplicates.
     *
     * @param category The category to select from
     * @return The randomly selected product name
     */
    private String getRandomProductFromCategory(String category) {
        List<String> availableItems = new ArrayList<>();
        String categoryId = category.toLowerCase();

        // Locate the menu category section using the header ID pattern
        String menuGroupSelector = "#menu-group-header-" + categoryId;
        LoggerHelper.info("✓ Menu category section found: " + menuGroupSelector);

        // Wait for category section to be visible (category is already selected in calling method)
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(menuGroupSelector)),
                "Confirm " + category + " section is visible", true, 2000);

        // Find all buttons within this category that have data-cy attribute starting with "button_product_"
        Locator categorySection = page.getByLocator(menuGroupSelector);
        Locator productButtons = categorySection.locator("[data-cy^='button_product_']");

        // Get the count of available products
        int productCount = productButtons.count();

        // Limit to first 5 items for better performance and faster test execution
        int maxItems = Math.min(5, productCount);
        LoggerHelper.info("Total products available: " + productCount + ", fetching first " + maxItems + " items");

        // Extract the product name from each button (it's in the h2 tag) - only first 5
        for (int i = 0; i < maxItems; i++) {
            Locator productButton = productButtons.nth(i);
            Locator h2Element = productButton.locator("h2");
            if (h2Element.count() > 0) {
                String productName = h2Element.textContent().trim();
                // Only add non-empty product names
                if (!productName.isEmpty()) {
                    availableItems.add(productName);
                    LoggerHelper.info("  ✓ Found menu item [" + (i + 1) + "]: " + productName);
                }
            }
        }

        // Get or create the set of selected products for this category
        Set<String> selectedInCategory = selectedProductsByCategory.computeIfAbsent(category, k -> new HashSet<>());

        // Filter out already selected items
        List<String> uniqueItems = new ArrayList<>();
        for (String item : availableItems) {
            if (!selectedInCategory.contains(item)) {
                uniqueItems.add(item);
            }
        }

        // Log the selection status
        if (!uniqueItems.isEmpty()) {
            LoggerHelper.info("Available unique items: " + uniqueItems.size() + " (already selected: " + selectedInCategory.size() + ")");
        } else if (!availableItems.isEmpty()) {
            LoggerHelper.info("⚠ All items already selected (" + selectedInCategory.size() + " items). Resetting tracking to allow reselection.");
            selectedInCategory.clear();
            uniqueItems = new ArrayList<>(availableItems);
        }

        // If we found unique items, select a random one
        if (!uniqueItems.isEmpty()) {
            Random random = new Random();
            String selectedItem = uniqueItems.get(random.nextInt(uniqueItems.size()));
            // Add to the set of selected products for this category
            selectedInCategory.add(selectedItem);
            LoggerHelper.info("SUCCESS: Fetched " + availableItems.size() + " items from " + category + " (limited to first 5)");
            LoggerHelper.info("Randomly selected: " + selectedItem + " [Unique selection #" + selectedInCategory.size() + "]");
            return selectedItem;
        } else {
            LoggerHelper.info("❌ No valid items extracted from category '" + category + "'. Using fallback.");
            return null;
        }
    }

    /**
     * Validates that the product outage message is displayed on the UI.
     */
    public void validateProductOutage() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.outageProduct"))), "Confirm Product Outage", true, 0);
    }

    /**
     * Selects a product from the sales panel based on the provided text.
     *
     * @param text The text of the product to select from the sales panel
     */
    public void selectPromoProductFromSalesPanel(String text) {
        ActionHelper.waitAndClick(new McdLocator(page.getByText(text)), "Product " + text + " from sales panel");
    }

    /**
     * Completes missing meal items (drink and side). Clicks on "Select Drink"
     * button and chooses the first available drink option. Validates that missing
     * items are completed without warnings.
     */
    public void completeMissingMealItems(String drink) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mealChoiceWithClearButton"))), "Clicked on Select Drink");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectDrinkOption", drink))),
                "Selected " + drink + " drink option");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSubProductText"))),
                "Missing item warning was not displayed (Select text visible in sales panel)", false, 0);
    }

    /**
     * Clicks the Clear 'X' button to remove a meal choice. After clicking, the
     * missing item should be highlighted with exclamation mark.
     */
    public void clearSelectedChoice() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mealChoiceWithClearButton"))), "Clicked Clear 'X' button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mealChoiceWithClearButton"))),
                "Missing item warning displayed (Select text visible in sales panel)", true, 0);

    }

    public void removeMealItemFromChoice(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.removeItemFromChoice", productName))), "Clicked on remove button for " + productName);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mealChoiceWithClearButton"))), "Clicked Clear 'X' button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectYourDrinkMsg"))), "Select Drink Message is present", true, 0);
    }

    /**
     * Validates if a specific category is visible or hidden based on daypart configuration
     *
     * @param category  The category name to validate (e.g., "Drinks", "Dessert")
     * @param isVisible Expected visibility state - true if should be visible, false if should be hidden
     */
    public void validateCategoryVisible(String category, boolean isVisible) {
        if (isVisible) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                    "Confirm " + category + " button is present", true, 3000);
            LoggerHelper.info("Validating category '" + category + "' visibility. Expected visible: " + isVisible);
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                    "Confirm " + category + " button is not present", false, 3000);
            LoggerHelper.info("Validating category '" + category + "' visibility. Expected visible: " + "button is not present)");
        }

    }

    /**
     * Helper method to get the product count for the currently selected daypart
     *
     * @return The number of products visible in the current daypart
     */
    private int getProductCountForCurrentDaypart() {
        Locator productLocators = page.getByLocator(prop.getProperty("sesameUX.productButtons"));
        int count = productLocators.count();
        return count;
    }

    public void clickRemoveDrinkButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeDrinkButton"))), "Clicked on remove drink button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectYourDrinkMsg"))), "Select Drink Message is present", true, 0);
    }

    public void selectFriesSize(String size) {
        LoggerHelper.info("Selecting fries size: " + size);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.friesSizeButton", size))),
                "Clicked on " + size + " size button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.friesAndDrinkSizeConfirmation", size))),
                size + " size confirmed in sales panel", true, 0);
    }

    public void validateContinueToPaymentButtonDisplayedAndTableTagNotVisible() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Continue to Payment button should be visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterTableTag"))), "Select Table Tag button should not be visible after table tag has been confirmed", false, 0);
    }

    public void selectDrinkCategory(String categoryName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkCategoryTabs"))), "Drink category tabs are visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkCategory", categoryName))), "Selected drink category: " + categoryName);
    }

    public void selectDrinkForMeal(String drinkName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mealDrinkOption", drinkName))), "Selected drink for meal:: " + drinkName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultDrinkSize"))), "Medium Drink size option selected by default", true, 0);
    }

    public void validateDefaultSizeSelected() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultDrinkSize"))), "Medium Drink size option selected by default", true, 0);
    }

    public void selectCafeDrinkSize(String size) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.cafeDrinkSizeOption", size))), "Selected size for cafe drink: " + size);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeMealButton"))), "Remove Meal button is visible", true, 0);
    }

    public void validateDrinkSizeChanged(String expectedDrinkWithSize) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderItemsList", expectedDrinkWithSize))), "Drink size is updated with  " + expectedDrinkWithSize, true, 0);
    }

    public void orderProgressPopUpMSG() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallButton"))), "Clicked on order recall button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderProgressPopUpMSG"))), "order submitted popupMsg",
                true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderProgressPopUpMSG"))), "There is an order in progress. You must first store or tender the order.");
    }

    public void clearHappyMealSelection() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeToy"))), "Clicked on edit toy button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeToy"))), "Confirm edit toy selection choice is visible", true, 0);
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeToyConfirmation"))), "Toy is removed from the order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.toyRemovedWithCriticalIcon"))),
                "Confirm toy is removed from the order and Critical Icon is displayed", true, 2000);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.ConfirmSubmitOrder"), "cursor", "auto"), "Confirm submit order button is in disabled state after toy is removed from the order");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Clicked on remove meal button to check popup is displayed");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.errorMessage"))),
                "Confirm error message popup is Displayed with text The order must contain at least 1 item. Please add another item before removing this one.", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "First Toy from the list selected ");
    }

    /**
     * Validates lane selection popup is NOT displayed on Front Counter
     * This method ensures FC terminal does not show DT-specific lane selection popup
     */
    public void validateLaneSelectionPopupNotDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.laneSelectionPopup"))), "✓ Validate lane selection popup is NOT displayed on Front Counter", false, 0);
    }

    public void validateOrderTakingScreenWithProduct(String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(productName)), "Product " + productName + " is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm order button is visible indicating editable state", true, 0);
        LoggerHelper.info("Successfully validated order taking screen with product: " + productName + " ready for editing");
    }

    /**
     * Validate Item Isn't Added As Meal
     * Validates that a product is added as a single item, not as a meal
     *
     * @param productName - Name of the product to validate
     */
    public void validateItemNotAddedAsMeal(String productName) {
        LoggerHelper.info("Validating that '" + productName + "' is added as single item, not as meal");
        // Locator for the product in order list
        String productLocatorKey = prop.getProperty("sesameUX.orderList.product").replace("{productName}", productName);
        McdLocator productLocator = new McdLocator(page.getByLocator(productLocatorKey));
        // Wait for product to be visible in order list
        ActionHelper.waitForSpecifiedVisibility(productLocator, "Waiting for product '" + productName + "' to be visible in order list", true, 0);
        // Check that meal indicator is NOT present
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderList.mealIndicator"))), "Meal Indicator is not  visible", false, 0);
        LoggerHelper.info("✓ Validated '" + productName + "' is added as a single item without meal indicator");
    }

    /**
     * Validates that the Drink Selection panel is correctly displayed.
     * <p>
     * Checks:
     * 1) "Select Meal Drink" header is visible
     * 2) Missing‑drink icon is visible
     * 3) Drink options are listed and logged
     * 4) a Customization panel is NOT visible
     */
    public void validateDrinkSelectionPanelDisplayed() {
        // Validate 'Select Meal Drink' header is present
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectMealDrinkHeader"))), "'Select Meal Drink' header is displayed", true, 0);
        // Validate missing drink icon is displayed
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.missingDrinkIcon"))), "Missing drink icon is displayed", true, 0);
        // Validate drink option buttons are displayed
        List<Locator> drinkOptions = ActionHelper.getAllElements(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkOptionButtons"))), "Available drink options");

        if (drinkOptions != null && drinkOptions.size() > 0) {
            LoggerHelper.info("✓ Confirmed " + drinkOptions.size() + " drink options are displayed");
            for (int i = 0; i < drinkOptions.size(); i++) {
                String drinkName = drinkOptions.get(i).textContent().trim();
                LoggerHelper.info((i + 1) + ". " + drinkName);
            }
        } else {
            LoggerHelper.error("No drink options found on selection panel");
        }

        // Validate customization panel is NOT displayed (should show drink selection instead)
        boolean customizationNotVisible = !page.getByLocator(prop.getProperty("sesameUX.customizationPanel")).isVisible();
        if (customizationNotVisible) {
            LoggerHelper.info("✓ Confirmed customization panel is not displayed - showing drink selection panel instead");
        } else {
            LoggerHelper.error("FAIL: Customization panel is displayed instead of drink selection panel");
        }
    }

    public void clickMakeAMeal() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Clicked on Make A Meal");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrink"))), "'Select Drink' header is displayed", true, 0);
    }

    public void selectDrinkOption() {
        if(!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.missingDrinkIcon"))).isVisible()) {
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrink"))), "Selected Drink ", 0);
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.missingDrinkIcon"))), "Missing drink icon is displayed", true, 0);
    }

    public void selectDrinkToCustomize(String drinkName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Remove meal button is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectDrinkCustomize", drinkName))), "Selected drink to customize: " + drinkName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanel"))), "Customization panel is displayed", true, 0);
    }

    public void selectSideChoice(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.selectSideChoice", productName))),
                "Side Item is selected " + productName + "side item is selected");
    }

    public void selectNoSauceOption() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noSauceButton"))), "Clicked on No Sauce to remove ");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Returned to order screen after removing sauce", true, 0);
    }

    public void removeHoneyMustardSauceAndValidate() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeHoneyMustardSauce"))), "Clicked on No Sauce to remove ");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSauceMissingSymbol"))),
                "✓ Confirm Select Sauce 0 of 2 symbol is displayed", true, 0);
    }

    public void selectDrinkRemainderAlert() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrinkAlert"))),
                "Select Drink alert is displayed", true, 0);
    }

    public void select10pcNuggetsMeal() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.tenPcNuggetsMeals"))),
                "Clicked on 10pc nuggets Happy Meals", 0);
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectSauce"))), 0);
        ActionHelper.waitAndClick(new McdLocator((page.getByLocator(prop.getProperty("sesameUX.selectSauce")))), "Selected Ketchup Packet");
    }

    public void selectDrink() {
        LoggerHelper.info( "market is "+market);
        if("us-postmvp".equalsIgnoreCase(market)){
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drink"))), "Selected Drink ", 0);
        }else {
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrink"))), "Selected Drink ", 0);
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drink"))), "Selected Drink ", 0);
        }
    }

    // This method is click on Select Drink and select valid drink
    public void selectValidDrinkForMeal(String drink) {
        if ((new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton")))).isVisible()) {
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                    "Clicked on Select Missing Drink button", 2000);
        } else {
            LoggerHelper.info("No specific Drink selection button found, and default button is also not visible.");
        }
        commonUtils.waitForMilliseconds(1000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.validDrinkOption", drink))),
                "Valid drink option is visible: " + drink, true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.validDrinkOption", drink))),
                "Clicked on drink option: " + drink);
    }

    public void validateUpdatedSizeProductInOrderList() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.updatedSizeItem"))),
                "✓ Confirm Drink Size Large is updated from medium size to large", true, 0);
    }

    public void validateDrinkIsChargedSeparately() {
        // Adding wait as it is taking some time to add the product and show on sales
        // panel
        // TODO : Need to remove this wait once the performance issues are fixed.
        commonUtils.waitForMilliseconds(3000);
        List<Locator> orderLines = page.getByLocator(prop.getProperty("sesameUX.allItemsOnSalesPanel")).all();
        boolean mealHasSelectDrink = false;
        boolean foundSeparateDrink = false;

        for (Locator orderLine : orderLines) {
            // Get all visible text from the order line and its descendants, robust to class
            // name changes
            String orderLineText = orderLine.textContent().trim();
            LoggerHelper.info("Order line (text): '" + orderLineText + "'");
            // Check for 'Select Drink' in sub-items (indicates meal without valid drink)
            if (orderLineText.contains("Select Drink")) {
                mealHasSelectDrink = true;
                LoggerHelper.info("Found 'Select Drink' in meal");
            }
            // Check for a line that looks like a drink (not 'Select Drink', not a meal, has
            // a price)
            if (!orderLineText.contains("Meal") && !orderLineText.contains("Select Drink")) {
                // Check if this line has a price (e.g., $X.XX)
                if (orderLineText.matches(".*\\$\\d+\\.\\d{2}.*")) {
                    foundSeparateDrink = true;
                    LoggerHelper.info("Found separate drink line with price: '" + orderLineText + "'");
                }
            }
        }
        if (!mealHasSelectDrink) {
            LoggerHelper.error("Meal does not show 'Select Drink' placeholder, indicating a valid drink was selected or UI changed.");
        }
        if (!foundSeparateDrink) {
            LoggerHelper.error("No separate drink line found with a price. Invalid drink may not be charged separately.");
        }
    }

    // This method is to just select meal and without selecting the choice
    public void selectMealWithoutChoice(String productName) {
        String locatorProductName = productName.replace(" ", "_").replace("'", "_").replace("/", "_");
        LoggerHelper.info("Modified product name for locator: " + locatorProductName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.product", locatorProductName,productName))),
                "Confirm button for product '" + productName + "' is present", true, 1000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.product", locatorProductName,productName))),
                "Selected menu item: " + productName, 2000);
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", productName))),
                "Confirmed selected product '" + productName + "' is displayed on Sales Panel", true, 0);
    }

    public void missingItemAlert() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionAlert"))),
                "Choice option required alert is displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceRequiredAlert"))),
                "Choice required alert is displayed", true, 0);
    }

    public void removeDrink() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeDrinkButton"))),
                "Clicked on remove drink button", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chooseYourDrinkMsg"))),
                "Confirm Choose Your Drink Message is present", true, 0);
    }

    public void selectHappyMealDrink(String drinkName) {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))),
                "Clicked on Select Missing drink button", 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectBottled"))), "Clicked on Bottled button", 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.happyMealDrinkChoice", drinkName))),
                "Clicked on happy meal drink : " + drinkName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Submit Order button is present", true, 0);
    }

   public void selectHappyMealDrink(String drinkName, String drinkType) {
        commonUtils.waitForMilliseconds(2000);
        if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkSelectionMsg"))).isVisible()) {
            LoggerHelper.info("inside If");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkSelectionMsg"))),
                    "Clicked on choose your Drink");
        }
       commonUtils.waitForMilliseconds(2000);
       if(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkSelectionButton"))).isVisible()) {
           ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkSelectionButton"))),
                   "Clicked on choose your Drink button");
       }

       ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUx.happyMealDrinkType", drinkType))),
               "Clicked on happy meal drinkType : " + drinkType,true,0);
       ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUx.happyMealDrinkType", drinkType))),
               "Clicked on happy meal drinkType : " + drinkType);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.happyMealDrinkChoice", drinkName))),
                "Clicked on happy meal drink : " + drinkName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Submit Order button is present", true, 0);
    }

    public void selectChickenMenu() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chickenMenu"))), "Clicked on chicken Menu", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chickenNuggetsMenu"))),
                "Chicken Nuggets Menu is present", true, 1000);
    }

    public void selectChickenNuggetsMenu() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chickenNuggetsMenu"))),
                "Clicked on chicken Nuggets Menu", 0);
    }

    public void sauceHoneyMustardPacket() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sauceHoneyMustardPacket"))), "Clicked on sauce", 0);
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), 0);
    }

    public void selectHappyMeal() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.happyMeals"))), "Clicked on Happy Meals", 0);
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.hamburgerHappyMeals"))), 0);
    }

    public void selectHamburgerHappyMeal() {
        commonUtils.waitForMilliseconds(2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.hamburgerHappyMeals"))),
                "Clicked on Hamburger Happy Meals");
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectToyButton"))), 0);
    }

    public void selectToyButton() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectToyButton"))), "Clicked on Select Toy button",
                0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))),
                "First Toy from the list selected ", 0);
    }

    public void selectChocolateMilk() {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectChoiceOptionText", "Choose your drink"))),
                "Clicked on Select Missing drink button", 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectBottled"))), "Clicked on Bottled button", 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.chocolateMilk"))), "Selected Drink ", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Submit Order button is present", true, 0);
    }

    public void selectFirstItemFromOrderList() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.firstItemFromOrderList"))), "First Item From Order List clicked");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Remove Meal button is visible",
                true, 0);
    }

    public void clickRemoveMealButton() {
        commonUtils.waitForMilliseconds(3000); // Wait for 2 seconds to ensure the customization panel is fully loaded and the remove button is in an interactive state
        // This prevents premature clicks before the UI completes rendering after item selection from order list
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Remove Meal Button clicked");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mngIdMsg"))), "Manager Authentication Message",
                true, 0);
    }

    public void selectProductFromOrderItemList(String productName) {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectProductFromOrderItemList", productName))),
                "Selected " + productName + " From Order Item List", 10000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.currentPanelProduct", productName))),
                "Check Current Panel ordered Item", true, 0);
    }

    public void clickAddAndSelectButter() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButton"))), "Add Button clicked", 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButter"))), "Add Butter clicked");
    }
    public void clickRemoveItemAndValidateMessage() {
        String message = "The order must contain at least 1 item. Please add another item before removing this one.";
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Clicked on Remove Item");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(message)), "Confirm order must contain at least 1 item Message displayed", true,
                2000);
    }
    public void selectBigMac() {
        commonUtils.waitForMilliseconds(1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bigMac"))), "Clicked on Big Mac");
    }

    public void selectCoke() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))), "Clicked on coke");
    }
    public void selectChickenMcNuggets() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ChickenMcNuggets"))),
                "Confirm ChickenMcNuggets is present", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ChickenMcNuggets"))), "Clicked on ChickenMcNuggets",
                0);
    }

    //------------------------------------- voidItems -------------------------------------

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
        getNavigationAction().callManagerAuthentication("authenticationHALOHILO");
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

    //------------------------------------- promoItems -------------------------------------

    /**
     * Applies promo item to a selected product.
     *
     * @param text     Product name
     * @param quantity Quantity of promo items
     */
    public void promoItem(String text, String quantity) {
        selectPromoProductFromSalesPanel(text);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.quantity", quantity))), "Quantity " + quantity);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoItem"))), "Promo Item");
        if (Integer.parseInt(quantity) > 2) {
            getNavigationAction().callManagerAuthentication("basicAuthentication");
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
            promotion.promotionNotApplied(number, productName);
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

    public void missingItemAlertForHappyMeal() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.happyMealAlertMsg"))),
                "Choice option required alert is displayed", true, 0);
    }

    public void selectBigMacMealWithQuantity(int quantity) {
        LoggerHelper.info("Setting quantity to: " + quantity);
        productQuantity(String.valueOf(quantity));

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bigMacMeal"))), "Clicked on Big Mac Meal");
        getNavigationAction().callManagerAuthentication("authenticationHALOHILO");
        getNavigationAction().callManagerAuthentication("authenticationHALOHILO");

        for (int i = 1; i <= quantity; i++) {
            LoggerHelper.info("Selecting Big Mac Meal count: " + i);
            commonUtils.waitForMilliseconds(3000);
            if(!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrinkText"))), "Clicked on Select Drink for meal count: " + i);
            }
            commonUtils.waitForMilliseconds(3000);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))), "Selected Coke for meal count: " + i);
        }
        LoggerHelper.info("Successfully selected " + quantity + " Big Mac Meals.");
    }

    public void selectTempType(String tempType) {
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.tempType", tempType))),
                "Clicked on " + tempType + " temp type");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectTempType", tempType))),
                "Confirmed Flavor selection step is visible after selecting temp type: " + tempType, true, 0);
    }

    public void selectFlavor(String flavorName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectFlavor"))), "Select Flavor is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.flavorOption", flavorName))),
                "Clicked on flavor option: " + flavorName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectedItemProductOnSalesPanel"))),
                "Confirmed selected product is displayed on Sales Panel", true, 0);
    }

    public void selectPremiumRoastCoffee() {
        ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smallPremiumRoastCoffee"))), 5000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smallPremiumRoastCoffee"))),
                "Clicked on small Prime Roast Coffee", 5000);
    }

    public void selectSweetSize(String size) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.sweetSize", size))),
                "Confirm " + size + " Size button is present", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.sweetSize", size))),
                "Click on " + size + " Size Button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm RMHC button is present",
                true, 2000);
    }

    public void makeMeal() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Clicked on Make A Meal");
        commonUtils.waitForMilliseconds(3000);
        if(!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrinkText"))), "Clicked on Select Drink");
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))), "Clicked on Coke in Meal Selection");
    }

    public void validateOrderLineItems(List<String> itemNames) {
        // Validate input list
        if (itemNames == null || itemNames.isEmpty()) {
            LoggerHelper.error("Product names list cannot be null or empty.");
        }
        for (String itemName : itemNames) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.mealProductName", itemName))), itemName + " Product confirmed in sales panel", true, 0);
        }
    }

    /**
     * Validates that the quantity value resets after product selection.
     * This method checks if the quantity value is empty or null, indicating that it has been reset.
     * Logs the result of the validation.
     */
    public void validateQuantityResetAfterProductSelection() {
        String quantity = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityValue"))), "Quantity value").trim();
        if (quantity == null || quantity.isEmpty()) {
            LoggerHelper.info("Quantity value is reset, after product selection");
        } else {
            LoggerHelper.error("Quantity did not reset after product selection");
        }
    }

    // This methods reads the price of the meal after selecting the valid drink and
    // compare it with price we captured in selectSubProductORChoices and compare
    // both are same
    public void getProductPriceAfterDrinkSelectionAndValidate() {
        String productPriceAfterSelectingChoice = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.priceOnSalesPanel"))),
                "Price of the product");
        commonUtils.strAssertEquals(productPriceAfterSelectingChoice, productPriceBeforeSelectingChoice,
                "The price of the meal is same after selecting the valid drink!!");
    }

    public void selectDrinkSize(String size) {
        LoggerHelper.info("Selecting drink size: " + size);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.drinkSizeButton", size))),
                "Clicked on " + size + " size button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.friesAndDrinkSizeConfirmation", size))),
                size + " size confirmed in sales panel", true, 0);
    }

    public void incrementChoice(String Sauce) {
        LoggerHelper.info("Incrementing choice for sauce: " + Sauce);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.increaseChoiceButton", Sauce))),
                "Clicked on + button to increase quantity for " + Sauce);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sauceQuantityCount"))), "Updated choice count for ",
                true, 0);
    }

    public void decrementChoice(String Sauce) {
        LoggerHelper.info("Decrementing choice for sauce: " + Sauce);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.minusButton", Sauce))),
                "Clicked on - button to decrease quantity for " + Sauce);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sauceDecreasedQuantityCount"))),
                "Updated choice count for ", true, 0);
    }

    public void selectQuarterPounderWithCheese() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quarterPounderWithCheese"))), "Clicked on Quarter Pounder With Cheese");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                "Order header menu button is visible", true, 2000); // TO DO - Remove Hard Wait Later
    }

    /**
     * Validates that no reminder alert is displayed after a valid drink is selected for a Value Meal.
     * After selecting a valid drink, the system should not show any drink reminder/smart remainder alert.
     * This is the inverse validation of validateSmartReminderAlertForMissingChoice().
     */
    public void validateNoReminderAlertDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.AlertMessageForMissingDrinkOption"))),
                "Smart Remainder Alert 'Would you like a Coke with that?' should NOT be displayed",
                false, 0);
    }

    public void clickOnReplaceButtonForSides() {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.replaceSidesButton"))), "Clicked on Replace/cancel button for sides item", 2000);
        selectDrinkRemainderAlert();
    }

    /**
     * Validates that product count remains consistent when toggling between dayparts
     *
     * @param daypart1 First daypart to validate (e.g., "Breakfast")
     * @param daypart2 Second daypart to validate (e.g., "Lunch")
     */
    public void validateProductCountConsistencyBetweenDayparts(String daypart1, String daypart2) {
        LoggerHelper.info("Validating product count consistency between " + daypart1 + " and " + daypart2);
        selectDaypart(daypart1);
        int productCountDaypart1 = getProductCountForCurrentDaypart();
        LoggerHelper.info("Product count for " + daypart1 + ": " + productCountDaypart1);

        // Select second daypart and get product count
        selectDaypart(daypart2);
        int productCountDaypart2 = getProductCountForCurrentDaypart();
        LoggerHelper.info("Product count for " + daypart2 + ": " + productCountDaypart2);

        // Switch back to first daypart and verify count hasn't changed
        selectDaypart(daypart1);
        int productCountDaypart1Again = getProductCountForCurrentDaypart();
        LoggerHelper.info("Product count for " + daypart1 + " (after toggle): " + productCountDaypart1Again);

        // Validate counts remain consistent
        if (productCountDaypart1 == productCountDaypart1Again) {
            LoggerHelper.info("✓ Product count for " + daypart1 + " remained consistent: " + productCountDaypart1);
        } else {
            LoggerHelper.error("✗ Product count changed for " + daypart1 + ": " +
                    productCountDaypart1 + " vs " + productCountDaypart1Again);
        }

        // Switch back to second daypart and verify
        selectDaypart(daypart2);
        int productCountDaypart2Again = getProductCountForCurrentDaypart();
        LoggerHelper.info("Product count for " + daypart2 + " (after toggle): " + productCountDaypart2Again);

        if (productCountDaypart2 == productCountDaypart2Again) {
            LoggerHelper.info("✓ Product count for " + daypart2 + " remained consistent: " + productCountDaypart2);
        } else {
            LoggerHelper.error("✗ Product count changed for " + daypart2 + ": " +
                    productCountDaypart2 + " vs " + productCountDaypart2Again);
        }
    }

    public void clickOnVoidOrder() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidOrderButton"))), "Clicked on void order button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.voidOrderButtonOnPopup"))), "Clicked on void order button on popup");
        navigate.callManagerAuthentication("basicAuthentication");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.msgLastOrderVoided"))),
                "Last Order Voided",
                false, 0);

    }

    public void selectItemsForPromo(String... itemNames) {
        if (itemNames == null || itemNames.length == 0) {
            LoggerHelper.error("No items provided to select for promo");
            return;
        }

        for (String name : itemNames) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectPromoItem", name))), "Select item for promo: " + name);
        }

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmPromoItemSelectionButton"))), "Clicked on Confirm Selection");
    }
}








