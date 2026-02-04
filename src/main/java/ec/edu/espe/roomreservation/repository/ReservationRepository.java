package ec.edu.espe.roomreservation.repository;

import ec.edu.espe.roomreservation.model.RoomReservation;

import java.util.Optional;

public interface ReservationRepository {
    RoomReservation save(RoomReservation reservation);
    Optional<RoomReservation> findByRoomCode(String roomCode);
    boolean existsByRoomCode(String roomCode);
}
