package automation;

import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BaseUiTest {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected final String baseUrl = System.getProperty("lams.baseUrl",
            System.getenv().getOrDefault("LAMS_BASE_URL", "http://localhost:8080"));
    protected final String adminUser = System.getProperty("lams.admin.username",
            System.getenv().getOrDefault("LAMS_ADMIN_USER", "admin01"));
    protected final String adminPass = System.getProperty("lams.admin.password",
            System.getenv().getOrDefault("LAMS_ADMIN_PASSWORD", "Admin@123"));
    protected final String techUser = System.getProperty("lams.tech.username",
            System.getenv().getOrDefault("LAMS_TECH_USER", "ktv01"));
    protected final String techPass = System.getProperty("lams.tech.password",
            System.getenv().getOrDefault("LAMS_TECH_PASSWORD", "Ktv@12345"));

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications", "--disable-popup-blocking");
        if (Boolean.getBoolean("lams.headless")) {
            options.addArguments("--headless=new", "--window-size=1440,1000");
        }
        driver = new ChromeDriver(options); // Selenium Manager tự tìm ChromeDriver
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(300));
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    protected void open(String path) {
        driver.get(baseUrl + path);
        wait.until(d -> ((String)((org.openqa.selenium.JavascriptExecutor)d)
                .executeScript("return document.readyState")).equals("complete"));
    }

    protected void login(String username, String password) {
        open("/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.cssSelector("form button[type='submit']")).click();
    }

    protected void adminLogin() { login(adminUser, adminPass); }
    protected void techLogin() { login(techUser, techPass); }

    protected void clickText(String text) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[self::a or self::button][normalize-space()='" + text + "']"))).click();
    }

    protected String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    protected String unique(String prefix) {
        return prefix + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmssSSS"));
    }

    protected void selectValue(String id, String value) {
        new Select(driver.findElement(By.id(id))).selectByValue(value);
    }

    protected void fillRoom(String code, String name) {
        driver.findElement(By.id("code")).clear();
        driver.findElement(By.id("code")).sendKeys(code);
        driver.findElement(By.id("name")).clear();
        driver.findElement(By.id("name")).sendKeys(name);
        driver.findElement(By.id("location")).sendKeys("Khu kiểm thử tự động");
        driver.findElement(By.id("note")).sendKeys("Dữ liệu Selenium Automation");
    }

    protected void screenshot(String testName) {
        try {
            File dir = new File("target/automation-screenshots");
            dir.mkdirs();
            File output = new File(dir, testName + "-" +
                    System.currentTimeMillis() + ".png");
            ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE)
                    .renameTo(output);
        } catch (Exception ignored) { }
    }

    @AfterEach
    void stopBrowser(TestInfo info) {
        if (driver != null) {
            // Lưu ảnh kết thúc mỗi test để có bằng chứng thao tác.
            screenshot(info.getDisplayName().replaceAll("[^a-zA-Z0-9-_]", "_"));
            driver.quit();
        }
    }
}
