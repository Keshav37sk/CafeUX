package helperMethods;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import org.testng.log4testng.Logger;

public class RandomGenerators {
	public String firstName, lastName, userName, emailId, password;
	String emailDomain = "@dummymail.com";
	private static final Logger LOGGER = Logger.getLogger(RandomGenerators.class);

	public void generateRandomUser() {
		firstName = "bob" + getRandom("alphanumeric", 5).toLowerCase();
		LOGGER.info("Generated Random Firstname :: " + firstName);
		lastName = "ryan" + getRandom("alphanumeric", 5).toLowerCase();
		LOGGER.info("Generated Random Lastname :: " + lastName);
		userName = ("US" + LocalDateTime.now(ZoneId.of("UTC")).format(DateTimeFormatter.ofPattern("ddMMyyHHmmssSSS")))
				.toLowerCase();
		LOGGER.info("Generated Random Username :: " + userName);
		emailId = userName + emailDomain;
		LOGGER.info("Generated Random email :: " + emailId);
		password = getRandom("alphanumeric", 4) + "@" + getRandom("alphanumeric", 5).toLowerCase();
		LOGGER.info("Generated Random password :: " + password);
	}

	public static String getRandom(String format, int number) {
		String output = "";
		try {
			char[] charsString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
			char[] charsAlphaNum = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890".toCharArray();
			char[] charsNum = "123456789".toCharArray();// 0 is removed to avoid 00 as number
			char[] chars = null;
			if (format.equalsIgnoreCase("ALPHANUMERIC"))
				chars = charsAlphaNum;
			else if (format.equalsIgnoreCase("INT"))
				chars = charsNum;
			else
				chars = charsString;
			StringBuilder sb = new StringBuilder();
			Random random = new Random();
			for (int i = 0; i < number; i++) {
				char c = chars[random.nextInt(chars.length)];
				sb.append(c);
			}
			output = sb.toString();
			LOGGER.info("Generated random value is : " + output);

		} catch (Exception e) {
			LOGGER.error("Exception to generate random value");
		} 
		return output;
	}
}
