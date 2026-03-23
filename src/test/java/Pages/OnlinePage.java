package Pages;

import Utils.Master;
import io.qameta.allure.Allure;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;

public class OnlinePage extends Master {
    AndroidDriver driver;
    HomePage homePage = new HomePage(driver);

    public static final String ONLINE_PAGE = "//android.widget.ImageView[@content-desc= 'Trực tuyến']";
    public static final String liveRoomOnSuggestScreenXpath = "(//android.widget.ScrollView//android.view.View[contains(@content-desc,'Talk')])[1]";
    public static final String gift = "//android.widget.TextView[@resource-id='com.yokara.dev.v1:id/titleNoRow1' and @text='Gấu Bắc Cực']";
    public static final String sendGiftButton = "//android.widget.TextView[@resource-id='com.yokara.dev.v1:id/sendGift']";
    public static final String orderSongIcon = "//android.widget.ImageView[@resource-id='com.yokara.dev.v1:id/btnOrderSong']";
    public static final String singType = "//android.widget.ImageView[@content-desc='%s']";
    public static final String userOnline = "//android.widget.TextView[@resource-id='com.yokara.dev.v1:id/tvName' and @text='%s']";


    @FindBy(xpath = ONLINE_PAGE)
    private WebElement onlinePage;

    @FindBy(xpath = liveRoomOnSuggestScreenXpath)
    private WebElement liveRoomOnSuggestScreen;

    public OnlinePage(AndroidDriver driver) {
        super();
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void naviageToOnlinePage () {
        Allure.step("Allow notification permission if popup is displayed", () -> {
            homePage.permisionNotification(HomePage.ACCEPT);
        });
        Allure.step("Navigate to Online page", () -> {
            clickElement(ONLINE_PAGE);
        });
    }

    //Check push git - xóa dòng này đi

    public void joinRoom () {
        Allure.step("Join liveroom", () -> {
            clickElement(liveRoomOnSuggestScreen);
            waitForVisibleElement("//android.widget.ImageView[@resource-id='com.yokara.dev.v1:id/ivRoomKara']");
        });
    }

    public void enterPassword(String pasword) {
        Allure.step("Enter password", () -> {
            WebElement passwordFieldElement = driver.findElement(By.id("com.yokara.dev.v1:id/pinView"));
            sendKeys(passwordFieldElement, pasword);
        });
    }

    public void clickListGift () {
        Allure.step("Click list gifts", () -> {
            clickElement("//android.widget.LinearLayout[@resource-id='com.yokara.dev.v1:id/btnGift']");
        });
    }

    public void sendGiftInLiveRoom () {
        Allure.step("Send gift in liveroom", () -> {
            clickElement("(//android.widget.LinearLayout[@resource-id='com.yokara.dev.v1:id/lnIcoin1'])[2]");
            clickElement(sendGiftButton);
            waitForVisibleElement("//android.widget.TextView[contains(@text, 'Thu Thu: Tặng Thu Thu')]");
        });
    }

    public void checkGiftCommentAfterSendGift (String giftComment) {
        Allure.step("Check send comment successful", () -> {
            waitForVisibilityOfElement(By.xpath(giftComment));
            boolean giftCommentIsDisplayed = driver.findElement(By.xpath(giftComment)).isDisplayed();
            if(giftCommentIsDisplayed) {
                Assert.assertTrue(true, "Gift comment is display");
            }
            else {
                Assert.assertTrue(false, "Gift comment isn't display");
            }
        });
    }

    public void queueSong (String selectSingType) {
        Allure.step("Queue Song", () -> {
            clickElement(orderSongIcon);
            clickElement("(//android.view.View[@content-desc='Queueing'])[2]");
            clickElement("//android.widget.Button[@resource-id='com.android.permissioncontroller:id/permission_allow_foreground_only_button']");
            //clickElement("//android.widget.ImageView[@content-desc='Live video']");
            String singTypeXpath = String.format(singType, selectSingType);
            WebElement liveAudioType = driver.findElement(By.xpath(singTypeXpath));
            clickElement(liveAudioType);
        });
    }

    public void openListRoomUserOnline () {
        Allure.step("Open list room user online", () -> {
            clickElement("//android.widget.RelativeLayout[@resource-id='com.yokara.dev.v1:id/lnNumberUser']");
        });
    }

    public void openListGiftsFromRoomUserOnline (String userName) {
        Allure.step("Open List Gifts From Room User Online", () -> {
            String xpathUserOnline = String.format(userOnline, userName);
            clickElement(xpathUserOnline);
            clickElement("//android.widget.TextView[@text='Tặng quà']");
            waitForVisibleElement("//android.widget.TextView[@resource-id='com.yokara.dev.v1:id/titleNoRow1' and @text='Rương may mắn']");
        });
    }

    public void sendComment (String commentContent) {
        Allure.step("Send comment in liveRoom", () -> {
            WebElement chatBox = driver.findElement(By.id("com.yokara.dev.v1:id/tvComment"));
            clickElement(chatBox);
            sendKeys("//android.widget.EditText[@resource-id='com.yokara.dev.v1:id/edtComment']", commentContent);
            clickElement("//android.widget.RelativeLayout[@resource-id='com.yokara.dev.v1:id/rlSubmitButton']");
            waitForInvisibilityOfElement("//android.widget.RelativeLayout[@resource-id='com.yokara.dev.v1:id/rlSubmitButton']");
        });

    }

    public void checkSendCommentSuccessful (String comment) {
        Allure.step("Check send comment successful", () -> {
            waitForVisibilityOfElement(By.id(comment));
            boolean commentIsDisplayed = driver.findElement(By.id(comment)).isDisplayed();
            if(commentIsDisplayed) {
                Assert.assertTrue(true, "Send comment successfully");
            }
            else {
                Assert.assertTrue(false, "Send comment failed");
            }
        });
    }

    public void searchLiveRoom (String roomNameOrUID) {
        Allure.step("Search liveRoom", () -> {
            clickElement("//android.widget.ImageView[@content-desc='Nhập ID, tên phòng']");
            String searchBoxXpath = "//android.widget.EditText";
            sendKeys(searchBoxXpath, roomNameOrUID);
            driver.pressKey(new KeyEvent(AndroidKey.ENTER));
            waitForClickableElement("//android.view.View[contains(@content-desc,'hayyyyy ho')]");
        });
    }

    public void joinRoomFromSearch (String roomName) {
        Allure.step("Join liveRoom from search", () -> {
            String liveRoomXpath = String.format("//android.view.View[contains(@content-desc,'%s')]", roomName);
            clickElement(liveRoomXpath);
        });
    }

    public void checkJoinRoomtSuccessful () {
        Allure.step("Check join liveRoom successful", () -> {
            String giftIconId = "com.yokara.dev.v1:id/lnInfoRoomName";
            waitForVisibilityOfElement(By.id(giftIconId));
            boolean giftIconDisplayed = driver.findElement(By.id("com.yokara.dev.v1:id/lnInfoRoomName")).isDisplayed();
            if(giftIconDisplayed) {
                Assert.assertTrue(true, "Join liveRoom successful");
            }
            else {
                Assert.assertTrue(false, "Cannot join liveRoom");
            }
        });
    }
}
