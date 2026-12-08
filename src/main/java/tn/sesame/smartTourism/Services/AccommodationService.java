package tn.sesame.smartTourism.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sesame.smartTourism.Entities.Accommodation;
import tn.sesame.smartTourism.Entities.Destination;
import tn.sesame.smartTourism.Entities.TourismProvider;
import tn.sesame.smartTourism.Repositories.AccommodationRepository;
import tn.sesame.smartTourism.Repositories.DestinationRepository;
import tn.sesame.smartTourism.Repositories.TourismProviderRepository;
import tn.sesame.smartTourism.dto.AccommodationRequest;
import tn.sesame.smartTourism.dto.AccommodationResponse;
import tn.sesame.smartTourism.exception.ResourceNotFoundException;
import tn.sesame.smartTourism.mapper.AccommodationMapper;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AccommodationService {

    private final AccommodationRepository accommodationRepository;
    private final DestinationRepository destinationRepository;
    private final TourismProviderRepository tourismProviderRepository;
    private final AccommodationMapper accommodationMapper;

    @Transactional(readOnly = true)
    public List<AccommodationResponse> findAll() {
        return accommodationRepository.findAll().stream()
                .map(accommodationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccommodationResponse getById(UUID id) {
        return accommodationMapper.toResponse(requireAccommodation(id));
    }

    public AccommodationResponse create(AccommodationRequest request, Jwt jwt) {
        Accommodation entity = accommodationMapper.toEntity(request, jwt.getSubject());
        applyRelations(entity, request);
        return accommodationMapper.toResponse(accommodationRepository.save(entity));
    }

    public AccommodationResponse update(UUID id, AccommodationRequest request) {
        Accommodation entity = requireAccommodation(id);
        accommodationMapper.updateEntity(entity, request);
        applyRelations(entity, request);
        return accommodationMapper.toResponse(entity);
    }

    private void applyRelations(Accommodation entity, AccommodationRequest request) {
        if (request.destinationId() != null) {
            Destination destination = destinationRepository.findById(request.destinationId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Destination not found: " + request.destinationId()));
            entity.setDestination(destination);
        }
        if (request.tourismProviderId() != null) {
            TourismProvider provider = tourismProviderRepository.findById(request.tourismProviderId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Tourism provider not found: " + request.tourismProviderId()));
            entity.setTourismProvider(provider);
        }
    }

    private Accommodation requireAccommodation(UUID id) {
        return accommodationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation not found: " + id));
    }
}
