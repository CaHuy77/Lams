package automation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

class DeviceAndQrTest extends BaseUiTest {
    @Test void DEVICE01_deviceListLoads() {
        adminLogin(); open("/admin/devices");
        assertTrue(pageText().contains("Quản lý thiết bị"));
        assertTrue(pageText().contains("PC-A101-01"));
    }
    @Test void DEVICE02_searchByDeviceCode() {
        adminLogin(); open("/admin/devices?q=PC-A101-01");
        assertTrue(pageText().contains("PC-A101-01"));
    }
    @Test void DEVICE03_filterByRoom() {
        adminLogin(); open("/admin/devices?roomId=1");
        assertTrue(pageText().contains("PC-A101-01"));
    }
    @Test void DEVICE04_createFormContainsRequiredFields() {
        adminLogin(); open("/admin/devices/new");
        assertTrue(driver.findElement(By.id("roomId")).isDisplayed());
        assertTrue(driver.findElement(By.id("code")).isDisplayed());
        assertTrue(driver.findElement(By.id("name")).isDisplayed());
        assertTrue(driver.findElement(By.id("type")).isDisplayed());
    }
    @Test void DEVICE05_requiredFieldsAreValidated() {
        adminLogin(); open("/admin/devices/new");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Vui lòng nhập mã thiết bị")
                || pageText().contains("Vui lòng nhập tên thiết bị"));
    }
    @Test void DEVICE06_createAndSearchDevice() {
        adminLogin();
        String code=unique("AUTO-PC");
        open("/admin/devices/new");
        new Select(driver.findElement(By.id("roomId"))).selectByValue("1");
        driver.findElement(By.id("code")).sendKeys(code);
        driver.findElement(By.id("name")).sendKeys("Selenium Test Device");
        new Select(driver.findElement(By.id("type"))).selectByValue("COMPUTER");
        driver.findElement(By.id("description")).sendKeys("Thiết bị được tạo bởi Selenium");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/devices"));
        open("/admin/devices?q="+code);
        assertTrue(pageText().contains(code));
    }
    @Test void DEVICE07_editDeviceFormLoads() {
        adminLogin(); open("/admin/devices");
        driver.findElement(By.xpath("//tr[td[contains(.,'PC-A101-01')]]//a[normalize-space()='Sửa']")).click();
        assertEquals("PC-A101-01",driver.findElement(By.id("code")).getAttribute("value"));
    }
    @Test void DEVICE08_qrPageLoadsForSeededDevice() {
        adminLogin(); open("/admin/devices/1/qr");
        assertTrue(pageText().contains("mã QR") || pageText().contains("Mã QR"));
    }
    @Test void DEVICE09_qrPngCanBeRequested() {
        adminLogin(); open("/admin/devices/1/qr/image");
        assertTrue(driver.getCurrentUrl().contains("/qr/image"));
        assertTrue(driver.findElement(By.tagName("body")).isDisplayed());
    }
    @Test void DEVICE10_qrDownloadEndpointResponds() {
        adminLogin(); open("/admin/devices/1/qr/download");
        assertTrue(driver.getCurrentUrl().contains("/qr/download"));
    }
    @Test void QR01_existingQrContainsPublicReportUrl() {
        adminLogin(); open("/admin/devices/1/qr");
        assertTrue(pageText().contains("/report/"));
    }
    @Test void QR02_publicReportFormCanBeOpenedWithoutLogin() {
        open("/admin/devices/1/qr");
        String body=pageText();
        java.util.regex.Matcher m=java.util.regex.Pattern
                .compile("http://[^\\s]+/report/([A-Za-z0-9-]+)")
                .matcher(body);
        assertTrue(m.find(),"Không tìm thấy URL QR trên trang QR");
        open("/report/"+m.group(1));
        assertTrue(pageText().contains("Báo cáo sự cố"));
        assertTrue(driver.findElement(By.id("description")).isDisplayed());
    }
    @Test void QR03_unknownTokenShowsInvalidPage() {
        open("/report/not-a-real-qr-token-automation");
        assertTrue(driver.getPageSource().contains("không hợp lệ")
                || driver.getPageSource().contains("Không tìm thấy")
                || driver.getPageSource().contains("404"));
    }
    @Test void DEVICE11_duplicateDeviceCodeIsRejected() {
        adminLogin(); open("/admin/devices/new");
        new Select(driver.findElement(By.id("roomId"))).selectByValue("1");
        driver.findElement(By.id("code")).sendKeys("PC-A101-01");
        driver.findElement(By.id("name")).sendKeys("Duplicate Device");
        new Select(driver.findElement(By.id("type"))).selectByValue("COMPUTER");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Mã thiết bị đã tồn tại"));
    }
    @Test void DEVICE12_inactiveDeviceCanBeDeleted() {
        adminLogin();
        String code=unique("DELPC");
        open("/admin/devices/new");
        new Select(driver.findElement(By.id("roomId"))).selectByValue("1");
        driver.findElement(By.id("code")).sendKeys(code);
        driver.findElement(By.id("name")).sendKeys("Temporary Inactive Device");
        new Select(driver.findElement(By.id("type"))).selectByValue("COMPUTER");
        driver.findElement(By.cssSelector("input[name='status'][value='INACTIVE']")).click();
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/devices"));
        open("/admin/devices?q="+code);
        org.openqa.selenium.WebElement row=driver.findElement(
                By.xpath("//tr[td[normalize-space()='"+code+"']]"));
        row.findElement(By.xpath(".//button[normalize-space()='Xóa']")).click();
        driver.switchTo().alert().accept();
        wait.until(d -> !d.getPageSource().contains(code));
        assertFalse(pageText().contains(code));
    }
    @Test void DEVICE13_activeDeviceCannotBeDeleted() {
        adminLogin(); open("/admin/devices?q=PC-A101-01");
        org.openqa.selenium.WebElement row=driver.findElement(
                By.xpath("//tr[td[normalize-space()='PC-A101-01']]"));
        row.findElement(By.xpath(".//button[normalize-space()='Xóa']")).click();
        driver.switchTo().alert().accept();
        assertTrue(pageText().contains("hãy chuyển sang trạng thái Ngừng sử dụng"));
    }

}
