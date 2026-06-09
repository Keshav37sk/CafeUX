package sesame_library.OfferAction;

/**
 * Defines the types of offers that can be mocked.
 * Maps directly to the offerType enum in cypost.
 */
public enum OfferType {
    OFFER("OFFER"),
    REWARD("REWARD"),
    SINGLE_VOUCHER("SINGLEVOUCHER"),
    MULTIPLE_VOUCHER("MULTIPLEVOUCHER"),
    PUNCH("PUNCH");

    private final String value;

    OfferType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
