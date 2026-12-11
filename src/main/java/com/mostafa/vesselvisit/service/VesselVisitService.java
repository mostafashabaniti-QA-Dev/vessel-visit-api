package com.mostafa.vesselvisit.service;

import com.mostafa.vesselvisit.domain.VesselVisit;
import com.mostafa.vesselvisit.domain.VisitStatus;
import com.mostafa.vesselvisit.dto.VesselVisitRequest;
import com.mostafa.vesselvisit.dto.VesselVisitResponse;
import com.mostafa.vesselvisit.repository.VesselVisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VesselVisitService {

    private final VesselVisitRepository repository;

    public VesselVisitService(VesselVisitRepository repository) {
        this.repository = repository;
    }

    public List<VesselVisitResponse> findAll(VisitStatus status) {
        List<VesselVisit> visits = (status == null)
                ? repository.findAllByOrderByEtaAsc()
                : repository.findByStatusOrderByEtaAsc(status);
        return visits.stream().map(VesselVisitResponse::from).toList();
    }

    public VesselVisitResponse findById(Long id) {
        return VesselVisitResponse.from(getOrThrow(id));
    }

    @Transactional
    public VesselVisitResponse create(VesselVisitRequest request) {
        if (repository.existsByImoNumber(request.imoNumber())) {
            throw new DuplicateImoNumberException(request.imoNumber());
        }
        VesselVisit visit = new VesselVisit();
        apply(visit, request);
        return VesselVisitResponse.from(repository.save(visit));
    }

    @Transactional
    public VesselVisitResponse update(Long id, VesselVisitRequest request) {
        VesselVisit visit = getOrThrow(id);
        if (repository.existsByImoNumberAndIdNot(request.imoNumber(), id)) {
            throw new DuplicateImoNumberException(request.imoNumber());
        }
        apply(visit, request);
        return VesselVisitResponse.from(repository.save(visit));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private VesselVisit getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new VesselVisitNotFoundException(id));
    }

    private void apply(VesselVisit visit, VesselVisitRequest request) {
        visit.setVesselName(request.vesselName().trim());
        visit.setImoNumber(request.imoNumber().trim());
        visit.setBerthCode(request.berthCode().trim());
        visit.setEta(request.eta());
        visit.setEtd(request.etd());
        visit.setStatus(request.status());
    }
}
