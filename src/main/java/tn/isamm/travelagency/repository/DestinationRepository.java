package tn.isamm.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isamm.travelagency.model.Destination;

import java.util.List;

public interface DestinationRepository extends JpaRepository<Destination, Long> {
    List<Destination> findByPaysContainingIgnoreCase(String pays);
}
