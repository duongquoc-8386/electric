package com.devteria.electric.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tierconfig")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TierConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Điện năng tiêu thụ tối thiểu của bậc
    @Column(nullable = false)
    private Integer min;

    // Điện năng tiêu thụ tối đa của bậc
    private Integer max;

    // Giá (VNĐ/kWh) cho bậc
    @Column(nullable = false)
    private Double price;
}
