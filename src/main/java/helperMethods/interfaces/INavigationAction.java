package helperMethods.interfaces;

/**
 * Interface defining the contract for Navigation Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently,
 * ensuring zero coupling between the two libraries.
 */
public interface INavigationAction {

    void launchURL(String node);

    void closeCashDrawer();

    void selectLane(String laneInfo);

    void validateSelectLaneStatusIsVisible(String laneInfo);

    void navigateToOrderRecall();

    void navigateToOrderTakingFC();

    void navigateToOrderTakingDT();

    void navigateToPagePreferences();

    void navigateToOrderRecallAndValidateMessage(String expectedMessage);

    void navigateBackToOrderEditing();

    void validateLaneSelectionPopUp();

    void selectLaneFromPopUpWindow(String laneNumber);

    void clickBackArrowButton();

    void clickCloseLaneSelectionPopUpButton();

    void pagePreferenceValidation();

    void navigateToDTOrderTakingFromPagePreference();

    void mainMenuBackButtonFunctionality();

    void managerAuthentication(String UserNameMessage, String passwordMessage, boolean withValidCredentials);

    void managerAuthentication(String idMsg, String pwdMsg);

    void callManagerAuthentication(String functionality);

    void enterNumberOnNumPad(String number);

    void validateHILO(String msg);

    void validateHALO(String msg);
}

