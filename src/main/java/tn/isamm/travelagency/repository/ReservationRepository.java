package tn.isamm.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isamm.travelagency.model.Reservation;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClientId(Long clientId);
    List<Reservation> findByVoyageId(Long voyageId);
    List<Reservation> findByStatut(String statut);
    boolean existsByClientId(Long clientId);
    boolean existsByVoyageId(Long voyageId);
}
