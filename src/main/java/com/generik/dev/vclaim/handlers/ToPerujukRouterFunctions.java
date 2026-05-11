package com.generik.dev.vclaim.handlers;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class ToPerujukRouterFunctions {
	@Bean
	RouterFunction<ServerResponse> PerujukRoute(ToPerujukHandlers toPerujukHandlers) {

		return RouterFunctions
				.route(RequestPredicates.GET("/api/rujukanto/insert")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), toPerujukHandlers::getToRujukan)
				.andRoute(RequestPredicates.GET("/api/icare").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						toPerujukHandlers::getToICare)
				// .andRoute(RequestPredicates.GET("/api/icareNew")
				// .and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
				// toPerujukHandlers::getToICareNew)

				.andRoute(RequestPredicates.GET("/api/rujukanto/keluar/list")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), toPerujukHandlers::listRujukanTo)
				.andRoute(
						RequestPredicates.GET("/api/rujukanto/delete")
								.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						toPerujukHandlers::deleteToRujukan);

	}
}
