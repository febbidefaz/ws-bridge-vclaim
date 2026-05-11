package com.generik.dev.vclaim.handlers;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class ReferenceRouterFunctions {
	@Bean
	RouterFunction<ServerResponse> referenceRoute(ReferenceHandlers referenceHandlers) {

		return RouterFunctions
				.route(RequestPredicates.GET("/api/propinsi").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						referenceHandlers::getPropinsi)
				.andRoute(RequestPredicates.GET("/api/kabupaten")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), referenceHandlers::getKabupaten)
				.andRoute(RequestPredicates.GET("/api/kecamatan")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), referenceHandlers::getKecamatan)
				.andRoute(RequestPredicates.GET("/api/diagnosa")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), referenceHandlers::getDiagnosa)
				.andRoute(RequestPredicates.GET("/api/poli").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						referenceHandlers::getPoli)
				.andRoute(
						RequestPredicates.GET("/api/faskes").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						referenceHandlers::getFaskes)
				.andRoute(RequestPredicates.GET("/api/procedure")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), referenceHandlers::getTindak)
				.andRoute(RequestPredicates.GET("/api/diagnosaprb")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), referenceHandlers::getDiagPrb)
				.andRoute(
						RequestPredicates.GET("/api/obatprb").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						referenceHandlers::getObatPrb)
				.andRoute(RequestPredicates.GET("/api/kelasrawat")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), referenceHandlers::getKelasRawat)
				.andRoute(
						RequestPredicates.GET("/api/dokter").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						referenceHandlers::getDokter)
				.andRoute(RequestPredicates.GET("/api/carakeluar")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), referenceHandlers::getCaraKeluar)
				.andRoute(
						RequestPredicates.GET("/api/spesialistik")
								.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						referenceHandlers::getSpesialistik)
				.andRoute(RequestPredicates.GET("/api/ruangrawat")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), referenceHandlers::getRuangRawat)
				.andRoute(RequestPredicates.GET("/api/dpjp").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						referenceHandlers::getDpjp)
				.andRoute(
						RequestPredicates.GET("/api/pascapulang")
								.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						referenceHandlers::getPascaPulang);
		

	}
}
