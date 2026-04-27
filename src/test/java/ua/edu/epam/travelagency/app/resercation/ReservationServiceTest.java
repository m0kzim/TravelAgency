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

    @Mock // ДОДАЙ ЦЕ
    private ReservationMapper reservationMapper;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void createReservation_ShouldCreateNewPendingReservation() {
        // Arrange (Налаштування)
        Long userId = 1L;
        Long tourId = 10L;
        User user = new User();
        Tour tour = new Tour();


        // Імітуємо, що юзер і тур існують, а активних бронювань немає
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tourRepository.findById(tourId)).thenReturn(Optional.of(tour));
        when(reservationRepository.existsByUserAndTourAndStatusIn(any(), any(), any())).thenReturn(false);

        // Нам потрібно повернути об'єкт при save, щоб мапер не впав на null
        when(reservationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act (Дія)
        when(reservationMapper.toDto(any(ReservationEntity.class))).thenReturn(new ReservationDto());

        ReservationDto resultDto = reservationService.createReservation(userId, tourId);

        Assertions.assertThat(resultDto).isNotNull();

        // Assert (Перевірка)
        Assertions.assertThat(resultDto).isNotNull();
        Assertions.assertThat(resultDto.getStatus()).isEqualTo(ReservationStatus.PENDING);
        verify(reservationRepository, times(1)).save(any()); // Перевіряємо, що збереження було
    }

    @Test
    void createReservation_ShouldThrowIfActiveReservationExists() {
        // Arrange
        Long userId = 1L;
        Long tourId = 10L;

        // Імітуємо, що активне бронювання ВЖЕ є
        when(reservationRepository.existsByUserAndTourAndStatusIn(any(), any(), any())).thenReturn(true);

        // Act & Assert
        Assertions.assertThatThrownBy(() -> reservationService.createReservation(userId, tourId))
                .isInstanceOf(ReservationException.class);

        // Перевіряємо, що save НІКОЛИ не викликався, бо викинуто Exception
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void cancelReservation_ShouldChangeStatusToCancelled() {
        // Arrange
        User user = new User();
        user.setId(1L);

        ReservationEntity reservation = new ReservationEntity();
        reservation.setId(100L);
        reservation.setUser(user);
        reservation.setStatus(ReservationStatus.PENDING);

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        // Act
        ReservationDto result = reservationService.cancelReservation(user, 100L);

        // Assert
        Assertions.assertThat(result.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        verify(reservationRepository).save(reservation); // Перевіряємо, що оновлений об'єкт збережено
    }

    @Test
    void cancelReservation_ShouldThrowIfUserIsNotOwner() {
        // Arrange
        User owner = new User(); owner.setId(1L);
        User stranger = new User(); stranger.setId(2L);

        ReservationEntity reservation = new ReservationEntity();
        reservation.setUser(owner); // Власник — юзер №1

        when(reservationRepository.findById(anyLong())).thenReturn(Optional.of(reservation));

        // Act & Assert (Юзер №2 намагається скасувати)
        Assertions.assertThatThrownBy(() -> reservationService.cancelReservation(stranger, 100L))
                .isInstanceOf(ReservationException.class);
    }

    @Test
    void updateReservationStatus_ShouldThrowIfStatusIsNotPending() {
        // Arrange
        ReservationEntity confirmedReservation = new ReservationEntity();
        confirmedReservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findById(anyLong())).thenReturn(Optional.of(confirmedReservation));

        // Act & Assert
        Assertions.assertThatThrownBy(() ->
                        reservationService.updateReservationStatus(1L, ReservationStatus.REJECTED))
                .isInstanceOf(ReservationException.class);
    }
}
