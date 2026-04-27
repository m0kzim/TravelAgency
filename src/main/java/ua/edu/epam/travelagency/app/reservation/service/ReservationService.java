package ua.edu.epam.travelagency.app.reservation.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.reservation.exception.ReservationException;
import ua.edu.epam.travelagency.app.reservation.exception.type.ReservationErrorType;
import ua.edu.epam.travelagency.app.reservation.model.ReservationEntity;
import ua.edu.epam.travelagency.app.reservation.model.dto.ReservationDto;
import ua.edu.epam.travelagency.app.reservation.model.mapper.ReservationMapper;
import ua.edu.epam.travelagency.app.reservation.model.util.ReservationStatus;
import ua.edu.epam.travelagency.app.reservation.repository.ReservationRepository;
import ua.edu.epam.travelagency.app.tour.model.entity.Tour;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final UserRepository userRepository;
    private final TourRepository tourRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    private static final List<ReservationStatus> ACTIVE = List.of(
            ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED
    );
    private static final List<ReservationStatus> CANCELLED = List.of(
            ReservationStatus.CANCELLED
    );
    private static final List<ReservationStatus> COMPLETED = List.of(
            ReservationStatus.COMPLETED
    );
    private static final List<ReservationStatus> REJECTED = List.of(
            ReservationStatus.REJECTED
    );
    private static final List<ReservationStatus> INACTIVE = List.of(
            ReservationStatus.REJECTED,
            ReservationStatus.CANCELLED,
            ReservationStatus.COMPLETED
    );


    /// NEW RESERVATION
    @Transactional
    public ReservationDto createReservation(Long userId, Long tourId) {
        log.info("Attempting to create reservation for userId: {} and tourId: {}", userId, tourId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Failed to create reservation: User with ID {} not found", userId);
                    return new EntityNotFoundException("User not found");
                });
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> {
                    log.error("Failed to create reservation: Tour with ID {} not found", tourId);
                    return new EntityNotFoundException("Tour not found");
                });

        boolean exists = reservationRepository.existsByUserAndTourAndStatusIn(user, tour, ACTIVE);
        if (exists) {
            log.warn("Reservation failed: User {} already has an active reservation for tour {}", userId, tourId);
            throw new ReservationException(ReservationErrorType.ALREADY_EXISTS, tourId);
        }

        ReservationEntity reservation = ReservationEntity.builder()
                .user(user)
                .tour(tour)
                .status(ReservationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        ReservationEntity savedReservation = reservationRepository.save(reservation);
        log.info("Reservation successfully created. ID: {}, User: {}, Tour: {}", savedReservation.getId(), userId, tour.getTitle());
        return reservationMapper.toDto(savedReservation);
    }

    /// GET ACTIVE USER RESERVATION
    public List<ReservationDto> getActiveReservationDtos(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return reservationRepository
                .findByUserAndStatusIn(user, ACTIVE).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    /// GET CANCELED USER RESERVATIONS
    public List<ReservationDto> getCanceledReservationDtos(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return reservationRepository
                .findByUserAndStatusIn(user, CANCELLED).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    /// GET COMPLETED USER RESERVATIONS
    public List<ReservationDto> getCompletedReservationDtos(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return reservationRepository
                .findByUserAndStatusIn(user, COMPLETED).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    /// GET REJECTED USER RESERVATIONS
    public List<ReservationDto> getRejectedReservationDtos(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return reservationRepository
                .findByUserAndStatusIn(user, REJECTED).stream()
                .map(reservationMapper::toDto)
                .toList();
    }


    /// CANCEL USER RESERVATION
    @Transactional
    public ReservationDto cancelReservation(User currentUser, Long reservationId) {
        log.info("User {} is attempting to cancel reservation {}", currentUser.getEmail(), reservationId);

        ReservationEntity reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> {
                    log.error("Cancel failed: Reservation {} not found", reservationId);
                    return new EntityNotFoundException("Reservation not found");
                });

        if (!reservation.getUser().getId().equals(currentUser.getId())) {
            log.error("Security alert! User {} tried to cancel reservation {} belonging to User {}",
                    currentUser.getId(), reservationId, reservation.getUser().getId());
            throw new ReservationException(ReservationErrorType.NOT_ALLOWED, currentUser.getId());
        }

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            log.warn("User {} tried to cancel already CONFIRMED reservation {}", currentUser.getId(), reservationId);
            throw new ReservationException(ReservationErrorType.CANNOT_CANCEL, currentUser.getId());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setUpdatedAt(LocalDateTime.now());


        log.info("Reservation {} successfully cancelled by user", reservationId);
        return reservationMapper.toDto(reservationRepository.save(reservation));
    }

    /// CLEAR CANCELED RESERVATIONS
    @Transactional
    public void clearCanceledReservations(Long userId) {
        reservationRepository.deleteByUserIdAndStatus(userId, ReservationStatus.CANCELLED);
    }

    /// ADMIN
    ///
    /// GET ALL RESERVATIONS
    public List<ReservationDto> getAllReservationDtos() {
        List<ReservationEntity> reservations = reservationRepository.findAll();
        return reservations.stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    /// UPDATE RESERVATION STATUS
    @Transactional
    public void updateReservationStatus(Long reservationId, ReservationStatus newStatus) {
        log.info("Admin: Updating status of reservation {} to {}", reservationId, newStatus);

        ReservationEntity reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new EntityNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            log.warn("Admin failed to change status of reservation {}: current status is {}",
                    reservationId, reservation.getStatus());
            throw new ReservationException(ReservationErrorType.STATUS_NOT_CHANGEABLE);
        }

        reservation.setStatus(newStatus);
        reservation.setUpdatedAt(LocalDateTime.now());
        reservationRepository.save(reservation);

        log.info("Reservation {} status updated to {}", reservationId, newStatus);
    }

    /// CLEAR INACTIVE RESERVATIONS
    public void clearInactiveReservation() {
        log.info("Admin action: Clearing all inactive reservations (REJECTED, CANCELLED, COMPLETED)");
        List<ReservationEntity> inactive = reservationRepository.findByStatusIn(INACTIVE);
        int size = inactive.size();
        reservationRepository.deleteAll(inactive);
        log.info("Successfully deleted {} inactive reservations", size);
    }

    /// GET ACTIVE RESERVATIONS
    public List<ReservationDto> getActiveReservationDtos() {

        List<ReservationEntity> active = reservationRepository.findByStatusIn(ACTIVE);
        return active.stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    public List<ReservationDto> getInactiveReservationDtos() {
        List<ReservationEntity> inactive = reservationRepository.findByStatusIn(INACTIVE);
        return inactive.stream()
                .map(reservationMapper::toDto)
                .toList();
    }
}
