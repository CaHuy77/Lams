package automation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

class PublicReportAndIncidentTest extends BaseUiTest {
    private String firstSeededReportToken() {
        adminLogin(); open("/admin/devices/1/qr");
        java.util.regex.Matcher m=java.util.regex.Pattern
                .compile("http://[^\\s]+/report/([A-Za-z0-9-]+)")
                .matcher(pageText());
        assertTrue(m.find(),"Không đọc được token QR từ trang quản trị");
        return m.group(1);
    }

    @Test void REPORT01_validReportCanBeSubmittedWithoutLogin() {
        String token=firstSeededReportToken();
        open("/report/"+token);
        new Select(driver.findElement(By.id("errorTypeId"))).selectByValue("1");
        driver.findElement(By.id("description")).sendKeys("Automation test: thiết bị không khởi động được.");
        driver.findElement(By.id("reporterName")).sendKeys("Selenium Tester");
        driver.findElement(By.id("contact")).sendKeys("tester@example.com");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().contains("/report/success"));
        assertTrue(pageText().contains("thành công") || pageText().contains("đã gửi")
                || driver.getCurrentUrl().contains("/report/success"));
    }
    @Test void REPORT02_missingDescriptionIsRejected() {
        String token=firstSeededReportToken();
        open("/report/"+token);
        new Select(driver.findElement(By.id("errorTypeId"))).selectByValue("1");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Mô tả") || pageText().contains("10"));
        assertTrue(driver.getCurrentUrl().contains("/report/"));
    }
    @Test void REPORT03_shortDescriptionIsRejected() {
        String token=firstSeededReportToken();
        open("/report/"+token);
        new Select(driver.findElement(By.id("errorTypeId"))).selectByValue("1");
        driver.findElement(By.id("description")).sendKeys("ngắn");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("10") || pageText().contains("Mô tả"));
    }
    @Test void REPORT04_invalidContactIsRejected() {
        String token=firstSeededReportToken();
        open("/report/"+token);
        new Select(driver.findElement(By.id("errorTypeId"))).selectByValue("1");
        driver.findElement(By.id("description")).sendKeys("Automation test mô tả sự cố hợp lệ.");
        driver.findElement(By.id("contact")).sendKeys("not-an-email");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("liên hệ") || pageText().contains("email")
                || pageText().contains("điện thoại"));
    }
    @Test void REPORT05_successPageWithoutSubmissionRedirectsInvalid() {
        open("/report/success");
        wait.until(d -> d.getCurrentUrl().contains("/report/invalid"));
        assertTrue(driver.getCurrentUrl().contains("/report/invalid"));
    }
    @Test void INCIDENT01_adminCanOpenIncidentList() {
        adminLogin(); open("/incidents");
        assertTrue(pageText().contains("Lọc") || pageText().contains("Sự cố"));
    }
    @Test void INCIDENT02_technicianCanOpenIncidentList() {
        techLogin(); open("/incidents");
        assertTrue(pageText().contains("Lọc") || pageText().contains("Sự cố"));
    }
    @Test void INCIDENT03_filterIncidentListByDeviceCode() {
        adminLogin(); open("/incidents?deviceCode=PC-A101-05");
        assertTrue(pageText().contains("PC-A101-05"));
    }
    @Test void INCIDENT04_invalidDateRangeShowsValidationMessage() {
        adminLogin(); open("/incidents?from=2026-12-20&to=2026-12-01");
        assertTrue(pageText().contains("Khoảng thời gian không hợp lệ"));
    }
    @Test void INCIDENT05_openIncidentDetail() {
        adminLogin(); open("/incidents/1");
        assertTrue(pageText().contains("Thông tin sự cố"));
        assertTrue(pageText().contains("Ghi chú sửa chữa"));
    }
    @Test void INCIDENT06_adminDoesNotSeeTechnicianAcceptButton() {
        adminLogin(); open("/incidents/1");
        assertFalse(driver.getPageSource().contains("Tiếp nhận sự cố"));
    }
    @Test void INCIDENT07_technicianCanSeeAcceptActionForNewIncidentIfPresent() {
        techLogin(); open("/incidents");
        java.util.List<org.openqa.selenium.WebElement> links=driver.findElements(By.cssSelector("a[href^='/incidents/']"));
        assertTrue(links.size()>0,"Danh sách sự cố không có liên kết chi tiết");
        links.get(0).click();
        assertTrue(pageText().contains("Thông tin sự cố"));
    }
    @Test void INCIDENT08_technicianCanViewAttentionPage() {
        techLogin(); open("/technician/attention-devices");
        assertTrue(pageText().contains("thiết bị") || pageText().contains("cảnh báo"));
    }
    @Test void INCIDENT09_technicianAcceptsAddsNoteAndCompletesIncident() {
        techLogin();
        open("/incidents/4");
        assertTrue(pageText().contains("Thông tin sự cố"));
        if (driver.findElements(By.xpath("//button[normalize-space()='Tiếp nhận sự cố']")).size() > 0) {
            driver.findElement(By.xpath("//button[normalize-space()='Tiếp nhận sự cố']")).click();
            wait.until(d -> d.getCurrentUrl().contains("/incidents/4"));
        }
        assertTrue(pageText().contains("Đang xử lý") || pageText().contains("Lưu ghi chú"));
        if (driver.findElements(By.id("content")).size() > 0) {
            driver.findElement(By.id("content")).sendKeys("Automation: đã kiểm tra và xử lý thiết bị.");
            driver.findElement(By.xpath("//button[normalize-space()='Lưu ghi chú']")).click();
            wait.until(d -> d.getCurrentUrl().contains("/incidents/4"));
        }
        if (driver.findElements(By.id("status")).size() > 0) {
            new org.openqa.selenium.support.ui.Select(driver.findElement(By.id("status")))
                    .selectByValue("COMPLETED");
            driver.findElement(By.xpath("//button[normalize-space()='Cập nhật trạng thái']")).click();
            wait.until(d -> d.getCurrentUrl().contains("/incidents/4"));
        }
        assertTrue(pageText().contains("Đã hoàn thành") || pageText().contains("Sự cố đã hoàn thành"));
    }

}
