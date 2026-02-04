package ec.edu.espe.roomreservation.service;

import ec.edu.espe.roomreservation.dto.ReservationResponse;
import ec.edu.espe.roomreservation.model.ReservationStatus;
import ec.edu.espe.roomreservation.model.RoomReservation;
import ec.edu.espe.roomreservation.repository.ReservationRepository;

public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final UserPolicyClient userPolicyClient;

    public ReservationService(ReservationRepository reservationRepository, UserPolicyClient userPolicyClient) {
        this.reservationRepository = reservationRepository;
        this.userPolicyClient = userPolicyClient;
    }

    public ReservationResponse createReservation(String roomCode, String email, int hours) {
        // Validaciones de casos negativos
        if (roomCode == null || roomCode.isEmpty()) {
            throw new IllegalArgumentException("Room code cannot be null or empty");
        }

        if (email == null || email.isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }

        if (hours <= 0 || hours > 8) {
            throw new IllegalArgumentException("Hours must be between 1 and 8");
        }

        // Regla de negocio: sala ya reservada (chequear antes de user policy)
        if (reservationRepository.existsByRoomCode(roomCode)) {
            throw new IllegalStateException("Room is already reserved");
        }

        // Regla de negocio: usuario bloqueado
        if (userPolicyClient.isBlocked(email)) {
            throw new IllegalStateException("User is blocked by institutional policies");
        }

        RoomReservation reservation = new RoomReservation(roomCode, email, hours);
        RoomReservation saved = reservationRepository.save(reservation);

        return new ReservationResponse(saved.getId(), saved.getStatus());
    }
}
