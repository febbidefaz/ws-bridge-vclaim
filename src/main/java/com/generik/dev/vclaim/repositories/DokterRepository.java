package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.Dokter;

public interface DokterRepository extends R2dbcRepository<Dokter, Long> {

}
