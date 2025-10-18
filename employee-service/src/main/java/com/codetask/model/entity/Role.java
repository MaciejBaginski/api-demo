package com.codetask.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Role {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;
}
