package sesame_legacy_library;

import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.LoggerHelper;

public class SalesPanelInfoLegacy {

	private final String rawSalesPanelText;
	private final int orderNum;

	public SalesPanelInfoLegacy(McdPage page, Properties prop) {
		this.rawSalesPanelText = readSalesPanelText(page, prop);
		this.orderNum = extractOrderNum(rawSalesPanelText);
		LoggerHelper.info("Legacy Sales Panel Raw Text: " + rawSalesPanelText);
		LoggerHelper.info("Legacy Sales Panel Order Number: " + orderNum);
	}

	private String readSalesPanelText(McdPage page, Properties prop) {
		if (page == null || prop == null) {
			return "";
		}

		String locator = firstConfiguredValue(prop.getProperty("pos.orderNumber"), prop.getProperty("dt.salePanelOrderNum"));
		if (locator.isEmpty()) {
			return "";
		}

		try {
			String text = ActionHelper.getText(new McdLocator(page.getByLocator(locator)), "Legacy Sales Panel Order Number");
			return text == null ? "" : text.trim();
		} catch (Exception ex) {
			LoggerHelper.info("Unable to read legacy sales panel text: " + ex.getMessage());
			return "";
		}
	}

	private int extractOrderNum(String rawText) {
		if (rawText == null || rawText.trim().isEmpty()) {
			return 0;
		}

		Pattern orderPattern = Pattern.compile("(?i)order\\s*#\\s*(\\d+)");
		Matcher matcher = orderPattern.matcher(rawText);
		if (matcher.find()) {
			return parseSafe(matcher.group(1));
		}

		String trimmed = rawText.trim();
		if (trimmed.matches("\\d+")) {
			return parseSafe(trimmed);
		}

		for (String line : rawText.split("\\R")) {
			String lineText = line.trim();
			if (lineText.isEmpty()) {
				continue;
			}
			Matcher lineMatcher = orderPattern.matcher(lineText);
			if (lineMatcher.find()) {
				return parseSafe(lineMatcher.group(1));
			}
			if (lineText.matches("\\d+")) {
				return parseSafe(lineText);
			}
		}

		return 0;
	}

	private int parseSafe(String value) {
		try {
			return Integer.parseInt(value);
		} catch (Exception ex) {
			return 0;
		}
	}

	private String firstConfiguredValue(String... values) {
		for (String value : values) {
			if (value != null && !value.trim().isEmpty()) {
				return value.trim();
			}
		}
		return "";
	}

	public int getOrderNum() {
		return orderNum;
	}

	public String getRawSalesPanelText() {
		return rawSalesPanelText;
	}
}

