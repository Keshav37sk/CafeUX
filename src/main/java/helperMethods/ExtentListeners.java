package helperMethods;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.Markup;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import org.testng.*;
import org.testng.log4testng.Logger;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;

public class ExtentListeners implements ITestListener, ISuiteListener, IClassListener {
	static Date d = new Date();
	static String fileName = "AppiumReport_" + d.getTime() + ".html";
	private static ExtentReports extent = ExtentManager.createInstance("./reports/" + fileName);
	public static ExtentTest test;

	public static ThreadLocal<ExtentTest> testReport = new ThreadLocal<>();

	public static ThreadLocal<Boolean> beforeSuiteflag = new ThreadLocal<>();
	public static ThreadLocal<Boolean> beforeClassflag = new ThreadLocal<>();
	public static ThreadLocal<Boolean> beforeTestflag = new ThreadLocal<>();
	private static final Logger LOGGER = Logger.getLogger(ExtentListeners.class);

	public static ExtentTest getExtent() {
		return testReport.get();
	}

	public static void setBeforeClassflag(Boolean beforeclass) {
		beforeClassflag.set(beforeclass);
	}

	public static Boolean getBeforeClassflag() {

		return beforeClassflag.get();
	}

	public static void setBeforeSuiteflag(Boolean beforesuite) {
		beforeSuiteflag.set(beforesuite);
	}

	public static Boolean getBeforeSuiteflag() {
		return beforeSuiteflag.get();
	}

	public static void setBeforeTestflag(Boolean beforetest) {
		beforeTestflag.set(beforetest);
	}

	public static Boolean getBeforeTestflag() {
		return beforeTestflag.get();
	}

	public void onTestStart(ITestResult result) {
		// set these flags to false to enable Extent report in @Test and later
		// annotations.
		setBeforeSuiteflag(false);
		setBeforeClassflag(false);
		setBeforeTestflag(false);
//		test = extent
//				.createTest(result.getTestClass().getName() + " @Test Case : " + result.getMethod().getMethodName());
//		test.assignCategory(AppiumLib.getPlatform() + "-" + AppiumLib.getDeviceName());
		testReport.set(test);
	}

	public void onTestSuccess(ITestResult result) {
		String methodName = result.getMethod().getMethodName();
		String logText = "<b>" + "Test Case : " + methodName.toUpperCase() + " PASSED" + "</b>";
		Markup m = MarkupHelper.createLabel(logText, ExtentColor.GREEN);
		getExtent().pass(m);
	}

	private String getBase64Image() {
		try {
			// Use Playwright to capture screenshot
			actions.McdPage page = PlaywrightManager.getInstance().getPage();
			if (page != null) {
				byte[] screenshot = page.screenshot();
				return java.util.Base64.getEncoder().encodeToString(screenshot);
			} else {
				LOGGER.warn("Cannot take screenshot - Playwright page is null");
				return "";
			}
		} catch (Exception e) {
			LOGGER.warn("Failed to capture screenshot: " + e.getMessage());
			return "";
		}
	}

	public void onTestFailure(ITestResult result) {
		if (result.getThrowable() != null) {
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			result.getThrowable().printStackTrace(pw);
			LOGGER.info(sw.toString());
		}

		String methodName = result.getMethod().getMethodName();
		String logText = "<b>" + "Test Case : " + methodName.toUpperCase() + " FAILED" + "</b>";

		getExtent().fail(result.getThrowable().getMessage());
		getExtent().fail("<b><font color=red>" + "Screenshot of failure" + "</font></b><br>",
				MediaEntityBuilder.createScreenCaptureFromBase64String(getBase64Image()).build());

		getExtent().fail(result.getThrowable());
		Markup m = MarkupHelper.createLabel(logText, ExtentColor.RED);
		getExtent().log(Status.FAIL, m);
	}

	public void onTestSkipped(ITestResult result) {
		String methodName = result.getMethod().getMethodName();
		String logText = "<b>" + "Test Case : " + methodName + " Skipped" + "</b>";
		Markup m = MarkupHelper.createLabel(logText, ExtentColor.YELLOW);
		getExtent().skip(m);
	}

	public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
		// TODO Auto-generated method stub

	}

	public void onStart(ITestContext context) {
		setBeforeTestflag(true);
		if (getBeforeClassflag() == null)
			setBeforeClassflag(false);
		if (getBeforeSuiteflag() == null)
			setBeforeSuiteflag(false);
	}

	public void onFinish(ITestContext context) {
		if (extent != null) {
			extent.flush();
		}
	}

	public void onStart(ISuite suite) {
		setBeforeSuiteflag(true);
		if (getBeforeClassflag() == null)
			setBeforeClassflag(false);
		if (getBeforeTestflag() == null)
			setBeforeTestflag(false);
	}

	String messageBody;

	public void onFinish(ISuite suite) {
	}

	@Override
	public void onBeforeClass(ITestClass testClass) {
		setBeforeClassflag(true);
		if (getBeforeSuiteflag() == null)
			setBeforeSuiteflag(false);
		if (getBeforeTestflag() == null)
			setBeforeTestflag(false);
	}

	@Override
	public void onAfterClass(ITestClass testClass) {
	}
}
