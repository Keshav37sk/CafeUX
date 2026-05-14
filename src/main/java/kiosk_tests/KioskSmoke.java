package kiosk_tests;

import helperMethods.LoggerHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Kiosk Smoke Tests.
 * Basic sanity tests to verify the Kiosk application launches and is accessible.
 */
public class KioskSmoke extends KioskBaseTest {

    @Override
    protected String getReportName() {
        return "Kiosk Smoke Automation";
    }

    @Override
    protected String getReportFileName() {
        return "Kiosk-Smoke-Auto";
    }

    @Test(timeOut = 300000, groups = { "smoke" })
    public void launchKioskApplication() {
        LoggerHelper.setTestName("Kiosk - Launch Kiosk Application");
        kiosk.launchKiosk();
        boolean isLoaded = kiosk.isKioskLoaded();
        Assert.assertTrue(isLoaded, "Kiosk application should be loaded successfully");
        LoggerHelper.info("Kiosk application launched and verified successfully");
    }
}
