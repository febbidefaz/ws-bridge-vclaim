package com.generik.dev.vclaim.handlers;

//import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

//import com.fasterxml.jackson.core.type.TypeReference;
//import com.generik.dev.vclaim.entities.Propinsi;
import com.generik.dev.vclaim.models.Metadata;
import com.generik.dev.vclaim.models.ResponseBody;
import com.generik.dev.vclaim.models.reference.ListCaraKeluar;
import com.generik.dev.vclaim.models.reference.ListDiagPRB;
import com.generik.dev.vclaim.models.reference.ListDiagnosa;
import com.generik.dev.vclaim.models.reference.ListDokter;
import com.generik.dev.vclaim.models.reference.ListFaskes;
import com.generik.dev.vclaim.models.reference.ListKabu;
import com.generik.dev.vclaim.models.reference.ListKecam;
import com.generik.dev.vclaim.models.reference.ListKlasRawat;
import com.generik.dev.vclaim.models.reference.ListObatPRB;
import com.generik.dev.vclaim.models.reference.ListPascaPulang;
import com.generik.dev.vclaim.models.reference.ListPoli;
import com.generik.dev.vclaim.models.reference.ListProv;
//import com.generik.dev.vclaim.models.reference.ListProv.VCProv;
import com.generik.dev.vclaim.models.reference.ListRuangRawat;
import com.generik.dev.vclaim.models.reference.ListSpesialistik;
import com.generik.dev.vclaim.models.reference.ListTindak;
import com.generik.dev.vclaim.models.reference.VcService;
import com.generik.dev.vclaim.repositories.PropinsiRepository;

import reactor.core.publisher.Mono;

@Component
public class ReferenceHandlers {
	@Autowired
	PropinsiRepository propRepo;

	
	public Mono<ServerResponse> getPropinsi(ServerRequest request) {
		VcService<ListProv> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListProv>> rvc = vcService.getRef("/propinsi");		
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}
	
	
	public Mono<ServerResponse> getKabupaten(ServerRequest request) {
		VcService<ListKabu> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListKabu>> rvc = vcService
				.getRef("/kabupaten/propinsi/".concat(request.queryParam("prop").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getKecamatan(ServerRequest request) {

		VcService<ListKecam> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListKecam>> rvc = vcService
				.getRef("/Kecamatan/kabupaten/".concat(request.queryParam("kab").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getDiagnosa(ServerRequest request) {
		VcService<ListDiagnosa> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListDiagnosa>> rvc = vcService
				.getRef("/diagnosa".concat("/").concat(request.queryParam("icd").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getPoli(ServerRequest request) {

		VcService<ListPoli> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListPoli>> rvc = vcService
				.getRef("/poli".concat("/").concat(request.queryParam("poli").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getFaskes(ServerRequest request) {
		VcService<ListFaskes> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListFaskes>> rvc = vcService
				.getRef("/faskes".concat("/").concat(request.queryParam("kode").orElse("")).concat("/")
						.concat(request.queryParam("jenis").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getTindak(ServerRequest request) {

		VcService<ListTindak> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListTindak>> rvc = vcService
				.getRef("/procedure/".concat(request.queryParam("tindak").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getDiagPrb(ServerRequest request) {

		VcService<ListDiagPRB> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListDiagPRB>> rvc = vcService.getRef("/diagnosaprb");
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getObatPrb(ServerRequest request) {

		VcService<ListObatPRB> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListObatPRB>> rvc = vcService
				.getRef("/obatprb/".concat(request.queryParam("kode").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getKelasRawat(ServerRequest request) {

		VcService<ListKlasRawat> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListKlasRawat>> rvc = vcService.getRef("/kelasrawat");
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getDokter(ServerRequest request) {

		VcService<ListDokter> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListDokter>> rvc = vcService
				.getRef("/dokter/".concat(request.queryParam("kode").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getCaraKeluar(ServerRequest request) {

		VcService<ListCaraKeluar> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListCaraKeluar>> rvc = vcService.getRef("/carakeluar");
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getSpesialistik(ServerRequest request) {

		VcService<ListSpesialistik> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListSpesialistik>> rvc = vcService.getRef("/spesialistik");
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getRuangRawat(ServerRequest request) {
		VcService<ListRuangRawat> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListRuangRawat>> rvc = vcService.getRef("/ruangrawat");
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getDpjp(ServerRequest request) {
		VcService<ListDokter> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListDokter>> rvc = vcService
				.getRef("/dokter/pelayanan/".concat(request.queryParam("jnsPel").orElse("")).concat("/tglPelayanan/")
						.concat(request.queryParam("tglPel").orElse("")).concat("/Spesialis/")
						.concat(request.queryParam("spePel").orElse("")));
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

	public Mono<ServerResponse> getPascaPulang(ServerRequest request) {

		VcService<ListPascaPulang> vcService = new VcService<>();
		Mono<ResponseBody<Metadata, ListPascaPulang>> rvc = vcService.getRef("/pascapulang");
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(rvc, VcService.class);
	}

}
