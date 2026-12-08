package tn.sesame.smartTourism.mapper;

import org.springframework.stereotype.Component;
import tn.sesame.smartTourism.Entities.Accommodation;
import tn.sesame.smartTourism.Entities.Address;
import tn.sesame.smartTourism.Entities.GeoLocation;
import tn.sesame.smartTourism.dto.AccommodationRequest;
import tn.sesame.smartTourism.dto.AccommodationResponse;
import tn.sesame.smartTourism.dto.AddressDto;
import tn.sesame.smartTourism.dto.GeoLocationDto;

@Component
public class AccommodationMapper {

    public Accommodation toEntity(AccommodationRequest request, String managerSub) {
        return Accommodation.builder()
                .name(request.name())
                .description(request.description())
                .category(request.category() != null ? request.category() : "HOTEL")
                .openingHours(request.openingHours())
                .active(true)
                .coordinates(toGeo(request.coordinates()))
                .location(toAddress(request.location()))
                .starRating(request.starRating())
                .checkInHour(request.checkInHour())
                .checkOutHour(request.checkOutHour())
                .managerSub(managerSub)
                .build();
    }

    public void updateEntity(Accommodation entity, AccommodationRequest request) {
        entity.setName(request.name());
        entity.setDescription(request.description());
        if (request.category() != null) {
            entity.setCategory(request.category());
        }
        entity.setOpeningHours(request.openingHours());
        entity.setCoordinates(toGeo(request.coordinates()));
        if (request.location() != null) {
            entity.setLocation(toAddress(request.location()));
        }
        entity.setStarRating(request.starRating());
        entity.setCheckInHour(request.checkInHour());
        entity.setCheckOutHour(request.checkOutHour());
    }

    public AccommodationResponse toResponse(Accommodation entity) {
        return new AccommodationResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCategory(),
                entity.getOpeningHours(),
                entity.getAverageRating(),
                entity.isActive(),
                entity.getDestination() != null ? entity.getDestination().getId() : null,
                entity.getTourismProvider() != null ? entity.getTourismProvider().getId() : null,
                toGeoDto(entity.getCoordinates()),
                toAddressDto(entity.getLocation()),
                entity.getStarRating(),
                entity.getCheckInHour(),
                entity.getCheckOutHour()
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

    private Address toAddress(AddressDto dto) {
        if (dto == null) {
            return null;
        }
        return Address.builder()
                .street(dto.street())
                .city(dto.city())
                .region(dto.region())
                .country(dto.country())
                .postalCode(dto.postalCode())
                .build();
    }

    private AddressDto toAddressDto(Address address) {
        if (address == null) {
            return null;
        }
        return new AddressDto(
                address.getId(),
                address.getStreet(),
                address.getCity(),
                address.getRegion(),
                address.getCountry(),
                address.getPostalCode()
        );
    }
}
