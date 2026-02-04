package ec.edu.espe.roomreservation;

import ec.edu.espe.roomreservation.dto.ReservationResponse;
import ec.edu.espe.roomreservation.model.ReservationStatus;
import ec.edu.espe.roomreservation.model.RoomReservation;
import ec.edu.espe.roomreservation.repository.ReservationRepository;
import ec.edu.espe.roomreservation.service.ReservationService;
import ec.edu.espe.roomreservation.service.UserPolicyClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ReservationServiceTest {
    private ReservationRepository reservationRepository;
    private ReservationService reservationService;
    private UserPolicyClient userPolicyClient;

    @BeforeEach
    public void setUp(){
        reservationRepository = Mockito.mock(ReservationRepository.class);
        userPolicyClient = Mockito.mock(UserPolicyClient.class);
        reservationService = new ReservationService(reservationRepository, userPolicyClient);
    }

    @Test
    void createReservation_validData_shouldSaveAndReturnResponse(){
        //Arrange
        String roomCode = "LAB-101";
        String email = "coarico@espe.edu.ec";
        int hours = 4;

        when(userPolicyClient.isBlocked(email)).thenReturn(Boolean.FALSE);
        when(reservationRepository.existsByRoomCode(roomCode)).thenReturn(Boolean.FALSE);
        when(reservationRepository.save(any(RoomReservation.class))).thenAnswer(i -> {
            RoomReservation reservation = i.getArgument(0);
            return new RoomReservation("123", reservation.getRoomCode(), reservation.getReservedByEmail(), reservation.getHours(), reservation.getStatus());
        });

        //Act
        ReservationResponse response = reservationService.createReservation(roomCode, email, hours);

        //Assert
        assertNotNull(response.getReservationId());
        assertEquals(ReservationStatus.CREATED, response.getStatus());

        verify(userPolicyClient).isBlocked(email);
        verify(reservationRepository).save(any(RoomReservation.class));
        verify(reservationRepository).existsByRoomCode(roomCode);
    }

    @Test
    void createReservation_invalidEmail_shouldThrow_andNotCallDependencies(){
        //Arrange
        String roomCode = "LAB-101";
        String invalidEmail = "coaricoespe.edu.ec";
        int hours = 4;

        //Act + Assert
        assertThrows(IllegalArgumentException.class, () -> reservationService.createReservation(roomCode, invalidEmail, hours));

        //No debe llamar a ninguna dependencia porque falla la validacion
        verifyNoInteractions(reservationRepository, userPolicyClient);
    }

    @Test
    void createReservation_hoursOutOfRange_shouldThrow_andNotCallDependencies(){
        //Arrange
        String roomCode = "LAB-101";
        String email = "coarico@espe.edu.ec";
        int invalidHours = 10; // Mayor a 8

        //Act + Assert
        assertThrows(IllegalArgumentException.class, () -> reservationService.createReservation(roomCode, email, invalidHours));

        //No debe llamar a ninguna dependencia porque falla la validacion
        verifyNoInteractions(reservationRepository, userPolicyClient);
    }

    @Test
    void createReservation_roomAlreadyReserved_shouldThrow(){
        //Arrange
        String roomCode = "LAB-101";
        String email = "coarico@espe.edu.ec";
        int hours = 4;

        when(reservationRepository.existsByRoomCode(roomCode)).thenReturn(Boolean.TRUE);

        //Act + Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> reservationService.createReservation(roomCode, email, hours));

        assertEquals("Room is already reserved", exception.getMessage());
        verify(reservationRepository).existsByRoomCode(roomCode);
        verify(reservationRepository, never()).save(any());
        verifyNoInteractions(userPolicyClient);
    }
}
