package com.generik.dev.vclaim.repositories;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.PayLoadBackFinger;

public interface BackFingerRepository extends R2dbcRepository<PayLoadBackFinger, Long> {
	
}
