package tn.esprit.microservice3.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.microservice3.entities.RentalApplication;
import tn.esprit.microservice3.enums.ApplicationStatus;

import java.util.Collection;
import java.util.List;

@Repository
public interface RentalApplicationRepository extends JpaRepository<RentalApplication, Long> {

    List<RentalApplication> findByStudentId(Long studentId);

    List<RentalApplication> findByHousingId(Long housingId);

    boolean existsByStudentIdAndHousingIdAndStatusIn(Long studentId, Long housingId,
                                                     Collection<ApplicationStatus> statuses);
}
