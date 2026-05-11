package com.generik.dev.vclaim.repositories;

//import java.util.Optional;

//import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

import com.generik.dev.vclaim.entities.ReferralPx;

import reactor.core.publisher.Mono;

public interface ReferralRepository extends R2dbcRepository<ReferralPx, Long> {
	Mono<ReferralPx> findByNoKunj(String referNo);
	Mono<ReferralPx> findBynoKartu(String referNo);
//	@Query()

}
