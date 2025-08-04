package com.devteria.electric.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@Setter
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder   
public class ElectricityRequest {
    @NotNull
    private LocalDate recordDate;
    private LocalDate date;
    private Double number;
}

