package helperMethods.interfaces;

import java.util.Map;

/**
 * Interface defining the contract for KVS Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently.
 */
public interface IKVSAction {

    default void validateKVSScreenDisplayed() {}

    default void validateOrderOnKVS(String orderNumber) {}

    default void validateOrderStatus(String orderNumber, String status) {}

    default void validateOrderItemOnKVS(String orderNumber, String itemName) {}
    default void validateItemQuantityOnKVS(String orderNumber, String itemName, String quantity) {}

    default void validateOrderTimer(String orderNumber) {}

    default void clickOrderOnKVS(String orderNumber) {}

    default void serveOrder(String monitor) {}

    default void markOrderAsComplete(String orderNumber) {}

    default void validateOrderCustomization(String orderNumber, String customization) {}

    default void validateOrderNotOnKVS(String orderNumber) {}

    default void validateKVSStation(String stationName) {}

    default void validateOrderPriority(String orderNumber, String priority) {}

    default void validateOrderType(String orderNumber, String orderType) {}

    default void doKvsValidation(String spotNumber, Map<String, Object> dataRecords) {}

    default void doKvsValidationWithOffer(String spotNumber, Map<String, Object> dataRecords) {}

    default void kvsValidateGeneralInformation(String nodeName, String monitorName, String status) {}

    default void kvsValidation(String nodeName, String monitorName, String Status) {}

    default void validateKVSOrderCount(int expectedCount) {}

    int getCurrentOrderNumber();

    default void validateBorderColorOfCell() {}

    default void validateMainORB(String monitorName, String expectedState) {}

    default void validateSwapTextForMultipleRecalls(String nodeName, String monitorName, String headerLeftText) {}

    default void checkPendingOrderStatus() {}

    default void validateElementVisible(String locatorNameInProp, String description) {}

    default void validateORB(String monitorName, String expectedStatus) {}

    default void miniOrbValidation(String monitorName, String status) {}

    default void checkKVSScreenForMultiOrder() {}

    default String validateRecallSecondOrderFirst(int numberOfOrdersToRecall) {
        return "";
    }

    default void serveKVSNext() {}

    default void validateKVSNext(String expectedProducts, String expectedPackaging, String monitorName, String status) {}

    default void validateMFYOrderWithLoadBalancing(String expectedProducts, String expectedPackaging, String monitorName, String sourceNodeName){}

}