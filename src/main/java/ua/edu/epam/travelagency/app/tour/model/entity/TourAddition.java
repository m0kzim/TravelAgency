package ua.edu.epam.travelagency.app.tour.model.entity;


import jakarta.persistence.*;
import lombok.*;

@Table(name = "tour_additions")
@Entity
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourAddition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name",length = 20)
    private String name;


}