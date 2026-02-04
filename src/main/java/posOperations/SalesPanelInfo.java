package posOperations;

import java.util.ArrayList;

import helperMethods.LoggerHelper;

public class SalesPanelInfo {
	int orderNum = 0;
	ArrayList<String[]> products = new ArrayList<String[]>();
	double subtotal = 0.0;
	double tax = 0.0;
	double total = 0.0;

	public SalesPanelInfo(String orderInfo) {
		LoggerHelper.info("Parsing Sales Panel Data - Full Input: " + orderInfo);
		System.out.println("============ STARTING PARSING ============");
		String laneNum = "";
		String[] split = orderInfo.split("\n");
		String[] item = new String[3];
		int index = 0;
		for (String str : split) {
			LoggerHelper.info("Processing line: [" + str + "] | Current index: " + index + " | item array: " + java.util.Arrays.toString(item));

			// Skip empty or blank lines
			if (str == null || str.trim().isEmpty()) {
				LoggerHelper.info(">> Skipping empty line");
				continue;
			}

			// parses the order #
			if (str.contains("Order #")) {
				setOrderNum(Integer.valueOf(str.substring(str.indexOf("#") + 1, str.indexOf("#") + 3)));
				// parses which lane and use laneNum as the break check for each product item
			} else if (str.contains("Lane")) {
				laneNum = str.split(" ")[1];
				// if see lane #, set it to product. ignore the first one since that's timer
			} else if (str.equalsIgnoreCase(laneNum)) {
				if (item[1] != null) {
					addProducts(item);
				}
				item = new String[3];
				index = 0;
			// Found Subtotal text, so set the last known item
		} else if (str.contains("Subtotal")) {
			System.out.println(">> Found 'Subtotal' in line: [" + str + "]");
			addProducts(item);
			// Check if subtotal value is on the same line
			if (str.contains("$")) {
				double parsedSubtotal = Double.parseDouble(str.substring(str.indexOf("$") + 1).trim());
				setSubtotal(parsedSubtotal);
				System.out.println(">> Parsed Subtotal from SAME line: " + parsedSubtotal);
				LoggerHelper.info("Parsed Subtotal from same line: " + parsedSubtotal);
			}
			item = new String[3];
			index = 0;
		// Found Tax field, so store the previous entry "Subtotal"
	} else if (str.contains("Tax")) {
		System.out.println(">> Found 'Tax' in line: [" + str + "], item[0]=" + item[0]);
		LoggerHelper.info("Found Tax line. str: [" + str + "], item[0]: " + item[0]);
		// Check if tax value is on the same line
		if (str.contains("$")) {
			double parsedTax = Double.parseDouble(str.substring(str.indexOf("$") + 1).trim());
			setTax(parsedTax);
			System.out.println(">> Parsed Tax from SAME line: " + parsedTax);
			LoggerHelper.info("Parsed Tax from same line: " + parsedTax);
		} else if (item[0] != null && item[0].contains("$")) {
			// Otherwise, parse from previous line (item[0] is the subtotal value)
			double parsedSubtotal = Double.parseDouble(item[0].substring(item[0].indexOf("$") + 1));
			setSubtotal(parsedSubtotal);
			System.out.println(">> Parsed Subtotal from PREVIOUS line (item[0]): " + parsedSubtotal);
			LoggerHelper.info("Successfully parsed Subtotal from item[0]: " + parsedSubtotal);
		} else {
			System.out.println(">> Could NOT parse Subtotal");
			LoggerHelper.info("Could not parse Subtotal - item[0] is null or doesn't contain $");
		}
		item = new String[3];
		index = 0;
		// Found Total field, so store the previous entry "Tax"
	} else if (str.contains("Total")) {
		System.out.println(">> Found 'Total' in line: [" + str + "], item[0]=" + item[0]);
		LoggerHelper.info("Found Total line. str: [" + str + "], item[0]: " + item[0]);
		// Check if total value is on the same line
		if (str.contains("$")) {
			double parsedTotal = Double.parseDouble(str.substring(str.indexOf("$") + 1).trim());
			setTotal(parsedTotal);
			System.out.println(">> Parsed Total from SAME line: " + parsedTotal);
			LoggerHelper.info("Parsed Total from same line: " + parsedTotal);
		} else if (item[0] != null && item[0].contains("$")) {
			// Otherwise, parse from previous line (item[0] is the tax value)
			double parsedTax = Double.parseDouble(item[0].substring(item[0].indexOf("$") + 1));
			setTax(parsedTax);
			System.out.println(">> Parsed Tax from PREVIOUS line (item[0]): " + parsedTax);
			LoggerHelper.info("Successfully parsed Tax from item[0]: " + parsedTax);
		} else {
			System.out.println(">> Could NOT parse Tax");
			LoggerHelper.info("Could not parse Tax - item[0] is null or doesn't contain $");
		}
		item = new String[3];
		index = 0;
		// Found Submit Order, so store the previous entry "Total"
	} else if (str.contains("Submit Order") || str.contains("Continue to Payment") || str.contains("Submit Multi-Order")) {
		System.out.println(">> Found Submit/Continue button in line: [" + str + "], item[0]=" + item[0]);
		LoggerHelper.info("Found Submit/Continue line. item[0]: " + item[0]);
		if (item[0] != null && item[0].contains("$")) {
			double parsedTotal = Double.parseDouble(item[0].substring(item[0].indexOf("$") + 1));
			setTotal(parsedTotal);
			System.out.println(">> Parsed Total from PREVIOUS line (item[0]): " + parsedTotal);
			LoggerHelper.info("Successfully parsed Total from item[0]: " + parsedTotal);
		} else {
			System.out.println(">> Could NOT parse Total");
			LoggerHelper.info("Could not parse Total - item[0] is null or doesn't contain $");
		}
		item = new String[3];
		index = 0;
			// Iterate through each product item
		} else {
			// Dynamically resize array if it contains "Meal" and current size is less than 6
			if (str.contains("Meal") && item.length < 6) {
				String[] newItem = new String[6];
				// Copy existing data
				for (int i = 0; i < index && i < item.length; i++) {
					newItem[i] = item[i];
				}
				item = newItem;
				LoggerHelper.info("Resized item array to 6 for Meal product");
			}

			// Safety check: Ensure array has space before assignment
			if (index >= item.length) {
				String[] newItem = new String[item.length + 3];
				// Copy existing data using System.arraycopy for better performance
				System.arraycopy(item, 0, newItem, 0, item.length);
				item = newItem;
				LoggerHelper.info("Resized item array from " + (item.length - 3) + " to " + item.length + " at index " + index);
			}

			item[index] = str;
			index++;
		}
		}

		// If we finished parsing and Total is still 0.0, check if item[0] has a value (the last total amount)
		if (total == 0.0 && item[0] != null && item[0].contains("$")) {
			double parsedTotal = Double.parseDouble(item[0].substring(item[0].indexOf("$") + 1));
			setTotal(parsedTotal);
			System.out.println(">> Parsed Total at end of parsing from item[0]: " + parsedTotal);
			LoggerHelper.info("Parsed Total at end of parsing from item[0]: " + parsedTotal);
		}

		LoggerHelper.info("Parsing Complete - Subtotal: " + subtotal + ", Tax: " + tax + ", Total: " + total);
		System.out.println("============ PARSING COMPLETE ============");
		System.out.println("Subtotal: " + subtotal);
		System.out.println("Tax: " + tax);
		System.out.println("Total: " + total);
		System.out.println("==========================================");
	}

	public int getOrderNum() {
		return orderNum;
	}

	public void setOrderNum(int newOrderNum) {
		orderNum = newOrderNum;
	}

	public ArrayList<String[]> getProducts() {
		return products;
	}

	public void setProducts(ArrayList<String[]> newProducts) {
		products = newProducts;
	}

	public void addProducts(String[] product) {
		products.add(product);
	}

	public double getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(double newSubtotal) {
		subtotal = newSubtotal;
	}

	public double getTax() {
		return tax;
	}

	public void setTax(double newTax) {
		tax = newTax;
	}

	public double getTotal() {
		return total;
	}

	public void setTotal(double newTotal) {
		total = newTotal;
	}
}
