package com.cloudledger.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categories")
@Getter @Setter @NoArgsConstructor
public class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    /** INCOME or EXPENSE */
    @Column(nullable = false, length = 10)
    private String type;

    /** null for default categories, otherwise the owner of a custom category */
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Category(String name, String type) {
        this.name = name;
        this.type = type;
    }
}
