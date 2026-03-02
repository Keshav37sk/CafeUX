package testNG;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import helperMethods.LoggerHelper;

public class TestRetry implements IRetryAnalyzer {
	private static final int maxTry = 1;
	private static int count = 0;

	@Override
	public boolean retry(final ITestResult iTestResult) {
		if (!iTestResult.isSuccess()) {
			if (count < maxTry) {
				LoggerHelper.info("Retrying test " + iTestResult.getName() + " with status " + getResultStatusName(iTestResult.getStatus()) + " for the "
						+ (count + 1) + " time(s).");
				count++;
				return true;
			}
		}
		count = 0;
		return false;
	}

	public String getResultStatusName(final int status) {
		String resultName = null;
		if (status == 1) {
			resultName = "SUCCESS";
		}
		if (status == 2) {
			resultName = "FAILURE";
		}
		if (status == 3) {
			resultName = "SKIP";
		}
		return resultName;
	}
}