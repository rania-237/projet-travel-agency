package tn.isamm.travelagency.dto;
import java.time.LocalDate;
public record VoyageRequest(String titre, LocalDate dateDepart, LocalDate dateRetour,
                            double prix, int placesDisponibles, Long destinationId) {}
