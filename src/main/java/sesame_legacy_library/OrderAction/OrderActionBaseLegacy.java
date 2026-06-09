package sesame_legacy_library.OrderAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IOrderAction;

import java.util.Properties;

/**
 * Legacy-specific implementation of IOrderAction.
 * Fully independent from sesame_library — no inheritance from OrderActionBase.
 */
public class OrderActionBaseLegacy implements IOrderAction {

    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;

    public OrderActionBaseLegacy(Properties prop, String market) {
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }

    public void mealSelection(String menu, String size, String product, String drink) {
        if (menu == null || menu.trim().isEmpty()) {
            LoggerHelper.error("Menu must not be null or empty.");
        }
        if (size == null || size.trim().isEmpty()) {
            LoggerHelper.error("Size must not be null or empty.");
        }
        if (product == null || product.trim().isEmpty()) {
            LoggerHelper.error("Product must not be null or empty.");
        }
        if (drink == null || drink.trim().isEmpty()) {
            LoggerHelper.error("Drink must not be null or empty.");
        }

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.menu", menu.trim()))), "Select Menu");
        LoggerHelper.info("Menu selected: " + menu);
        commonUtils.waitForMilliseconds(1000);

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.size", size.trim()))), "Select Meal Size");
        LoggerHelper.info("Meal size selected: " + size);

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.product", product.trim()))), "Select item");
        LoggerHelper.info("Product selected: " + product);

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.drink", drink.trim()))), "Select Drink");
        LoggerHelper.info("Meal selected successfully with drink: " + drink);
    }

