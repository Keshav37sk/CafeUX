package helperMethods;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Reporter;

/**
 * helper method to unify the logging experience
 */
public class LoggerHelper {
	public static Logger log = LoggerFactory.getLogger(LoggerHelper.class);

	public static void info(String msg) {
		log.info(msg);
		Reporter.log(msg);
	}

	public static void debug(String msg) {
		log.debug(msg);
		Reporter.log(msg);
	}

	public static void error(String msg) {
		log.error(msg);
		Reporter.log(msg);
	}

	public static void warning(String msg) {
		log.warn(msg);
		Reporter.log(msg);
	}
}
