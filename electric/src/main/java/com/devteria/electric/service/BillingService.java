    package com.devteria.electric.service;

    import com.devteria.electric.entity.TierConfig;
    import org.springframework.stereotype.Service;

    import java.util.List;

    @Service
    public class BillingService {

        public double calculate(int kwh, List<TierConfig> tiers) {
            double total = 0;


            for (TierConfig tier : tiers) {//Xử lý an toàn nếu min, max trong TierConfig bị null
                int min = tier.getMin() != null ? tier.getMin() : 0;
                int max = tier.getMax() != null ? tier.getMax() : Integer.MAX_VALUE; //Bậc cuối không có max thì gán Integer.MAX_VALUE (không giới hạn)

                if (kwh <= min) continue; //Nếu số điện nhỏ hơn hoặc bằng min của bậc → không thuộc bậc này, bỏ qua

                int used = Math.min(kwh, max) - min; // Math.min(kwh, max) đảm bảo không vượt quá giới hạn của bậc
                total += used * (tier.getPrice() != null ? tier.getPrice() : 0.0); //Math.min(kwh, max) đảm bảo không vượt quá giới hạn của bậc , Xử lý null trong tier.getPrice() để tránh lỗi

                if (kwh <= max) break; // xử lý hết số điện  thì thoát vòng lặp


            }

            return total;
        }
    }
