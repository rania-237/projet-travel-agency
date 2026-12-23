package tn.isamm.travelagency.service;

import org.springframework.stereotype.Service;
import tn.isamm.travelagency.dto.ReservationRequest;
import tn.isamm.travelagency.dto.ReservationResponse;
import tn.isamm.travelagency.exception.ConflictException;
import tn.isamm.travelagency.exception.ResourceNotFoundException;
import tn.isamm.travelagency.model.Client;
import tn.isamm.travelagency.model.Reservation;
import tn.isamm.travelagency.model.Voyage;
import tn.isamm.travelagency.repository.PaiementRepository;
import tn.isamm.travelagency.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {
    private static final String CONFIRMEE = "CONFIRMEE";
    private static final String ANNULEE = "ANNULEE";

    private final ReservationRepository repository;
    private final ClientService clientService;
    private final VoyageService voyageService;
    private final PaiementRepository paiementRepository;

    public ReservationService(ReservationRepository repository, ClientService clientService,
                              VoyageService voyageService, PaiementRepository paiementRepository) {
        this.repository = repository;
        this.clientService = clientService;
        this.voyageService = voyageService;
        this.paiementRepository = paiementRepository;
    }

    private ReservationResponse toResponse(Reservation r) {
        return new ReservationResponse(r.getId(), r.getDateReservation(), r.getNombrePersonnes(), r.getStatut(),
                r.getClient().getId(), r.getClient().getNom() + " " + r.getClient().getPrenom(),
                r.getVoyage().getId(), r.getVoyage().getTitre());
    }

    public List<ReservationResponse> findAll() { return repository.findAll().stream().map(this::toResponse).toList(); }

    public Reservation getEntity(Long id) {
        if (id == null) throw new IllegalArgumentException("L'identifiant de la reservation est obligatoire.");
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable: " + id));
    }

    public ReservationResponse findById(Long id) { return toResponse(getEntity(id)); }

    public List<ReservationResponse> byClient(Long id) {
        clientService.getEntity(id);
        return repository.findByClientId(id).stream().map(this::toResponse).toList();
    }

    public List<ReservationResponse> byVoyage(Long id) {
        voyageService.getEntity(id);
        return repository.findByVoyageId(id).stream().map(this::toResponse).toList();
    }

    public List<ReservationResponse> byStatut(String statut) {
        String s = statut == null ? "" : statut.trim().toUpperCase();
        if (!CONFIRMEE.equals(s) && !ANNULEE.equals(s))
            throw new IllegalArgumentException("Statut invalide : utiliser CONFIRMEE ou ANNULEE.");
        return repository.findByStatut(s).stream().map(this::toResponse).toList();
    }

    private void validate(ReservationRequest r) {
        if (r.nombrePersonnes() <= 0)
            throw new IllegalArgumentException("Le nombre de personnes doit etre positif.");
        if (r.clientId() == null || r.voyageId() == null)
            throw new IllegalArgumentException("Le client et le voyage sont obligatoires.");
    }

    private int placesReservees(Long voyageId, Long exceptReservationId) {
        return repository.findByVoyageId(voyageId).stream()
                .filter(x -> !ANNULEE.equals(x.getStatut()))
                .filter(x -> exceptReservationId == null || !x.getId().equals(exceptReservationId))
                .mapToInt(Reservation::getNombrePersonnes).sum();
    }

    public ReservationResponse create(ReservationRequest r) {
        validate(r);
        Client client = clientService.getEntity(r.clientId());
        Voyage voyage = voyageService.getEntity(r.voyageId());
        if (!voyage.getDateDepart().isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Impossible de reserver un voyage deja commence ou passe.");
        if (placesReservees(voyage.getId(), null) + r.nombrePersonnes() > voyage.getPlacesDisponibles())
            throw new ConflictException("Nombre de places insuffisant pour ce voyage.");
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVoyage(voyage);
        reservation.setNombrePersonnes(r.nombrePersonnes());
        reservation.setDateReservation(LocalDate.now());
        reservation.setStatut(CONFIRMEE);
        return toResponse(repository.save(reservation));
    }

    public ReservationResponse update(Long id, ReservationRequest r) {
        Reservation old = getEntity(id);
        if (!CONFIRMEE.equals(old.getStatut()))
            throw new ConflictException("Seule une reservation confirmee peut etre modifiee.");
        validate(r);
        Client client = clientService.getEntity(r.clientId());
        Voyage voyage = voyageService.getEntity(r.voyageId());
        if (placesReservees(voyage.getId(), id) + r.nombrePersonnes() > voyage.getPlacesDisponibles())
            throw new ConflictException("Nombre de places insuffisant pour ce voyage.");
        old.setClient(client);
        old.setVoyage(voyage);
        old.setNombrePersonnes(r.nombrePersonnes());
        return toResponse(repository.save(old));
    }

    public ReservationResponse cancel(Long id) {
        Reservation r = getEntity(id);
        if (ANNULEE.equals(r.getStatut()))
            throw new ConflictException("Cette reservation est deja annulee.");
        r.setStatut(ANNULEE);
        return toResponse(repository.save(r));
    }

    public void delete(Long id) {
        Reservation r = getEntity(id);
        if (paiementRepository.existsByReservationId(id))
            throw new ConflictException("Suppression impossible : cette reservation a des paiements.");
        repository.delete(r);
    }
}
