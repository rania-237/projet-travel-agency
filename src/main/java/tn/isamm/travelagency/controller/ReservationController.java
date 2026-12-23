package tn.isamm.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.isamm.travelagency.dto.*;
import tn.isamm.travelagency.service.*;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService service;
    private final PaiementService paiementService;
    public ReservationController(ReservationService service, PaiementService paiementService) {
        this.service = service; this.paiementService = paiementService;
    }
    @GetMapping public List<ReservationResponse> all() { return service.findAll(); }
    @GetMapping("/search") public List<ReservationResponse> search(@RequestParam String statut) { return service.byStatut(statut); }
    @GetMapping("/{id}") public ReservationResponse one(@PathVariable Long id) { return service.findById(id); }
    @GetMapping("/{id}/paiements") public List<PaiementResponse> paiements(@PathVariable Long id) { return paiementService.byReservation(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@RequestBody ReservationRequest r) { return service.create(r); }
    @PutMapping("/{id}") public ReservationResponse update(@PathVariable Long id, @RequestBody ReservationRequest r) { return service.update(id, r); }
    @PatchMapping("/{id}/annuler") public ReservationResponse cancel(@PathVariable Long id) { return service.cancel(id); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
