package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.Propinsi;

public interface PropinsiRepository extends R2dbcRepository<Propinsi, Long> {
}