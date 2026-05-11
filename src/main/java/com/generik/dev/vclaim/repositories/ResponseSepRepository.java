package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.generik.dev.vclaim.entities.RespSep;

//import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ResponseSepRepository extends R2dbcRepository<RespSep, Long> {
	Mono<RespSep> findBySepId(Long pxid);
	Mono<RespSep> findByNoSep(String nosep);
}
