package ua.edu.epam.travelagency.app.tour.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ua.edu.epam.travelagency.app.tour.model.entity.Tour;


@Repository
public interface TourRepository extends JpaRepository<Tour,Long>,JpaSpecificationExecutor<Tour> {
    boolean existsByCity_Id(Long cityId);

    boolean existsByCategory_Id(Long categoryId);

    boolean existsByTourAdditions_Id(Long id);

    @Query("select t from Tour t where t.tourAdditions is not empty ")
    Page<Tour> findToursWithAdditions(Pageable pageable);
}
