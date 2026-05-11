package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

import com.generik.dev.vclaim.entities.ReqICareTo;

@EnableR2dbcRepositories
public interface ToICareRepository extends R2dbcRepository<ReqICareTo, Long> {
}
