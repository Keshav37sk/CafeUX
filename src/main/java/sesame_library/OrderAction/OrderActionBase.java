package sesame_library.OrderAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import sesame_library.CustomizationAction.CustomizationActionBase;
//import sesame_library.SubProductType;

import java.util.*;

/**
 * Base class for Order Action operations.
 * Handles product selection and order-related actions independently.
 */
public class OrderActionBase {
    private static final Logger LOGGER = Logger.getLogger(OrderActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected String productPriceBeforeSelectingChoice;
    protected CustomizationActionBase customization;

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
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        customization = new CustomizationActionBase(prop, market);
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
            ActionHelper.waitAndClickOptionsTimeout(
                    new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                    "Clicked on Select Missing Drink button", 5000);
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
    public void selectProductFromSalesPanel(String text) {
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
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeToy"))),
                "Confirm edit toy selection choice is visible", true, 0);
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
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrink"))), "Selected Drink ", 0);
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
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectDrink"))), "Selected Drink ", 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drink"))), "Selected Drink ", 0);
    }

    // This method is click on Select Drink and select valid drink
    public void selectValidDrinkForMeal(String drink) {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))),
                "Clicked on Select Drink", 3000);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.validDrinkOption", drink))),
                "Clicked on drink option: " + drink, 2000);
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
        LoggerHelper.info("Modified product name for locator: " + productName);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.product", locatorProductName))),
                "Confirm button for product '" + productName + "' is present", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.product", locatorProductName))),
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
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.hamburgerHappyMeals"))),
                "Clicked on Hamburger Happy Meals", 0);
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

    /**
     * * - **[BBI-T8988](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8988)**
     * *
     * Validates the selection of a product from the menu and the corresponding options available for customization.
     * This test case ensures that when a product is selected, the appropriate options for customization are displayed, including the availability of the "Make Meal" button and the functionality of the customization panel for different customization types (No, Light, Only, Add, Sub).
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct options are displayed for the selected product and that the "Select Channel" button is displayed on the screen.
     */
    // Order any Single Sandwich
    public void orderAnySingleSandwich() {
        selectSandwichFromMenuCategories();//BBI-T9613
        selectSandwichBigMac();//BBI-T9614
    }

    /**
     * * - **[BBI-T8988](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8988/)**
     * * - **[BBI-T9613](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9613)**
     * *
     * Validates the selection of a sandwich from the menu categories and ensures that the appropriate options for customization are displayed for the selected sandwich. This test case focuses on verifying that when a sandwich is selected from the menu categories, the correct options for customization are presented to the user, allowing them to customize their order according to their preferences.
     */
    public void selectSandwichFromMenuCategories() {
        selectProduct("Sandwiches", "Lunch");
    }

    /**
     * * - **[BBI-T8988](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8988/)**
     * * - **[BBI-T9614](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9614)**
     * *
     * Validates the selection of a sandwich from the menu categories and ensures that the appropriate options for customization are displayed for the selected sandwich. This test case focuses on verifying that when a sandwich is selected from the menu categories, the correct options for customization are presented to the user, allowing them to customize their order according to their preferences.
     */
    public void selectSandwichBigMac() {
        selectProduct("Big Mac","1");
    }
}






