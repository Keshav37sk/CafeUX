package posOperations;

import java.util.ArrayList;

public class RecallOrderInfo {
    private ArrayList<String[]> products = new ArrayList<>();
    private String tax = null;
    private String total = null;

    public RecallOrderInfo(String bagInfo) {
        String[] split = bagInfo.split("\n");
        String[] item = new String[3];
        for (int i = 0; i < split.length; i++) {
            String str = split[i].trim();
            if (str.equalsIgnoreCase("Tax")) {
                if (i + 1 < split.length) {
                    setTax(split[i + 1].trim());
                }
            } else if (str.equalsIgnoreCase("Total Items")) {
                if (i + 2 < split.length) {
                    setTotal(split[i + 2].trim());
                }
            } else {
                // Try to parse product: look for a line with a number (quantity), followed by name and price
                if (isNumeric(str) && i + 2 < split.length && split[i + 2].trim().startsWith("$")) {
                    item = new String[3];
                    item[0] = str; // quantity
                    item[1] = split[i + 1].trim(); // name
                    item[2] = split[i + 2].trim(); // price
                    addProduct(item);
                    i += 2;
                }
            }
        }
    }

    public ArrayList<String[]> getProducts() {
        return products;
    }

    public void addProduct(String[] product) {
        products.add(product);
    }

    public String getTax() {
        return tax;
    }

    public void setTax(String tax) {
        this.tax = tax;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    private boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}

