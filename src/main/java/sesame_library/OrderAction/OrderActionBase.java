package sesame_library.OrderAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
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

    /**
     * Constructs a new OrderActionBase instance.
     * @param prop Properties containing configuration and locator values.
     */
    public OrderActionBase(Properties prop) {
        LOGGER.info("Initializing OrderActionBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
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
    private void handleDrinkSelection() {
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
    private void handleToyWithDrinkSelection() {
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
}






