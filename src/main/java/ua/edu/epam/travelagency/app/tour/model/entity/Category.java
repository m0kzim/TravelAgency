package ua.edu.epam.travelagency.app.tour.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "category")
    @Entity
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public class Category {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long  id;

        @Column(name = "name", nullable = false, unique = true, length = 30)
        private String name;

}
