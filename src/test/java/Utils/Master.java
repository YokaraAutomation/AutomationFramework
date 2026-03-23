package Utils;

import io.appium.java_client.android.AndroidDriver;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.List;

public class Master{

    public AndroidDriver driver;
    private static final Duration DEFAULT_WAIT = Duration.ofSeconds(10);

    public Master() {
        this.driver = BaseClass.getDriver();
    }

    //Chờ Element hiển thị trên màn hình - Check đọc text, kiểm tra hiển thị
    protected WebElement waitForVisibleElement(String xpath) {
        return new WebDriverWait(driver, DEFAULT_WAIT)
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
    }

    //Chờ Element hiển thị trên màn hình - Dùng trực tiếp WebElement
    protected WebElement waitForVisibleElement(WebElement element) {
        return new WebDriverWait(driver, DEFAULT_WAIT)
                .until(ExpectedConditions.visibilityOf(element));
    }

    //Chờ Element có thể click - Check trường hợp click
    protected WebElement waitForClickableElement(String xpath) {
        return new WebDriverWait(driver, DEFAULT_WAIT)
                .until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
    }

    //Chờ Element có thể click - Dùng trực tiếp WebElement
    protected WebElement waitForClickableElement(WebElement element) {
        return new WebDriverWait(driver, DEFAULT_WAIT)
                .until(ExpectedConditions.elementToBeClickable(element));
    }

    //Chờ Element không còn trong DOM nữa - Check trường hợp loading hoặc popup biến mất
    protected Boolean waitForInvisibilityOfElement(String xpath) {
        return new WebDriverWait(driver, DEFAULT_WAIT)
                .until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(xpath)));
    }

    //Chờ text xuất hiện bên trong Element - Check toast/message
    protected Boolean waitForTextToBePresentInElement(String xpath, String expectedText) {
        return new WebDriverWait(driver, DEFAULT_WAIT)
                .until(ExpectedConditions.textToBePresentInElementLocated(By.xpath(xpath), expectedText));
    }

    //Chờ element có exact attribute value (không chứa, mà bằng đúng) - Check state
    protected Boolean waitForAttributeToBe(String xpath, String attribute, String value) {
        return new WebDriverWait(driver, DEFAULT_WAIT)
                .until(ExpectedConditions.attributeToBe(By.xpath(xpath), attribute, value));
    }

    //Chờ Element hiển thị trên màn hình - By locator - Hỗ trợ id, accessibilityId, className...
    //Ví dụ:
    //waitForVisibilityOfElement(MobileBy.AccessibilityId("login-button"));
    //waitForVisibilityOfElement(By.id("com.example:id/tv_welcome"));
    protected WebElement waitForVisibilityOfElement(By locator) {
        return new WebDriverWait(driver, DEFAULT_WAIT)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void clickElement(String xpath) {
        try {
            waitForClickableElement(xpath).click();
        } catch (Exception e) {
            Assert.fail("Click element failed with xpath: " + xpath, e);
        }
    }

    public void clickElement(WebElement element) {
        try {
            waitForClickableElement(element).click();
        } catch (Exception e) {
            Assert.fail("Click element failed for provided WebElement", e);
        }
    }

    //Nhập text
    public void sendKeys(String xpath, String text) {
        try {
            WebElement element = waitForClickableElement(xpath);
            element.clear();
            element.sendKeys(text);
        } catch (Exception e) {
            Assert.fail("Send keys failed with xpath: " + xpath + ", text: " + text, e);
        }
    }

    //Nhập text
    public void sendKeys(WebElement element, String text) {
        try {
            WebElement textBoxElement = waitForClickableElement(element);
            textBoxElement.clear();
            textBoxElement.sendKeys(text);
        } catch (Exception e) {
            Assert.fail("Send keys failed for provided WebElement, text: " + text, e);
        }
    }

}