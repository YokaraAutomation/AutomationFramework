package Utils;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

public class BaseClass {

    public static final String PLATFORM_NAME = "Android";
    public static final String AUTOMATION_NAME = "uiautomator2";
    public static final String APP_PACKAGE = "com.yokara.dev.v1";
    public static final String APP_ACTIVITY = "com.yokara.v3.MainActivity";

    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();
    private Properties props;

    @BeforeMethod
    public void setup() throws Exception {
        props = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/capabilities.properties")) {
            props.load(fis);
        }

        String appiumServerUrl = props.getProperty("appiumServerUrl", "http://127.0.0.1:4723");
        String appiumBasePath = props.getProperty("appiumBasePath", "");
        DesiredCapabilities caps = new DesiredCapabilities();
        String platformName = getRequiredProperty("platformName").trim();
        caps.setCapability("platformName", platformName);

        String normalizedPlatformName = platformName.toLowerCase();
        if (normalizedPlatformName.equals("android")) {
            caps.setCapability("appium:automationName", getRequiredProperty("automationName"));
            caps.setCapability("appium:appPackage", getRequiredProperty("appPackage"));
            caps.setCapability("appium:appActivity", getRequiredProperty("appActivity"));
            caps.setCapability("appium:deviceName", getRequiredProperty("deviceName"));

            String platformVersion = getOptionalProperty("platformVersion");
            if (platformVersion != null && !platformVersion.isBlank()) {
                caps.setCapability("appium:platformVersion", platformVersion);
            }

            String udid = getOptionalProperty("udid");
            if (udid != null && !udid.isBlank()) {
                caps.setCapability("appium:udid", udid);
            }

            AndroidDriver driver = createAndroidDriverWithFallback(appiumServerUrl, appiumBasePath, caps);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
            DRIVER.set(driver);
        } else if (normalizedPlatformName.equals("ios")) {
            throw new UnsupportedOperationException("iOS driver is not implemented yet.");
        } else {
            throw new IllegalArgumentException("Unsupported platformName: " + platformName);
        }

