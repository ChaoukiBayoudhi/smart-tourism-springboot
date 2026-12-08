package tn.sesame.smartTourism.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.sesame.smartTourism.Entities.Destination;

import java.util.List;
import java.util.UUID;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, UUID> {
    List<Destination> findByActiveTrueAndCountryIgnoreCase(String country);

    List<Destination> findByActiveTrueAndRegionIgnoreCase(String region);

    List<Destination> findByActiveTrue();
}
