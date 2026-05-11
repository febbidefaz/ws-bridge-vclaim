package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import com.generik.dev.vclaim.entities.RespPerujukTo;
import reactor.core.publisher.Mono;


@Repository
public interface ResponseRujukToRepository extends R2dbcRepository<RespPerujukTo, Long> {
	Mono<RespPerujukTo> findByAppoId(Long appoId);

}
