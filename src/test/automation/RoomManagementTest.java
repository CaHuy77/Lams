package automation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class RoomManagementTest extends BaseUiTest {
    @Test void ROOM01_roomListLoads() {
        adminLogin(); open("/admin/rooms");
        assertTrue(pageText().contains("Quản lý phòng máy"));
        assertTrue(pageText().contains("A101"));
    }
    @Test void ROOM02_searchExistingRoom() {
        adminLogin(); open("/admin/rooms?q=A101");
        assertTrue(pageText().contains("A101"));
    }
    @Test void ROOM03_openCreateRoomForm() {
        adminLogin(); open("/admin/rooms/new");
        assertTrue(driver.findElement(By.id("code")).isDisplayed());
        assertTrue(driver.findElement(By.id("name")).isDisplayed());
    }
    @Test void ROOM04_createRoomSuccessfully() {
        adminLogin();
        String code=unique("AT");
        open("/admin/rooms/new"); fillRoom(code,"Automation Room");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/rooms"));
        assertTrue(pageText().contains(code));
    }
    @Test void ROOM05_requiredFieldsAreValidated() {
        adminLogin(); open("/admin/rooms/new");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Vui lòng nhập mã phòng"));
        assertTrue(driver.getCurrentUrl().contains("/new"));
    }
    @Test void ROOM06_duplicateRoomCodeIsRejected() {
        adminLogin(); open("/admin/rooms/new");
        fillRoom("A101","Duplicate Automation Room");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        assertTrue(pageText().contains("Mã phòng đã tồn tại"));
    }
    @Test void ROOM07_editRoomFormLoads() {
        adminLogin(); open("/admin/rooms");
        driver.findElement(By.xpath("//tr[td[contains(.,'A101')]]//a[normalize-space()='Sửa']")).click();
        assertTrue(driver.findElement(By.id("code")).getAttribute("value").equals("A101"));
    }
    @Test void ROOM08_updateRoomName() {
        adminLogin();
        String code=unique("ER");
        open("/admin/rooms/new"); fillRoom(code,"Room Before Edit");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/rooms"));
        driver.findElement(By.xpath("//tr[td[contains(.,'"+code+"')]]//a[normalize-space()='Sửa']")).click();
        driver.findElement(By.id("name")).clear();
        driver.findElement(By.id("name")).sendKeys("Room After Edit");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/rooms"));
        assertTrue(pageText().contains("Room After Edit"));
    }
    @Test void ROOM09_roomDeviceLinkOpensFilteredDevices() {
        adminLogin(); open("/admin/rooms");
        driver.findElement(By.xpath("//tr[td[contains(.,'A101')]]//a[contains(.,'Xem thiết bị')]")).click();
        assertTrue(driver.getCurrentUrl().contains("/admin/devices"));
        assertTrue(driver.getCurrentUrl().contains("roomId"));
    }
    @Test void ROOM10_cannotDeleteRoomThatStillHasDevices() {
        adminLogin(); open("/admin/rooms");
        org.openqa.selenium.WebElement row=driver.findElement(
                By.xpath("//tr[td[normalize-space()='A101']]"));
        row.findElement(By.xpath(".//button[normalize-space()='Xóa']")).click();
        driver.switchTo().alert().accept();
        assertTrue(pageText().contains("phòng còn thiết bị"));
    }
    @Test void ROOM11_createThenDeleteEmptyRoom() {
        adminLogin();
        String code=unique("DEL");
        open("/admin/rooms/new"); fillRoom(code,"Temporary Room For Delete");
        driver.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/rooms"));
        org.openqa.selenium.WebElement row=driver.findElement(
                By.xpath("//tr[td[normalize-space()='"+code+"']]"));
        row.findElement(By.xpath(".//button[normalize-space()='Xóa']")).click();
        driver.switchTo().alert().accept();
        wait.until(d -> !d.getPageSource().contains(code));
        assertFalse(pageText().contains(code));
    }

}
