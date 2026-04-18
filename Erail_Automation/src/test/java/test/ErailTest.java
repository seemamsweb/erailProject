package test;

import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.ErailHomePage;
import retry.RetryAnalyzer;
import utiles.DateUtil;
import utiles.ExcelUtil;

import java.util.List;

public class ErailTest extends BaseTest {

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void dropdownStationTest() throws Exception {

        ErailHomePage homePage = new ErailHomePage();

        // Step 2: Click on From field
        homePage.clickFromField();

        // Step 3: Clear From field
        homePage.clearFromField();

        // Step 4: Enter DEL
        homePage.enterFromStation("DEL");

        // Step 7: Capture dropdown list BEFORE selecting
        List<String> dropdownStations = homePage.getDropdownStations();

        System.out.println("Dropdown Stations:");
        for (String station : dropdownStations) {
            System.out.println(station);
        }

        // Validation: dropdown must have at least 4
        Assert.assertTrue(dropdownStations.size() > 0, "Dropdown is empty!");

        boolean containsDEL = dropdownStations.stream()
                .anyMatch(st -> st.toUpperCase().contains("DEL"));

        Assert.assertTrue(containsDEL, "Dropdown does not contain DEL station!");

        // Step 5: Select 4th station & print it
        String station4th = homePage.selectStationByIndex(4);
        System.out.println("4th station selected: " + station4th);

        // Excel Path
        String excelPath = System.getProperty("user.dir") + "/testdata/StationData.xlsx";
        ExcelUtil excelUtil = new ExcelUtil(excelPath);

        // Step 6: Read expected station codes from Excel
        List<String> expectedFromExcel = excelUtil.readData("ExpectedStations");

        // Step 7: Write dropdown stations into Excel
        excelUtil.writeData("DropdownStations", dropdownStations);

        // Compare expected vs actual
        List<String> missingCodes = excelUtil.getMissingStationCodes(expectedFromExcel, dropdownStations);

        // If mismatch write to excel
        if (!missingCodes.isEmpty()) {
            System.out.println("Missing Station Codes: " + missingCodes);
            excelUtil.writeMismatchStations(missingCodes);
        }

        // Assertion
        Assert.assertTrue(missingCodes.isEmpty(),
                "Expected stations NOT matching dropdown list! Missing codes: " + missingCodes);

        System.out.println("Excel Comparison PASSED");

        // Step 8: Select future date (+30 days)
        String futureDate = DateUtil.getFutureDate(30);
        homePage.selectDate(futureDate);

        System.out.println("Selected Date: " + futureDate);
    }
}