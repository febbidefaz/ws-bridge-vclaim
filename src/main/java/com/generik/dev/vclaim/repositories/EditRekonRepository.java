package com.generik.dev.vclaim.repositories;



import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.ReqEditPxCtrl;

public interface EditRekonRepository extends R2dbcRepository<ReqEditPxCtrl, Long> {
}
