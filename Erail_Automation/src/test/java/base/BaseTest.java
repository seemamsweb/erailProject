package base;

import org.testng.annotations.AfterMethod;
import config.ConfigReader;
import org.testng.annotations.*;

import java.util.Properties;

@Listeners(listeners.TestListener.class)
public class BaseTest {

    DriverFactory df;
    Properties prop;

    @BeforeSuite
    public void loadConfig() {
        prop = ConfigReader.initProperties();
    }

    @BeforeMethod
    public void setup() {
        df = new DriverFactory();
        df.initDriver(prop.getProperty("browser"));
        DriverFactory.getDriver().get(prop.getProperty("url"));
    }

    
	@AfterMethod
    public void tearDown() {
        DriverFactory.getDriver().quit();
    }
}

