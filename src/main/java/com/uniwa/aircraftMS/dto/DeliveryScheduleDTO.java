package com.uniwa.aircraftMS.dto;

import java.time.LocalDate;


public class DeliveryScheduleDTO {

    private int deliveryId;

    private LocalDate deliveryDate;

    private int quantity;

    private int quantityDelivered;

    public DeliveryScheduleDTO() {
    }

    public DeliveryScheduleDTO(
            LocalDate deliveryDate,
            int quantity) {

        this.deliveryDate = deliveryDate;
        this.quantity = quantity;
    }

    public DeliveryScheduleDTO(
            int deliveryId,
            LocalDate deliveryDate,
            int quantity,
            int quantityDelivered) {

        this.deliveryId = deliveryId;
        this.deliveryDate = deliveryDate;
        this.quantity = quantity;
        this.quantityDelivered = quantityDelivered;
    }

    public int getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(int deliveryId) {
        this.deliveryId = deliveryId;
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

    public int getQuantityDelivered() {
        return quantityDelivered;
    }

    public void setQuantityDelivered(int quantityDelivered) {
        this.quantityDelivered = quantityDelivered;
    }

    public boolean isDelivered() {
        return quantityDelivered > 0;
    }
}