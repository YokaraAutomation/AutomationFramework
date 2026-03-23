package Android;

import Pages.HomePage;
import Utils.BaseClass;
import io.appium.java_client.android.AndroidDriver;
import org.testng.annotations.BeforeMethod;

public class TestCase2 extends BaseClass {
    private AndroidDriver driver;
    private HomePage homePage;

    @BeforeMethod
    public void setup() {
        driver = getDriver();
        homePage = new HomePage(driver);
    }
}
