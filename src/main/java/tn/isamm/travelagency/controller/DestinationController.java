package tn.isamm.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.isamm.travelagency.dto.*;
import tn.isamm.travelagency.service.*;
import java.util.List;

@RestController
@RequestMapping("/api/destinations")
public class DestinationController {
    private final DestinationService service;
    private final VoyageService voyageService;
    public DestinationController(DestinationService service, VoyageService voyageService) {
        this.service = service; this.voyageService = voyageService;
    }
    @GetMapping public List<DestinationResponse> all() { return service.findAll(); }
    @GetMapping("/{id}") public DestinationResponse one(@PathVariable Long id) { return service.findById(id); }
    @GetMapping("/search") public List<DestinationResponse> search(@RequestParam String pays) { return service.searchByPays(pays); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public DestinationResponse create(@RequestBody DestinationRequest r) { return service.create(r); }
    @PutMapping("/{id}") public DestinationResponse update(@PathVariable Long id, @RequestBody DestinationRequest r) { return service.update(id, r); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
    @GetMapping("/{id}/voyages") public List<VoyageResponse> voyages(@PathVariable Long id) { return voyageService.byDestination(id); }
}
