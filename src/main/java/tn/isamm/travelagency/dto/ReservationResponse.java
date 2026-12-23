package tn.isamm.travelagency.dto;
import java.time.LocalDate;
public record ReservationResponse(Long id, LocalDate dateReservation, int nombrePersonnes, String statut,
                                  Long clientId, String client, Long voyageId, String voyage) {}
