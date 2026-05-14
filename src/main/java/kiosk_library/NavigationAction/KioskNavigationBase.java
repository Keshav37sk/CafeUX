package kiosk_library.NavigationAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;

import java.util.Properties;

/**
 * Base class for Kiosk navigation operations.
 * Handles navigation between different Kiosk screens.
 */
public class KioskNavigationBase {
    protected McdPage page;
    protected Properties prop;
    private final CommonUtils commonUtils;

    public KioskNavigationBase(Properties prop) {
        LoggerHelper.info("Initializing KioskNavigationBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Navigates to the Kiosk home/welcome screen.
     */
    public void navigateToHome() {
        String kioskUrl = prop.getProperty("kiosk.url");
        LoggerHelper.info("Navigating to Kiosk home: " + kioskUrl);
        page.navigate(kioskUrl);
        commonUtils.waitForMilliseconds(3000);
    }
}
