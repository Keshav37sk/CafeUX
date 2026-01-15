package sesame_library;

import java.util.Properties;

public class POSActionsFactory {

	public static POSActionsBase getInstance(Properties prop, String market) {
		return new POSActionsBase(prop, market);

//        String marketName = market.toUpperCase().split("-")[0];
//        return switch (marketName) {
//            case "DE" -> new POSActionsDE(prop, market);
//            case "UK" -> new POSActionsUK(prop, market);
//            case "AU" -> new POSActionsAU(prop, market);
//            case "CA" -> new POSActionsCA(prop, market);
//            default -> new POSActionsBase(prop, market) {;
//                @Override
//                public void clearChoice(String choice) {
//                    throw new UnsupportedOperationException("Method not implemented for market: " + market);
//                }
//
//            };
//        };
	}
}
