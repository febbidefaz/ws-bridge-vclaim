package com.generik.dev.vclaim.repositories;

//import java.util.Optional;

//import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.ReferralPxList;

import reactor.core.publisher.Mono;

public interface ReferralListRepository extends R2dbcRepository<ReferralPxList, Long> {
	Mono<ReferralPxList> findBynoKartu(String referNo);
//	@Query()



}
