package com.devteria.electric.dto.request;

import java.time.LocalDate;

public class ElectricityDTO {

    private LocalDate date;
    private int kwh;

    public ElectricityDTO() {
    }

    public ElectricityDTO(LocalDate date, int kwh) {
        this.date = date;
        this.kwh = kwh;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getKwh() {
        return kwh;
    }

    public void setKwh(int kwh) {
        this.kwh = kwh;
    }
}
