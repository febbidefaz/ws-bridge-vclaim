package com.generik.dev.vclaim.handlers;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class SepRouterFunctions {
	@Bean
	RouterFunction<ServerResponse> sepRoute(SepHandlers sepHandlers) {

		return RouterFunctions
				.route(RequestPredicates.GET("/api/insert").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						sepHandlers::insertSep)
				.andRoute(RequestPredicates.GET("/api/update").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						sepHandlers::updateSep)
				.andRoute(RequestPredicates.GET("/api/delete").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						sepHandlers::deleteSep)
				.andRoute(RequestPredicates.GET("/api/deleteManual").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						sepHandlers::deleteSepManual)
				.andRoute(RequestPredicates.GET("/api/lakainduk/list")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), sepHandlers::listLakaInduk)
				.andRoute(RequestPredicates.GET("/api/jasaraharja/suplesi")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), sepHandlers::jasaRaharjaSuplesi)
				.andRoute(RequestPredicates.GET("/api/findsep").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						sepHandlers::findSep)
				.andRoute(RequestPredicates.GET("/api/findsepruj").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						sepHandlers::findSepRuj)
				.andRoute(RequestPredicates.GET("/api/sep/intern")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), sepHandlers::getSepIntern)
				.andRoute(RequestPredicates.GET("/api/sep/intern/delete")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), sepHandlers::deleteSepIntern)
				.andRoute(RequestPredicates.GET("/api/sep/updtplg")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), sepHandlers::updateTglPlg)
				.andRoute(RequestPredicates.GET("/api/sep/backfinger")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), sepHandlers::sepBackFinger)
				.andRoute(RequestPredicates.POST("/api/insertWeb").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						sepHandlers::insertSepWeb);
				

	}
}
