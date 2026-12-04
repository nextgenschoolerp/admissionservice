package com.kvs.erp.admission.repo;

import com.kvs.erp.admission.entity.CounselingCall;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CounselingCallRepository extends JpaRepository<CounselingCall, Long> {

    List<CounselingCall> findByEnquiryIdOrderByCalledAtDesc(UUID enquiryId);
}
