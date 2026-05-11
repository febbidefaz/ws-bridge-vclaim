package com.generik.dev.vclaim.handlers;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class PersertaRouterFunctions {
	@Bean
	RouterFunction<ServerResponse> pesertaRoute(PesertaHandlers pesertaHandlers) {
		return RouterFunctions
				.route(RequestPredicates.GET("/api/peserta/nokartu").and(
						RequestPredicates.accept(MediaType.APPLICATION_JSON)), pesertaHandlers::getPesertaByNoKartu)
				.andRoute(RequestPredicates.GET("/api/peserta/nik")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), pesertaHandlers::getPesertaByNik)
				.andRoute(RequestPredicates.GET("/api/rujukan").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getRujukanFromNomorRujukan)
				.andRoute(RequestPredicates.GET("/api/rujukanPCare")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getRujukanFromNomorRujukanP)
				.andRoute(RequestPredicates.GET("/api/rujukan/peserta")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getRujukanFromNoJkn)
				.andRoute(RequestPredicates.GET("/api/rujukan/list/peserta")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getRujukanFromNomorRujukanList)
				.andRoute(RequestPredicates.GET("/api/rujukanPCare/peserta")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getRujukanFromNoJknP)
				.andRoute(RequestPredicates.GET("/api/rujukanPCare/list/peserta")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getRujukanFromNomorRujukanListP)
				.andRoute(RequestPredicates.GET("/api/suplesi").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::suplesisep)
				.andRoute(RequestPredicates.GET("/api/history").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getHistory)
				.andRoute(RequestPredicates.GET("/api/history").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getHistory)
				.andRoute(RequestPredicates.GET("/api/historySukon").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),
						pesertaHandlers::getHistorySukon)
				.andRoute(RequestPredicates.GET("/api/HistoriPelayananPeserta")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),	pesertaHandlers::getHistoriPelayananPeserta)
				.andRoute(RequestPredicates.GET("/api/HistoriSukon")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),	pesertaHandlers::getHistoriSukon)
				.andRoute(RequestPredicates.GET("/api/HistoriSukonWeb")
						.and(RequestPredicates.accept(MediaType.APPLICATION_JSON)),	pesertaHandlers::getHistoriSukonWeb);
	}
}
