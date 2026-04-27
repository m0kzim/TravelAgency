package ua.edu.epam.travelagency.app.tour.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "country")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String name;
    @OneToMany(mappedBy = "country",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<City> cities = new ArrayList<>();


}
