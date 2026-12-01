package tn.sesame.smartTourism.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.sesame.smartTourism.Entities.Tourist;

import java.util.UUID;

@Repository
public interface TouristRepository extends JpaRepository<Tourist, UUID> {
}
