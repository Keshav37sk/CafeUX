package sesame_tests;

import helperMethods.LoggerHelper;
import org.testng.annotations.Test;

public class FCCashlessTestcases extends BaseTest {
    @Override
    protected String getReportName() {
        return "FC Cashless Testcases";
    }

    @Override
    protected String getReportFileName() {
        return "FC Cashless Testcases";
    }

    @Override
    protected String getCleanupMode() {
        return "FC";
    }

}
