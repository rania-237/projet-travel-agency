package tn.isamm.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isamm.travelagency.model.Voyage;

import java.util.List;

public interface VoyageRepository extends JpaRepository<Voyage, Long> {
    List<Voyage> findByDestinationId(Long destinationId);
    List<Voyage> findByPrixLessThanEqual(double prix);
    boolean existsByDestinationId(Long destinationId);
}
