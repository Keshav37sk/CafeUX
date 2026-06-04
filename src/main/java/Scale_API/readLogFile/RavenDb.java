
package Scale_API.readLogFile;

import com.fasterxml.jackson.databind.JsonNode;
import helperMethods.LoggerHelper;

import java.util.List;

/**
 * Demo application class to fetch JSON objects from RavenDB
 * Connects to RavenDB at http://localhost:9900
 * Database: ScaleIntegration
 * RavenDB URL: http://localhost:9900/studio/index.html#databases/documents?&database=ScaleIntegration
 */
public class RavenDb {

    // ✅ Reusable method with the same logic as your original main
    public static void runRavenDbDemo(String orderKey) {

        RavenDbService ravenDbService = new RavenDbService();

        try {
            // 1. Fetch and store JSON object by OrderKey
            JsonNode orderDocument = ravenDbService.fetchAndStoreByOrderKey(orderKey);

            if (orderDocument != null) {

                LoggerHelper.info(orderDocument.toPrettyString());

                // Extract specific fields if available
                if (orderDocument.has("OrderKey")) {
                    LoggerHelper.info("\nExtracted OrderKey: " + orderDocument.get("OrderKey").asText());
                }
                if (orderDocument.has("ORBID")) {
                    LoggerHelper.info("Extracted ORBID: " + orderDocument.get("ORBID").asText());
                }
            }

            // 2. Fetch all documents matching OrderKey

            List<JsonNode> allDocuments = ravenDbService.fetchAllByOrderKey(orderKey);

            for (int i = 0; i < allDocuments.size(); i++) {
//                LoggerHelper.info("\nDocument " + (i + 1) + ":");
//                LoggerHelper.info(allDocuments.get(i).toPrettyString());
            }

            // 3. Execute custom RQL query
            String customQuery = "from @all_docs where OrderKey = '" + orderKey + "' limit 10";
            JsonNode queryResult = ravenDbService.executeQuery(customQuery);

            if (queryResult != null) {
//                LoggerHelper.info("\nQuery Result:");
//                LoggerHelper.info(queryResult.toPrettyString());
            }

        } catch (Exception e) {
            LoggerHelper.error("Error connecting to RavenDB: " + e.getMessage());
            LoggerHelper.info("\nMake sure RavenDB is running at http://localhost:9900");
            LoggerHelper.info("and the database 'ScaleIntegration' exists.");
            e.printStackTrace();
        }
    }
}
