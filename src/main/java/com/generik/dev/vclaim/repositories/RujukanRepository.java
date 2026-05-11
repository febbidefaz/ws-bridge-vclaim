package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.Rujukan;

public interface RujukanRepository extends R2dbcRepository<Rujukan, Long> {
}