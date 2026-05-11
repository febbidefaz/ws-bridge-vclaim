package com.generik.dev.vclaim.repositories;

//import org.springframework.data.r2dbc.repository.Query;

//import java.util.Optional;

//import java.util.Optional;

//import org.springframework.data.r2dbc.repository.Query;

//import java.util.Optional;

//import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.generik.dev.vclaim.entities.ReqICareTo;

//import reactor.core.publisher.Mono;

//import reactor.core.publisher.Mono;
@Repository
public interface RequestICareToRepository extends R2dbcRepository<ReqICareTo, Long> {
}
