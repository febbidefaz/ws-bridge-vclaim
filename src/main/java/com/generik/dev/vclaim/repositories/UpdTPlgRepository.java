package com.generik.dev.vclaim.repositories;



import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.PayLoadUpdTPlg;

public interface UpdTPlgRepository extends R2dbcRepository<PayLoadUpdTPlg, Long> {
}
