package tn.sesame.smartTourism.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.sesame.smartTourism.Entities.Tourist;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TouristRepository extends JpaRepository<Tourist, UUID> {
    Optional<Tourist> findByKeycloakSub(String keycloakSub);

    Optional<Tourist> findByUsername(String username);

    Optional<Tourist> findByEmail(String email);
}
