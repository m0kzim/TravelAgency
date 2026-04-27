package ua.edu.epam.travelagency.app.tour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.edu.epam.travelagency.app.tour.model.entity.Country;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
    boolean existsByName(String name);


    @Query("select c.id from Country c where c.name=:name")
    Long findIdByName(@Param("name") String name);
}
