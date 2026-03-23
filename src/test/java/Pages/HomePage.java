package Pages;

import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Allure;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import Utils.*;


public class HomePage extends Master {
    AndroidDriver driver;

    public static final String ACCEPT = "Cho phép";
    public static final String DENY = "Không cho phép";

    public static final String acceptButtonXpath = "//android.widget.Button[@resource-id=\"com.android.permissioncontroller:id/permission_allow_button\"]";
    public static final String closeIconXpath = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.ImageView[3]\n";
    public static final String searchBoxXpath = "//android.widget.ImageView[@content-desc=\"Nhập tên bài hát, thành viên hoặc ID\"]";

    @FindBy(xpath = acceptButtonXpath)
    private WebElement acceptButton;

    @FindBy(xpath = closeIconXpath)
    private WebElement closeIcon;

    @FindBy(xpath = searchBoxXpath)
    private WebElement searchBox;

    public HomePage(AndroidDriver driver) {
        super();
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void permisionNotification (String permission) {
        Allure.step("Permision notification", () -> {
            String popUpXpath = String.format("//android.widget.Button[@text='%s']", permission);
            clickElement(popUpXpath);
        });
    }

    public void search() {
        System.out.println("Print element in page class");
        clickElement(acceptButtonXpath);
        waitForClickableElement(searchBoxXpath).click();
    }
}
