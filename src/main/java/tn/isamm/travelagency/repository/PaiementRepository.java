package tn.isamm.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isamm.travelagency.model.Paiement;

import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByReservationId(Long reservationId);
    boolean existsByReservationId(Long reservationId);
}
