package helperMethods;

import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Reporter;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import actions.McdPage;

/**
 * helper method to unify the logging experience
 */
public class LoggerHelper {
//	String FILE_PATH = "src/main/resources/configProperties/us.properties";
	static String path = "test-output/ExtentReport.html";
	public static Logger log = LoggerFactory.getLogger(LoggerHelper.class);
	//static McdPage page = PlaywrightManager.getInstance().getPage();
    private static McdPage getActivePage() {
        return PlaywrightManager.getInstance().getPage();
    }
	static ExtentReports extent;
	static ExtentTest test;

//	public static void setReportName(String reportName) {
//		htmlReport.config().setReportName(reportName);
//	}
//
//	public static void setDocName(String docName) {
//		htmlReport.config().setDocumentTitle(docName);
//	}

	public static void createReport(String reportName, String docName) {
		ExtentSparkReporter htmlReport = new ExtentSparkReporter(path);
		htmlReport.config().setReportName(reportName);
		htmlReport.config().setDocumentTitle(docName);
		extent = new ExtentReports();
		extent.attachReporter(htmlReport);
	}

	public static void generateReport() {
		extent.flush();
	}
	
	public static void setTestName(String inTestName) {
		test = extent.createTest(inTestName);
		info("Starting " + inTestName);
	}

	public static void info(String msg) {
		log.info(msg);
		Reporter.log(msg);
		if (test != null) {
			test.log(Status.INFO, msg);
		}
	}

	public static void debug(String msg) {
		log.debug(msg);
		Reporter.log(msg);
		if (test != null) {
			test.log(Status.INFO, msg);
		}
	}

	public static void error(String msg) {
		log.error(msg);
		Reporter.log(msg);

		// Add null check for test object as well
		if (test != null) {
			test.log(Status.FAIL, msg);

			// Get page dynamically and add null check
			try {
				// Wait briefly for page to stabilize
				Thread.sleep(300);
				
				PlaywrightManager pm = PlaywrightManager.getInstance();
				McdPage page = pm.getPageForNode(pm.getActivePosNode());

				if (page == null) {
					page = pm.getPage();
				}

				if (page != null) {
					byte[] screenshot = page.screenshot();
					// Check if screenshot is suspiciously small (likely blank)
					if (screenshot.length < 5000) {
						log.warn("Screenshot seems too small (" + screenshot.length + " bytes), trying alternative page");
						McdPage altPage = pm.getPage();
						if (altPage != null && altPage != page) {
							byte[] altScreenshot = altPage.screenshot();
							if (altScreenshot.length > screenshot.length) {
								screenshot = altScreenshot;
							}
						}
					}
					String converted = Base64.getEncoder().encodeToString(screenshot);
					test.addScreenCaptureFromBase64String(converted, msg);
				} else {
					log.warn("Cannot take screenshot - page is null (Playwright session may not be initialized)");
				}
			} catch (Exception e) {
				log.warn("Failed to capture screenshot: " + e.getMessage());
			}
		} else {
			log.warn("Cannot log to ExtentReport - test object is null (setTestName() may not have been called)");
		}
	}

	public static void warning(String msg) {
		log.warn(msg);
		Reporter.log(msg);
		if (test != null) {
			test.log(Status.WARNING, msg);
		}
	}
    
    public static void infoForPropertyDuplicates(String msg) {
        log.warn(msg);
        Reporter.log(msg);
    }

    public static void fail(String msg) {
        log.error("[FAIL] " + msg);
        Reporter.log("[FAIL] " + msg);
        if (test != null) {
            test.log(Status.FAIL, msg);
            try {
                // Wait briefly for page to stabilize
                Thread.sleep(300);
                
                PlaywrightManager pm = PlaywrightManager.getInstance();
                McdPage page = pm.getPageForNode(pm.getActivePosNode());
                
                if (page == null) {
                    page = pm.getPage();
                }
                
                if (page != null) {
                    byte[] screenshot = page.screenshot();
                    // Check if screenshot is suspiciously small (likely blank)
                    if (screenshot.length < 5000) {
                        log.warn("Screenshot seems too small (" + screenshot.length + " bytes), trying alternative page");
                        McdPage altPage = pm.getPage();
                        if (altPage != null && altPage != page) {
                            byte[] altScreenshot = altPage.screenshot();
                            if (altScreenshot.length > screenshot.length) {
                                screenshot = altScreenshot;
                            }
                        }
                    }
                    String converted = Base64.getEncoder().encodeToString(screenshot);
                    test.addScreenCaptureFromBase64String(converted, msg);
                } else {
                    log.warn("Cannot take screenshot - page is null (Playwright session may not be initialized)");
                }
            } catch (Exception e) {
                log.warn("Failed to capture screenshot: " + e.getMessage());
            }
        } else {
            log.warn("Cannot log to ExtentReport - test object is null (setTestName() may not have been called)");
        }
    }

    public static void pass(String msg) {
        log.info("[PASS] " + msg);
        Reporter.log("[PASS] " + msg);
        if (test != null) {
            test.log(Status.PASS, msg);
        }
    }
}
