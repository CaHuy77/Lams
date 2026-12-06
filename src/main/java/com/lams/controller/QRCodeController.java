package com.lams.controller;

import com.lams.entity.Device;
import com.lams.entity.QRCode;
import com.lams.exception.BusinessException;
import com.lams.service.DeviceService;
import com.lams.service.QRCodeService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Tạo, xem và tải mã QR của thiết bị (UC006) - chỉ Quản trị viên. */
@Controller
public class QRCodeController {

    private final QRCodeService qrCodeService;
    private final DeviceService deviceService;

    public QRCodeController(QRCodeService qrCodeService, DeviceService deviceService) {
        this.qrCodeService = qrCodeService;
        this.deviceService = deviceService;
    }

    /** Trang xem mã QR của một thiết bị. */
    @GetMapping("/admin/devices/{id}/qr")
    public String show(@PathVariable Long id, Model model) {
        Device device = deviceService.getById(id);
        QRCode qr = qrCodeService.findByDeviceId(id).orElse(null);
        model.addAttribute("device", device);
        model.addAttribute("qr", qr);
        if (qr != null) {
            model.addAttribute("url", qrCodeService.buildUrl(qr.getQrToken()));
        }
        return "admin/devices/qr";
    }

    /** Bấm nút "Tạo mã QR". */
    @PostMapping("/admin/devices/{id}/qr")
    public String create(@PathVariable Long id, RedirectAttributes ra) {
        try {
            qrCodeService.getOrCreate(id);
            ra.addFlashAttribute("success", "Đã tạo mã QR");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/devices/" + id + "/qr";
    }

    /** Ảnh PNG hiển thị trong trang. */
    @GetMapping("/admin/devices/{id}/qr/image")
    public ResponseEntity<byte[]> image(@PathVariable Long id) {
        QRCode qr = qrCodeService.getOrCreate(id);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(qrCodeService.generatePng(qr.getQrToken()));
    }

    /** Tải ảnh PNG về máy để in và dán lên thiết bị. */
    @GetMapping("/admin/devices/{id}/qr/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        QRCode qr = qrCodeService.getOrCreate(id);
        String fileName = "QR-" + qr.getDevice().getCode() + ".png";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName).build().toString())
                .contentType(MediaType.IMAGE_PNG)
                .body(qrCodeService.generatePng(qr.getQrToken()));
    }
}
