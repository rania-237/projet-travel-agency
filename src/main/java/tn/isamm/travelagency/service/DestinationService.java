package tn.isamm.travelagency.service;

import org.springframework.stereotype.Service;
import tn.isamm.travelagency.dto.DestinationRequest;
import tn.isamm.travelagency.dto.DestinationResponse;
import tn.isamm.travelagency.exception.ConflictException;
import tn.isamm.travelagency.exception.ResourceNotFoundException;
import tn.isamm.travelagency.model.Destination;
import tn.isamm.travelagency.repository.DestinationRepository;
import tn.isamm.travelagency.repository.VoyageRepository;

import java.util.List;

@Service
public class DestinationService {
    private final DestinationRepository repository;
    private final VoyageRepository voyageRepository;

    public DestinationService(DestinationRepository repository, VoyageRepository voyageRepository) {
        this.repository = repository;
        this.voyageRepository = voyageRepository;
    }

    private DestinationResponse toResponse(Destination d) {
        return new DestinationResponse(d.getId(), d.getPays(), d.getVille(), d.getDescription());
    }

    public List<DestinationResponse> findAll() { return repository.findAll().stream().map(this::toResponse).toList(); }

    public Destination getEntity(Long id) {
        if (id == null) throw new IllegalArgumentException("L'identifiant de la destination est obligatoire.");
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Destination introuvable: " + id));
    }

    public DestinationResponse findById(Long id) { return toResponse(getEntity(id)); }

    public List<DestinationResponse> searchByPays(String pays) {
        return repository.findByPaysContainingIgnoreCase(pays).stream().map(this::toResponse).toList();
    }

    private void validate(DestinationRequest r) {
        if (r.pays() == null || r.pays().isBlank() || r.ville() == null || r.ville().isBlank())
            throw new IllegalArgumentException("Le pays et la ville sont obligatoires.");
    }

    public DestinationResponse create(DestinationRequest r) {
        validate(r);
        return toResponse(repository.save(new Destination(r.pays(), r.ville(), r.description())));
    }

    public DestinationResponse update(Long id, DestinationRequest r) {
        Destination d = getEntity(id);
        validate(r);
        d.setPays(r.pays()); d.setVille(r.ville()); d.setDescription(r.description());
        return toResponse(repository.save(d));
    }

    public void delete(Long id) {
        Destination d = getEntity(id);
        if (voyageRepository.existsByDestinationId(id))
            throw new ConflictException("Suppression impossible : cette destination est utilisee par des voyages.");
        repository.delete(d);
    }
}
