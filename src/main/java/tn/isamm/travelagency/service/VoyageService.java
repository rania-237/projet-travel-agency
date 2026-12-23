package tn.isamm.travelagency.service;

import org.springframework.stereotype.Service;
import tn.isamm.travelagency.dto.VoyageRequest;
import tn.isamm.travelagency.dto.VoyageResponse;
import tn.isamm.travelagency.exception.ConflictException;
import tn.isamm.travelagency.exception.ResourceNotFoundException;
import tn.isamm.travelagency.model.Reservation;
import tn.isamm.travelagency.model.Voyage;
import tn.isamm.travelagency.repository.ReservationRepository;
import tn.isamm.travelagency.repository.VoyageRepository;

import java.util.List;

@Service
public class VoyageService {
    private final VoyageRepository repository;
    private final DestinationService destinationService;
    private final ReservationRepository reservationRepository;

    public VoyageService(VoyageRepository repository, DestinationService destinationService,
                         ReservationRepository reservationRepository) {
        this.repository = repository;
        this.destinationService = destinationService;
        this.reservationRepository = reservationRepository;
    }

    private VoyageResponse toResponse(Voyage v) {
        return new VoyageResponse(v.getId(), v.getTitre(), v.getDateDepart(), v.getDateRetour(),
                v.getPrix(), v.getPlacesDisponibles(), v.getDestination().getId(),
                v.getDestination().getVille() + ", " + v.getDestination().getPays());
    }

    public List<VoyageResponse> findAll() { return repository.findAll().stream().map(this::toResponse).toList(); }

    public Voyage getEntity(Long id) {
        if (id == null) throw new IllegalArgumentException("L'identifiant du voyage est obligatoire.");
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Voyage introuvable: " + id));
    }

    public VoyageResponse findById(Long id) { return toResponse(getEntity(id)); }

    public List<VoyageResponse> byDestination(Long id) {
        destinationService.getEntity(id);
        return repository.findByDestinationId(id).stream().map(this::toResponse).toList();
    }

    public List<VoyageResponse> byMaxPrice(double prix) {
        return repository.findByPrixLessThanEqual(prix).stream().map(this::toResponse).toList();
    }

    public VoyageResponse create(VoyageRequest r) {
        validate(r);
        Voyage v = new Voyage();
        fill(v, r);
        return toResponse(repository.save(v));
    }

    public VoyageResponse update(Long id, VoyageRequest r) {
        Voyage v = getEntity(id);
        validate(r);
        int placesReservees = reservationRepository.findByVoyageId(id).stream()
                .filter(x -> !"ANNULEE".equals(x.getStatut()))
                .mapToInt(Reservation::getNombrePersonnes).sum();
        if (r.placesDisponibles() < placesReservees)
            throw new ConflictException("Impossible de reduire les places a " + r.placesDisponibles()
                    + " : " + placesReservees + " places sont deja reservees.");
        fill(v, r);
        return toResponse(repository.save(v));
    }

    private void fill(Voyage v, VoyageRequest r) {
        v.setTitre(r.titre()); v.setDateDepart(r.dateDepart()); v.setDateRetour(r.dateRetour());
        v.setPrix(r.prix()); v.setPlacesDisponibles(r.placesDisponibles());
        v.setDestination(destinationService.getEntity(r.destinationId()));
    }

    private void validate(VoyageRequest r) {
        if (r.titre() == null || r.titre().isBlank()) throw new IllegalArgumentException("Le titre est obligatoire.");
        if (r.dateDepart() == null || r.dateRetour() == null || !r.dateRetour().isAfter(r.dateDepart()))
            throw new IllegalArgumentException("La date de retour doit etre apres la date de depart.");
        if (r.prix() <= 0 || r.placesDisponibles() <= 0)
            throw new IllegalArgumentException("Le prix et le nombre de places doivent etre positifs.");
        if (r.destinationId() == null) throw new IllegalArgumentException("La destination est obligatoire.");
    }

    public void delete(Long id) {
        Voyage v = getEntity(id);
        if (reservationRepository.existsByVoyageId(id))
            throw new ConflictException("Suppression impossible : ce voyage a des reservations.");
        repository.delete(v);
    }
}
