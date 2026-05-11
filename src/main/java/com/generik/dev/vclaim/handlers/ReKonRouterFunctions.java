package com.generik.dev.vclaim.handlers;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class ReKonRouterFunctions {
	@Bean
	RouterFunction<ServerResponse> reKonRoute(ReKonHandlers reKonHandlers) {

		return RouterFunctions
				.route(RequestPredicates.GET("/api/rencanakontrol/insert")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), reKonHandlers::getCtrlLetter)
				.andRoute(
						RequestPredicates.GET("/api/rencanakontrol/update").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::updateCtrlLetter)
				.andRoute(
						RequestPredicates.GET("/api/rencanakontrol/delete").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::deleteCtrlLetter)
				.andRoute(
						RequestPredicates.GET("/api/rencanakontrol/deleteUser").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::deleteCtrlLetterUser)
				.andRoute(
						RequestPredicates.GET("/api/rencanakontrol/deleteNoru").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::deleteCtrlLetterNoru)
				.andRoute(
						RequestPredicates.GET("/api/rencanakontrol/deleteNoruUser").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::deleteCtrlLetterNoruUser)
				.andRoute(
						RequestPredicates.GET("/api/rencanakontrol/list").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::listCtrlLetter)
				.andRoute(
						RequestPredicates.GET("/api/rencanakontrol/search").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::searchCtrlLetter)
				.andRoute(
						RequestPredicates.GET("/api/suratkontrol/search").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::searchCtrlLetterSave)
				.andRoute(
						RequestPredicates.GET("/api/rencanakontrol/insertspri").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::insertSpri)
				.andRoute(RequestPredicates.POST("/api/rencanakontrol/insertWeb")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), reKonHandlers::postCtrlLetterWeb)
				.andRoute(
						RequestPredicates.POST("/api/rencanakontrol/updateWeb").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::updateCtrlLetterWeb)
				.andRoute(
						RequestPredicates.DELETE("/api/rencanakontrol/deleteWeb").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::deleteCtrlLetterWeb)
				.andRoute(
						RequestPredicates.GET("/api/WebRencanakontrol/list").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						reKonHandlers::listCtrlLetterWeb);

	}
}
