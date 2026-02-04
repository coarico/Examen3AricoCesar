package ec.edu.espe.roomreservation.model;

import java.util.UUID;

public class RoomReservation {
    private final String id;
    private final String roomCode;
    private final String reservedByEmail;
    private final int hours;
    private ReservationStatus status;

    public RoomReservation(String id, String roomCode, String reservedByEmail, int hours, ReservationStatus status) {
        this.id = id;
        this.roomCode = roomCode;
        this.reservedByEmail = reservedByEmail;
        this.hours = hours;
        this.status = status;
    }

    // Constructor backwards-compatible
    public RoomReservation(String roomCode, String reservedByEmail, int hours) {
        this.id = UUID.randomUUID().toString();
        this.roomCode = roomCode;
        this.reservedByEmail = reservedByEmail;
        this.hours = hours;
        this.status = ReservationStatus.CREATED;
    }

    public String getId() {
        return id;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getReservedByEmail() {
        return reservedByEmail;
    }

    public int getHours() {
        return hours;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void confirm() {
        this.status = ReservationStatus.CONFIRMED;
    }
}
