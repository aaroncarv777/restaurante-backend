package com.merida.tecnm.restaurant_backend.domain;

import com.fasterxml.jackson.annotation.JsonAlias;

public class OrderItem {

    @JsonAlias({"idPlatillo", "id"})
    private Integer dishId;

    @JsonAlias({"cantidad"})
    private Integer quantity;

    @JsonAlias({"total"})
    private Double total;

    @JsonAlias({"estado"})
    private Boolean active = true;

    public Integer getDishId() {
        return dishId;
    }

    public void setDishId(Integer dishId) {
        this.dishId = dishId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}

