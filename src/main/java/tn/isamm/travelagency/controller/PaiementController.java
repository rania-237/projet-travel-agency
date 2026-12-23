package tn.isamm.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.isamm.travelagency.dto.*;
import tn.isamm.travelagency.service.*;
import java.util.List;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {
    private final PaiementService service;
    public PaiementController(PaiementService service) { this.service = service; }
    @GetMapping public List<PaiementResponse> all() { return service.findAll(); }
    @GetMapping("/{id}") public PaiementResponse one(@PathVariable Long id) { return service.findById(id); }
    @GetMapping("/reservation/{reservationId}") public List<PaiementResponse> byReservation(@PathVariable Long reservationId) { return service.byReservation(reservationId); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public PaiementResponse create(@RequestBody PaiementRequest r) { return service.create(r); }
    @PutMapping("/{id}") public PaiementResponse update(@PathVariable Long id, @RequestBody PaiementRequest r) { return service.update(id, r); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
