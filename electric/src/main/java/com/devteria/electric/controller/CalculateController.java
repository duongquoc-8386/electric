package com.devteria.electric.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class    CalculateController {

    @PostMapping("/calculate")
    public ResponseEntity<?> calculateElectricBill(@RequestBody CalculateRequest request) {

        double kwh = request.getKwh(); // Lấy số kWh điện cần tính tiền từ request

        double total = 0;  // Tổng tiền điện khởi tạo bằng 0


        List<StepDetail> steps = new ArrayList<>();

        double[] limits = {50, 50, 100, 100, 100}; //Bậc thang giới hạn kWh
        double[] prices = {1806, 1866, 2167, 2729, 3050, 3151}; // Giá tương ứng

        for (int i = 0; i < limits.length; i++) {  // Vòng lặp tính tiền cho từng bậc

            if (kwh <= 0) break;// Nếu hết kWh cần tính thì dừng vòng lặp

            double used = Math.min(kwh, limits[i]);// Lấy số kWh tối đa trong bậc

            double cost = used * prices[i];// Tính tiền cho phần kWh của bậc đó

            steps.add(new StepDetail(used, prices[i], cost));  // Lưu  số kWh, giá, tiền

            total += cost;  // Cộng dồn tiền của bậc hiện tại vào tổng tiền

            kwh -= used; // Trừ số kWh đã tính vào kWh còn lại để tính các bậc tiếp theo
        }


        if (kwh > 0) {// Nếu vẫn còn kWh chưa tính hết sau khi qua các bậc trên

            double cost = kwh * prices[prices.length - 1];  // Tính tiền với giá bậc cao nhất (giá cuối mảng)

            steps.add(new StepDetail(kwh, prices[prices.length - 1], cost)); // Thêm chi tiết bậc cuối cùng

            total += cost; // Cộng thêm tiền này vào tổng
        }

        CalculateResponse response = new CalculateResponse((long) total, steps);
        return ResponseEntity.ok(response);
    }

    @Data
    static class CalculateRequest {
        private double kwh;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    static class CalculateResponse {
        private long total;
        private List<StepDetail> steps;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    static class StepDetail {
        private double kwhUsed;
        private double price;
        private double cost;
    }
}
