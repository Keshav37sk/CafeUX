package sesame_legacy_library;

public class PosConstantsLegacy {

    private final String node;
    private final String baseUrl;

    public PosConstantsLegacy(String node, String baseUrl) {
        this.node = node;
        this.baseUrl = baseUrl;
    }

    public String getCashdrawerStatusUrl() {
        return String.format("%s/cashdrawer/state?node=%s", baseUrl, node);
    }

    public String getCashdrawerCloseUrl() {
        return String.format("%s/cashdrawer/close", baseUrl);
    }

    public String getCashdrawerClosePayload() {
        return String.format("{\"node\": \"%s\"}", node);
    }

    public String serveUrl(String monitor) {
        return String.format("%s/api/bumpbar/key/name", baseUrl);
    }

    public String servePayload(String monitor) {
        if ("dtp".equalsIgnoreCase(monitor) || "dlvr".equalsIgnoreCase(monitor)) {
            return String.format("{ \"key\": \"runnerServe\", \"nodename\": \"%s\" }", node);
        } else if ("fcx".equalsIgnoreCase(monitor)) {
            return String.format("{ \"key\": \"serve\", \"nodename\": \"%s\" }", node);
        } else if ("dtr".equalsIgnoreCase(monitor)) {
            return String.format("{ \"key\": \"serve\", \"nodename\": \"%s\" }", node);
        } else {
            return String.format("{ \"key\": \"serve\", \"nodename\": \"%s\" }", node);
        }
    }
}