    public void clearChoiceSelected(String choice) {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("pos.clearChoice"))), "Clear Choice", 3000);
        LoggerHelper.info("Clicked on Clear Choice for: " + choice);
    }

    public void drinkSelection(String drink) {
        if (drink == null || drink.trim().isEmpty()) {
            LoggerHelper.error("Drink must not be null or empty.");
        }

        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.drink", drink.trim()))), "Selected drink: " + drink, 3000);
        commonUtils.waitForMilliseconds(500);
        LoggerHelper.info("Drink selected successfully: " + drink);
    }

    public void productSelection(String menu, String quantity, String product, String choiceQty, String choice) {
        commonUtils.waitForMilliseconds(500);
        if (menu != null && !menu.trim().isEmpty()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.menu", menu))), "Select Menu");
            LoggerHelper.info("Menu selected");
        }

        if (quantity != null && !quantity.trim().isEmpty()) {
            for (char digit : quantity.toCharArray()) {
                commonUtils.waitForMilliseconds(1000);
                String d = String.valueOf(digit);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.quantity", d))), "Quantity button: " + d);
                LoggerHelper.info("Clicked quantity digit: " + d);
            }
        }
        commonUtils.waitForMilliseconds(500);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.product", product))), "Select item");
        LoggerHelper.info("Product selected successfully");

        if (choiceQty != null && !choiceQty.trim().isEmpty()) {
            for (char digit : choiceQty.toCharArray()) {
                String d = String.valueOf(digit);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.quantity", d))), "Choice Qty button: " + d);
                LoggerHelper.info("Clicked choiceQty digit: " + d);
            }
        }

        if (choice != null && !choice.trim().isEmpty()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.choice", choice))), "Select Choice");
            LoggerHelper.info("Choice selected successfully");
        }
    }

    @Override
    public void selectProductWithoutSubProductORChoices(String productName) {
        String buttonId = "(//h2[text()='" + productName + "'])[1]";
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(buttonId)), "Selected: " + productName, 3000);
    }

    public void selectProduct(String menu, String quantity, String product, String choiceQty, String choice) {
        commonUtils.waitForMilliseconds(500);
        if (menu != null && !menu.trim().isEmpty()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.menu", menu))), "Select Menu");
            LoggerHelper.info("Menu selected");
        }

        if (quantity != null && !quantity.trim().isEmpty()) {
            for (char digit : quantity.toCharArray()) {
                commonUtils.waitForMilliseconds(1000);
                String d = String.valueOf(digit);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.quantity", d))), "Quantity button: " + d);
                LoggerHelper.info("Clicked quantity digit: " + d);
            }
        }
        commonUtils.waitForMilliseconds(500);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.product", product))), "Select item");
        LoggerHelper.info("Product selected successfully");

        if (choiceQty != null && !choiceQty.trim().isEmpty()) {
            for (char digit : choiceQty.toCharArray()) {
                String d = String.valueOf(digit);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.quantity", d))), "Choice Qty button: " + d);
                LoggerHelper.info("Clicked choiceQty digit: " + d);
            }
        }

        if (choice != null && !choice.trim().isEmpty()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.choice", choice))), "Select Choice");
            LoggerHelper.info("Choice selected successfully");
        }
    }

    public void selectCOD(String codType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.cod", codType ))), "COD Button");
        LoggerHelper.info("Clicked on COD button");
    }
    /**
     * Make-A-Meal — evmType + product only (no sideItem, no sideChoice, no productType).
     * e.g. makeAMeal("EVM", "MED_FRIES_EVM")
     */
    @Override
    public void makeAMeal(String evmType, String product) {
        makeAMeal(evmType, product, null, null, null);
    }

    /**
     * Make-A-Meal — with sideChoice only (most common 3-param case), no sideItem or productType.
     * e.g. makeAMeal("EVM", "MED_FRIES_EVM", "Medium_Coke_Zero_")
     */
    @Override
    public void makeAMeal(String evmType, String product, String sideChoice) {
        makeAMeal(evmType, product, null, sideChoice, null);
    }

    /**
     * Make-A-Meal — with sideItem + sideChoice, no productType.
     * e.g. makeAMeal("EVM", "MED_FRIES_EVM", "Ketchup", "Medium_Coke_Zero_")
     */
    @Override
    public void makeAMeal(String evmType, String product, String sideItem, String sideChoice) {
        makeAMeal(evmType, product, sideItem, sideChoice, null);
    }

    /**
     * Make-A-Meal — full call with all parameters.
     *
     * @param evmType     EVM size/type (e.g. "EVM")
     * @param product     First product (e.g. "MED_FRIES_EVM")
     * @param sideItem    sideItem/sauce (e.g. "Ketchup"). {@code null} to skip.
     * @param sideChoice  Second product / drink (e.g. "Medium_Coke_Zero_"). {@code null} to skip.
     * @param productType Floating screen type for sideChoice (e.g. "Primary"). {@code null} to skip.
     */
    @Override
    public void makeAMeal(String evmType, String product, String sideItem, String sideChoice, String productType) {
        // Select EVM type
        String evmKey = evmType.trim().replace(" ", "_");
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.evmMeal", evmKey))),
                "Select EVM type: " + evmType);
        LoggerHelper.info("EVM type selected: " + evmType);
        commonUtils.waitForMilliseconds(500);

        // Select first product
        String product1Key = product.trim().replace(" ", "_");
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.product", product1Key))),
                "Select product: " + product);
        LoggerHelper.info("Product selected: " + product);
        commonUtils.waitForMilliseconds(2000);

        if (sideItem != null && !sideItem.trim().isEmpty()) {
            String dipKey = sideItem.trim().replace(" ", "_");
            ActionHelper.waitAndClick(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.sideItem", dipKey))),
                    "Select sideItem: " + sideItem);
            LoggerHelper.info("sideItem selected: " + sideItem);
        } else {
            LoggerHelper.info("No sideItem required — makeAMeal flow complete");
        }

        // Select side choice (second product / drink) — optional
        if (sideChoice != null && !sideChoice.trim().isEmpty()) {
            String evmSide = sideChoice.trim().replace(" ", "_");
            ActionHelper.waitAndClick(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.evmDrink", evmSide))),
                    "Select sideChoice: " + sideChoice);
            LoggerHelper.info("sideChoice selected: " + sideChoice);
            commonUtils.waitForMilliseconds(500);
        } else {
            LoggerHelper.info("No sideChoice provided — skipping");
        }
        // Extra wait before floating screen check
        commonUtils.waitForMilliseconds(500);

        // Handle floating screen for sideChoice if visible
        boolean floatingScreenVisible = ActionHelper.checkForElementVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("pos.floatingScreenTab"))), 3000);

        if (floatingScreenVisible) {
            LoggerHelper.info("Floating screen detected after sideChoice selection");
            if (productType != null && !productType.trim().isEmpty()) {
                String typeKey = productType.trim().replace(" ", "_");
                ActionHelper.waitAndClick(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.customizeTypeFloat", typeKey))),
                        "Select product type from floating screen: " + productType);
                LoggerHelper.info("Product type selected: " + productType);
                commonUtils.waitForMilliseconds(500);
            } else {
                LoggerHelper.info("Floating screen visible but no productType provided — skipping type selection");
            }
            boolean closeButtonVisible2 = ActionHelper.checkForElementVisibility(
                    new McdLocator(page.getByLocator(prop.getProperty("pos.closeFloatingScreen"))), 2000);
            if (closeButtonVisible2) {
                ActionHelper.waitAndClick(
                        new McdLocator(page.getByLocator(prop.getProperty("pos.closeFloatingScreen"))),
                        "Close floating screen");
                LoggerHelper.info("Floating screen closed");
                commonUtils.waitForMilliseconds(500);
            } else {
                LoggerHelper.info("Floating screen close button no longer visible (auto-closed after type selection)");
            }
        } else {
            LoggerHelper.info("No floating screen — proceeding");
        }

        LoggerHelper.info("makeAMeal complete → evmType=" + evmType
                + ", product=" + product + ", sideItem=" + sideItem
                + ", sideChoice=" + sideChoice + ", productType=" + productType);
    }

    @Override
    public void selectCategory(String category) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))), "Category: " + category);
    }

    @Override
    public void selectDaypart(String daypart) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.lunch", daypart))), "Daypart: " + daypart);
    }

    @Override
    public void productQuantity(String number) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.productQty", number))), "Qty: " + number);
    }

    @Override
    public void selectSize(String size) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.size", size))), "Size: " + size);
    }

    @Override
    public void selectSubProductORChoices() { /* Legacy stub */ }

    @Override
    public void handleDrinkSelection() { /* Legacy stub */ }

    @Override
    public void handleToyWithDrinkSelection() { /* Legacy stub */ }

    @Override
    public void validateErrorIconBasedOnCookieCount() { /* Legacy stub */ }

    @Override
    public void validateSuccessIconAfterCookieSelection() { /* Legacy stub */ }

    @Override
    public String selectRandomProduct(String menuCategory, String dayPart, String quantity, String size) { return ""; }

    @Override
    public String selectRandomProduct(String menuCategory) { return ""; }

    @Override
    public String selectRandomProduct(String menuCategory, String dayPart) { return ""; }

    @Override
    public String selectRandomProduct(String menuCategory, String dayPart, String quantity) { return ""; }

    @Override
    public void validateProductOutage() { /* Legacy stub */ }

    @Override
    public void selectPromoProductFromSalesPanel(String text) { /* Legacy stub */ }

    @Override
    public void completeMissingMealItems(String drink) { /* Legacy stub */ }

    @Override
    public void clearSelectedChoice() { /* Legacy stub */ }

    @Override
    public void removeMealItemFromChoice(String productName) { /* Legacy stub */ }

    @Override
    public void validateCategoryVisible(String category, boolean isVisible) { /* Legacy stub */ }

    @Override
    public void clickRemoveDrinkButton() { /* Legacy stub */ }

    @Override
    public void selectFriesSize(String size) { /* Legacy stub */ }

    @Override
    public void validateContinueToPaymentButtonDisplayedAndTableTagNotVisible() { /* Legacy stub */ }

    @Override
    public void selectDrinkCategory(String categoryName) { /* Legacy stub */ }

    @Override
    public void selectDrinkForMeal(String drinkName) { /* Legacy stub */ }

    @Override
    public void validateDefaultSizeSelected() { /* Legacy stub */ }

    @Override
    public void selectCafeDrinkSize(String size) { /* Legacy stub */ }

    @Override
    public void validateDrinkSizeChanged(String expectedDrinkWithSize) { /* Legacy stub */ }

    @Override
    public void orderProgressPopUpMSG() { /* Legacy stub */ }

    @Override
    public void clearHappyMealSelection() { /* Legacy stub */ }

    @Override
    public void validateLaneSelectionPopupNotDisplayed() { /* Legacy stub */ }

    @Override
    public void validateOrderTakingScreenWithProduct(String productName) { /* Legacy stub */ }

    @Override
    public void validateItemNotAddedAsMeal(String productName) { /* Legacy stub */ }

    @Override
    public void validateDrinkSelectionPanelDisplayed() { /* Legacy stub */ }

    @Override
    public void clickMakeAMeal() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Make a Meal");
    }

    @Override
    public void selectDrinkOption() { /* Legacy stub */ }

    @Override
    public void selectDrinkToCustomize(String drinkName) { /* Legacy stub */ }

    @Override
    public void selectSideChoice(String productName) { /* Legacy stub */ }

    @Override
    public void selectNoSauceOption() { /* Legacy stub */ }

    @Override
    public void removeHoneyMustardSauceAndValidate() { /* Legacy stub */ }

    @Override
    public void selectDrinkRemainderAlert() { /* Legacy stub */ }

    @Override
    public void select10pcNuggetsMeal() { /* Legacy stub */ }

    @Override
    public void selectDrink() { /* Legacy stub */ }

    @Override
    public void selectValidDrinkForMeal(String drink) { /* Legacy stub */ }

    @Override
    public void validateUpdatedSizeProductInOrderList() { /* Legacy stub */ }

    @Override
    public void validateDrinkIsChargedSeparately() { /* Legacy stub */ }

    @Override
    public void selectMealWithoutChoice(String productName) { /* Legacy stub */ }

    @Override
    public void missingItemAlert() { /* Legacy stub */ }

    @Override
    public void removeDrink() { /* Legacy stub */ }

    @Override
    public void selectHappyMealDrink(String drinkName) { /* Legacy stub */ }

    @Override
    public void selectChickenMenu() { /* Legacy stub */ }

    @Override
    public void selectChickenNuggetsMenu() { /* Legacy stub */ }

    @Override
    public void sauceHoneyMustardPacket() { /* Legacy stub */ }

    @Override
    public void selectHappyMeal() { /* Legacy stub */ }

    @Override
    public void selectHamburgerHappyMeal() { /* Legacy stub */ }

    @Override
    public void selectToyButton() { /* Legacy stub */ }

    @Override
    public void selectChocolateMilk() { /* Legacy stub */ }

    @Override
    public void selectFirstItemFromOrderList() { /* Legacy stub */ }

    @Override
    public void clickRemoveMealButton() { /* Legacy stub */ }

    @Override
    public void selectProductFromOrderItemList(String productName) { /* Legacy stub */ }

    @Override
    public void clickAddAndSelectButter() { /* Legacy stub */ }

    @Override
    public void clickRemoveItemAndValidateMessage() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Remove Item");
    }

    @Override
    public void selectBigMac() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bigMac"))), "Big Mac");
    }

    @Override
    public void selectCoke() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.coke"))), "Coke");
    }

    @Override
    public void selectChickenMcNuggets() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ChickenMcNuggets"))), "Chicken McNuggets");
    }

    @Override
    public void clickRemoveItemButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Remove Item");
    }

    @Override
    public void voidItem(String productName) { /* Legacy stub */ }

    @Override
    public void voidItem(String productName, String quantity) { /* Legacy stub */ }

    @Override
    public void validateSalesPanelWithVoidItems() { /* Legacy stub */ }

    @Override
    public void validateVoidedItemNotDisplayedOnRecall(String productName) { /* Legacy stub */ }

    @Override
    public void promoItem(String text, String quantity) { /* Legacy stub */ }

    @Override
    public void clickPromoItemsButton() { /* Legacy stub */ }

    @Override
    public void selectFirstPromoItemList() { /* Legacy stub */ }

    @Override
    public void validatePromoPriceTag() { /* Legacy stub */ }

    @Override
    public void promotionItemOnSalesPanel(String number, String productName) { /* Legacy stub */ }

    @Override
    public void validateMainMenuButtonWithPromoOrderBtn() { /* Legacy stub */ }

    @Override
    public void validatePromoItemModel(int numberOfItemOnSalesPanel) { /* Legacy stub */ }

    @Override
    public void selectAndValidatePromoItem(String productName) { /* Legacy stub */ }

    @Override
    public void validateSelectedPromoItemOnSalesPanel(String quantity) { /* Legacy stub */ }

    @Override
    public void validatePromoItemNotRemoved() { /* Legacy stub */ }

    @Override
    public void validateInvalidActionPromoPopupAndClickOk() { /* Legacy stub */ }

    @Override
    public void validatePromoItemUnmarkingUpdatesPrice(String number, String productName) { /* Legacy stub */ }

    @Override
    public void validatePromoItemWithZeroPricePopup() { /* Legacy stub */ }

    @Override
    public void selectBigMacMealWithQuantity(int quantity){}

    @Override
    public void selectSaladChoice(String choice) {
        if (choice == null || choice.trim().isEmpty()) {
            LoggerHelper.warning("Salad choice is null/empty; skipping selection.");
            return;
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.choice", choice.trim()))), "Select Choice");
        LoggerHelper.info("Choice for salad selected successfully");
    }
}

