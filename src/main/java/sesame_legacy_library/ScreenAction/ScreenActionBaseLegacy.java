package sesame_legacy_library.ScreenAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IScreenAction;
import org.testng.log4testng.Logger;
import posOperations.RecallOrderInfo;
import posOperations.SalesPanelInfo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Properties;

/**
 * Legacy-specific implementation of ScreenAction.
 * Fully independent from sesame_library — no inheritance from ScreenActionBase.
 */
public class ScreenActionBaseLegacy implements IScreenAction {

    private static final Logger LOGGER = Logger.getLogger(ScreenActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    
    // Internal list to accumulate expected items
    private java.util.List<String> expectedItemsList = new java.util.ArrayList<>();

    public ScreenActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing ScreenActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Reads actual items from the sales panel and returns as a raw string.
     * This method waits 5 seconds for the sales panel to fully update with flex packaging
     * details (as the UI initially shows "1 Box - package choice" before updating to the actual
     * packaging type).
     *
     * @return raw sales panel items joined with commas
     */
    public String readActualSalesPanelItems() {
        // Wait for sales panel to update with flex packaging fee details
        // Initially shows "1 Box - package choice", then updates to actual packaging type (SingleUse, Reusable, BYO)
        commonUtils.waitForMilliseconds(5000);
        
        Locator items = page.getByLocator(".order-panel .order-item:not(.void-line)");
        List<String> actualItems = items.allTextContents().stream()
                .map(text -> text.toLowerCase()
                        .replaceAll("\\s+", " ")  // normalize spaces
                        .replaceAll("/\\w+", "")  // remove /md, /lg etc
                        .trim())
                .toList();

        String actualLine = String.join(", ", actualItems);
        LoggerHelper.info("Actual sales panel items (raw): " + actualLine);
        return actualLine;
    }

    /**
     * Validates actual sales panel items against expected items.
     * The validation is order-independent - items can appear in any order.
     *
     * @param expectedLine the expected sales panel content as comma-separated string
     * @param actualLine the actual sales panel content (from readActualSalesPanelItems)
     */
    public void validateSalesPanel(String expectedLine, String actualLine) {


        LoggerHelper.info("Expected items : " + expectedLine);
        LoggerHelper.info("Actual items : " + actualLine);

        // Split into individual items and normalize for comparison
        java.util.Set<String> expectedItemsSet = new java.util.HashSet<>();
        if (expectedLine != null && !expectedLine.isEmpty()) {
            for (String item : expectedLine.split(",")) {
                // Normalize individual item (lowercase, collapse spaces, trim)
                String normalized = item.trim().replace('\u00A0', ' ').toLowerCase().replaceAll("\\s+", " ").trim();
                if (!normalized.isEmpty()) {
                    expectedItemsSet.add(normalized);
                    LoggerHelper.info("Expected normalized item: [" + normalized + "]");
                }
            }
        }

        java.util.Set<String> actualItemsSet = new java.util.HashSet<>();

        // Split by commas first (separates different order lines), then by multiple spaces (separates items within a line)
        // The POS UI groups items on the same line with multiple spaces, and separates lines with commas
        String[] lines = actualLine.split(",");
        
        for (String line : lines) {
            // Each line may contain multiple items separated by multiple spaces (2+ spaces)
            String normalizedLine = line.trim().replace('\u00A0', ' ').toLowerCase();
            
            // Split by 2 or more spaces to separate individual items on the same line
            String[] itemsInLine = normalizedLine.split("\\s{2,}");
            
            for (String item : itemsInLine) {
                // Collapse any remaining multiple spaces within an item to single space
                String normalized = item.replaceAll("\\s+", " ").trim();
                if (!normalized.isEmpty()) {
                    actualItemsSet.add(normalized);
                    LoggerHelper.info("Actual normalized item: [" + normalized + "]");
                }
            }
        }

        // Check if all expected items are present in actual (allows any order and extra items)
        boolean allFound = actualItemsSet.containsAll(expectedItemsSet);

        if (allFound) {
            LoggerHelper.pass("Sales panel values are matching (all expected items found, order independent).");
        } else {
            // Find missing items
            java.util.Set<String> missingItems = new java.util.HashSet<>(expectedItemsSet);
            missingItems.removeAll(actualItemsSet);
            LoggerHelper.error("Sales panel values are not matching. Missing items: " + missingItems + ". Expected='" + expectedLine + "' Actual='" + actualLine + "'");
        }
    }

    /**
     * Convenience method that reads actual sales panel and validates against expected.
     * Combines readActualSalesPanelItems() and validateSalesPanel() in one call.
     *
     * @param expectedLine the expected sales panel content as comma-separated string
     */
    public void validateSalesPaneLAll(String expectedLine) {
        String actualLine = readActualSalesPanelItems();
        validateSalesPanel(expectedLine, actualLine);
    }


    /**
     * Adds expected items for a category to the internal list.
     * This method allows building expectations incrementally without managing strings in test code.
     *
     * @param quantity the quantity of items (defaults to "1" if null or empty)
     * @param productDisplayName comma-separated product names (e.g., "Big Mac" or "x6 Nuggets,Mayo Dip")
     * @param productPrice comma-separated prices (use empty for free items, e.g., "4.00," for nuggets + free mayo)
     * @param packagingType packaging type (e.g., "SingleUse", "Reusable", "BYO")
     * @param tenderType tender type ("TAKEOUT" or "EATIN")
     * @param packagingDisplayName the display name for packaging (e.g., "BOX SU", "M DRINK SU")
     * @param category the product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
     */
    public void generateExpectedProdWithPackaging(String quantity, String productDisplayName, String productPrice,
                                                  String packagingType, String tenderType, 
                                                  String packagingDisplayName, String category) {
        String expected = generateExpectedWithPackaging(quantity, productDisplayName, productPrice,
                packagingType, tenderType, packagingDisplayName, category);
        expectedItemsList.add(expected);
    }

    /**
     * Validates the sales panel against all accumulated expected items.
     * This method reads the actual sales panel, compares with accumulated expectations,
     * and then clears the internal list for the next validation.
     */
    public void validateAccumulatedSalesPanelItems() {
        if (expectedItemsList.isEmpty()) {
            LoggerHelper.error("No expected items accumulated. Call generateExpectedProdWithPackaging() first.");
            return;
        }
        
        // Combine all accumulated expectations
        String combinedExpected = String.join(", ", expectedItemsList);
        LoggerHelper.info("Combined expected items: " + combinedExpected);
        
        // Read actual sales panel
        String actualItems = readActualSalesPanelItems();
        
        // Validate
        validateSalesPanel(combinedExpected, actualItems);
        
        // Clear the list for next validation
        expectedItemsList.clear();
    }

    /**
     * Generates expected sales panel string for products with their packaging fee.
     * This is a convenience method that combines product expectations and packaging expectations
     * for a single category in one call.
     *
     * @param quantity the quantity of items (defaults to "1" if null or empty)
     * @param productDisplayName comma-separated product names (e.g., "Big Mac" or "x6 Nuggets,Mayo Dip")
     * @param productPrice comma-separated prices (use empty for free items, e.g., "4.00," for nuggets + free mayo)
     * @param packagingType packaging type (e.g., "SingleUse", "Reusable", "BYO")
     * @param tenderType tender type ("TAKEOUT" or "EATIN")
     * @param packagingDisplayName the display name for packaging (e.g., "BOX SU", "M DRINK SU")
     * @param category the product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
     * @return expected string including products and packaging fee (e.g., "1 Big Mac 6.60, 1 BOX SU 1.03")
     */
    public String generateExpectedWithPackaging(String quantity, String productDisplayName, String productPrice,
                                                String packagingType, String tenderType, 
                                                String packagingDisplayName, String category) {
        // Generate product expectations
        String products = generateExpectedProducts(quantity, productDisplayName, productPrice);
        
        // Generate packaging expectations
        String packaging = generateExpectedPackaging(quantity, packagingType, tenderType, packagingDisplayName, category);
        
        // Combine and return
        return products + ", " + packaging;
    }

    /**
     * Generates expected product string for validation.
     * This method builds the product portion of the expected string without packaging fees.
     * Detects grill customizations (Only, Plus, No, etc.) and prefixes them with * instead of quantity.
     *
     * @param quantity the quantity of items (defaults to "1" if null or empty)
     * @param productDisplayName comma-separated product names (e.g., "Big Mac,Only Big Mac Sauce")
     * @param productPrice comma-separated prices (use empty for free items, e.g., "6.60,")
     * @return expected string for products (e.g., "1 Big Mac 6.60, *Only Big Mac Sauce")
     */
    public String generateExpectedProducts(String quantity, String productDisplayName, String productPrice) {
        String normalizedQuantity = (quantity == null || quantity.trim().isEmpty()) ? "1" : quantity.trim();
        StringBuilder expectedProducts = new StringBuilder();

        String[] products = productDisplayName != null ? productDisplayName.split(",") : new String[0];
        String[] prices = productPrice != null ? productPrice.split(",", -1) : new String[0];

        for (int i = 0; i < products.length; i++) {
            if (i > 0) expectedProducts.append(", ");
            
            String productName = products[i].trim();
            
            // Check if this is a grill customization (starts with Only, Plus, No, Extra, Light, etc.)
            if (isGrillCustomization(productName)) {
                // Grill customizations are prefixed with * on the sales panel
                expectedProducts.append("*").append(productName);
            } else {
                // Regular products are prefixed with quantity
                expectedProducts.append(normalizedQuantity).append(" ").append(productName);
            }
            
            // Add price only if it exists and is not empty
            if (i < prices.length && prices[i] != null && !prices[i].trim().isEmpty()) {
                expectedProducts.append(" ").append(prices[i].trim());
            }
        }

        return expectedProducts.toString();
    }
    
    /**
     * Determines if a product name is a grill customization instruction.
     * Grill customizations typically start with: Only, Plus, No, Extra, Light, Add, Remove, etc.
     * These appear with an asterisk (*) prefix on the sales panel instead of a quantity.
     *
     * @param productName the product name to check
     * @return true if it's a grill customization, false otherwise
     */
    private boolean isGrillCustomization(String productName) {
        if (productName == null || productName.isEmpty()) {
            return false;
        }
        
        String normalized = productName.trim().toLowerCase();
        
        // Check for common grill customization prefixes
        return normalized.startsWith("only ") ||
               normalized.startsWith("plus ") ||
               normalized.startsWith("no ") ||
               normalized.startsWith("extra ") ||
               normalized.startsWith("light ") ||
               normalized.startsWith("add ") ||
               normalized.startsWith("remove ") ||
               normalized.startsWith("sub ") ||
               normalized.startsWith("without ");
    }

    /**
     * Generates expected sales panel string for packaging fee based on category.
     * Fetches the packaging fee from product-db.xml and formats it with the packaging display name.
     *
     * @param quantity the quantity of items (defaults to "1" if null or empty)
     * @param packagingType packaging type (e.g., "SingleUse", "Reusable", "BYO")
     * @param tenderType tender type ("TAKEOUT" or "EATIN")
     * @param packagingDisplayName the display name for packaging (e.g., "BOX SU", "M DRINK SU")
     * @param category the product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
     * @return expected string for packaging fee (e.g., "1 BOX SU 1.03" or "1 BOX BYO -0.50")
     */
    public String generateExpectedPackaging(String quantity, String packagingType, String tenderType, String packagingDisplayName, String category) {
        String normalizedQuantity = (quantity == null || quantity.trim().isEmpty()) ? "1" : quantity.trim();
        String cat = category.trim();

        BigDecimal packagingFee = commonUtils.getPackagingFeePrice(packagingType, tenderType, cat);
        if (packagingFee == null) {
            throw new AssertionError("Packaging fee not found in product-db.xml for packagingType='" + packagingType +
                    "', tenderType='" + tenderType + "', category='" + cat + "'");
        }

        boolean addMinus = isByoPackaging(packagingType) && commonUtils.isPackagingFeeReduction(packagingType, tenderType, cat);
        String signPrefix = addMinus ? "-" : "";
        String feeValue = packagingFee.setScale(2, RoundingMode.HALF_UP).toPlainString();

        LoggerHelper.info("Fetched packaging fee from product-db.xml: " + feeValue +
                " [packagingType=" + packagingType + ", tenderType=" + tenderType +
                ", category=" + cat + ", addMinus=" + addMinus + "]");

        return normalizedQuantity + " " + packagingDisplayName.trim() + " " + signPrefix + feeValue;
    }

    /**
     * Determines if the packaging type is BYO (Bring Your Own).
     * Checks if the packaging type string contains any of the BYO-related keywords:
     * "BYO", "BRING", "OWN BOX", or "OWNBOX" (case-insensitive).
     * @param packagingType the packaging type string to check
     * @return true if the packaging type is BYO-related, false otherwise
     */
    private boolean isByoPackaging(String packagingType) {
        if (packagingType == null) {
            return false;
        }
        String normalized = packagingType.trim().toUpperCase();
        return normalized.contains("BYO") || normalized.contains("BRING") || normalized.contains("OWN BOX") || normalized.contains("OWNBOX");
    }

    public void verifySmartReminder() {
        String missingItem = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("salespanel.remainingproduct"))), "Remaining Product Message");
        if (missingItem != null) {
            LoggerHelper.info("Missing item message displayed as expected : " + missingItem);
        }
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.smartReminder"))), prop.getProperty("pos.missingChoiceMsg"), "Smart Reminder message is as expected.");
        LoggerHelper.info("Smart Reminder message is displayed correctly.");
    }

    public void receiptPopup(String yesOrNo) {

        LoggerHelper.info("Checking for receipt popup...");
        //adding wait since it's taking time for the pop up to appear
        commonUtils.waitForMilliseconds(5000);
        // Re-resolve page to ensure we're on the correct POS browser
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        McdLocator receiptPopupLocator = new McdLocator(page.getByLocator(prop.getProperty("pos.receiptPopUpMsg")));
        if (receiptPopupLocator.isVisible()) {
            McdLocator yesButtonLocator = new McdLocator(page.getByLocator(prop.getProperty("pos.yesPopup")));
            McdLocator noButtonLocator = new McdLocator(page.getByLocator(prop.getProperty("pos.noPopup")));

            // Select button to click
            McdLocator buttonToClick = yesOrNo.equalsIgnoreCase("yes") ? yesButtonLocator : noButtonLocator;
            String buttonName = yesOrNo.equalsIgnoreCase("yes") ? "Yes" : "No";

            if (buttonToClick.isVisible()) {
                LoggerHelper.info("Button is visible, using normal click...");
                ActionHelper.waitAndClick(buttonToClick, "Receipt popup - " + buttonName);
                LoggerHelper.info("Clicked '" + buttonName + "' on receipt popup using normal click");
            } else {
                LoggerHelper.warning("Button not visible");
            }
        }
    }

    public void storeOrderOT(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.storeOrder"))),"Store Order button in OT ",true,0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.storeOrder"))), "Store Order OT");
        LoggerHelper.info("Clicked on Store Order button in OT");
    }

    public void clickEatInToggleButton(){
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("flex.EatInButton"))), "Click on EaIn Total Toggle Button");
        LoggerHelper.info("Clicked on EatIn Total toggle button");
    }


    @Override
    public SalesPanelInfo extractSalesPanelData() {
        return null;
    }

    @Override
    public RecallOrderInfo extractRecallOrderInfo() {
        return null;
    }

    @Override
    public void validatePOSNodeState(String posNodeName, String posState) {
    }

    @Override
    public String getPreviousOrderInfo() {
        return null;
    }

    @Override
    public String currentOrderNumber() {
        return null;
    }

}
