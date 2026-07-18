package com.lumo.delumo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_balance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserBalance {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    private BigDecimal amount;

    @Column(name = "updated_at")
    private Instant updatedAt;
}