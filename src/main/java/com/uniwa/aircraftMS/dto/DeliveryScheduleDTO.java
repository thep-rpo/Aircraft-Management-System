package com.uniwa.aircraftMS.dto;

import java.time.LocalDate;

public class DeliveryScheduleDTO {

	
    private LocalDate deliveryDate;
    private int quantity;

    public DeliveryScheduleDTO() {
    }

    public DeliveryScheduleDTO(LocalDate deliveryDate, int quantity) {
        this.deliveryDate = deliveryDate;
        this.quantity = quantity;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}