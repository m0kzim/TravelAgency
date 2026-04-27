package ua.edu.epam.travelagency.app.reservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.edu.epam.travelagency.app.reservation.model.ReservationEntity;
import ua.edu.epam.travelagency.app.reservation.model.util.ReservationStatus;
import ua.edu.epam.travelagency.app.tour.model.entity.Tour;
import ua.edu.epam.travelagency.app.user.model.User;

import java.util.Collection;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity,Long> {

    boolean existsByUserAndTourAndStatusIn(User user, Tour tour, Collection<ReservationStatus> statuses);

    List<ReservationEntity> findByUserAndStatusIn(User user, List<ReservationStatus> statuses);

    void deleteByUserIdAndStatus(Long userId, ReservationStatus reservationStatus);

    List<ReservationEntity> findByStatusIn(Collection<ReservationStatus> statuses);
}
