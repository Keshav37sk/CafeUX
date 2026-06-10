package helperMethods.interfaces;

/**
 * Interface defining the contract for Navigation Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently,
 * ensuring zero coupling between the two libraries.
 */
public interface INavigationAction {

    void launchURL(String node);

    void closeCashDrawer();

    default void closeCashDrawer(String node){}

    default void selectLane(String laneInfo) {
        // No-op by default; override in implementations that support lane selection
    }

    default void validateSelectLaneStatusIsVisible(String laneInfo) {
        // No-op by default
    }

    default void navigateToOrderRecall() {
        // No-op by default
    }

    default void navigateToOrderTakingFC() {
        // No-op by default
    }

    default void navigateToOrderTakingDT() {
        // No-op by default
    }

    default void navigateToPagePreferences() {
        // No-op by default
    }

    default void navigateToOrderRecallAndValidateMessage(String expectedMessage) {
        // No-op by default
    }

    default void navigateBackToOrderEditing() {
        // No-op by default
    }

    default void validateLaneSelectionPopUp() {
        // No-op by default
    }

    default void selectLaneFromPopUpWindow(String laneNumber) {
        // No-op by default
    }

    default void clickBackArrowButton() {
        // No-op by default
    }

    default void clickCloseLaneSelectionPopUpButton() {
        // No-op by default
    }

    default void pagePreferenceValidation() {
        // No-op by default
    }

    default void navigateToDTOrderTakingFromPagePreference() {
        // No-op by default
    }

    default void mainMenuBackButtonFunctionality() {
        // No-op by default
    }

    default void managerAuthentication(String UserNameMessage, String passwordMessage, boolean withValidCredentials){};

    void managerAuthentication(String idMsg, String pwdMsg);

    default void callManagerAuthentication(String functionality){}

    default void enterNumberOnNumPad(String number){}

    default void validateHILO(String msg){}

    default void validateHALO(String msg){}

    default void skimPopup() {}

     default void validateLaneVisibilityOnOrderTakingScreen() {}

    default void validateRemoveItemWithManagerAuth(){}

    default void clickOnTakeoutResetButtonAndValidateFulfilmentChannelDeselected() {}

    default void clickOnPreviousOrder() {}

    default void LoyaltyCode() {}

    default void validateMyMButtonMobileOrderFunctionality(String laneNumber) {}

    default void clickOnMyMButtonAndRefreshButton() {}

    default void validateLaneNotSelected() {}

    default void cleanUp(String cleanupMode){}

    default void clickPackagingTabOnFloatingScreen(){}

    default void selectPackaging(String packagingText){}

    default void resetPackaging(){}

}

