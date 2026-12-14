package automation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class AuthenticationAndPermissionTest extends BaseUiTest {
    @Test void AUTH01_loginPageLoads() {
        open("/login");
        assertTrue(pageText().contains("Đăng nhập"));
        assertTrue(driver.findElement(By.id("username")).isDisplayed());
        assertTrue(driver.findElement(By.id("password")).isDisplayed());
    }
    @Test void AUTH02_adminCanLogin() {
        adminLogin();
        assertTrue(driver.getCurrentUrl().contains("/dashboard"));
        assertTrue(pageText().contains("Tổng quan"));
    }
    @Test void AUTH03_technicianCanLogin() {
        techLogin();
        assertTrue(driver.getCurrentUrl().contains("/dashboard"));
    }
    @Test void AUTH04_wrongPasswordIsRejected() {
        login(adminUser, "Wrong-password-123");
        wait.until(d -> d.getCurrentUrl().contains("/login"));
        assertTrue(driver.getCurrentUrl().contains("error"));
    }
    @Test void AUTH05_unknownUsernameIsRejected() {
        login("unknown-auto-user", "Anything123");
        wait.until(d -> d.getCurrentUrl().contains("/login"));
        assertTrue(driver.getCurrentUrl().contains("error"));
    }
    @Test void AUTH06_lockedAccountCannotLogin() {
        login("ktv03", "Ktv@12345");
        wait.until(d -> d.getCurrentUrl().contains("/login"));
        assertTrue(driver.getCurrentUrl().contains("locked"));
    }
    @Test void AUTH07_anonymousUserIsRedirectedFromDashboard() {
        open("/dashboard");
        wait.until(d -> d.getCurrentUrl().contains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }
    @Test void AUTH08_anonymousUserCanOpenPublicReportInvalidPage() {
        open("/report/invalid");
        assertTrue(driver.getCurrentUrl().contains("/report/invalid"));
    }
    @Test void ROLE01_adminCanOpenAdminRooms() {
        adminLogin(); open("/admin/rooms");
        assertTrue(pageText().contains("Quản lý phòng máy"));
    }
    @Test void ROLE02_technicianCannotOpenAdminRooms() {
        techLogin(); open("/admin/rooms");
        assertTrue(pageText().contains("403") || pageText().contains("không có quyền")
                || pageText().contains("Không có quyền"));
    }
    @Test void ROLE03_technicianCanOpenIncidents() {
        techLogin(); open("/incidents");
        assertTrue(pageText().contains("Sự cố") || pageText().contains("Lọc"));
    }
    @Test void ROLE04_adminCanViewIncidents() {
        adminLogin(); open("/incidents");
        assertTrue(pageText().contains("Sự cố") || pageText().contains("Lọc"));
    }
    @Test void ROLE05_adminCanOpenStatistics() {
        adminLogin(); open("/admin/statistics");
        assertTrue(pageText().contains("Thống kê") || pageText().contains("cảnh báo"));
    }
    @Test void ROLE06_technicianCanOpenAttentionDevices() {
        techLogin(); open("/technician/attention-devices");
        assertTrue(pageText().contains("thiết bị") || pageText().contains("cảnh báo"));
    }
    @Test void AUTH09_logoutReturnsToLogin() {
        adminLogin();
        driver.findElement(By.cssSelector("form[action*='/logout'] button")).click();
        wait.until(d -> d.getCurrentUrl().contains("/login"));
        assertTrue(driver.getCurrentUrl().contains("logout"));
    }
}
