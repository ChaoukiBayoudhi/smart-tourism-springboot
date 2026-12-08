package tn.sesame.smartTourism.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sesame.smartTourism.Entities.Destination;
import tn.sesame.smartTourism.Repositories.DestinationRepository;
import tn.sesame.smartTourism.dto.DestinationRequest;
import tn.sesame.smartTourism.dto.DestinationResponse;
import tn.sesame.smartTourism.exception.ResourceNotFoundException;
import tn.sesame.smartTourism.mapper.DestinationMapper;

import java.util.List;
import java.util.UUID;

/**
 * Destination catalogue service (search / CRUD helpers).
 * Access control lives on {@code DestinationController}; here we only query and map.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DestinationService {

    private final DestinationRepository destinationRepository;
    private final DestinationMapper destinationMapper;

    @Transactional(readOnly = true)
    public List<DestinationResponse> search(String country, String region) {
        List<Destination> destinations;
        if (region != null && !region.isBlank()) {
            destinations = destinationRepository.findByActiveTrueAndRegionIgnoreCase(region.trim());
        } else if (country != null && !country.isBlank()) {
            destinations = destinationRepository.findByActiveTrueAndCountryIgnoreCase(country.trim());
        } else {
            destinations = destinationRepository.findByActiveTrue();
        }
        return destinations.stream().map(destinationMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DestinationResponse getById(UUID id) {
        return destinationMapper.toResponse(requireDestination(id));
    }

    public DestinationResponse create(DestinationRequest request) {
        Destination saved = destinationRepository.save(destinationMapper.toEntity(request));
        return destinationMapper.toResponse(saved);
    }

    public DestinationResponse update(UUID id, DestinationRequest request) {
        Destination entity = requireDestination(id);
        destinationMapper.updateEntity(entity, request);
        return destinationMapper.toResponse(entity);
    }

    public void delete(UUID id) {
        Destination entity = requireDestination(id);
        entity.setActive(false);
    }

    private Destination requireDestination(UUID id) {
        return destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found: " + id));
    }
}
