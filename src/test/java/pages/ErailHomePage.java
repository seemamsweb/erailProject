package pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.*;

import base.DriverFactory;

public class ErailHomePage {

    WebDriver driver;
    WebDriverWait wait;

    public ErailHomePage() {
        driver = DriverFactory.getDriver();
        PageFactory.initElements(driver, this);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @FindBy(id = "txtStationFrom")
    WebElement fromField;

    // Visible dropdown list only
    By dropdownOptions = By.xpath("//div[@class='autocomplete']/div[normalize-space()!='']");

    // Date button (based on screenshot)
    By dateButton = By.xpath("//input[@type='button' and contains(@title,'Select Departure date')]");

    // Step 2: Click on From field
    public void clickFromField() {
        wait.until(ExpectedConditions.elementToBeClickable(fromField)).click();
    }

    // Step 3: Clear From field
    public void clearFromField() {
        wait.until(ExpectedConditions.elementToBeClickable(fromField)).click();
        fromField.sendKeys(Keys.CONTROL + "a");
        fromField.sendKeys(Keys.BACK_SPACE);
    }

    // Step 4: Enter station code
    public void enterFromStation(String station) {
        fromField.click();
        fromField.sendKeys(Keys.CONTROL + "a");
        fromField.sendKeys(Keys.BACK_SPACE);

        fromField.sendKeys(station);

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(dropdownOptions, 3));
    }

    // Step 7: Get dropdown stations list
    public List<String> getDropdownStations() {

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(dropdownOptions, 0));

        List<WebElement> options = driver.findElements(dropdownOptions);

        List<String> stations = new ArrayList<>();

        for (WebElement opt : options) {

            String text = (String) ((JavascriptExecutor) driver)
                    .executeScript("return arguments[0].innerText;", opt);

            text = text.replace("\n", "").trim();

            if (!text.isEmpty()) {

                // Extract last 3 chars (station code)
                if (text.length() >= 3) {
                    String code = text.substring(text.length() - 3).trim().toUpperCase();
                    stations.add(code);
                }
            }
        }

        return stations;
    }

    // Step 5: Select station by index
    public String selectStationByIndex(int index) {

        List<WebElement> elements = driver.findElements(dropdownOptions);

        if (elements.size() < index) {
            throw new RuntimeException("Dropdown has only " + elements.size()
                    + " stations. Cannot select index " + index);
        }

        WebElement stationToSelect = elements.get(index - 1);
        String stationName = stationToSelect.getText().trim();

        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", stationToSelect);

        return stationName;
    }

    // Step 8: Select future date (+30 days)
    public void selectDate(String date) {

        WebElement dateElement = wait.until(ExpectedConditions.visibilityOfElementLocated(dateButton));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dateElement);

        // Click to open calendar
        dateElement.click();

        // Set date value using JS (input type=button cannot use sendKeys)
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].setAttribute('value', arguments[1]);",
                dateElement, date
        );

        System.out.println("Date set in Sort on Date: " + date);
    }
}