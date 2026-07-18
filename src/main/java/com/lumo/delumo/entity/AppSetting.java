package com.lumo.delumo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "app_setting")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppSetting {

    @Id
    private String key;

    private String value;
}