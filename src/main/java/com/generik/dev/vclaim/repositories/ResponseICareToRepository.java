package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import com.generik.dev.vclaim.entities.RespICareTo;

import reactor.core.publisher.Mono;


@Repository
public interface ResponseICareToRepository extends R2dbcRepository<RespICareTo, Long> {
	Mono<RespICareTo> findById(Long appoId);

//	Mono<ServerResponse> save(RespICareTo resic);

}
