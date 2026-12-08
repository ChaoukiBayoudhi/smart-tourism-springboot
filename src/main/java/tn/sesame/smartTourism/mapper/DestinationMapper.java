package tn.sesame.smartTourism.mapper;

import org.springframework.stereotype.Component;
import tn.sesame.smartTourism.Entities.Destination;
import tn.sesame.smartTourism.Entities.GeoLocation;
import tn.sesame.smartTourism.dto.DestinationRequest;
import tn.sesame.smartTourism.dto.DestinationResponse;
import tn.sesame.smartTourism.dto.GeoLocationDto;

@Component
public class DestinationMapper {

    public Destination toEntity(DestinationRequest request) {
        return Destination.builder()
                .name(request.name())
                .description(request.description())
                .country(request.country())
                .region(request.region())
                .climate(request.climate())
                .active(request.active())
                .center(toGeo(request.center()))
                .build();
    }

    public void updateEntity(Destination entity, DestinationRequest request) {
        entity.setName(request.name());
        entity.setDescription(request.description());
        entity.setCountry(request.country());
        entity.setRegion(request.region());
        entity.setClimate(request.climate());
        entity.setActive(request.active());
        entity.setCenter(toGeo(request.center()));
    }

    public DestinationResponse toResponse(Destination entity) {
        return new DestinationResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCountry(),
                entity.getRegion(),
                entity.getClimate(),
                entity.isActive(),
                toGeoDto(entity.getCenter())
        );
    }

    private GeoLocation toGeo(GeoLocationDto dto) {
        if (dto == null) {
            return null;
        }
        return GeoLocation.builder()
                .latitude(dto.latitude())
                .longitude(dto.longitude())
                .timezone(dto.timezone())
                .build();
    }

    private GeoLocationDto toGeoDto(GeoLocation geo) {
        if (geo == null) {
            return null;
        }
        return new GeoLocationDto(geo.getLatitude(), geo.getLongitude(), geo.getTimezone());
    }
}
