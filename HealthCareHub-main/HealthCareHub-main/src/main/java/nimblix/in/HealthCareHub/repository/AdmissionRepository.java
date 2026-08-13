package nimblix.in.HealthCareHub.repository;

import nimblix.in.HealthCareHub.model.Admission;
import nimblix.in.HealthCareHub.model.Doctor;
import nimblix.in.HealthCareHub.response.CurePercentageResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionRepository extends JpaRepository<Admission, Long> {

    // Check if patient already has an active admission
    // Uses simple Long patientId field
    boolean existsByPatientIdAndStatus(Long patientId, String status);

    // Check if room already has an active admission
    // Uses simple Long roomId field
    boolean existsByRoomIdAndStatus(Long roomId, String status);

    // Get admission history by patient
    List<Admission> findByPatientId(Long patientId);

    // Get admission history by patient and status
    List<Admission> findByPatientIdAndStatus(Long patientId, String status);
    @Query("""
SELECT new nimblix.in.HealthCareHub.response.CurePercentageResponse(
    a.doctorId,
    COUNT(a),
    SUM(CASE WHEN a.status = 'DISCHARGED' THEN 1 ELSE 0 END),
    (SUM(CASE WHEN a.status = 'DISCHARGED' THEN 1 ELSE 0 END) * 100.0 / COUNT(a))
)
FROM Admission a
WHERE a.doctorId = :doctorId
""")
    Optional<CurePercentageResponse> getCurePercentage(@Param("doctorId") Long doctorId);
}