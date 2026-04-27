package ua.edu.epam.travelagency.app.tour.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Table(name = "tour")
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tour_id")
    private Long id;

    @Column(name = "title",nullable = false,length = 25)
    private String title;

    @Column(name = "description",nullable = false, length = 2000)
    private String description;

    @Column(name = "price_per_person",nullable = false)
    private BigDecimal pricePerPerson;

    @Column(name = "image",nullable = false)
    private String imageUrl;

    @Column(name = "start_date",nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date",nullable = false)
    private LocalDate endDate;

    @ManyToOne()
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne()
    @JoinColumn(name = "city_id",nullable = false)
    private City city;

    @ManyToMany()
    @JoinTable(name = "tour_addition_links",
            joinColumns = @JoinColumn(name = "tour_id"),
            inverseJoinColumns = @JoinColumn(name = "addition_id"))
    private Set<TourAddition> tourAdditions = new HashSet<>();

    @Column(name = "created_at",nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (imageUrl==null || imageUrl.trim().isEmpty()) {
            imageUrl = "https://mchcny.org/wp-content/uploads/2025/01/DC2361-100.1.jpg";
        }
    }
}
