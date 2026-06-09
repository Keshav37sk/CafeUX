package helperMethods.interfaces;


import java.util.List;

/**
 * Interface defining the contract for Order Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently,
 * ensuring zero coupling between the two libraries.
 */
public interface IOrderAction {

    default void productSelection(String menu, String quantity, String product, String choiceQty, String choice) {
    }

    default void productSelection(String menu) {
    }

    void selectProductWithoutSubProductORChoices(String productName);

    default void selectProduct(String productName, String menuCategory, String dayPart, String quantity, String size) {
    }

    default void selectProduct(String productName, String menuCategory) {
    }

    default void selectProduct(String productName, String menuCategory, String dayPart) {
    }

    default void selectProduct(String productName, String menuCategory, String dayPart, String quantity) {
    }

    void selectCategory(String category);

    void selectDaypart(String daypart);

    void productQuantity(String number);

    void selectSize(String size);

    void selectSubProductORChoices();

    void handleDrinkSelection();

    void handleToyWithDrinkSelection();

    void validateErrorIconBasedOnCookieCount();

    void validateSuccessIconAfterCookieSelection();

    String selectRandomProduct(String menuCategory, String dayPart, String quantity, String size);

    String selectRandomProduct(String menuCategory);

    String selectRandomProduct(String menuCategory, String dayPart);

    String selectRandomProduct(String menuCategory, String dayPart, String quantity);

    void validateProductOutage();

    void selectPromoProductFromSalesPanel(String text);

    void completeMissingMealItems(String drink);

    void clearSelectedChoice();

    void removeMealItemFromChoice(String productName);

    void validateCategoryVisible(String category, boolean isVisible);

    void clickRemoveDrinkButton();

    void selectFriesSize(String size);

    void validateContinueToPaymentButtonDisplayedAndTableTagNotVisible();

    void selectDrinkCategory(String categoryName);

    void selectDrinkForMeal(String drinkName);

    void validateDefaultSizeSelected();

    void selectCafeDrinkSize(String size);

    void validateDrinkSizeChanged(String expectedDrinkWithSize);

    void orderProgressPopUpMSG();

    void clearHappyMealSelection();

    void validateLaneSelectionPopupNotDisplayed();

    void validateOrderTakingScreenWithProduct(String productName);

    void validateItemNotAddedAsMeal(String productName);

    void validateDrinkSelectionPanelDisplayed();

    void clickMakeAMeal();

    void selectDrinkOption();

    void selectDrinkToCustomize(String drinkName);

    void selectSideChoice(String productName);

    void selectNoSauceOption();

    void removeHoneyMustardSauceAndValidate();

    void selectDrinkRemainderAlert();

    void select10pcNuggetsMeal();

    void selectDrink();

    void selectValidDrinkForMeal(String drink);

    void validateUpdatedSizeProductInOrderList();

    void validateDrinkIsChargedSeparately();

    void selectMealWithoutChoice(String productName);

    void missingItemAlert();

    void removeDrink();

    void selectHappyMealDrink(String drinkName);

    void selectChickenMenu();

    void selectChickenNuggetsMenu();

    void sauceHoneyMustardPacket();

    void selectHappyMeal();

    void selectHamburgerHappyMeal();

    void selectToyButton();

    void selectChocolateMilk();

    void selectFirstItemFromOrderList();

    void clickRemoveMealButton();

    void selectProductFromOrderItemList(String productName);

    void clickAddAndSelectButter();

    void clickRemoveItemAndValidateMessage();

    void selectBigMac();

    void selectCoke();

    void selectChickenMcNuggets();

    void clickRemoveItemButton();

    void voidItem(String productName);

    void voidItem(String productName, String quantity);

    void validateSalesPanelWithVoidItems();

    void validateVoidedItemNotDisplayedOnRecall(String productName);

    void promoItem(String text, String quantity);

    void clickPromoItemsButton();

    void selectFirstPromoItemList();

    void validatePromoPriceTag();

    void promotionItemOnSalesPanel(String number, String productName);

    void validateMainMenuButtonWithPromoOrderBtn();

    void validatePromoItemModel(int numberOfItemOnSalesPanel);

    void selectAndValidatePromoItem(String productName);

    void validateSelectedPromoItemOnSalesPanel(String quantity);

    void validatePromoItemNotRemoved();

    void validateInvalidActionPromoPopupAndClickOk();

    void validatePromoItemUnmarkingUpdatesPrice(String number, String productName);

    void validatePromoItemWithZeroPricePopup();

    default void missingItemAlertForHappyMeal() {

    }

    default void selectHappyMealDrinks(String drinkName, String drinkType) {

    }

    default void selectBigMacMealWithQuantity(int quantity) {

    }

    default void clearChoiceSelected(String choice) {

    }

    default void mealSelection(String menu, String size, String product, String drink) {
    }

    default void drinkSelection(String drink) {
    }

    default void selectProduct(String productName){

    }

    default void selectTempType(String tempType) {}

    default void selectFlavor(String flavorName) {}

    default void selectPremiumRoastCoffee(){}

    default void selectSweetSize(String size) {}

    default void makeMeal(){}

    default void validateOrderLineItems(List<String> itemNames) {}

    default void selectHappyMealDrink(String drinkName, String drinkType) {}

    default void validateQuantityResetAfterProductSelection() {}

    default void getProductPriceAfterDrinkSelectionAndValidate() {}

    default void selectDrinkSize(String size) {}

    default void incrementChoice(String Sauce) {}

    default void decrementChoice(String Sauce) {}

    default void selectQuarterPounderWithCheese() {}

    default void validateNoReminderAlertDisplayed() {}

    default void clickOnReplaceButtonForSides() {}

    default void validateProductCountConsistencyBetweenDayparts(String daypart1, String daypart2) {}

    default void clickOnVoidOrder(){}

    default void selectSaladChoice(String choice) {}

    default void selectItemsForPromo(String... itemNames){}

    default void selectCOD(String codType){ }

    default void makeAMeal(String evmType, String product) {}

    default void makeAMeal(String evmType, String product, String sideChoice) {}

    default void makeAMeal(String evmType, String product, String sideItem, String sideChoice) {}

    default void makeAMeal(String evmType, String product, String sideItem, String sideChoice, String productType) {}
}

