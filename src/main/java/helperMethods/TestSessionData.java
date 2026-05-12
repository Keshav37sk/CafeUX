package helperMethods;

import posOperations.SalesPanelInfo;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * TestSessionData - Singleton class to share data across different test components
 * This class provides a centralized way to store and retrieve test data like
 * sales panel information that needs to be accessed from multiple classes.
 */
public class TestSessionData {
    private static volatile TestSessionData instance;

    // Keep SalesPanelInfo keyed by extracted order number for parallel-safe reads.
    private final ConcurrentMap<Integer, SalesPanelInfo> salesPanelInfoByOrder = new ConcurrentHashMap<>();
    private final ThreadLocal<Integer> currentOrderNumber = new ThreadLocal<>();
    private final ThreadLocal<String> currentOrderRawData = new ThreadLocal<>();
    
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
                    LoggerHelper.info("[TestSessionData] Singleton initialized");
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
        if (salesPanelInfo == null) {
            LoggerHelper.error(logPrefix() + "Cannot store Sales Panel Info - input is null");
            return;
        }

        int orderNumber = salesPanelInfo.getOrderNum();
        salesPanelInfoByOrder.put(orderNumber, salesPanelInfo);
        currentOrderNumber.set(orderNumber);
        currentOrderRawData.set(String.valueOf(orderNumber));

