package com.generik.dev.vclaim.handlers;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class IcareRouterFunctions {
	@Bean
	RouterFunction<ServerResponse> IcareRoute(IcareHandlers icareHandlers) {

		return RouterFunctions
		//		.route(RequestPredicates.GET("/api/rujukanto/insert")
		//				.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), toPerujukHandlers::getToRujukan)
				.route(RequestPredicates.GET("/api/icare").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						icareHandlers::getToICare)
				.andRoute(RequestPredicates.GET("/api/Webicare").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						icareHandlers::getToWebICare);
				// .andRoute(RequestPredicates.GET("/api/icareNew")
				// .and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
				// toPerujukHandlers::getToICareNew)

		//		.andRoute(RequestPredicates.GET("/api/rujukanto/keluar/list")
		//				.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), toPerujukHandlers::listRujukanTo)
		//		.andRoute(RequestPredicates.GET("/api/rujukanto/delete")
		//				.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
		//				toPerujukHandlers::deleteToRujukan);

	}
}
