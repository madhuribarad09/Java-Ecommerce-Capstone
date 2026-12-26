package com.capstone.ecommerce.dto;

import com.capstone.ecommerce.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull OrderStatus status) {}
