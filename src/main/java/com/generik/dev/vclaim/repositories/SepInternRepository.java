package com.generik.dev.vclaim.repositories;


import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import com.generik.dev.vclaim.entities.RujukIntern;

import reactor.core.publisher.Mono;

@Repository
public interface SepInternRepository extends R2dbcRepository<RujukIntern, Long> {
	Mono<Void> deleteByNoSep(String nosep);
}
