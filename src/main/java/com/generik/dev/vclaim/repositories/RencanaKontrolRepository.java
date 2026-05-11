package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.RencanaKontrol;
import reactor.core.publisher.Mono;

public interface RencanaKontrolRepository extends R2dbcRepository<RencanaKontrol, Long> {
	Mono<RencanaKontrol> findByNoSukon(String noSukon);
	
}