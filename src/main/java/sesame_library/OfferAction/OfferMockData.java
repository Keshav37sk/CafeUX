package sesame_library.OfferAction;

import java.util.ArrayList;
import java.util.List;

/**
 * Data class holding all configuration for an offer mock.
 * This is the Java equivalent of the OfferMockData type in cypost.
 */
public class OfferMockData {
    private List<OfferMainData> offerMainData;
    private String customerFirstName;
    private String customerLastName;
    private String customerId;
    private int customerType;
    private String dcsId;
    private String profanityCustomerOptedOut;
    private boolean isLoyalty;
    private boolean isLinkedPayment;
    private LinkedPaymentType linkedPaymentType;
    private double orderTotal;
    private String svCardNumber;
    private int svBalance;
    private int amountMinorUnit;
    private String orderKey;

    public OfferMockData() {
        this.offerMainData = new ArrayList<>();
        this.linkedPaymentType = LinkedPaymentType.NONE;
    }

    public List<OfferMainData> getOfferMainData() {
        return offerMainData;
    }

    public void setOfferMainData(List<OfferMainData> offerMainData) {
        this.offerMainData = offerMainData;
    }

    public String getCustomerFirstName() {
        return customerFirstName;
    }

    public void setCustomerFirstName(String customerFirstName) {
        this.customerFirstName = customerFirstName;
    }

    public String getCustomerLastName() {
        return customerLastName;
    }

    public void setCustomerLastName(String customerLastName) {
        this.customerLastName = customerLastName;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public int getCustomerType() {
        return customerType;
    }

    public void setCustomerType(int customerType) {
        this.customerType = customerType;
    }

    public String getDcsId() {
        return dcsId;
    }

    public void setDcsId(String dcsId) {
        this.dcsId = dcsId;
    }

    public String getProfanityCustomerOptedOut() {
        return profanityCustomerOptedOut;
    }

    public void setProfanityCustomerOptedOut(String profanityCustomerOptedOut) {
        this.profanityCustomerOptedOut = profanityCustomerOptedOut;
    }

    public boolean isLoyalty() {
        return isLoyalty;
    }

    public void setLoyalty(boolean loyalty) {
        isLoyalty = loyalty;
    }

    public boolean isLinkedPayment() {
        return isLinkedPayment;
    }

    public void setLinkedPayment(boolean linkedPayment) {
        isLinkedPayment = linkedPayment;
    }

    public LinkedPaymentType getLinkedPaymentType() {
        return linkedPaymentType;
    }

    public void setLinkedPaymentType(LinkedPaymentType linkedPaymentType) {
        this.linkedPaymentType = linkedPaymentType;
    }

    public double getOrderTotal() {
        return orderTotal;
    }

    public void setOrderTotal(double orderTotal) {
        this.orderTotal = orderTotal;
    }

    public String getSvCardNumber() {
        return svCardNumber;
    }

    public void setSvCardNumber(String svCardNumber) {
        this.svCardNumber = svCardNumber;
    }

    public int getSvBalance() {
        return svBalance;
    }

    public void setSvBalance(int svBalance) {
        this.svBalance = svBalance;
    }

    public int getAmountMinorUnit() {
        return amountMinorUnit;
    }

    public void setAmountMinorUnit(int amountMinorUnit) {
        this.amountMinorUnit = amountMinorUnit;
    }

    public String getOrderKey() {
        return orderKey;
    }

    public void setOrderKey(String orderKey) {
        this.orderKey = orderKey;
    }
}
