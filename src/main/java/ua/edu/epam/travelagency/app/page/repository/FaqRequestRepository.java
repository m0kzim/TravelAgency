package ua.edu.epam.travelagency.app.page.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.edu.epam.travelagency.app.page.model.FaqRequest;
import ua.edu.epam.travelagency.app.page.model.util.FaqRequestStatus;

import java.util.List;

@Repository
public interface FaqRequestRepository extends JpaRepository<FaqRequest,Long> {

    @Query("select r from FaqRequest r where r.status=:status")
    List<FaqRequest> findByStatus(
            @Param("status") FaqRequestStatus status);
}
