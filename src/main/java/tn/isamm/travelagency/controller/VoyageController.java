package tn.isamm.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.isamm.travelagency.dto.*;
import tn.isamm.travelagency.service.*;
import java.util.List;

@RestController
@RequestMapping("/api/voyages")
public class VoyageController {
    private final VoyageService service;
    private final ReservationService reservationService;
    public VoyageController(VoyageService service, ReservationService reservationService) {
        this.service = service; this.reservationService = reservationService;
    }
    @GetMapping public List<VoyageResponse> all() { return service.findAll(); }
    @GetMapping("/{id}") public VoyageResponse one(@PathVariable Long id) { return service.findById(id); }
    @GetMapping("/search/destination") public List<VoyageResponse> byDestination(@RequestParam Long destinationId) { return service.byDestination(destinationId); }
    @GetMapping("/search/prix") public List<VoyageResponse> byPrice(@RequestParam double prixMax) { return service.byMaxPrice(prixMax); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public VoyageResponse create(@RequestBody VoyageRequest r) { return service.create(r); }
    @PutMapping("/{id}") public VoyageResponse update(@PathVariable Long id, @RequestBody VoyageRequest r) { return service.update(id, r); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
    @GetMapping("/{id}/reservations") public List<ReservationResponse> reservations(@PathVariable Long id) { return reservationService.byVoyage(id); }
}
