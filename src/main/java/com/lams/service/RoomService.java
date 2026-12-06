package com.lams.service;

import com.lams.dto.RoomForm;
import com.lams.dto.RoomRow;
import com.lams.entity.Room;
import com.lams.repository.DeviceRepository;
import com.lams.repository.RoomRepository;
import com.lams.exception.BusinessException;
import com.lams.exception.NotFoundException;
import com.lams.util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ quản lý phòng máy (UC004). */
@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final DeviceRepository deviceRepository;

    public RoomService(RoomRepository roomRepository, DeviceRepository deviceRepository) {
        this.roomRepository = roomRepository;
        this.deviceRepository = deviceRepository;
    }

    /** Danh sách phòng kèm số thiết bị của mỗi phòng. */
    public List<RoomRow> search(String q) {
        List<RoomRow> rows = new ArrayList<>();
        for (Room room : roomRepository.search(q)) {
            rows.add(new RoomRow(room, deviceRepository.countByRoomId(room.getId())));
        }
        return rows;
    }

    public List<Room> findAll() {
        return roomRepository.findAllByOrderByCodeAsc();
    }

    public Room getById(Long id) {
        return roomRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy phòng máy"));
    }

    public RoomForm toForm(Long id) {
        Room room = getById(id);
        RoomForm form = new RoomForm();
        form.setId(room.getId());
        form.setCode(room.getCode());
        form.setName(room.getName());
        form.setLocation(room.getLocation());
        form.setNote(room.getNote());
        return form;
    }

    @Transactional
    public void create(RoomForm form) {
        String code = form.getCode().trim();
        if (roomRepository.existsByCode(code)) {
            throw new BusinessException("code", "Mã phòng đã tồn tại");
        }
        Room room = new Room();
        room.setCode(code);
        copy(form, room);
        roomRepository.save(room);
    }

    @Transactional
    public void update(Long id, RoomForm form) {
        Room room = getById(id);
        String code = form.getCode().trim();
        if (roomRepository.existsByCodeAndIdNot(code, id)) {
            throw new BusinessException("code", "Mã phòng đã tồn tại");
        }
        room.setCode(code);
        copy(form, room);
        roomRepository.save(room);
    }

    /** Phòng còn thiết bị thì không được xóa. */
    @Transactional
    public void delete(Long id) {
        Room room = getById(id);
        if (deviceRepository.existsByRoomId(id)) {
            throw new BusinessException("Không thể xóa phòng " + room.getCode()
                    + ": phòng còn thiết bị. Hãy chuyển hoặc xóa thiết bị trước.");
        }
        roomRepository.delete(room);
    }

    private void copy(RoomForm form, Room room) {
        room.setName(form.getName().trim());
        room.setLocation(TextUtil.blankToNull(form.getLocation()));
        room.setNote(TextUtil.blankToNull(form.getNote()));
    }
}
