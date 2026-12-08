package tn.sesame.smartTourism.mapper;

import org.springframework.stereotype.Component;
import tn.sesame.smartTourism.Entities.User;
import tn.sesame.smartTourism.dto.UserResponse;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
