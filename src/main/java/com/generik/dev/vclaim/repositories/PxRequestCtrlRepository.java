package com.generik.dev.vclaim.repositories;


import org.springframework.data.r2dbc.repository.R2dbcRepository;

import com.generik.dev.vclaim.entities.ReqPxCtrl;

public interface PxRequestCtrlRepository extends R2dbcRepository<ReqPxCtrl, Long> {

}
