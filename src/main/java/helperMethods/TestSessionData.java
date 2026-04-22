package helperMethods;

import posOperations.SalesPanelInfo;

/**
 * TestSessionData - Singleton class to share data across different test components
 * This class provides a centralized way to store and retrieve test data like
 * sales panel information that needs to be accessed from multiple classes.
 */
public class TestSessionData {
    private static TestSessionData instance;
    private SalesPanelInfo salesPanelInfo;
    private String currentOrderNumber;
    
    /**
     * Private constructor to prevent direct instantiation
     */
    private TestSessionData() {
        // Private constructor for singleton pattern
    }
    
    /**
     * Get the singleton instance of TestSessionData
     * 
     * @return TestSessionData instance
     */
    public static TestSessionData getInstance() {
        if (instance == null) {
            synchronized (TestSessionData.class) {
                if (instance == null) {
                    instance = new TestSessionData();
                }
            }
        }
        return instance;
    }
    
    /**
     * Store sales panel information
     * 
     * @param salesPanelInfo The sales panel data to store
     */
    public void setSalesPanelInfo(SalesPanelInfo salesPanelInfo) {
        this.salesPanelInfo = salesPanelInfo;
        LoggerHelper.info("Sales Panel Info stored in TestSessionData: Order #" + 
            salesPanelInfo.getOrderNum() + ", Subtotal: $" + 
            salesPanelInfo.getSubtotal() + ", Tax: $" + 
            salesPanelInfo.getTax() + ", Total: $" + 
            salesPanelInfo.getTotal());
    }
    
    /**
     * Retrieve stored sales panel information
     * 
     * @return The stored SalesPanelInfo object, or null if not set
     */
    public SalesPanelInfo getSalesPanelInfo() {
        if (salesPanelInfo == null) {
            LoggerHelper.error("Sales Panel Info is null in TestSessionData. It may not have been set yet.");
        }
        return salesPanelInfo;
    }
    
    /**
     * Store current order number for quick access
     * 
     * @param orderNumber The order number to store
     */
    public void setCurrentOrderNumber(String orderNumber) {
        this.currentOrderNumber = orderNumber;
        LoggerHelper.info("Current order number stored in TestSessionData: " + orderNumber);
    }
    
    /**
     * Get the current order number
     * 
     * @return The stored order number, or null if not set
     */
    public String getCurrentOrderNumber() {
        return currentOrderNumber;
    }
    
    /**
     * Get formatted order number from sales panel info
     * 
     * @return Formatted order number (e.g., "Order #05"), or null if not available
     */
    public String getFormattedOrderNumber() {
        if (salesPanelInfo == null) {
            LoggerHelper.error("Cannot get formatted order number - Sales Panel Info is null");
            return null;
        }
        int num = salesPanelInfo.getOrderNum();
        return num < 10 ? "Order #0" + num : "Order #" + num;
    }
    
    /**
     * Check if sales panel info is available
     * 
     * @return true if sales panel info is set, false otherwise
     */
    public boolean hasSalesPanelInfo() {
        return salesPanelInfo != null;
    }
    
    /**
     * Clear all stored data (useful for cleanup between tests)
     */
    public void clear() {
        LoggerHelper.info("Clearing TestSessionData data");
        salesPanelInfo = null;
        currentOrderNumber = null;
    }
    
    /**
     * Get order number from stored sales panel info
     * 
     * @return The order number, or 0 if not available
     */
    public int getOrderNumber() {
        if (salesPanelInfo == null) {
            LoggerHelper.error("Cannot get order number - Sales Panel Info is null");
            return 0;
        }
        return salesPanelInfo.getOrderNum();
    }
    
    /**
     * Get subtotal from stored sales panel info
     * 
     * @return The subtotal amount, or 0.0 if not available
     */
    public double getSubtotal() {
        if (salesPanelInfo == null) {
            LoggerHelper.error("Cannot get subtotal - Sales Panel Info is null");
            return 0.0;
        }
        return salesPanelInfo.getSubtotal();
    }
    
    /**
     * Get tax from stored sales panel info
     * 
     * @return The tax amount, or 0.0 if not available
     */
    public double getTax() {
        if (salesPanelInfo == null) {
            LoggerHelper.error("Cannot get tax - Sales Panel Info is null");
            return 0.0;
        }
        return salesPanelInfo.getTax();
    }
    
    /**
     * Get total from stored sales panel info
     * 
     * @return The total amount, or 0.0 if not available
     */
    public double getTotal() {
        if (salesPanelInfo == null) {
            LoggerHelper.error("Cannot get total - Sales Panel Info is null");
            return 0.0;
        }
        return salesPanelInfo.getTotal();
    }
}




