package Android;

import Pages.*;
import Utils.BaseClass;
import io.appium.java_client.android.AndroidDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class Demo extends BaseClass {

    private AndroidDriver driver;
    private HomePage homePage;
    private MePage mePage;
    private MainPage mainPage;
    private OnlinePage onlinePage;

    @BeforeMethod
    public void setUp() {
        driver = getDriver();
        homePage = new HomePage(driver);
        mePage = new MePage(driver);
        mainPage = new MainPage(driver);
        onlinePage = new OnlinePage(driver);
    }

    @Test
    public void commentInLiveRoom () throws InterruptedException {
        onlinePage.naviageToOnlinePage();
        onlinePage.joinRoom();
        onlinePage.checkJoinRoomtSuccessful();
        onlinePage.sendComment("Demo");
        //Thread.sleep(3000);
        String commentId = "com.yokara.dev.v1:id/nameUser";
        onlinePage.checkSendCommentSuccessful(commentId);
    }

    @Test
    public void joinPrivateRoom () throws InterruptedException {
        onlinePage.naviageToOnlinePage();
        onlinePage.searchLiveRoom("1303");
        onlinePage.joinRoomFromSearch("hayyyyy ho");
        Thread.sleep(3000);
        onlinePage.enterPassword("1113");
        //Thread.sleep(3000);
        onlinePage.checkJoinRoomtSuccessful();
    }


    @Test
    public void sendGiftInLiveRoom () throws InterruptedException {
        onlinePage.naviageToOnlinePage();
        onlinePage.joinRoom();
        onlinePage.openListRoomUserOnline();
        onlinePage.openListGiftsFromRoomUserOnline("Thu Thu");
        onlinePage.sendGiftInLiveRoom();
        Thread.sleep(2000);
        String giftComment = "//android.widget.TextView[contains(@text, 'Thu Thu: Tặng Thu Thu')]";
        onlinePage.checkGiftCommentAfterSendGift(giftComment);
    }
}
