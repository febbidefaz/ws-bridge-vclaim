package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.HistoriPelayanan;

public interface HistoriPelayananRepository extends R2dbcRepository<HistoriPelayanan, Long> {

}