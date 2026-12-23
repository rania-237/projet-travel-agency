package tn.isamm.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.isamm.travelagency.dto.*;
import tn.isamm.travelagency.service.*;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientService service;
    private final ReservationService reservationService;
    public ClientController(ClientService service, ReservationService reservationService) {
        this.service = service; this.reservationService = reservationService;
    }
    @GetMapping public List<ClientResponse> all() { return service.findAll(); }
    @GetMapping("/search") public List<ClientResponse> search(@RequestParam String nom) { return service.searchByNom(nom); }
    @GetMapping("/{id}") public ClientResponse one(@PathVariable Long id) { return service.findById(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse create(@RequestBody ClientRequest r) { return service.create(r); }
    @PutMapping("/{id}") public ClientResponse update(@PathVariable Long id, @RequestBody ClientRequest r) { return service.update(id, r); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
    @GetMapping("/{id}/reservations") public List<ReservationResponse> reservations(@PathVariable Long id) { return reservationService.byClient(id); }
}
