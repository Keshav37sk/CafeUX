package kiosk_library.OrderAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;

import java.util.Properties;

/**
 * Base class for Kiosk order operations.
 * Handles product selection and order-related actions on the Kiosk.
 */
public class KioskOrderBase {
    protected McdPage page;
    protected Properties prop;
    private final CommonUtils commonUtils;

    public KioskOrderBase(Properties prop) {
        LoggerHelper.info("Initializing KioskOrderBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }
}
