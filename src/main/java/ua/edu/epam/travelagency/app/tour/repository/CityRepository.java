package ua.edu.epam.travelagency.app.tour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.edu.epam.travelagency.app.tour.model.entity.City;
import ua.edu.epam.travelagency.app.tour.model.entity.Country;

public interface CityRepository extends JpaRepository<City, Long> {
    boolean existsByNameAndCountry(String formatted, Country country);

    @Query("select c.id from City c where c.name=:name and c.country=:country")
    Long findIdByNameAndCountry(
            @Param("name") String name,
            @Param("country") Country country);

}
