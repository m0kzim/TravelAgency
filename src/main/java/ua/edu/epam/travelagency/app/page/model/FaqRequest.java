package ua.edu.epam.travelagency.app.page.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.edu.epam.travelagency.app.page.model.util.FaqRequestStatus;
import ua.edu.epam.travelagency.app.user.model.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "faq_request")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaqRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email",nullable = false)
    private String email;

    @Column(name = "question",nullable = false, length = 255)
    private String question;

    @Column(name = "answer", length = 255)
    private String answer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",nullable = false,length = 50)
    private FaqRequestStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "andmin_id")
    private User answeredBy;

    @Column(name = "created_at",nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist()
    {
        this.status = FaqRequestStatus.PENDING;
        this.answeredBy = null;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = null;
    }
}
