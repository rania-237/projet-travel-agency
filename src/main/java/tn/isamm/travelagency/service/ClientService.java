package tn.isamm.travelagency.service;

import org.springframework.stereotype.Service;
import tn.isamm.travelagency.dto.ClientRequest;
import tn.isamm.travelagency.dto.ClientResponse;
import tn.isamm.travelagency.exception.ConflictException;
import tn.isamm.travelagency.exception.ResourceNotFoundException;
import tn.isamm.travelagency.model.Client;
import tn.isamm.travelagency.repository.ClientRepository;
import tn.isamm.travelagency.repository.ReservationRepository;

import java.util.List;

@Service
public class ClientService {
    private final ClientRepository repository;
    private final ReservationRepository reservationRepository;

    public ClientService(ClientRepository repository, ReservationRepository reservationRepository) {
        this.repository = repository;
        this.reservationRepository = reservationRepository;
    }

    private ClientResponse toResponse(Client c) {
        return new ClientResponse(c.getId(), c.getNom(), c.getPrenom(), c.getEmail(), c.getTelephone());
    }

    public List<ClientResponse> findAll() { return repository.findAll().stream().map(this::toResponse).toList(); }

    public ClientResponse findById(Long id) { return toResponse(getEntity(id)); }

    public Client getEntity(Long id) {
        if (id == null) throw new IllegalArgumentException("L'identifiant du client est obligatoire.");
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Client introuvable: " + id));
    }

    public List<ClientResponse> searchByNom(String nom) {
        return repository.findByNomContainingIgnoreCase(nom).stream().map(this::toResponse).toList();
    }

    private void validate(ClientRequest r) {
        if (r.nom() == null || r.nom().isBlank() || r.email() == null || r.email().isBlank())
            throw new IllegalArgumentException("Le nom et l'email sont obligatoires.");
        if (!r.email().contains("@"))
            throw new IllegalArgumentException("L'email n'est pas valide.");
    }

    public ClientResponse create(ClientRequest r) {
        validate(r);
        if (repository.findByEmail(r.email()).isPresent())
            throw new ConflictException("Cet email existe deja.");
        return toResponse(repository.save(new Client(r.nom(), r.prenom(), r.email(), r.telephone())));
    }

    public ClientResponse update(Long id, ClientRequest r) {
        Client c = getEntity(id);
        validate(r);
        if (repository.findByEmail(r.email()).filter(x -> !x.getId().equals(id)).isPresent())
            throw new ConflictException("Cet email est deja utilise par un autre client.");
        c.setNom(r.nom()); c.setPrenom(r.prenom()); c.setEmail(r.email()); c.setTelephone(r.telephone());
        return toResponse(repository.save(c));
    }

    public void delete(Long id) {
        Client c = getEntity(id);
        if (reservationRepository.existsByClientId(id))
            throw new ConflictException("Suppression impossible : ce client a des reservations.");
        repository.delete(c);
    }
}
