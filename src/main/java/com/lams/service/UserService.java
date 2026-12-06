package com.lams.service;

import com.lams.dto.TechnicianForm;
import com.lams.entity.IncidentStatus;
import com.lams.entity.Role;
import com.lams.entity.User;
import com.lams.repository.IncidentRepository;
import com.lams.repository.RepairNoteRepository;
import com.lams.repository.UserRepository;
import com.lams.exception.BusinessException;
import com.lams.exception.NotFoundException;
import com.lams.util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Nghiệp vụ quản lý tài khoản kỹ thuật viên (UC007). */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final IncidentRepository incidentRepository;
    private final RepairNoteRepository repairNoteRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       IncidentRepository incidentRepository, RepairNoteRepository repairNoteRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.incidentRepository = incidentRepository;
        this.repairNoteRepository = repairNoteRepository;
    }

    public List<User> searchTechnicians(String q) {
        return userRepository.searchByRole(Role.TECHNICIAN, q);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản"));
    }

    private User getTechnician(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản"));
        if (user.getRole() != Role.TECHNICIAN) {
            throw new NotFoundException("Không tìm thấy tài khoản");
        }
        return user;
    }

    public TechnicianForm toForm(Long id) {
        User user = getTechnician(id);
        TechnicianForm form = new TechnicianForm();
        form.setId(user.getId());
        form.setUsername(user.getUsername());
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setEnabled(user.isEnabled());
        return form;
    }

    @Transactional
    public void createTechnician(TechnicianForm form) {
        String username = form.getUsername().trim();
        String email = form.getEmail().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("username", "Tên đăng nhập đã tồn tại");
        }
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("email", "Email đã tồn tại");
        }
        User user = new User();
        user.setUsername(username);
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setRole(Role.TECHNICIAN);
        user.setEnabled(form.isEnabled());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        userRepository.save(user);
    }

    /** Sửa họ tên, email, trạng thái; chỉ đổi mật khẩu khi có nhập mật khẩu mới. */
    @Transactional
    public void updateTechnician(Long id, TechnicianForm form) {
        User user = getTechnician(id);
        String email = form.getEmail().trim();
        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new BusinessException("email", "Email đã tồn tại");
        }
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setEnabled(form.isEnabled());
        if (TextUtil.blankToNull(form.getPassword()) != null) {
            user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        }
        userRepository.save(user);
    }

    /** Khóa / mở khóa tài khoản (không xóa để giữ lịch sử xử lý sự cố). */
    @Transactional
    public boolean toggleEnabled(Long id) {
        User user = getTechnician(id);
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        return user.isEnabled();
    }

    /**
     * Xóa kỹ thuật viên khi không còn sự cố nào đang xử lý.
     * Các sự cố đã hoàn thành do người này xử lý (và ghi chú của họ) bị xóa theo,
     * vì CSDL bắt buộc sự cố đã tiếp nhận phải có người tiếp nhận.
     */
    @Transactional
    public void deleteTechnician(Long id) {
        User user = getTechnician(id);
        if (incidentRepository.existsByReceivedByIdAndStatus(id, IncidentStatus.IN_PROGRESS)) {
            throw new BusinessException("Không thể xóa tài khoản " + user.getUsername()
                    + ": đang tiếp nhận sự cố chưa hoàn thành. Hãy chờ xử lý xong.");
        }
        repairNoteRepository.deleteByUserId(id);
        incidentRepository.deleteByReceivedById(id);
        userRepository.delete(user);
    }
}
