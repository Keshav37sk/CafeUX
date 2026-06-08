package sesame_library.OfferAction;

/**
 * Defines the types of linked payments for offer mocks.
 */
public enum LinkedPaymentType {
    NONE("NONE"),
    CARD("CARD"),
    STORED_VALUE_FC("STORED_VALUE_FC"),
    STORED_VALUE_DECLINED("STORED_VALUE_DECLINED"),
    STORED_VALUE_ACCEPTED("STORED_VALUE_ACCEPTED");

    private final String value;

    LinkedPaymentType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
