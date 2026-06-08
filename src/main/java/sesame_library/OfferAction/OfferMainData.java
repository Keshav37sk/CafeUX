package sesame_library.OfferAction;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the main data for a single offer within an offer mock configuration.
 * Each offer has a type, promotion code, optional crew message, and item code groups.
 */
public class OfferMainData {
    private OfferType offerType;
    private String promotionCode;
    private String crewMessage;
    private List<List<String>> itemCodeGroups;

    public OfferMainData() {
        this.crewMessage = "";
        this.itemCodeGroups = new ArrayList<>();
    }

    public OfferMainData(OfferType offerType, String promotionCode) {
        this.offerType = offerType;
        this.promotionCode = promotionCode;
        this.crewMessage = "";
        this.itemCodeGroups = new ArrayList<>();
    }

    public OfferType getOfferType() {
        return offerType;
    }

    public void setOfferType(OfferType offerType) {
        this.offerType = offerType;
    }

    public String getPromotionCode() {
        return promotionCode;
    }

    public void setPromotionCode(String promotionCode) {
        this.promotionCode = promotionCode;
    }

    public String getCrewMessage() {
        return crewMessage;
    }

    public void setCrewMessage(String crewMessage) {
        this.crewMessage = crewMessage;
    }

    public List<List<String>> getItemCodeGroups() {
        return itemCodeGroups;
    }

    public void setItemCodeGroups(List<List<String>> itemCodeGroups) {
        this.itemCodeGroups = itemCodeGroups;
    }
}
