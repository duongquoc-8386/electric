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

    // Tính tiền điện theo bảng giá bậc thang
    public double calculatePrice(int kwh, List<TierConfig> tiers) {
        double price = 0; // Biến lưu tổng số tiền
        for (TierConfig tier : tiers) { //  Duyệt từng bậc giá từ bậc 1 - bậc cao nhất
            int min = tier.getMin(); // lấy giá trị min / max của bậc
            int max = tier.getMax() == null ? Integer.MAX_VALUE : tier.getMax(); // nếu max = null nghĩa bậc cuối không giới hạn -> dùng Integer.MAX_VALUE


            if (kwh <= min) continue; // nếu so điện < MIN bỏ qua

            int used = Math.min(kwh, max) - min; // nếu bạn dùng ít hơn max -> dùng toàn bộ phần điện giữa min và kwh , Nếu bạn dùng vượt max → chỉ tính đến max
            price += used * tier.getPrice(); //  Nhân số điện sử dụng trong bậc này với giá tiền của bậc và cộng vào tổng.

            if (kwh <= max) break; //Nếu số điện đã nhỏ hơn hoặc bằng max → đã xử lý hết, không cần xét tiếp bậc sau
        }
        return price;
    }

    // Ghi lại số điện của người dùng tự nhập
    public ElectricityHistory recordElectricity(ElectricityRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // Lấy từ JWT token

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Double kwh = request.getNumber();
        if (kwh == null) {
            throw new IllegalArgumentException("Số điện không được để trống");
        }

        List<TierConfig> tiers = tierRepository.findAll();
        if (tiers.isEmpty()) {
            throw new IllegalStateException("Chưa cấu hình bảng giá điện");
        }

        double totalPrice = calculatePrice(kwh.intValue(), tiers);

        ElectricityHistory history = ElectricityHistory.builder()
                .user(user)
                .kwh(kwh)
                .recordDate(request.getDate() != null ? request.getDate() : LocalDate.now())
                .totalPrice(totalPrice)
                .build();

        return electricityRepository.save(history);
    }



    // Ghi lại số điện của người dùng do technician nhập hộ
    public void record(TechnicianElectricityRequest request) {
        User targetUser = userService.findById(request.getUserId());
        if (targetUser == null || !targetUser.getRole().getName().equals("USER")) {
            throw new RuntimeException("Người dùng không hợp lệ");
        }

        Double kwh = request.getNumber();
        if (kwh == null) {
            throw new IllegalArgumentException("Số điện không được để trống");
        }

        List<TierConfig> tiers = tierRepository.findAll();
        if (tiers.isEmpty()) {
            throw new IllegalStateException("Chưa cấu hình bảng giá điện ");
        }

        double totalPrice = calculatePrice(kwh.intValue(), tiers);

        ElectricityHistory history = new ElectricityHistory();
        history.setUser(targetUser);
        history.setKwh(kwh);
        history.setTotalPrice(totalPrice);
        history.setRecordDate(request.getRecordDate() != null ? request.getRecordDate().toLocalDate(): LocalDate.now());

        electricityRepository.save(history);
    }

    // Lấy lịch sử của người dùng
    public List<ElectricityHistory> getUserHistory(Long userId) {
        return electricityRepository.findByUserId(userId);
    }
}
