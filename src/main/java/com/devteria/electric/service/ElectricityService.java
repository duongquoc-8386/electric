package com.devteria.electric.service;

import com.devteria.electric.dto.request.ElectricityRequest;
import com.devteria.electric.dto.request.TechnicianElectricityRequest;
import com.devteria.electric.entity.ElectricityHistory;
import com.devteria.electric.entity.TierConfig;
import com.devteria.electric.entity.User;
import com.devteria.electric.repository.ElectricityHistoryRepository;
import com.devteria.electric.repository.TierRepository;
import com.devteria.electric.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ElectricityService {

    private final ElectricityHistoryRepository electricityRepository;
    private final UserRepository userRepository;
    private final TierRepository tierRepository;
    private final UserService userService;

    // Ct tính giá điện
    public double calculate(int kwh) { // nhận vào kwh 
        List<TierConfig> tiers = tierRepository.findAll(); // DL cấu hình TierConfig trong DB
        if (tiers.isEmpty()) { // Thiết lập bảo vệ cho hệ thống
            throw new IllegalStateException("Chưa cấu hình bảng giá điện"); // nếu ko có số điện cấu hình trong db ->ném exception -> controller trả lỗi 500
        }

        double price = 0; // khởi tạo biến price để lưu tổng tiền điện tích lũy 
        for (TierConfig tier : tiers) { //Lặp qua từng cấu hình bậc điện
            int min = tier.getMin(); // Lấy giới hạn min của bậc 
            int max = tier.getMax() == null ? Integer.MAX_VALUE : tier.getMax(); // Cho phép bậc cuối không có giới hạn trên

            if (kwh <= min) continue; // Nếu chưa đến bậc này thì bỏ qua

            int used = Math.min(kwh, max) - min; // 	Tính số điện nằm trong bậc hiện tại
            price += used * tier.getPrice(); // 	Cộng tiền điện cho bậc này

            if (kwh <= max) break; // Nếu đã tính xong tất cả số điện thì thoát
        }
        return price; // trả về kq cuối cùng 
    }

    //  Tính tiền từ số điện đã nhập, dùng trong Controller nếu cần
    public double calculateFromRequest(int kwh) {
        return calculate(kwh);
    }

    // Ghi lại số điện của người dùng tự nhập
    public ElectricityHistory recordElectricity(ElectricityRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Double kwh = request.getNumber();
        if (kwh == null) {
            throw new IllegalArgumentException("Số điện không được để trống");
        }

        double totalPrice = calculate(kwh.intValue());

        ElectricityHistory history = ElectricityHistory.builder()
                .user(user)
                .kwh(kwh)
                .recordDate(request.getDate() != null ? request.getDate() : LocalDate.now())
                .totalPrice(totalPrice)
                .build();

        return electricityRepository.save(history);
    }

    // Ghi lại số điện do thợ nhập hộ
    public void record(TechnicianElectricityRequest request) {
        User targetUser = userService.findById(request.getUserId());
        if (targetUser == null || !targetUser.getRole().getName().equals("USER")) {
            throw new RuntimeException("Người dùng không hợp lệ");
        }

        Double kwh = request.getNumber();
        if (kwh == null) {
            throw new IllegalArgumentException("Số điện không được để trống");
        }

        double totalPrice = calculate(kwh.intValue());

        ElectricityHistory history = new ElectricityHistory();
        history.setUser(targetUser);
        history.setKwh(kwh);
        history.setTotalPrice(totalPrice);
        history.setRecordDate(request.getRecordDate() != null ? request.getRecordDate().toLocalDate() : LocalDate.now());

        electricityRepository.save(history);
    }

    public List<ElectricityHistory> getUserHistory(Long userId) {
        return electricityRepository.findByUserId(userId);
    }
}
