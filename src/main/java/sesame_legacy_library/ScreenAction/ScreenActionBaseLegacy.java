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
import sesame_legacy_library.POSActionBaseLegacy;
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
    protected POSActionBaseLegacy posActionBase;

    // Internal list to accumulate expected items
    private java.util.List<String> expectedItemsList = new java.util.ArrayList<>();

    // Internal variables to store expected and actual tax for validation
    private BigDecimal expectedTax = null;
    private String actualTaxValue = null;

    public ScreenActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing ScreenActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
        // Initialize POSActionBaseLegacy to reuse its methods
        String activePosNode = PlaywrightManager.getInstance().getActivePosNode();
        this.posActionBase = new POSActionBaseLegacy(prop, market, activePosNode != null ? activePosNode : "FC");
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
     * @param quantity             the quantity of items (defaults to "1" if null or empty)
     * @param productDisplayName   comma-separated product names (e.g., "Big Mac" or "x6 Nuggets,Mayo Dip")
     * @param productPrice         comma-separated prices (use empty for free items, e.g., "4.00," for nuggets + free mayo)
     * @param packagingType        packaging type (e.g., "SingleUse", "Reusable", "BYO")
     * @param tenderType           tender type ("TAKEOUT" or "EATIN")
     * @param packagingDisplayName the display name for packaging (e.g., "BOX SU", "M DRINK SU")
     * @param category             the product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
     */
    public void generateExpectedProdWithPackaging(String quantity, String productDisplayName, String productPrice, String packagingType, String tenderType, String packagingDisplayName, String category) {
        String expected = generateExpectedWithPackaging(quantity, productDisplayName, productPrice, packagingType, tenderType, packagingDisplayName, category);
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
     * @param quantity             the quantity of items (defaults to "1" if null or empty)
     * @param productDisplayName   comma-separated product names (e.g., "Big Mac" or "x6 Nuggets,Mayo Dip")
     * @param productPrice         comma-separated prices (use empty for free items, e.g., "4.00," for nuggets + free mayo)
     * @param packagingType        packaging type (e.g., "SingleUse", "Reusable", "BYO")
     * @param tenderType           tender type ("TAKEOUT" or "EATIN")
     * @param packagingDisplayName the display name for packaging (e.g., "BOX SU", "M DRINK SU")
     * @param category             the product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
     * @return expected string including products and packaging fee (e.g., "1 Big Mac 6.60, 1 BOX SU 1.03")
     */
    public String generateExpectedWithPackaging(String quantity, String productDisplayName, String productPrice, String packagingType, String tenderType, String packagingDisplayName, String category) {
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
     * @param quantity           the quantity of items (defaults to "1" if null or empty)
     * @param productDisplayName comma-separated product names (e.g., "Big Mac,Only Big Mac Sauce")
     * @param productPrice       comma-separated prices (use empty for free items, e.g., "6.60,")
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
        return normalized.startsWith("only ") || normalized.startsWith("plus ") || normalized.startsWith("no ") || normalized.startsWith("extra ") || normalized.startsWith("light ") || normalized.startsWith("add ") || normalized.startsWith("remove ") || normalized.startsWith("sub ") || normalized.startsWith("without ");
    }

    /**
     * Generates expected sales panel string for packaging fee based on category.
     * Fetches the packaging fee from product-db.xml and formats it with the packaging display name.
     *
     * @param quantity             the quantity of items (defaults to "1" if null or empty)
     * @param packagingType        packaging type (e.g., "SingleUse", "Reusable", "BYO")
     * @param tenderType           tender type ("TAKEOUT" or "EATIN")
     * @param packagingDisplayName the display name for packaging (e.g., "BOX SU", "M DRINK SU")
     * @param category             the product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
     * @return expected string for packaging fee (e.g., "1 BOX SU 1.03" or "1 BOX BYO -0.50")
     */
    public String generateExpectedPackaging(String quantity, String packagingType, String tenderType, String packagingDisplayName, String category) {
        String normalizedQuantity = (quantity == null || quantity.trim().isEmpty()) ? "1" : quantity.trim();
        String cat = category.trim();

        BigDecimal packagingFee = commonUtils.getPackagingFeePrice(packagingType, tenderType, cat);
        if (packagingFee == null) {
            throw new AssertionError("Packaging fee not found in product-db.xml for packagingType='" + packagingType + "', tenderType='" + tenderType + "', category='" + cat + "'");
        }

        boolean addMinus = commonUtils.isByoPackaging(packagingType) && commonUtils.isPackagingFeeReduction(packagingType, tenderType, cat);
        String signPrefix = addMinus ? "-" : "";
        String feeValue = packagingFee.setScale(2, RoundingMode.HALF_UP).toPlainString();

        LoggerHelper.info("Fetched packaging fee from product-db.xml: " + feeValue + " [packagingType=" + packagingType + ", tenderType=" + tenderType + ", category=" + cat + ", addMinus=" + addMinus + "]");

        return normalizedQuantity + " " + packagingDisplayName.trim() + " " + signPrefix + feeValue;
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
                ActionHelper.waitAndClick(buttonToClick, "Receipt popup - " + buttonName);
                LoggerHelper.info("Clicked '" + buttonName + "' on receipt popup");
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

    /**
     * Generates a reprint receipt and stores the actual tax information internally.
     * This method performs the reprint flow and stores tax for later validation.
     */
    public void generateReprintReceipt() {
        // Clear the report file before reprinting to prevent appending data from previous receipts
        clearReportFile();

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.employeeMenu"))), "Click on Employee Menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.reprintReceipt"))), "Click on Reprint Receipt");
        fetchOrderNumber();
        // Click on confirm reprint button
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.confirmReprint"))), "Click on Confirm Reprint button");

        // Read and store the tax value from the receipt
        actualTaxValue = readTaxInfoFromReport();
    }

    private void fetchOrderNumber() {
        // Get the current order number from POS using POSActionBaseLegacy
        String fullOrderNumber = posActionBase.resolveCurrentOrderIdFromPos();
        // Extract just the numeric part (e.g., "Order #101" -> "01")
        String currentOrderNumber = extractOrderNumberFromFullString(fullOrderNumber);
        LoggerHelper.info("Current order number to match: " + currentOrderNumber);

        // Wait for the options dialog to appear
        commonUtils.waitForMilliseconds(2000);

        // Get all option elements
        Locator allOptions = page.getByLocator(".options .option");

        // Get count of options
        int optionCount = allOptions.count();

        boolean foundAndClicked = false;

        // Iterate through all options
        for (int i = 0; i < optionCount; i++) {
            Locator option = allOptions.nth(i);

            // Get the text from the option-left-value span
            Locator leftValue = option.locator(".option-left-value");
            String optionText = leftValue.textContent();

            if (optionText != null) {
                // Remove &nbsp; entities and actual non-breaking space characters, then normalize all spaces
                // The browser converts &nbsp; to Unicode character \u00A0, so we need to handle both
                String normalizedText = optionText.replace("&nbsp;", " ")           // Handle HTML entity
                        .replace('\u00A0', ' ')            // Handle actual non-breaking space character
                        .replaceAll("\\s+", " ")           // Collapse multiple spaces to single space
                        .trim();

                // Check if this option contains the current order number
                // The format is like: "0001 01 05/06/2026 19:20:34 EUR 5.60 FC"
                // We need to match the order number part (e.g., "01" matches order number "01")
                boolean matches = doesOptionMatchOrderNumber(normalizedText, currentOrderNumber);
                if (matches) {
                    LoggerHelper.info("Found matching option at index " + i + ": " + normalizedText);
                    ActionHelper.waitAndClick(new McdLocator(option), "Click on current order number " + currentOrderNumber);
                    foundAndClicked = true;
                    break;
                }
            }
        }

        if (!foundAndClicked) {
            LoggerHelper.error("Could not find option matching order number: " + currentOrderNumber);
            throw new AssertionError("No reprint receipt option found for order number: " + currentOrderNumber);
        }
    }

    /**
     * Extracts the numeric order number from the full order string.
     * Converts "Order #101" to "01" (last 2 digits)
     *
     * @param fullOrderNumber the full order string (e.g., "Order #101")
     * @return the extracted 2-digit order number (e.g., "01")
     */
    private String extractOrderNumberFromFullString(String fullOrderNumber) {
        if (fullOrderNumber == null || fullOrderNumber.isEmpty()) {
            return "";
        }

        // Extract numeric part from "Order #101" format
        String numericPart = fullOrderNumber.replaceAll("[^0-9]", "");

        if (numericPart.isEmpty()) {
            return "";
        }

        // Get last 2 digits (e.g., "101" -> "01")
        if (numericPart.length() >= 2) {
            return numericPart.substring(numericPart.length() - 2);
        } else {
            // Pad with zero if only 1 digit
            return String.format("%02d", Integer.parseInt(numericPart));
        }
    }

    /**
     * Checks if the option text matches the expected order number.
     * The option format is: "0001 01 05/06/2026 19:20:34 EUR 5.60 FC"
     * We need to extract and match the order number (second field after first space-separated group).
     *
     * @param optionText  the full text from the option
     * @param orderNumber the order number to match (e.g., "01")
     * @return true if the option matches the order number
     */
    private boolean doesOptionMatchOrderNumber(String optionText, String orderNumber) {
        if (optionText == null || optionText.isEmpty() || orderNumber == null || orderNumber.isEmpty()) {
            return false;
        }

        // Split by spaces and get the second field (index 1)
        // Format: "0001 01 05/06/2026 19:20:34 EUR 5.60 FC"
        //          [0]  [1] [2]       [3]      [4]  [5]  [6]
        String[] parts = optionText.split("\\s+");

        if (parts.length >= 2) {
            String optionOrderNumber = parts[1]; // This should be "01", "02", etc.
            return optionOrderNumber.equals(orderNumber);
        }

        return false;
    }

    /**
     * Clears the report file to prevent data from being appended from previous receipts.
     * Gets the report path from properties and clears the file before reprinting.
     * If the file doesn't exist, this method does nothing (no error).
     */
    private void clearReportFile() {
        String reportPath = prop.getProperty("pos.reportPath");

        // Fallback to default path if property is not configured
        if (reportPath == null || reportPath.trim().isEmpty()) {
            LoggerHelper.warning("Property 'pos.reportPath' not found in configuration.");
            return;
        }

        java.io.File reportFile = new java.io.File(reportPath);

        if (reportFile.exists()) {
            try {
                // Clear the file by creating a new empty file (overwrites existing content)
                java.io.FileWriter writer = new java.io.FileWriter(reportFile, false); // false = overwrite mode
                writer.close();
            } catch (java.io.IOException e) {
                LoggerHelper.warning("Could not clear report file: " + reportPath + ". Error: " + e.getMessage());
            }
        } else {
            LoggerHelper.info("Report file does not exist yet, no need to clear: " + reportPath);
        }
    }

    /**
     * Reads the saved report file and extracts tax value.
     * The report path is fetched from the properties file using the key "pos.reportPath".
     *
     * @return Tax value as String (e.g., "0.26"), or null if file not found or parsing failed
     */
    public String readTaxInfoFromReport() {
        String reportPath = prop.getProperty("pos.reportPath");

        // Validate report path
        if (reportPath == null || reportPath.trim().isEmpty()) {
            LoggerHelper.warning("Property 'pos.reportPath' not found in configuration.");
            return null;
        }

        java.io.File reportFile = new java.io.File(reportPath);

        if (!reportFile.exists()) {
            LoggerHelper.error("Report file not found at: " + reportPath);
            return null;
        }

        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(reportFile))) {
            String line;
            String headerLine = null;
            String taxDataLine = null;

            while ((line = reader.readLine()) != null) {
                String trimmedLine = line.trim();

                // Look for the header line containing "TAX%", "AMOUNT", "TAX"
                if (headerLine == null && trimmedLine.contains("TAX%") && trimmedLine.contains("AMOUNT") && trimmedLine.contains("TAX")) {
                    headerLine = line;
                    LoggerHelper.info("Found tax header line: " + headerLine);
                    continue;
                }

                // Look for the data line containing "INCL. TAX:"
                if (headerLine != null && taxDataLine == null && trimmedLine.contains("INCL. TAX:")) {
                    taxDataLine = line;
                    LoggerHelper.info("Found tax data line: " + taxDataLine);
                    break; // Found both lines, no need to continue
                }
            }

            if (headerLine == null || taxDataLine == null) {
                LoggerHelper.error("Could not find required tax information lines in the report");
                return null;
            }

            // Parse the tax data line
            String taxValue = parseTaxValueFromLine(taxDataLine);

            if (taxValue != null) {
                LoggerHelper.info("Successfully extracted tax value: " + taxValue);
            }

            return taxValue;

        } catch (java.io.IOException e) {
            LoggerHelper.error("Error reading report file: " + e.getMessage());
            return null;
        }
    }

    /**
     * Parses the tax data line to extract the tax value.
     * Expected format: "INCL. TAX:  13.50%       2.20      0.26"
     *
     * @param taxDataLine the line containing tax data
     * @return Tax value as String (e.g., "0.26"), or null if parsing failed
     */
    private String parseTaxValueFromLine(String taxDataLine) {
        try {
            // Remove "INCL. TAX:" prefix and split by whitespace
            String dataOnly = taxDataLine.replaceFirst("(?i)INCL\\.?\\s*TAX:\\s*", "").trim();

            // Split by one or more whitespace characters
            String[] parts = dataOnly.split("\\s+");

            if (parts.length < 3) {
                LoggerHelper.error("Tax data line does not have enough parts. Expected at least 3, found: " + parts.length);
                return null;
            }

            // Extract tax value (third part)
            // parts[0] = "13.50%" (tax percentage)
            // parts[1] = "2.20"   (amount)
            // parts[2] = "0.26"   (tax value) <- this is what we need
            String taxValue = parts[2];

            return taxValue;

        } catch (Exception e) {
            LoggerHelper.error("Error parsing tax data line: " + e.getMessage());
            return null;
        }
    }


    /**
     * Calculates and stores the expected tax for later validation.
     * Similar to generateExpectedProdWithPackaging - stores value internally.
     *
     * @param productName   The product name to look up in names-db.xml (e.g., "Big Mac", "Side Salad")
     * @param packagingType The packaging type ("BYO", "SingleUse", or "Reusable")
     * @param tenderType    The tender type ("EATIN" or "TAKEOUT") to determine packaging fee and price code
     * @param category      The product category (e.g., "Sandwich", "Drinks") for packaging fee lookup
     */
    public void calculateTaxWithPackaging(String productName, String packagingType, String tenderType, String category) {
        expectedTax = commonUtils.calculateTaxWithPackaging(productName, packagingType, tenderType, category);
        if (expectedTax != null) {
            LoggerHelper.info("Expected tax calculated and stored: " + expectedTax);
        } else {
            LoggerHelper.error("Failed to calculate expected tax");
        }
    }

    /**
     * Validates the stored expected tax against stored actual tax.
     * Similar to validateSalesPanel - compares stored values.
     * Call calculateTaxWithPackaging() first, then generateReprintReceipt(), then this method.
     */
    public void validateTax() {
        if (expectedTax == null) {
            LoggerHelper.error("Expected tax not set. Call calculateTaxWithPackaging() first.");
            return;
        }

        if (actualTaxValue == null) {
            LoggerHelper.error("Actual tax not set. Call generateReprintReceipt() (which reads receipt) first.");
            return;
        }

        if (actualTaxValue.trim().isEmpty()) {
            LoggerHelper.error("Actual tax value is empty");
            return;
        }

        try {
            BigDecimal actualTax = new BigDecimal(actualTaxValue.trim());

            // Compare with tolerance of 0.01 for rounding differences
            BigDecimal tolerance = new BigDecimal("0.01");
            BigDecimal difference = expectedTax.subtract(actualTax).abs();

            boolean isMatch = difference.compareTo(tolerance) <= 0;

            if (isMatch) {
                LoggerHelper.pass("Tax validation PASSED - Expected: " + expectedTax + ", Actual: " + actualTax + ", Difference: " + difference);
                // Clear the stored values after successful validation
                expectedTax = null;
                actualTaxValue = null;
            } else {
                LoggerHelper.error("Tax validation FAILED - Expected: " + expectedTax + ", Actual: " + actualTax + ", Difference: " + difference + " (exceeds tolerance of " + tolerance + ")");
            }

        } catch (NumberFormatException e) {
            LoggerHelper.error("Invalid actual tax value format: " + actualTaxValue);
        }
    }
    public void clickModifyOrder(){
        McdLocator modifyOrderButton = new McdLocator(page.getByLocator(prop.getProperty("pos.modifyOrderButton")));
        ActionHelper.waitForSpecifiedVisibility(modifyOrderButton, "Modify Order button is Visible", true, 0);
        ActionHelper.waitAndClick(modifyOrderButton, "Clicked on Modify Order");
        LoggerHelper.info("Clicked on Modify Order button");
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
