package Utils;

import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class AllureFailureListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        AndroidDriver driver = BaseClass.getDriver();

        if (driver == null) {
            attachDebugText("Failure Screenshot Error",
                    "Cannot capture screenshot because driver is null for test: " + testName);
            return;
        }

        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Failure Screenshot - " + testName, "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception ex) {
            attachDebugText("Failure Screenshot Error",
                    "Cannot capture screenshot for test: " + testName + ". Reason: " + ex.getMessage());
        }
    }

    private void attachDebugText(String attachmentName, String content) {
        Allure.addAttachment(attachmentName, "text/plain",
                new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), ".txt");
    }
}
