package ua.edu.epam.travelagency.app.tour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.edu.epam.travelagency.app.tour.model.entity.TourAddition;

@Repository
public interface TourAdditionRepository extends JpaRepository<TourAddition,Long> {

    @Query("select a.id from TourAddition a where a.name=:name")
    Long findIdByName(
            @Param("name") String name);

    boolean existsByName(String name);
}
