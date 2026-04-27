package ua.edu.epam.travelagency.app.resercation;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.edu.epam.travelagency.app.reservation.exception.ReservationException;
import ua.edu.epam.travelagency.app.reservation.model.ReservationEntity;
import ua.edu.epam.travelagency.app.reservation.model.dto.ReservationDto;
import ua.edu.epam.travelagency.app.reservation.model.mapper.ReservationMapper;
import ua.edu.epam.travelagency.app.reservation.model.util.ReservationStatus;
import ua.edu.epam.travelagency.app.reservation.repository.ReservationRepository;
import ua.edu.epam.travelagency.app.reservation.service.ReservationService;
import ua.edu.epam.travelagency.app.tour.model.entity.Tour;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.repository.UserRepository;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TourRepository tourRepository;

    @Mock 
    private ReservationMapper reservationMapper;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void createReservation_ShouldCreateNewPendingReservation() {
        Long userId = 1L;
        Long tourId = 10L;
        User user = new User();
        Tour tour = new Tour();


        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tourRepository.findById(tourId)).thenReturn(Optional.of(tour));
        when(reservationRepository.existsByUserAndTourAndStatusIn(any(), any(), any())).thenReturn(false);

        when(reservationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        when(reservationMapper.toDto(any(ReservationEntity.class))).thenReturn(new ReservationDto());

        ReservationDto resultDto = reservationService.createReservation(userId, tourId);

        Assertions.assertThat(resultDto).isNotNull();

        Assertions.assertThat(resultDto).isNotNull();
        Assertions.assertThat(resultDto.getStatus()).isEqualTo(ReservationStatus.PENDING);
        verify(reservationRepository, times(1)).save(any());
    }

    @Test
    void createReservation_ShouldThrowIfActiveReservationExists() {
        Long userId = 1L;
        Long tourId = 10L;

        when(reservationRepository.existsByUserAndTourAndStatusIn(any(), any(), any())).thenReturn(true);

        Assertions.assertThatThrownBy(() -> reservationService.createReservation(userId, tourId))
                .isInstanceOf(ReservationException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void cancelReservation_ShouldChangeStatusToCancelled() {
        User user = new User();
        user.setId(1L);

        ReservationEntity reservation = new ReservationEntity();
        reservation.setId(100L);
        reservation.setUser(user);
        reservation.setStatus(ReservationStatus.PENDING);

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        ReservationDto result = reservationService.cancelReservation(user, 100L);

        Assertions.assertThat(result.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        verify(reservationRepository).save(reservation);
    }

    @Test
    void cancelReservation_ShouldThrowIfUserIsNotOwner() {
        User owner = new User(); owner.setId(1L);
        User stranger = new User(); stranger.setId(2L);

        ReservationEntity reservation = new ReservationEntity();
        reservation.setUser(owner); 

        when(reservationRepository.findById(anyLong())).thenReturn(Optional.of(reservation));

        Assertions.assertThatThrownBy(() -> reservationService.cancelReservation(stranger, 100L))
                .isInstanceOf(ReservationException.class);
    }

    @Test
    void updateReservationStatus_ShouldThrowIfStatusIsNotPending() {
        ReservationEntity confirmedReservation = new ReservationEntity();
        confirmedReservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findById(anyLong())).thenReturn(Optional.of(confirmedReservation));

    
        Assertions.assertThatThrownBy(() ->
                        reservationService.updateReservationStatus(1L, ReservationStatus.REJECTED))
                .isInstanceOf(ReservationException.class);
    }
}
