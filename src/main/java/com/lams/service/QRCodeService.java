package com.lams.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lams.entity.Device;
import com.lams.entity.QRCode;
import com.lams.exception.BusinessException;
import com.lams.exception.NotFoundException;
import com.lams.repository.DeviceRepository;
import com.lams.repository.QRCodeRepository;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tạo và đọc mã QR của thiết bị (UC006). */
@Service
public class QRCodeService {

    private static final int QR_SIZE = 320;

    private final QRCodeRepository qrCodeRepository;
    private final DeviceRepository deviceRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    public QRCodeService(QRCodeRepository qrCodeRepository, DeviceRepository deviceRepository) {
        this.qrCodeRepository = qrCodeRepository;
        this.deviceRepository = deviceRepository;
    }

    public Optional<QRCode> findByDeviceId(Long deviceId) {
        return qrCodeRepository.findByDeviceId(deviceId);
    }

    /** Đã có mã thì dùng lại (mã QR không đổi), chưa có thì tạo mới. */
    @Transactional
    public QRCode getOrCreate(Long deviceId) {
        Optional<QRCode> existing = qrCodeRepository.findByDeviceId(deviceId);
        if (existing.isPresent()) {
            return existing.get();
        }
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy thiết bị"));
        QRCode qr = new QRCode();
        qr.setDevice(device);
        qr.setQrToken(UUID.randomUUID().toString());
        return qrCodeRepository.save(qr);
    }

    /** Từ mã trong đường dẫn /report/{token} tìm ra thiết bị. */
    public Device findDeviceByToken(String token) {
        return qrCodeRepository.findByQrToken(token)
                .map(QRCode::getDevice)
                .orElseThrow(() -> new NotFoundException("Mã QR không hợp lệ"));
    }

    /** Đường dẫn nằm bên trong mã QR. */
    public String buildUrl(String token) {
        String base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return base + "/report/" + token;
    }

    /** Vẽ mã QR thành ảnh PNG bằng thư viện ZXing. */
    public byte[] generatePng(String token) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 2);
            BitMatrix matrix = new QRCodeWriter().encode(buildUrl(token), BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE, hints);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Lỗi tạo mã QR, vui lòng thử lại");
        }
    }
}
