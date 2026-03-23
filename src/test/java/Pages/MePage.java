package Pages;

import Utils.Master;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.support.PageFactory;

public class MePage extends Master {
    AndroidDriver driver;

    public MePage(AndroidDriver driver){
        super();
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }
}
