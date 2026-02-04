package ec.edu.espe.roomreservation.dto;

import ec.edu.espe.roomreservation.model.ReservationStatus;

public class ReservationResponse {
    private final String reservationId;
    private final ReservationStatus status;

    public ReservationResponse(String reservationId, ReservationStatus status) {
        this.reservationId = reservationId;
        this.status = status;
    }

    public String getReservationId() {
        return reservationId;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
