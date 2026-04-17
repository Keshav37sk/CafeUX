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
        if (test != null) test.log(Status.INFO, msg);
	}

	public static void debug(String msg) {
		log.debug(msg);
		Reporter.log(msg);
		if (test != null) test.log(Status.INFO, msg);
	}

	public static void error(String msg) {
		log.error(msg);
		Reporter.log(msg);
		if (test != null) {
			test.log(Status.FAIL, msg);
			try {
				McdPage activePage = getActivePage();
				if (activePage != null) {
					String converted = Base64.getEncoder().encodeToString(activePage.screenshot());
					test.addScreenCaptureFromBase64String(converted, msg);
				}
			} catch (Exception e) {
				log.warn("Could not capture screenshot for error log: " + e.getMessage());
			}
		}
	}

	public static void warning(String msg) {
		log.warn(msg);
		Reporter.log(msg);
		if (test != null) test.log(Status.WARNING, msg);
	}
    
    public static void infoForPropertyDuplicates(String msg) {
        log.warn(msg);
        Reporter.log(msg);
    }
}
