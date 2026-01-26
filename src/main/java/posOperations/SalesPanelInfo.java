package posOperations;

import java.util.ArrayList;

public class SalesPanelInfo {
	int orderNum = 0;
	ArrayList<String[]> products = new ArrayList<String[]>();
	double subtotal = 0.0;
	double tax = 0.0;
	double total = 0.0;

	public SalesPanelInfo(String orderInfo) {
		String laneNum = "";
		String[] split = orderInfo.split("\n");
		String[] item = new String[3];
		int index = 0;
		for (String str : split) {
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
				addProducts(item);
				item = new String[3];
				index = 0;
				// Found Tax field, so store the previous entry "Subtotal"
			} else if (str.contains("Tax")) {
				setSubtotal(Double.valueOf(item[1].substring(item[1].indexOf("$") + 1)));
				item = new String[3];
				index = 0;
				// Found Total field, so store the previous entry "Tax"
			} else if (str.contains("Total")) {
				setTax(Double.valueOf(item[0].substring(item[0].indexOf("$") + 1)));
				item = new String[3];
				index = 0;
				// Found Submit Order, so store the previous entry "Total"
			} else if (str.contains("Submit Order") || str.contains("Continue to Payment") || str.contains("Submit Multi-Order")) {
				setTotal(Double.valueOf(item[1].substring(item[1].indexOf("$") + 1)));
				item = new String[3];
				index = 0;
				// Iterate through each product item
			} else {
				if (str.contains("Meal")) {
					item = new String[6];
				}
				item[index] = str;
				index++;
			}
		}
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
