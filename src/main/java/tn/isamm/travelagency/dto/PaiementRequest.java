package tn.isamm.travelagency.dto;
public record PaiementRequest(Long reservationId, double montant, String methode) {}
