package tn.sesame.smartTourism.mapper;

import org.springframework.stereotype.Component;
import tn.sesame.smartTourism.Entities.Booking;
import tn.sesame.smartTourism.Entities.BookingItem;
import tn.sesame.smartTourism.dto.BookingItemResponse;
import tn.sesame.smartTourism.dto.BookingResponse;

import java.util.List;

@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {
        List<BookingItemResponse> items = booking.getItems() == null
                ? List.of()
                : booking.getItems().stream().map(this::toItemResponse).toList();
        return new BookingResponse(
                booking.getId(),
                booking.getReference(),
                booking.getTourist() != null ? booking.getTourist().getId() : null,
                booking.getStatus(),
                booking.getTotalAmount(),
                booking.getCurrency(),
                booking.getBookingDate(),
                items
        );
    }

    private BookingItemResponse toItemResponse(BookingItem item) {
        return new BookingItemResponse(
                item.getId(),
                item.getBookableOffering() != null ? item.getBookableOffering().getId() : null,
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}
