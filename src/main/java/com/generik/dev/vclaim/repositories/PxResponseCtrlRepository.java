package com.generik.dev.vclaim.repositories;


import org.springframework.data.r2dbc.repository.R2dbcRepository;

import com.generik.dev.vclaim.entities.RespPxCtrl;

import reactor.core.publisher.Mono;

public interface PxResponseCtrlRepository extends R2dbcRepository<RespPxCtrl, Long> {
	Mono<RespPxCtrl> findByAppoId(Long appoId);
	Mono<RespPxCtrl> findByNoSuratKontrol(String noSuratKontrol);
}
