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

    public ScreenActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing ScreenActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Validates all items in the sales panel against an expected line of text.
     * This method waits 5 seconds for the sales panel to fully update with flex packaging
     * details (as the UI initially shows "1 Box - package choice" before updating to the actual
     * packaging type). It then extracts all non-voided order items, normalizes the text, and
     * compares against the expected line. The validation allows items to appear in any order.
     * @param expectedLine the expected sales panel content as a comma-separated string
     */
    public void validateSalesPaneLAll(String expectedLine) {
        // On Sales panel once we select the product, it is taking few seconds to update the flex packaging fee details. Initially it shows as 1 Box- package choice.
        // After few seconds it updates the default package say SingleUnit, Reusable or BYO. This wait is needed.
        commonUtils.waitForMilliseconds(5000);
        Locator items = page.getByLocator(".order-panel .order-item:not(.void-line)");
        List<String> actualItems = items.allTextContents().stream().map(text -> text.toLowerCase().replaceAll("\\s+", " ") // normalize spaces
                .replaceAll("/\\w+", "") // remove /md, /lg etc
                .trim()).toList();

        String actualLine = String.join(", ", actualItems);

        LoggerHelper.info("Expected items : " + expectedLine);
        LoggerHelper.info("Actual items : " + actualLine);
        LoggerHelper.info("Actual items list size: " + actualItems.size());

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

        // Check if actualLine has commas (items properly separated) or just spaces (all in one element)
        if (actualLine.contains(",")) {
            // Items are properly separated with commas
            for (String item : actualLine.split(",")) {
                String normalized = item.trim().replace('\u00A0', ' ').toLowerCase().replaceAll("\\s+", " ").trim();
                if (!normalized.isEmpty()) {
                    actualItemsSet.add(normalized);
                    LoggerHelper.info("Actual normalized item: [" + normalized + "]");
                }
            }
        } else {
            // All items came as one string - split by multiple spaces (item separator)
            // The actual items are separated by multiple spaces, so split by 2+ spaces
            String normalizedActual = actualLine.trim().replace('\u00A0', ' ').toLowerCase().replaceAll("\\s{2,}", "###SPLIT###");

            String[] parts = normalizedActual.split("###SPLIT###");

            for (String item : parts) {
                String normalized = item.replaceAll("\\s+", " ").trim();
                if (!normalized.isEmpty()) {
                    actualItemsSet.add(normalized);
                    LoggerHelper.info("Actual normalized item (split by multiple spaces): [" + normalized + "]");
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
     * Normalizes sales panel text for comparison.
     * Performs the following normalizations:
     * - Replaces non-breaking spaces (U+00A0) with regular spaces
     * - Converts to lowercase
     * - Removes commas (to ignore delimiter differences)
     * - Collapses multiple spaces into single spaces
     * - Trims leading and trailing whitespace
     * @param value the text to normalize
     * @return normalized text, or empty string if input is null
     */
    private String normalizeSalesPanelLine(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\u00A0', ' ')     // normalize non-breaking space from UI text
                .toLowerCase().replace(",", " ")         // ignore delimiter differences in UI rendering
                .replaceAll("\\s+", " ").trim();
    }

    /**
     * Validates the sales panel display for flex packaging orders.
     * This method fetches the packaging fee from product-db.xml based on the packaging type,
     * tender type, and product category, then constructs the expected sales panel string and
     * validates it against the actual display. For BYO (Bring Your Own) packaging with price
     * reduction, a minus sign is prefixed to the fee.
     *
     * The validation allows items to appear in any order on the sales panel.
     * Supports comma-separated products in productDisplayName, e.g., "Side Salad,balsam dressing"
     * with corresponding comma-separated prices, e.g., "2.90," (empty means no price for that item)
     *
     * @param quantity the quantity of items ordered (defaults to "1" if null or empty)
     * @param packagingType the type of packaging (e.g., "SingleUse", "Reusable", "BYO")
     * @param tenderType the tender type ("EatIn" or "TakeOut") which determines the price code
     * @param productDisplayName the display name of the product(s), comma-separated if multiple
     * @param productPrice the price of the product(s), comma-separated if multiple (empty for no price)
     * @param packagingDisplayName the display name of the packaging option
     * @param category the product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
     * @throws AssertionError if packaging fee is not found in product-db.xml
     */
    public void validateFlexPackagingSalesPanel(String quantity, String packagingType, String tenderType, String productDisplayName, String productPrice, String packagingDisplayName, String category) {
        BigDecimal packagingFee = commonUtils.getPackagingFeePrice(packagingType, tenderType, category);
        if (packagingFee == null) {
            throw new AssertionError("Packaging fee not found in product-db.xml for packagingType='" + packagingType + "', tenderType='" + tenderType + "', category='" + category + "'");
        }

        String normalizedQuantity = (quantity == null || quantity.trim().isEmpty()) ? "1" : quantity.trim();
        boolean addMinus = isByoPackaging(packagingType) && commonUtils.isPackagingFeeReduction(packagingType, tenderType, category);
        String signPrefix = addMinus ? "-" : "";
        String feeValue = packagingFee.setScale(2, RoundingMode.HALF_UP).toPlainString();

        StringBuilder expectedSalesPanel = new StringBuilder();

        // Handle multiple products if comma-separated
        if (productDisplayName != null && productDisplayName.contains(",")) {
            String[] products = productDisplayName.split(",");
            String[] prices = productPrice != null ? productPrice.split(",", -1) : new String[0];

            // Add each product with its price
            for (int i = 0; i < products.length; i++) {
                if (i > 0) expectedSalesPanel.append(", ");
                expectedSalesPanel.append(normalizedQuantity).append(" ").append(products[i].trim());
                // Add price only if it exists and is not empty
                if (i < prices.length && prices[i] != null && !prices[i].trim().isEmpty()) {
                    expectedSalesPanel.append(" ").append(prices[i].trim());
                }
            }
        } else {
            // Single product
            expectedSalesPanel.append(normalizedQuantity).append(" ").append(productDisplayName).append(" ").append(productPrice);
        }

        // Add packaging line
        expectedSalesPanel.append(", ").append(normalizedQuantity).append(" ").append(packagingDisplayName).append(" ").append(signPrefix).append(feeValue);

        LoggerHelper.info("Fetched packaging fee from product-db.xml: " + feeValue + " [packagingType=" + packagingType + ", tenderType=" + tenderType + ", category=" + category + ", addMinus=" + addMinus + "]");
        LoggerHelper.info("Expected sales panel string: " + expectedSalesPanel);

        validateSalesPaneLAll(expectedSalesPanel.toString());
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
