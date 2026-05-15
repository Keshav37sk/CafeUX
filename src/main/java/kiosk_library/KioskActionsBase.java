package kiosk_library;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;

import java.util.Properties;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;

/**
 * Base class for Kiosk automation actions.
 * Provides common keywords and operations specific to the Kiosk application.
 */
public class KioskActionsBase {
    protected McdPage page;
    protected Properties prop;
    protected String baseURL = "";
    private final CommonUtils commonUtils;

    public KioskActionsBase(Properties inProp) {
        this.prop = inProp;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Launches the Kiosk application URL.
     * Navigates to the configured kiosk URL and waits for the page to load.
     */
    public void launchKiosk() {
        this.baseURL = prop.getProperty("kiosk.url");
        LoggerHelper.info("Launching Kiosk application at: " + baseURL);
        page.navigate(baseURL);
        commonUtils.waitForMilliseconds(5000);
        LoggerHelper.info("Kiosk application launched successfully");
    }

}
