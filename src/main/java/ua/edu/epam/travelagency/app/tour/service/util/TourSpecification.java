package ua.edu.epam.travelagency.app.tour.service.util;

import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import ua.edu.epam.travelagency.app.tour.model.dto.filter.TourFilterDto;
import ua.edu.epam.travelagency.app.tour.model.entity.Tour;
import ua.edu.epam.travelagency.app.tour.model.entity.TourAddition;

import java.util.ArrayList;
import java.util.List;

public record TourSpecification(TourFilterDto filters) implements Specification<Tour> {

    @Override
    public Predicate toPredicate(Root<Tour> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        List<Predicate> predicates = new ArrayList<>();

        if (filters.getCategoryIds() != null && !filters.getCategoryIds().isEmpty()) {
            predicates.add(root.get("category").get("id").in(filters.getCategoryIds()));
        }
        if (filters.getCountryId() != null) {
            predicates.add(cb.equal(root.get("city").get("country").get("id"), filters.getCountryId()));
        }
        if (filters.getCityId() != null) {
            predicates.add(cb.equal(root.get("city").get("id"), filters.getCityId()));
        }
        if (filters.getMinPrice() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("pricePerPerson"), filters.getMinPrice()));
        }
        if (filters.getMaxPrice() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("pricePerPerson"), filters.getMaxPrice()));
        }
        if (filters.getStartDate() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), filters.getStartDate()));
        }
        if (filters.getEndDate() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), filters.getEndDate()));
        }
        if (filters.getAdditionIds() != null && !filters.getAdditionIds().isEmpty()) {
            Join<Tour, TourAddition> additions = root.join("tourAdditions", JoinType.INNER);
            predicates.add(additions.get("id").in(filters.getAdditionIds()));
            query.distinct(true);
        }
        return cb.and(predicates.toArray(new Predicate[0]));
    }
}
