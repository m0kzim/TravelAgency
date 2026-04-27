package ua.edu.epam.travelagency.app.user.service.util;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.dto.UserFilterDTO;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    public static Specification<User> filterUser(UserFilterDTO filters) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // by name
            if (filters.getFirstName() != null && !filters.getFirstName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("firstName")),
                        "%" + filters.getFirstName().toLowerCase() + "%"));
            }

            // by lastName
            if (filters.getLastName() != null && !filters.getLastName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("lastName")),
                        "%" + filters.getLastName().toLowerCase() + "%"));
            }

            // by emails
            if (filters.getEmail() != null && !filters.getEmail().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("email")),
                        "%" + filters.getEmail().toLowerCase() + "%"));
            }

            // by roles
            if (filters.getRoles() != null &&  !filters.getRoles().isEmpty()) {
                predicates.add(root.get("role").in(filters.getRoles()));
            }

            //all conditions
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}