package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.Query;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.generik.dev.vclaim.entities.ReqSep;

import reactor.core.publisher.Mono;

@Repository
public interface RequestSepRepository extends R2dbcRepository<ReqSep, Long> {
	@Query("SELECT noMR FROM ReqSep WHERE noKartu = :noJkn")
	Mono<ReqSep> findByNoKartu(String noJkn);
}
