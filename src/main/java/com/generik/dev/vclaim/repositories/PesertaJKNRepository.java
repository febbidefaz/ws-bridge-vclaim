package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.PesertaJKN;
import reactor.core.publisher.Mono;


public interface PesertaJKNRepository extends R2dbcRepository<PesertaJKN, Long> {
	Mono<PesertaJKN> findByNoKartu(String nojkn);
	Mono<PesertaJKN> findByNik(String nik);
}
