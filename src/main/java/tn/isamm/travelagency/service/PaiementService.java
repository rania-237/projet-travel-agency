package tn.isamm.travelagency.service;

import org.springframework.stereotype.Service;
import tn.isamm.travelagency.dto.PaiementRequest;
import tn.isamm.travelagency.dto.PaiementResponse;
import tn.isamm.travelagency.exception.ConflictException;
import tn.isamm.travelagency.exception.ResourceNotFoundException;
import tn.isamm.travelagency.model.Paiement;
import tn.isamm.travelagency.model.Reservation;
import tn.isamm.travelagency.repository.PaiementRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class PaiementService {
    private final PaiementRepository repository;
    private final ReservationService reservationService;

    public PaiementService(PaiementRepository repository, ReservationService reservationService) {
        this.repository = repository;
        this.reservationService = reservationService;
    }

    private PaiementResponse toResponse(Paiement p) {
        return new PaiementResponse(p.getId(), p.getMontant(), p.getDatePaiement(), p.getMethode(),
                p.getStatut(), p.getReservation().getId());
    }

    public List<PaiementResponse> findAll() { return repository.findAll().stream().map(this::toResponse).toList(); }

    public Paiement getEntity(Long id) {
        if (id == null) throw new IllegalArgumentException("L'identifiant du paiement est obligatoire.");
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable: " + id));
    }

    public PaiementResponse findById(Long id) { return toResponse(getEntity(id)); }

    public List<PaiementResponse> byReservation(Long id) {
        reservationService.getEntity(id);
        return repository.findByReservationId(id).stream().map(this::toResponse).toList();
    }

    private void validate(PaiementRequest r) {
        if (r.montant() <= 0) throw new IllegalArgumentException("Le montant doit etre positif.");
        if (r.reservationId() == null) throw new IllegalArgumentException("La reservation est obligatoire.");
        if (r.methode() == null || r.methode().isBlank())
            throw new IllegalArgumentException("La methode de paiement est obligatoire.");
    }

    /** Verifie que la reservation accepte ce paiement (non annulee, total non depasse). */
    private void checkReservation(Reservation reservation, double montant, Long exceptPaiementId) {
        if ("ANNULEE".equals(reservation.getStatut()))
            throw new ConflictException("Une reservation annulee ne peut pas etre payee.");
        double total = reservation.getVoyage().getPrix() * reservation.getNombrePersonnes();
        double dejaPaye = repository.findByReservationId(reservation.getId()).stream()
                .filter(p -> "ACCEPTE".equals(p.getStatut()))
                .filter(p -> exceptPaiementId == null || !p.getId().equals(exceptPaiementId))
                .mapToDouble(Paiement::getMontant).sum();
        if (dejaPaye + montant > total)
            throw new ConflictException("Le paiement depasse le montant total de la reservation ("
                    + total + " TND, deja paye : " + dejaPaye + " TND).");
    }

    public PaiementResponse create(PaiementRequest r) {
        validate(r);
        Reservation reservation = reservationService.getEntity(r.reservationId());
        checkReservation(reservation, r.montant(), null);
        Paiement p = new Paiement();
        p.setReservation(reservation);
        p.setMontant(r.montant());
        p.setMethode(r.methode());
        p.setDatePaiement(LocalDate.now());
        p.setStatut("ACCEPTE");
        return toResponse(repository.save(p));
    }

    public PaiementResponse update(Long id, PaiementRequest r) {
        Paiement p = getEntity(id);
        validate(r);
        Reservation reservation = reservationService.getEntity(r.reservationId());
        checkReservation(reservation, r.montant(), id);
        p.setReservation(reservation);
        p.setMontant(r.montant());
        p.setMethode(r.methode());
        return toResponse(repository.save(p));
    }

    public void delete(Long id) { repository.delete(getEntity(id)); }
}