        LoggerHelper.info(logPrefix() + "Sales Panel Info stored: Order #" + 
            salesPanelInfo.getOrderNum() + ", Subtotal: $" + 
            salesPanelInfo.getSubtotal() + ", Tax: $" + 
            salesPanelInfo.getTax() + ", Total: $" + 
            salesPanelInfo.getTotal() + ", ActiveOrderEntries=" + salesPanelInfoByOrder.size());
    }

    /**
     * Store sales panel information for a specific order key.
     *
     * @param orderNumber The order number key
     * @param salesPanelInfo The sales panel data to store
     */
    public void setSalesPanelInfo(int orderNumber, SalesPanelInfo salesPanelInfo) {
        if (salesPanelInfo == null) {
            LoggerHelper.error(logPrefix() + "Cannot store Sales Panel Info for order #" + orderNumber + " - input is null");
            return;
        }

        salesPanelInfoByOrder.put(orderNumber, salesPanelInfo);
        currentOrderNumber.set(orderNumber);
        currentOrderRawData.set(String.valueOf(orderNumber));
        LoggerHelper.info(logPrefix() + "Sales Panel Info stored by explicit key: Order #" + orderNumber
                + ", ActiveOrderEntries=" + salesPanelInfoByOrder.size());
    }
    
    /**
     * Retrieve stored sales panel information
     * 
     * @return The stored SalesPanelInfo object, or null if not set
     */
    public SalesPanelInfo getSalesPanelInfo() {
        Integer orderNumber = resolveCurrentOrderNumber();
        if (orderNumber == null) {
            LoggerHelper.error(logPrefix() + "Sales Panel Info key is not available for current thread.");
            return null;
        }

        SalesPanelInfo salesPanelInfo = salesPanelInfoByOrder.get(orderNumber);
        if (salesPanelInfo == null) {
            LoggerHelper.error(logPrefix() + "Sales Panel Info not found for order #" + orderNumber);
        } else {
            LoggerHelper.info(logPrefix() + "Sales Panel Info retrieved for order #" + orderNumber);
        }
        return salesPanelInfo;
    }

    /**
     * Retrieve stored sales panel information for a specific order key.
     *
     * @param orderNumber The order number key
     * @return The stored SalesPanelInfo object, or null if not set
     */
    public SalesPanelInfo getSalesPanelInfo(int orderNumber) {
        SalesPanelInfo salesPanelInfo = salesPanelInfoByOrder.get(orderNumber);
        if (salesPanelInfo == null) {
            LoggerHelper.error(logPrefix() + "No Sales Panel Info mapped for explicit order #" + orderNumber);
        } else {
            LoggerHelper.info(logPrefix() + "Sales Panel Info retrieved by explicit key for order #" + orderNumber);
        }
        return salesPanelInfo;
    }
    
    /**
     * Store current order number for quick access
     * 
     * @param orderNumber The order number to store
     */
    public void setCurrentOrderNumber(String orderNumber) {
        currentOrderRawData.set(orderNumber);

        Integer parsedOrderNumber = tryParseOrderNumber(orderNumber);
        if (parsedOrderNumber != null) {
            currentOrderNumber.set(parsedOrderNumber);
        }

        LoggerHelper.info(logPrefix() + "Current order number context set to: " + orderNumber);
    }
    
    /**
     * Get the current order number
     * 
     * @return The stored order number, or null if not set
     */
    public String getCurrentOrderNumber() {
        String orderNumber = currentOrderRawData.get();
        if (orderNumber == null) {
            LoggerHelper.info(logPrefix() + "Current order number context is empty");
        }
        return orderNumber;
    }
    
    /**
     * Get formatted order number from sales panel info
     * 
     * @return Formatted order number (e.g., "Order #05"), or null if not available
     */
    public String getFormattedOrderNumber() {
        Integer num = resolveCurrentOrderNumber();
        if (num == null) {
            LoggerHelper.error("Cannot get formatted order number - current order number is not available");
            return null;
        }

        return num < 10 ? "Order #0" + num : "Order #" + num;
    }
    
    /**
     * Check if sales panel info is available
     * 
     * @return true if sales panel info is set, false otherwise
     */
    public boolean hasSalesPanelInfo() {
        Integer orderNumber = resolveCurrentOrderNumber();
        return orderNumber != null && salesPanelInfoByOrder.containsKey(orderNumber);
    }

    /**
     * Check if sales panel info exists for a specific order key.
     *
     * @param orderNumber The order number key
     * @return true if data is set for the provided order number, false otherwise
     */
    public boolean hasSalesPanelInfo(int orderNumber) {
        return salesPanelInfoByOrder.containsKey(orderNumber);
    }
    
    /**
     * Clear current thread's order context and its mapped data.
     */
    public void clear() {
        int beforeClearSize = salesPanelInfoByOrder.size();
        Integer orderNumber = resolveCurrentOrderNumber();
        if (orderNumber != null) {
            salesPanelInfoByOrder.remove(orderNumber);
            LoggerHelper.info(logPrefix() + "Cleared TestSessionData for order #" + orderNumber
                    + ", EntriesBefore=" + beforeClearSize + ", EntriesAfter=" + salesPanelInfoByOrder.size());
        } else {
            LoggerHelper.info(logPrefix() + "Cleared thread context without order key"
                    + ", EntriesBefore=" + beforeClearSize + ", EntriesAfter=" + salesPanelInfoByOrder.size());
        }

        currentOrderNumber.remove();
        currentOrderRawData.remove();
    }

    /**
     * Clear all stored order data across threads/sessions.
     * Use this for suite-level cleanup only.
     */
    public void clearAll() {
        LoggerHelper.info("[TestSessionData] Clearing all order data across threads. EntriesBefore=" + salesPanelInfoByOrder.size());
        salesPanelInfoByOrder.clear();
        currentOrderNumber.remove();
        currentOrderRawData.remove();
        LoggerHelper.info("[TestSessionData] ClearAll complete. EntriesAfter=" + salesPanelInfoByOrder.size());
    }
    
    /**
     * Get order number from stored sales panel info
     * 
     * @return The order number, or 0 if not available
     */
    public int getOrderNumber() {
        Integer orderNumber = resolveCurrentOrderNumber();
        if (orderNumber != null) {
            return orderNumber;
        }

        LoggerHelper.error("Cannot get order number - current order number is not available");
        return 0;
    }
    
    /**
     * Get subtotal from stored sales panel info
     * 
     * @return The subtotal amount, or 0.0 if not available
     */
    public double getSubtotal() {
        SalesPanelInfo salesPanelInfo = getSalesPanelInfo();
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
        SalesPanelInfo salesPanelInfo = getSalesPanelInfo();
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
        SalesPanelInfo salesPanelInfo = getSalesPanelInfo();
        if (salesPanelInfo == null) {
            LoggerHelper.error("Cannot get total - Sales Panel Info is null");
            return 0.0;
        }
        return salesPanelInfo.getTotal();
    }

    private Integer resolveCurrentOrderNumber() {
        Integer orderNumber = currentOrderNumber.get();
        if (orderNumber != null) {
            return orderNumber;
        }

        String orderNumberText = currentOrderRawData.get();
        if (orderNumberText != null) {
            LoggerHelper.info(logPrefix() + "Resolved order context from text value: " + orderNumberText);
        }
        return tryParseOrderNumber(orderNumberText);
    }

    private Integer tryParseOrderNumber(String orderNumberText) {
        if (orderNumberText == null || orderNumberText.trim().isEmpty()) {
            return null;
        }

        try {
            String digitsOnly = orderNumberText.replaceAll("[^0-9]", "");
            if (digitsOnly.isEmpty()) {
                return null;
            }
            return Integer.parseInt(digitsOnly);
        } catch (NumberFormatException ex) {
            LoggerHelper.error(logPrefix() + "Unable to parse order number: " + orderNumberText);
            return null;
        }
    }

    private String logPrefix() {
        return "[TestSessionData][Thread-" + Thread.currentThread().getId() + "] ";
    }
}