        writeAllureEnvironment(props);

    }

    private void writeAllureEnvironment(Properties properties) {
        try {
            Path allureResultsDir = Path.of("target", "allure-results");
            Files.createDirectories(allureResultsDir);

            Properties environment = new Properties();
            environment.setProperty("deviceName", properties.getProperty("deviceName", "unknown"));
            environment.setProperty("platformName", properties.getProperty("platformName", "unknown"));
            environment.setProperty("platformVersion", properties.getProperty("platformVersion", "unknown"));
            environment.setProperty("os.name", System.getProperty("os.name", "unknown"));
            environment.setProperty("java.version", System.getProperty("java.version", "unknown"));

            try (OutputStream out = Files.newOutputStream(allureResultsDir.resolve("environment.properties"))) {
                environment.store(out, "Allure environment");
            }
        } catch (Exception ignored) {
            // Ignore environment writing error to avoid blocking test execution.
        }
    }

    private AndroidDriver createAndroidDriverWithFallback(String configuredUrl, String configuredBasePath, DesiredCapabilities caps) throws Exception {
        List<URL> candidateEndpoints = resolveCandidateEndpoints(configuredUrl, configuredBasePath);
        List<String> statusErrors = new ArrayList<>();
        List<String> sessionErrors = new ArrayList<>();

        for (URL endpoint : candidateEndpoints) {
            String statusError = validateStatusEndpoint(endpoint);
            if (statusError != null) {
                statusErrors.add(endpoint + " -> " + statusError);
                continue;
            }

            try {
                System.out.println("Creating Appium session at: " + endpoint);
                System.out.println("Capabilities: " + buildCapabilitiesSummary(caps));
                return new AndroidDriver(endpoint, caps);
            } catch (Exception sessionError) {
                String errorMessage = sessionError.getClass().getSimpleName() + ": " + sessionError.getMessage();
                sessionErrors.add(endpoint + " -> " + errorMessage);
            }
        }

        StringBuilder message = new StringBuilder("Failed to create Appium session. Checked endpoints: ");
        for (int i = 0; i < candidateEndpoints.size(); i++) {
            if (i > 0) {
                message.append(", ");
            }
            message.append(candidateEndpoints.get(i));
        }
        if (!statusErrors.isEmpty()) {
            message.append(". Status check failures: ").append(String.join(" | ", statusErrors));
        }
        if (!sessionErrors.isEmpty()) {
            message.append(". Session creation failures: ").append(String.join(" | ", sessionErrors));
        }

        throw new RuntimeException(message.toString());
    }

    private List<URL> resolveCandidateEndpoints(String configuredUrl, String configuredBasePath) throws Exception {
        URL parsedConfiguredUrl = new URL(configuredUrl);
        URI configuredUri = parsedConfiguredUrl.toURI();
        String rootUrl = buildRootUrl(parsedConfiguredUrl);

        Set<String> candidates = new LinkedHashSet<>();
        candidates.add(normalizeEndpoint(configuredUri.toString()));

        String configuredPath = configuredUri.getPath();
        if (configuredPath == null || configuredPath.isBlank() || "/".equals(configuredPath)) {
            if (configuredBasePath != null && !configuredBasePath.isBlank()) {
                candidates.add(normalizeEndpoint(combineRootAndBasePath(rootUrl, configuredBasePath)));
            }
            candidates.add(normalizeEndpoint(combineRootAndBasePath(rootUrl, "/wd/hub")));
            candidates.add(normalizeEndpoint(combineRootAndBasePath(rootUrl, "/appium")));
        } else {
            candidates.add(normalizeEndpoint(rootUrl));
            candidates.add(normalizeEndpoint(combineRootAndBasePath(rootUrl, "/wd/hub")));
            candidates.add(normalizeEndpoint(combineRootAndBasePath(rootUrl, "/appium")));
        }

        List<URL> result = new ArrayList<>();
        for (String candidate : candidates) {
            result.add(new URL(candidate));
        }
        return result;
    }

    private String combineRootAndBasePath(String rootUrl, String basePath) {
        String normalizedBasePath = basePath.trim();
        if (!normalizedBasePath.startsWith("/")) {
            normalizedBasePath = "/" + normalizedBasePath;
        }
        return normalizeEndpoint(rootUrl + normalizedBasePath);
    }

    private String buildRootUrl(URL url) {
        StringBuilder root = new StringBuilder(url.getProtocol())
                .append("://")
                .append(url.getHost());
        if (url.getPort() != -1) {
            root.append(":").append(url.getPort());
        }
        return root.toString();
    }

    private String normalizeEndpoint(String endpoint) {
        String normalized = endpoint.trim();
        while (normalized.endsWith("/") && normalized.length() > "http://x".length()) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String validateStatusEndpoint(URL endpoint) {
        HttpURLConnection connection = null;
        try {
            String statusUrl = endpoint.toString() + "/status";
            connection = (HttpURLConnection) new URL(statusUrl).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);

            int statusCode = connection.getResponseCode();
            if (statusCode >= 200 && statusCode < 300) {
                return null;
            }
            return "HTTP " + statusCode + " from " + statusUrl;
        } catch (Exception ex) {
            return ex.getClass().getSimpleName() + ": " + ex.getMessage();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String buildCapabilitiesSummary(DesiredCapabilities caps) {
        return "platformName=" + caps.getCapability("platformName")
                + ", automationName=" + caps.getCapability("appium:automationName")
                + ", deviceName=" + caps.getCapability("appium:deviceName")
                + ", appPackage=" + caps.getCapability("appium:appPackage")
                + ", appActivity=" + caps.getCapability("appium:appActivity")
                + ", platformVersion=" + caps.getCapability("appium:platformVersion");
    }

    private String getRequiredProperty(String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required property in capabilities.properties: " + key);
        }
        return value.trim();
    }

    private String getOptionalProperty(String key) {
        String value = props.getProperty(key);
        if (value == null) {
            return null;
        }
        value = value.trim();
        return value.isBlank() ? null : value;
    }

    @AfterMethod
    public void closeApp() {
        AndroidDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }

    public static AndroidDriver getDriver() {
        return DRIVER.get();
    }

    public String getProperty(String key, String defaultValue) {
        return props == null ? defaultValue : props.getProperty(key, defaultValue);
    }

    public String getProperty(String key) {
        return props == null ? null : props.getProperty(key);
    }
}
