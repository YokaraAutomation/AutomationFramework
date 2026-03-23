package Utils;

import io.appium.java_client.AppiumDriver;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DriverUtils {
    public static String captureScreenshot(AppiumDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Cannot capture screenshot because driver is null.");
        }
        try {
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String timestamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
            String screenshotPath = "reports/html/screenshots/" + "screenshot_" + timestamp + ".png";
            Files.createDirectories(Path.of("reports/html/screenshots"));
            FileUtils.copyFile(srcFile, new File(screenshotPath));
            return screenshotPath;
        } catch (Exception e) {
            throw new RuntimeException("Failed to capture screenshot.", e);
        }
    }
}