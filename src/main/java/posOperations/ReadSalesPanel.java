package posOperations;

import java.util.HashMap;
import java.util.List;
import java.util.Properties;

import org.json.JSONArray;
import org.json.JSONObject;

import com.microsoft.playwright.Locator;

import actions.McdPage;
import helperMethods.LoggerHelper;

public class ReadSalesPanel {
	McdPage page;
	Properties prop;

	public ReadSalesPanel(McdPage pageObj, Properties prop) {
		this.prop = prop;
		page = pageObj;
	}

	/**
	 * Retrieves sales panel data from the given Playwright page and maps order
	 * items with long names from the names database.
	 * 
	 * @param language the language for product names (e.g., "English")
	 * @return a JSONObject containing mapped sales panel data
	 */
	public SalesPanelInfo getMappedSalesPanelData(String language) {
		return getSalesPanelData();
//		JSONObject dbNames = CommonUtils.parseNamesDB(language);
//		mapOrderItemsWithLongNames(salesPanelData, dbNames, language);
	}

	/**
	 * Maps order items in the sales panel data with long names from the names
	 * database. It looks for matching product names in the database and updates the
	 * order items with their long names.
	 * 
	 * @param salesPanelData the JSONObject containing sales panel data with order
	 *                       items
	 * @param dbNames        the JSONObject containing product names from the names
	 *                       database
	 * @param language       the language for which to map long names
	 */
	private void mapOrderItemsWithLongNames(JSONObject salesPanelData, JSONObject dbNames, String language) {
		JSONArray orderItemsArray = salesPanelData.optJSONArray("orderItems");
		JSONArray dbProducts = dbNames.optJSONArray(language);

		if (dbProducts != null && orderItemsArray != null) {
//			reportAssert(true, "Mapping order items to long names for language: " + language, null);
			JSONArray updatedOrderItems = new JSONArray();
			for (int i = 0; i < orderItemsArray.length(); i++) {
				JSONObject orderItem = orderItemsArray.getJSONObject(i);
				String name = orderItem.optString("name");
				String lookupKey = "";
				java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\d+").matcher(name);
				if (matcher.find()) {
					lookupKey = matcher.group();
				}
				// Remove digits from the name to match with DB names
				String dtName = name.replaceAll("\\d+", "").trim();
				for (int j = 0; j < dbProducts.length(); j++) {
					JSONObject dbProduct = dbProducts.getJSONObject(j);
					if (dtName.equals(dbProduct.optString("DTName"))) {
						String longName = dbProduct.optString("LongName");
						if (!lookupKey.isEmpty()) {
							longName = lookupKey + " " + longName;
						}
						orderItem.put("LongName", longName);
						break;
					}
				}
				updatedOrderItems.put(orderItem);
			}
			salesPanelData.put("orderItems", updatedOrderItems);
		} else {
//			reportAssert(false, "No order items or DB products found for mapping.", null);
		}
	}

	/**
	 * Extracts sales panel data from the given Playwright page, including order and
	 * tender items.
	 * 
	 * @return a JSONObject containing arrays of order and tender items
	 */
	public SalesPanelInfo getSalesPanelData() {
		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		Locator element = page.getByHasTextWithTag("div", prop.getProperty("sesameUX.salePanelOrderNum"));
		String orderInfo = element.allInnerTexts().get(0);
		String[] temp = orderInfo.split("\n");
		if (!orderInfo.contains("Total") || !orderInfo.contains("Submit Order") || temp[0].length() <= 7) {
//			page.reload();
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			element = page.getByHasTextWithTag("div", prop.getProperty("sesameUX.salePanelOrderNum"));
			orderInfo = element.allInnerTexts().get(0);
		}

		LoggerHelper.info("Sales Panel Data:  " + orderInfo);
		System.out.println("============ RAW SALES PANEL DATA ============");
		System.out.println(orderInfo);
		System.out.println("==============================================");

		return parseOrderInfo(orderInfo);
	}

	private SalesPanelInfo parseOrderInfo(String input) {
		HashMap<String, String> parsedValues = new HashMap<String, String>();
		String[] values = input.split("\n");
		SalesPanelInfo info = new SalesPanelInfo(input);
		return info;
	}

//	/**
//	 * Extracts items from the page using the specified selector
//	 * 
//	 * @param itemSelector the CSS selector for the items, div.order-item or
//	 *                     div.tender-item
//	 * @return a JSONArray of extracted items with name and price
//	 */
//	private JSONArray extractItems(String itemSelector) {
//		Locator element = page.getByHasTextWithTag("div", itemSelector);
//		List<String> temp = element.allInnerTexts();
//		for (String str : temp) {
//			System.out.println("Here it is: " + str);
//		}
//
//		JSONArray itemsArray = new JSONArray();
//		return itemsArray;
//	}

	/**
	 * Retrieves the price value for a given item name from a JSON array.
	 * 
	 * @param array      the JSONArray of items
	 * @param targetName the name of the item to search for
	 * @return the price as a String, or null if not found String price =
	 *         ReadSalesPanel.getValueByName(orderItemsArray, "Coke");
	 */
	public String getValueByName(JSONArray array, String targetName) {
		for (int i = 0; i < array.length(); i++) {
			JSONObject item = array.getJSONObject(i);
			String name = item.getString("name");
			if (targetName.equalsIgnoreCase(name.trim())) {
//				reportAssert(true, "Found price for '" + targetName + "': " + item.getString("price"), null);
				return item.getString("price");
			}
		}
//		reportAssert(false, "No price found for '" + targetName + "'", null);
		return null; // or throw exception if not found
	}

}