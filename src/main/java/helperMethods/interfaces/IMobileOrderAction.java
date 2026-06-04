package helperMethods.interfaces;

/**
 * Interface defining the contract for Mobile Order Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently.
 */
public interface IMobileOrderAction {

    default void verifyLoyaltyCodeScenarios() {}

    default void enterNumberOnNumPad(String number) {}

    default void validateInvalidLoyaltyCodeErrorMessage() {}

    default void enterLoyaltyCodeFromTenderScreen(String shortCode) {}

    default void enterInvalidLoyaltyCode(String shortCode, boolean hitEnterButton) {}

    default void validateLoyaltyMobileOrderModel(boolean validateBackSpaceButtonEnabled, boolean validateEnterButtonEnabled) {}

    default void injectMobileOrder(String orderType, String fileName) {}

    default void enterMobileCodeAndSubmitOrder(String productNames, boolean validateOfferDetails) {}

    default void submitMobileOrderAndValidate() {}

    default void finalizeMobileOrderPaymentDT() {}

    default void clickOnMyMAndSubmitOrder(String productName) {}

    default void clickEnterMobileLoyaltyCodeButton() {}

    default void validateRecalledMobileOrder() {}

    default void closeLoyaltyCodePopup() {}

    default void validateMobileOrderSubmittedMsg() {}

    default void validateCancelOrderOnRecallOrderPage() {}

    default void validateByClickingOnXButtonOnRecallOrderPage() {}

    default void clickEnterMobileOrLoyaltyCodeButton() {}

    default void validateDTOrderNotRoutedToFC() {}

    default void validateRefreshIconOnMobileOrder() {}

    default void validateZeroPriceOfferApplied(String OfferName) {}

    default void verifyPreviousOrderDisplayOnMobileOrderScreen() {}

    default void clickMyMMenuButton() {}

    default void validateEnterMobileCodeWhenNoActiveOrder() {}

    default void clickOnLoyaltyMobileOrderOverlay() {}

    default void clickOnMobileCodeOnLoyaltyModel() {}

    default void validateRewardBadgeOfferIconOnMobileOrderRecall(){}
}

