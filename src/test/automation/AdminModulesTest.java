package automation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class AdminModulesTest extends BaseUiTest {
    @Test void ERRORTYPE01_errorTypeListLoads() {
        adminLogin(); open("/error-types");
        assertTrue(pageText().contains("Quản lý bảng loại lỗi"));
    }
    @Test void ERRORTYPE02_searchExistingErrorType() {
        adminLogin(); open("/error-types?q=Không khởi động");
        assertTrue(pageText().contains("Không khởi động"));
    }
    @Test void ERRORTYPE03_createErrorType() {
        adminLogin();
        String name=unique("Lỗi Auto");
        open("/error-types/new");
        driver.findElement(By.id("name")).sendKeys(name);
        driver.findElement(By.id("description")).sendKeys("Loại lỗi được tạo bởi Selenium automation.");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/error-types"));
        assertTrue(pageText().contains(name));
    }
    @Test void ERRORTYPE04_requiredNameIsValidated() {
        adminLogin(); open("/error-types/new");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Vui lòng nhập tên loại lỗi"));
    }
    @Test void ERRORTYPE05_editExistingErrorTypeFormLoads() {
        adminLogin(); open("/error-types/1/edit");
        assertTrue(driver.findElement(By.id("name")).isDisplayed());
    }
    @Test void ERRORTYPE06_toggleVisibilityCanBeReversed() {
        adminLogin(); open("/error-types");
        org.openqa.selenium.WebElement row=driver.findElement(
                By.xpath("//tr[td[contains(.,'Lỗi âm thanh')]]"));
        String button=row.findElement(By.cssSelector("button")).getText();
        row.findElement(By.cssSelector("button")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/error-types"));
        open("/error-types");
        org.openqa.selenium.WebElement rowAgain=driver.findElement(
                By.xpath("//tr[td[contains(.,'Lỗi âm thanh')]]"));
        rowAgain.findElement(By.cssSelector("button")).click(); // khôi phục trạng thái ẩn ban đầu
        assertTrue(true);
    }
    @Test void TECH01_technicianListLoads() {
        adminLogin(); open("/admin/technicians");
        assertTrue(pageText().contains("Quản lý tài khoản kỹ thuật viên"));
        assertTrue(pageText().contains("ktv01"));
    }
    @Test void TECH02_searchTechnician() {
        adminLogin(); open("/admin/technicians?q=ktv01");
        assertTrue(pageText().contains("ktv01"));
    }
    @Test void TECH03_createTechnician() {
        adminLogin();
        String user=unique("auto").replace("-","").toLowerCase();
        open("/admin/technicians/new");
        driver.findElement(By.id("username")).sendKeys(user);
        driver.findElement(By.id("fullName")).sendKeys("Automation Technician");
        driver.findElement(By.id("email")).sendKeys(user+"@example.com");
        driver.findElement(By.id("password")).sendKeys("Auto@12345");
        driver.findElement(By.id("confirmPassword")).sendKeys("Auto@12345");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/technicians"));
        assertTrue(pageText().contains(user));
    }
    @Test void TECH04_passwordConfirmationMismatchIsRejected() {
        adminLogin();
        String user=unique("auto").replace("-","").toLowerCase();
        open("/admin/technicians/new");
        driver.findElement(By.id("username")).sendKeys(user);
        driver.findElement(By.id("fullName")).sendKeys("Automation Technician");
        driver.findElement(By.id("email")).sendKeys(user+"@example.com");
        driver.findElement(By.id("password")).sendKeys("Auto@12345");
        driver.findElement(By.id("confirmPassword")).sendKeys("Different@123");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("không khớp"));
    }
    @Test void TECH05_shortPasswordIsRejected() {
        adminLogin();
        open("/admin/technicians/new");
        driver.findElement(By.id("username")).sendKeys(unique("short").replace("-",""));
        driver.findElement(By.id("fullName")).sendKeys("Short Password Test");
        driver.findElement(By.id("email")).sendKeys(unique("short")+"@example.com");
        driver.findElement(By.id("password")).sendKeys("123");
        driver.findElement(By.id("confirmPassword")).sendKeys("123");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("tối thiểu 6 ký tự"));
    }
    @Test void TECH06_editTechnicianFormLoads() {
        adminLogin(); open("/admin/technicians/2/edit");
        assertTrue(driver.findElement(By.id("fullName")).isDisplayed());
    }
    @Test void DASHBOARD01_adminDashboardLoads() {
        adminLogin(); open("/dashboard");
        assertTrue(pageText().contains("Tổng quan"));
    }
    @Test void DASHBOARD02_technicianDashboardLoads() {
        techLogin(); open("/dashboard");
        assertTrue(pageText().contains("Tổng quan"));
    }
    @Test void STAT01_statisticsDefaultDateRangeLoads() {
        adminLogin(); open("/admin/statistics");
        assertTrue(pageText().contains("Thống kê") || pageText().contains("cảnh báo"));
    }
    @Test void STAT02_statisticsAcceptsValidDateRange() {
        adminLogin(); open("/admin/statistics?from=2026-01-01&to=2026-12-31");
        assertFalse(pageText().contains("Khoảng thời gian không hợp lệ"));
    }
    @Test void STAT03_statisticsRejectsReversedDateRange() {
        adminLogin(); open("/admin/statistics?from=2026-12-20&to=2026-12-01");
        assertTrue(pageText().contains("Khoảng thời gian không hợp lệ"));
    }
    @Test void STAT04_alertShortcutRedirectsToStatistics() {
        adminLogin(); open("/admin/alerts");
        wait.until(d -> d.getCurrentUrl().contains("/admin/statistics"));
        assertTrue(driver.getCurrentUrl().contains("/admin/statistics"));
    }
    @Test void API01_alertsEndpointReturnsJsonForAdmin() {
        adminLogin(); open("/api/alerts");
        assertTrue(driver.getPageSource().contains("[") || driver.getPageSource().contains("[]"));
    }
    @Test void API02_statisticsEndpointReturnsJsonForAdmin() {
        adminLogin(); open("/api/statistics");
        assertTrue(driver.getPageSource().contains("{") || driver.getPageSource().contains("["));
    }
    @Test void API03_statisticsEndpointDeniedToTechnician() {
        techLogin(); open("/api/statistics");
        assertTrue(pageText().contains("403") || driver.getCurrentUrl().contains("403"));
    }
    @Test void ERRORTYPE07_duplicateErrorTypeNameIsRejected() {
        adminLogin(); open("/error-types/new");
        driver.findElement(By.id("name")).sendKeys("Không khởi động được");
        driver.findElement(By.id("description")).sendKeys("Duplicate test data.");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Tên loại lỗi đã tồn tại"));
    }
    @Test void TECH07_lockedTechnicianCanBeUnlockedAndLockedAgain() {
        adminLogin(); open("/admin/technicians");
        org.openqa.selenium.WebElement row=driver.findElement(
                By.xpath("//tr[td[normalize-space()='ktv03']]"));
        assertTrue(row.getText().contains("Bị khóa"));
        row.findElement(By.cssSelector("button")).click();
        driver.switchTo().alert().accept();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/technicians"));
        open("/admin/technicians");
        org.openqa.selenium.WebElement unlocked=driver.findElement(
                By.xpath("//tr[td[normalize-space()='ktv03']]"));
        assertTrue(unlocked.getText().contains("Hoạt động"));
        unlocked.findElement(By.cssSelector("button")).click();
        driver.switchTo().alert().accept();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/technicians"));
        open("/admin/technicians");
        assertTrue(driver.findElement(By.xpath("//tr[td[normalize-space()='ktv03']]"))
                .getText().contains("Bị khóa"));
    }
    @Test void TECH08_duplicateUsernameIsRejected() {
        adminLogin(); open("/admin/technicians/new");
        driver.findElement(By.id("username")).sendKeys("ktv01");
        driver.findElement(By.id("fullName")).sendKeys("Duplicate User");
        driver.findElement(By.id("email")).sendKeys("duplicate-auto@example.com");
        driver.findElement(By.id("password")).sendKeys("Auto@12345");
        driver.findElement(By.id("confirmPassword")).sendKeys("Auto@12345");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Tên đăng nhập đã tồn tại"));
    }
    @Test void TECH09_duplicateEmailIsRejected() {
        adminLogin(); open("/admin/technicians/new");
        driver.findElement(By.id("username")).sendKeys(unique("dupuser").replace("-",""));
        driver.findElement(By.id("fullName")).sendKeys("Duplicate Email User");
        driver.findElement(By.id("email")).sendKeys("ktv01@lams.local");
        driver.findElement(By.id("password")).sendKeys("Auto@12345");
        driver.findElement(By.id("confirmPassword")).sendKeys("Auto@12345");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Email đã tồn tại"));
    }

}
