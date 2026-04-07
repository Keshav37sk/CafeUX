package sesame_library.AutheticationPageAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * Base class for POS Navigation operations.
 * Handles navigation between different POS screens and common interaction patterns.
 */
public class AuthenticationActionBase {
    private static final Logger LOGGER = Logger.getLogger(AuthenticationActionBase.class);
    protected McdPage page;
    protected Properties prop;
    private final CommonUtils commonUtils;

    /**
     * Constructs a new NavigationActionBase instance.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public AuthenticationActionBase(Properties prop) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Handles manager authentication by entering the manager number and password.
     * Depending on the validity of the credentials, it interacts with the appropriate numpad buttons and confirms the authentication.
     *
     * @param UserNameMessage      the message prompting for the manager number
     * @param passwordMessage      the message prompting for the manager password
     * @param withValidCredentials a boolean indicating whether to use valid credentials or not
     */
    public void managerAuthentication(String UserNameMessage, String passwordMessage, boolean withValidCredentials) {
        String numpadButton = withValidCredentials
                ? prop.getProperty("sesameUX.managerAuthNumpad3")
                : prop.getProperty("sesameUX.managerAuthNumpad1"); // or any invalid number
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", UserNameMessage))),
                "Manager Number Authorize message", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(numpadButton)),
                "Clicked on Numpad button " + (withValidCredentials ? "3 (valid)" : "1 (invalid)"));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Clicked on Numpad button Enter");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", passwordMessage))),
                "Manager Password Authorize message", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(numpadButton)),
                "Clicked on Numpad button " + (withValidCredentials ? "3 (valid)" : "1 (invalid)"));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Clicked on Numpad button Enter");

    }

    /**
     * Performs manager authentication.5 Verifies that manager login prompts are
     * visible and enters the manager user and password.
     */
    public void managerAuthentication(String idMsg, String pwdMsg) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthNumpad3"))),
                "User ID Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "User ID Enter");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthNumpad3"))),
                "Password Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthEnterBtn"))), "Password Enter");
        LoggerHelper.info("Clicked on 'Enter' button");
    }

    /**
     * Handles manager authentication based on the specified functionality.
     * Depending on the functionality, it retrieves the appropriate messages and prompts for manager credentials.
     *
     * @param functionality a string indicating the type of manager authentication to perform
     */
    public void callManagerAuthentication(String functionality) {
        switch (functionality) {
            case "basicAuthentication":
                managerAuthentication("Please enter Manager Number to authorize this operation.", "Please enter Manager Password to authorize this operation.", true);
                break;
            case "authenticationHALOHILO":
                commonUtils.waitForMilliseconds(1000);
                String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.mngIdMsg"))), "Manager Authentication Message");

                managerAuthentication(message, "Please enter Manager Password to authorize this operation.", true);
                break;
            case "authenticationPromoItem":
                commonUtils.waitForMilliseconds(1000);
                String promoMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthTitle"))), "Manager Authentication Message");
                managerAuthentication(promoMessage, "Please enter Manager Password to authorize this operation.", true);
                //click on ok button on promo item manager auth popup
                //ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.okayButton"))), "Clicked on OK button on Promo Item Manager Authentication popup");
                break;
            case "authenticationPromoOrder":
                commonUtils.waitForMilliseconds(1000);
                String promoAuthMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerAuthTitle"))), "Manager Authentication Message");
                managerAuthentication(promoAuthMessage, "Please enter Manager Password to authorize this operation.", true);
                break;
            case "authenticateInvalidCredentials":
                managerAuthentication("Please enter Manager Number to authorize this operation.", "Please enter Manager Password to authorize this operation.", false);
                break;
            default:
                throw new IllegalArgumentException("Invalid functionality: " + functionality);
        }
    }

    /**
     * Enters a number using the on-screen numpad by clicking each digit
     * sequentially. Each digit is clicked with a 3-second delay between clicks.
     *
     * @param number The number to be entered on the numpad as a String (e.g.,
     *               "123", "50.00")
     */
    public void enterNumberOnNumPad(String number) {
        for (int i = 0; i < number.length(); i++) {
            char digit = number.charAt(i);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.numPadButtons", String.valueOf(digit)))),
                    "Table Number '" + digit + "'");
        }
    }

    /**
     * Validate HILO pop up - when quantity is more than quantity limit. Checks if
     * the high quantity limit message is visible. If visible, performs manager
     * authentication. Logs the validation process.
     */
    public void validateHILO(String msg) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(
                        commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", msg))),
                "HILO pop up was displayed : " +msg, true, 2000);
        // reportAssert(true,"HILO pop up was displayed", page.screenshot());
        managerAuthentication("sesameUX.mngIdMsg", "pos.managerPwdMsg");
        LoggerHelper.info("HILO was validated");
        // reportAssert(true,"HILO was validated", page.screenshot());
    }

    /**
     * Validate HALO pop up - when amount is more than amount limit. Checks if the
     * high amount limit message is visible. If visible, performs manager
     * authentication. Logs the validation process.
     */
    public void validateHALO(String msg) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(
                        commonUtils.replaceParamValues("sesameUX.managerAuthTitleMSG", msg))),
                "HILO pop up was displayed" +msg, true, 3000);
        // reportAssert(true,"HALO pop up was displayed", page.screenshot());
        managerAuthentication("sesameUX.mngIdMsg", "pos.managerPwdMsg");
        LoggerHelper.info("HALO was validated");

        // reportAssert(true,"HALO was validated", page.screenshot());
    }

    public void tenderScreenDiscountUI(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.couponTitle"))),
                "Confirm coupon Title is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.DiscountTitle"))),
                "Confirm Discount Title is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.LoyaltyMobileTitle"))),
                "Confirm Loyalty & Mobile Title is present", true, 0);

    }

}

