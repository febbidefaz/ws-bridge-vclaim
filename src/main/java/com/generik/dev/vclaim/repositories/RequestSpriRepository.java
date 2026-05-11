package com.generik.dev.vclaim.repositories;



import org.springframework.data.r2dbc.repository.R2dbcRepository;
import com.generik.dev.vclaim.entities.ReqSpri;

public interface RequestSpriRepository extends R2dbcRepository<ReqSpri, Long> {
}
