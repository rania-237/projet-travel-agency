package tn.isamm.travelagency.dto;
import java.time.LocalDate;
public record PaiementResponse(Long id, double montant, LocalDate datePaiement, String methode,
                               String statut, Long reservationId) {}
