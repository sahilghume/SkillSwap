package com.skillswap.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "skills")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column( name = "skill_name",nullable = false, unique = true, length = 100)
    private String skillName;

    @Column(length = 500)
    private String description;
}