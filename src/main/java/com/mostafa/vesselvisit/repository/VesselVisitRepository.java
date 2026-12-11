package com.mostafa.vesselvisit.repository;

import com.mostafa.vesselvisit.domain.VesselVisit;
import com.mostafa.vesselvisit.domain.VisitStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VesselVisitRepository extends JpaRepository<VesselVisit, Long> {

    List<VesselVisit> findByStatusOrderByEtaAsc(VisitStatus status);

    List<VesselVisit> findAllByOrderByEtaAsc();

    boolean existsByImoNumber(String imoNumber);

    boolean existsByImoNumberAndIdNot(String imoNumber, Long id);
}
