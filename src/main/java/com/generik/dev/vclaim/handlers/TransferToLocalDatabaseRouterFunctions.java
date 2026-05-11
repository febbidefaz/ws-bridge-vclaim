package com.generik.dev.vclaim.handlers;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class TransferToLocalDatabaseRouterFunctions {
	@Bean
	RouterFunction<ServerResponse> transferRefRoute(TransferToLocalDatabaseHandler saveRefHandlers) {
		return RouterFunctions
				.route(RequestPredicates.GET("/api/saveprov").and(
						RequestPredicates.accept(MediaType.APPLICATION_JSON)), 
						saveRefHandlers::saveProv)
				.andRoute(RequestPredicates.GET("/api/savediag").and(
						RequestPredicates.accept(MediaType.APPLICATION_JSON)), 
						saveRefHandlers::saveDiag)
				.andRoute(RequestPredicates.GET("/api/savepoli").and(
						RequestPredicates.accept(MediaType.APPLICATION_JSON)), 
						saveRefHandlers::savePoli)
				.andRoute(RequestPredicates.GET("/api/savefaskes").and(
						RequestPredicates.accept(MediaType.APPLICATION_JSON)), 
						saveRefHandlers::saveFaskes)
				.andRoute(RequestPredicates.GET("/api/saveprocedure").and(
						RequestPredicates.accept(MediaType.APPLICATION_JSON)), 
						saveRefHandlers::saveProcedure)
				.andRoute(RequestPredicates.GET("/api/saveRujukan").and(
						RequestPredicates.accept(MediaType.APPLICATION_JSON)), 
						saveRefHandlers::saveRujukan);

	} 
}