package com.generik.dev.vclaim.handlers;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
//import org.springframework.util.Base64Utils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.generik.dev.vclaim.entities.HistoriPelayanan;
import com.generik.dev.vclaim.entities.HistoriSukon;
import com.generik.dev.vclaim.entities.PesertaJKN;
import com.generik.dev.vclaim.entities.ReferralPx;
import com.generik.dev.vclaim.entities.ReferralPxList;
import com.generik.dev.vclaim.models.EncryptedResponse;
import com.generik.dev.vclaim.models.Metadata;

import com.generik.dev.vclaim.models.ResponseBody;
import com.generik.dev.vclaim.models.pxjkn.PasienJKN;
import com.generik.dev.vclaim.models.pxjkn.PesertaModel;
import com.generik.dev.vclaim.models.reference.ListMapHistori;
import com.generik.dev.vclaim.models.reference.ListMapHistoriSukon;
import com.generik.dev.vclaim.models.reference.MapHistori;
import com.generik.dev.vclaim.models.reference.MapHistoriSukon;
import com.generik.dev.vclaim.models.rujukan.Rujuk;
import com.generik.dev.vclaim.models.rujukan.RujukanList;
import com.generik.dev.vclaim.models.rujukfrom.AsalRujukan;
import com.generik.dev.vclaim.models.rujukfrom.AsalRujukanList;
import com.generik.dev.vclaim.models.sep.ListJasra;
import com.generik.dev.vclaim.repositories.HistoriPelayananRepository;
import com.generik.dev.vclaim.repositories.HistoriSukonRepository;
import com.generik.dev.vclaim.repositories.PesertaJKNRepository;
import com.generik.dev.vclaim.repositories.ReferralRepository;
import com.generik.dev.vclaim.repositories.ReferralListRepository;
import com.generik.dev.vclaim.utils.AesKeySpec;
import com.generik.dev.vclaim.utils.Enc;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class PesertaHandlers {
	// prod
	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/vclaim-rest";
	static final String CONSUMERID = "12029";
	static final String CONSUMERSECRETKEY = "7eU769CF82";
	static final String USERKEY = "463992342d5c3c504f8389f29a618fc2";

	// dev
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev";
//	static final String CONSUMERID = "5733";
//	static final String CONSUMERSECRETKEY = "2vSA8CEB35";
//	static final String USERKEY = "388e9a836fa9a706cdbab3df5d4993c5";

//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev";
//	static final String CONSUMERID = "14657";
//	static final String CONSUMERSECRETKEY = "3gS7D5C080";
//	static final String USERKEY = "39c211155e1be6e6b3fea502b15289cf";

	final WebClient client = WebClient.builder().baseUrl(BASEURL).build();

	@Autowired
	PesertaJKNRepository pesertaJKNRepo;
	@Autowired
	ReferralRepository referralRepo;
	@Autowired
	ReferralListRepository referralRepoList;
	@Autowired
	HistoriPelayananRepository historiPelayananRepository;
	@Autowired
	HistoriSukonRepository historiSukonRepository;

	public static String generateHmacSHA256Signature(String data, String key) {
		byte[] hmacData = null;

		try {
			SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(secretKey);
			hmacData = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
			return Base64.encodeBase64String(hmacData);
		} catch (Exception e) {
			return e.getMessage();
		}
	}

	private String getUnixTime() {
		final Long unixTime = Calendar.getInstance(TimeZone.getTimeZone("GMT+7")).getTimeInMillis() / 1000L;
		return Long.toString(unixTime);
	}

	public Mono<ServerResponse> getPesertaByNoKartu(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/Peserta/nokartu/".concat(request.queryParam("noKartu").orElse("")).concat("/tglSEP/")
						.concat(request.queryParam("tglSep").orElse(LocalDate.now().toString())))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = objectMapper
								.readTree(Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()))
								.findPath("peserta").toString();
						PasienJKN pclient = objectMapper.readValue(json, PasienJKN.class);
						return pesertaJKNRepo.findByNoKartu(pclient.getNoKartu()).hasElement().flatMap(found -> {
							if (Boolean.FALSE.equals(found)) {
								PesertaJKN pjkn = new PesertaJKN();
								pjkn.setHakKelas(pclient.getHakKelas().getKode());
								pjkn.setKetHakKelas(pclient.getHakKelas().getKeterangan());
								pjkn.setKetJnsPeserta(pclient.getJenisPeserta().getKeterangan());
								pjkn.setKetStatus(pclient.getStatusPeserta().getKeterangan());
								pjkn.setKodeJnsPeserta(pclient.getJenisPeserta().getKode());
								pjkn.setKodeStatus(pclient.getStatusPeserta().getKode());
								pjkn.setNik(pclient.getNik());
								pjkn.setNama(pclient.getNama());
								pjkn.setNoKartu(pclient.getNoKartu());
								pjkn.setNoMr(pclient.getMr().getNoMR());
								pjkn.setNoTelepon(pclient.getMr().getNoTelepon());
								pjkn.setPisa(pclient.getPisa());
								pjkn.setSex(pclient.getSex());
								pjkn.setTglLahir(LocalDate.parse(pclient.getTglLahir()));
								pesertaJKNRepo.save(pjkn).subscribe();
							}
							PesertaModel<PasienJKN> respo = new PesertaModel<>(pclient);
							ResponseBody<Metadata, PesertaModel<PasienJKN>> r = new ResponseBody<>(er.getMetaData(),
									respo);
							return Mono.just(r);
						});

					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty(); // ServerResponse.noContent().build();
					}
				}), ResponseBody.class);
	}

	public Mono<ServerResponse> getPesertaByNik(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/Peserta/nik/".concat(request.queryParam("nik").orElse("")).concat("/tglSEP/")
						.concat(request.queryParam("tglSep").orElse(LocalDate.now().toString())))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = objectMapper
								.readTree(Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()))
								.findPath("peserta").toString();
						PasienJKN pc = objectMapper.readValue(json, PasienJKN.class);
						return pesertaJKNRepo.findByNik(pc.getNik()).hasElement().flatMap(found -> {
							if (Boolean.FALSE.equals(found)) {
								PesertaJKN pjkn = new PesertaJKN();
								pjkn.setHakKelas(pc.getHakKelas().getKode());
								pjkn.setKetHakKelas(pc.getHakKelas().getKeterangan());
								pjkn.setKetJnsPeserta(pc.getJenisPeserta().getKeterangan());
								pjkn.setKetStatus(pc.getStatusPeserta().getKeterangan());
								pjkn.setKodeJnsPeserta(pc.getJenisPeserta().getKode());
								pjkn.setKodeStatus(pc.getStatusPeserta().getKode());
								pjkn.setNik(pc.getNik());
								pjkn.setNama(pc.getNama());
								pjkn.setNoKartu(pc.getNoKartu());
								pjkn.setNoMr(pc.getMr().getNoMR());
								pjkn.setNoTelepon(pc.getMr().getNoTelepon());
								pjkn.setPisa(pc.getPisa());
								pjkn.setSex(pc.getSex());
								pjkn.setTglLahir(LocalDate.parse(pc.getTglLahir()));
								pesertaJKNRepo.save(pjkn).subscribe();
							}
							PesertaModel<PasienJKN> respo = new PesertaModel<>(pc);
							ResponseBody<Metadata, PesertaModel<PasienJKN>> r = new ResponseBody<>(er.getMetaData(),
									respo);
							return Mono.just(r);
						});

					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), ResponseBody.class);
	}

	public Mono<ServerResponse> getRujukanFromNomorRujukan(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/Rujukan/RS/".concat(request.queryParam("noru").orElse(""))).header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_JSON).retrieve().bodyToMono(EncryptedResponse.class).flatMap(er -> {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						return Mono.just(objectMapper.readValue(json, AsalRujukan.class)).flatMap(ref -> referralRepo
								.findByNoKunj(ref.getRujukan().getNoKunjungan()).hasElement().flatMap(found -> {
									if (Boolean.FALSE.equals(found)) {
										ReferralPx rujPx = new ReferralPx();
										rujPx.setDiag(ref.getRujukan().getDiagnosa().getKode());
										rujPx.setKodePelay(ref.getRujukan().getPelayanan().getKode());
										rujPx.setNamaPelay(ref.getRujukan().getPelayanan().getNama());
										rujPx.setNamaPx(ref.getRujukan().getPeserta().getNama());
										rujPx.setNik(ref.getRujukan().getPeserta().getNik());
										rujPx.setNoKartu(ref.getRujukan().getPeserta().getNoKartu());
										rujPx.setNoKunj(ref.getRujukan().getNoKunjungan());
										rujPx.setPisa(ref.getRujukan().getPeserta().getPisa());
										rujPx.setPoliRuj(ref.getRujukan().getPoliRujukan().getKode());
										rujPx.setProvKode(ref.getRujukan().getProvPerujuk().getKode());
										rujPx.setProvNama(ref.getRujukan().getProvPerujuk().getNama());
										rujPx.setSex(ref.getRujukan().getPeserta().getSex());
										rujPx.setTglKunj(LocalDate.parse(ref.getRujukan().getTglKunjungan()));
										rujPx.setStKeter(
												ref.getRujukan().getPeserta().getStatusPeserta().getKeterangan());
										rujPx.setStKode(ref.getRujukan().getPeserta().getStatusPeserta().getKode());
										rujPx.setPlafonKlas(ref.getRujukan().getPeserta().getHakKelas().getKode());
										rujPx.setTglLahir(LocalDate.parse(ref.getRujukan().getPeserta().getTglLahir()));
										rujPx.setNoTelp(ref.getRujukan().getPeserta().getMr().getNoTelepon());
										rujPx.setAsalFaskes(ref.getAsalFaskes());
										referralRepo.save(rujPx).subscribe();
									}
									ResponseBody<Metadata, AsalRujukan> r = new ResponseBody<>(er.getMetaData(), ref);
									return Mono.just(r);
								}));
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), ResponseBody.class);

	}

	public Mono<ServerResponse> getRujukanFromNomorRujukanP(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.GET)
				.uri("/Rujukan/".concat(request.queryParam("noru").orElse("")))
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_JSON)
				.retrieve().bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
				//		referralRepo.deleteAll().subscribe();
						return Mono.just(objectMapper.readValue(json, AsalRujukan.class))
								.flatMap(ref -> referralRepo
								.findByNoKunj(ref.getRujukan().getNoKunjungan()).hasElement().flatMap(found -> {
									if (Boolean.FALSE.equals(found)) {
										ReferralPx rujPx = new ReferralPx();
										rujPx.setDiag(ref.getRujukan().getDiagnosa().getKode());
										rujPx.setDiagNama(ref.getRujukan().getDiagnosa().getNama());
										rujPx.setProvKode(ref.getRujukan().getPeserta().getProvUmum().getKdProvider());
										rujPx.setProvNama(ref.getRujukan().getPeserta().getProvUmum().getNmProvider());
										rujPx.setKodePelay(ref.getRujukan().getPelayanan().getKode());
										rujPx.setNamaPelay(ref.getRujukan().getPelayanan().getNama());
										rujPx.setNamaPx(ref.getRujukan().getPeserta().getNama());
									    rujPx.setNik(ref.getRujukan().getPeserta().getNik());
										rujPx.setNoKartu(ref.getRujukan().getPeserta().getNoKartu());
										rujPx.setNoKunj(ref.getRujukan().getNoKunjungan());
										rujPx.setPisa(ref.getRujukan().getPeserta().getPisa());
										rujPx.setPoliRuj(ref.getRujukan().getPoliRujukan().getKode());
									//	rujPx.setProvKode(ref.getRujukan().getProvPerujuk().getKode());
									//	rujPx.setProvNama(ref.getRujukan().getProvPerujuk().getNama());
										rujPx.setSex(ref.getRujukan().getPeserta().getSex());
										rujPx.setTglKunj(LocalDate.parse(ref.getRujukan().getTglKunjungan()));
										rujPx.setStKeter(
												ref.getRujukan().getPeserta().getStatusPeserta().getKeterangan());
										rujPx.setStKode(ref.getRujukan().getPeserta().getStatusPeserta().getKode());
										rujPx.setPlafonKlas(ref.getRujukan().getPeserta().getHakKelas().getKode());
										rujPx.setTglLahir(LocalDate.parse(ref.getRujukan().getPeserta().getTglLahir()));
										rujPx.setNoTelp(ref.getRujukan().getPeserta().getMr().getNoTelepon());
										rujPx.setAsalFaskes(ref.getAsalFaskes());
										referralRepo.save(rujPx).subscribe();
									}
									ResponseBody<Metadata, AsalRujukan> r = new ResponseBody<>(er.getMetaData(), ref);
									return Mono.just(r);
								}));
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), ResponseBody.class);

	}

	public Mono<ServerResponse> getRujukanFromNoJkn(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/Rujukan/RS/Peserta/".concat(request.queryParam("nojkn").orElse("")))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
//						ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(),json);
//						return Mono.just(r);

						return Mono.just(objectMapper.readValue(json, AsalRujukan.class)).flatMap(ref -> {
							ResponseBody<Metadata, AsalRujukan> r = new ResponseBody<>(er.getMetaData(), ref);
							return Mono.just(r);
						});
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), ResponseBody.class);

	}

	public Mono<ServerResponse> getRujukanFromNomorRujukanList(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/Rujukan/RS/List/Peserta/".concat(request.queryParam("nojkn").orElse("")))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
//						ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(),json);
//						return Mono.just(r);

						return Mono.just(objectMapper.readValue(json, AsalRujukanList.class)).flatMap(ref -> {
							ResponseBody<Metadata, AsalRujukanList> r = new ResponseBody<>(er.getMetaData(), ref);
							return Mono.just(r);
						});
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), ResponseBody.class);

	}

	/*
	 * public Mono<ServerResponse> getRujukanFromNoJknP(ServerRequest request) {
	 * final String timestamp = getUnixTime(); final String salt =
	 * CONSUMERID.concat("&").concat(timestamp); final String signature =
	 * generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
	 * 
	 * return ServerResponse.ok() .contentType(MediaType.APPLICATION_JSON)
	 * .body(client.method(HttpMethod.GET)
	 * .uri("/Rujukan/Peserta/".concat(request.queryParam("nojkn").orElse("")))
	 * .header("X-cons-id", CONSUMERID) .header("X-timestamp", timestamp)
	 * .header("X-signature", signature) .header("user_key", USERKEY)
	 * .contentType(MediaType.APPLICATION_JSON) .retrieve()
	 * .bodyToMono(EncryptedResponse.class) .flatMap(er -> { ObjectMapper
	 * objectMapper = new ObjectMapper(); objectMapper.registerModule(new
	 * JavaTimeModule()); final String concatKey =
	 * CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp); try { final
	 * AesKeySpec aesKey = Enc.generateKey(concatKey); String json =
	 * Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()); return
	 * Mono.just(objectMapper.readValue(json, AsalRujukan.class)) .flatMap(ref ->
	 * //{
	 * referralRepoList.findBynoKartu(ref.getRujukan().getNoKunjungan()).hasElement(
	 * ) .flatMap(found -> { if (Boolean.FALSE.equals(found)) { ReferralPx rujPx =
	 * new ReferralPx(); rujPx.setDiag(ref.getRujukan().getDiagnosa().getKode());
	 * rujPx.setKodePelay(ref.getRujukan().getPelayanan().getKode());
	 * rujPx.setNamaPelay(ref.getRujukan().getPelayanan().getNama());
	 * rujPx.setNamaPx(ref.getRujukan().getPeserta().getNama());
	 * rujPx.setNik(ref.getRujukan().getPeserta().getNik());
	 * rujPx.setNoKartu(ref.getRujukan().getPeserta().getNoKartu());
	 * rujPx.setNoKunj(ref.getRujukan().getNoKunjungan());
	 * rujPx.setPisa(ref.getRujukan().getPeserta().getPisa());
	 * rujPx.setPoliRuj(ref.getRujukan().getPoliRujukan().getKode());
	 * rujPx.setProvKode(ref.getRujukan().getProvPerujuk().getKode());
	 * rujPx.setProvNama(ref.getRujukan().getProvPerujuk().getNama());
	 * rujPx.setSex(ref.getRujukan().getPeserta().getSex());
	 * rujPx.setTglKunj(LocalDate.parse(ref.getRujukan().getTglKunjungan()));
	 * rujPx.setStKeter(
	 * ref.getRujukan().getPeserta().getStatusPeserta().getKeterangan());
	 * rujPx.setStKode(ref.getRujukan().getPeserta().getStatusPeserta().getKode());
	 * rujPx.setPlafonKlas(ref.getRujukan().getPeserta().getHakKelas().getKode());
	 * rujPx.setTglLahir(LocalDate.parse(ref.getRujukan().getPeserta().getTglLahir()
	 * )); rujPx.setNoTelp(ref.getRujukan().getPeserta().getMr().getNoTelepon());
	 * rujPx.setAsalFaskes(ref.getAsalFaskes());
	 * referralRepoList.save(rujPx).subscribe(); } ResponseBody<Metadata,
	 * AsalRujukan> r = new ResponseBody<>(er.getMetaData(),ref); return
	 * Mono.just(r); }); } catch (Exception e) {
	 * log.info(er.getMetaData().getMessage()); return Mono.empty(); } }),
	 * ResponseBody.class);
	 * 
	 * }
	 */

	public Mono<ServerResponse> getRujukanFromNoJknP(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/Rujukan/Peserta/".concat(request.queryParam("nojkn").orElse(""))).header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_JSON).retrieve().bodyToMono(EncryptedResponse.class).flatMap(er -> {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						return Mono.just(objectMapper.readValue(json, AsalRujukan.class))
								.flatMap(ref -> referralRepo.findBynoKartu(ref.getRujukan().getPeserta().getNoKartu())
										.hasElement().flatMap(found -> {
											if (Boolean.FALSE.equals(found)) {
												ReferralPx rujPx = new ReferralPx();
												rujPx.setDiag(ref.getRujukan().getDiagnosa().getKode());
												rujPx.setKodePelay(ref.getRujukan().getPelayanan().getKode());
												rujPx.setNamaPelay(ref.getRujukan().getPelayanan().getNama());
												rujPx.setNamaPx(ref.getRujukan().getPeserta().getNama());
												rujPx.setNik(ref.getRujukan().getPeserta().getNik());
												rujPx.setNoKartu(ref.getRujukan().getPeserta().getNoKartu());
												rujPx.setNoKunj(ref.getRujukan().getNoKunjungan());
												rujPx.setPisa(ref.getRujukan().getPeserta().getPisa());
												rujPx.setPoliRuj(ref.getRujukan().getPoliRujukan().getKode());
												rujPx.setProvKode(ref.getRujukan().getProvPerujuk().getKode());
												rujPx.setProvNama(ref.getRujukan().getProvPerujuk().getNama());
												rujPx.setSex(ref.getRujukan().getPeserta().getSex());
												rujPx.setTglKunj(LocalDate.parse(ref.getRujukan().getTglKunjungan()));
												rujPx.setStKeter(ref.getRujukan().getPeserta().getStatusPeserta()
														.getKeterangan());
												rujPx.setStKode(
														ref.getRujukan().getPeserta().getStatusPeserta().getKode());
												rujPx.setPlafonKlas(
														ref.getRujukan().getPeserta().getHakKelas().getKode());
												rujPx.setTglLahir(
														LocalDate.parse(ref.getRujukan().getPeserta().getTglLahir()));
												rujPx.setNoTelp(ref.getRujukan().getPeserta().getMr().getNoTelepon());
												rujPx.setAsalFaskes(ref.getAsalFaskes());
												referralRepo.save(rujPx).subscribe();
											}
											ResponseBody<Metadata, AsalRujukan> r = new ResponseBody<>(er.getMetaData(),
													ref);
											return Mono.just(r);
										}));
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), ResponseBody.class);

	}

	public Mono<ServerResponse> getRujukanFromNomorRujukanListP(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		final String uri = request.queryParam("ref").orElse("");
		Metadata metaData = new Metadata();

		return client.get().uri(uri)
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.accept(MediaType.APPLICATION_JSON)
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						ObjectMapper objectMapper = new ObjectMapper();
						objectMapper.registerModule(new JavaTimeModule());
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
//						String json = er.getResponse();
						metaData.setCode(er.getMetaData().getCode());
						metaData.setMessage(er.getMetaData().getMessage());
						RujukanList rujukanList = objectMapper.readValue(json, RujukanList.class);
					//	referralRepoList.deleteAll().subscribe();
						for (Rujuk rujuk : rujukanList.getRujukan()) {
							ReferralPxList r = new ReferralPxList();
							// p.setAsalFaskes(mapRef.getAsalFaskes());
							r.setNoKunj(rujuk.getNoKunjungan());
							r.setTglKunj(rujuk.getTglKunjungan());
							r.setDiag(rujuk.getDiagnosa().getKode());
							r.setDiagNama(rujuk.getDiagnosa().getNama());
							r.setProvKode(rujuk.getPeserta().getProvUmum().getKdProvider());
							r.setProvNama(rujuk.getPeserta().getProvUmum().getNmProvider());
							r.setKodePelay(rujuk.getPelayanan().getKode());
							r.setNamaPelay(rujuk.getPelayanan().getNama());
							r.setNoKartu(rujuk.getPeserta().getNoKartu());
							r.setNik(rujuk.getPeserta().getNik());
							r.setNamaPx(rujuk.getPeserta().getNama());
							r.setSex(rujuk.getPeserta().getSex());
							r.setPoliRuj(rujuk.getPoliRujukan().getNama());
							r.setStKode(rujuk.getPeserta().getStatusPeserta().getKode());
							r.setStKeter(rujuk.getPeserta().getStatusPeserta().getKeterangan());
							r.setPlafonKlas(rujuk.getPeserta().getHakKelas().getKode());
							r.setTglLahir(rujuk.getPeserta().getTglLahir());
							referralRepoList.save(r).subscribe();
						}
						return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData, rujukanList)), ResponseBody.class);
//						return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
//								.body(Mono.just(new ResponseBody<>(metaData, json)), ResponseBody.class);

					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}

				});

	}

	/*
	 * public Mono<ServerResponse> getRujukanFromNomorRujukanListP(ServerRequest
	 * request) { final String timestamp = getUnixTime(); final String salt =
	 * CONSUMERID.concat("&").concat(timestamp); final String signature =
	 * generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
	 * 
	 * return ServerResponse.ok() .contentType(MediaType.APPLICATION_JSON)
	 * .body(client.method(HttpMethod.GET)
	 * .uri("/Rujukan/List/Peserta/".concat(request.queryParam("nojkn").orElse("")))
	 * .header("X-cons-id", CONSUMERID) .header("X-timestamp", timestamp)
	 * .header("X-signature", signature) .header("user_key", USERKEY)
	 * .contentType(MediaType.APPLICATION_JSON) .retrieve()
	 * .bodyToMono(EncryptedResponse.class) .flatMap(er -> { ObjectMapper
	 * objectMapper = new ObjectMapper(); objectMapper.registerModule(new
	 * JavaTimeModule()); final String concatKey =
	 * CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp); try { final
	 * AesKeySpec aesKey = Enc.generateKey(concatKey); String json =
	 * Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()); //
	 * ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(),json);
	 * // return Mono.just(r);
	 * 
	 * return Mono.just(objectMapper.readValue(json, AsalRujukanList.class))
	 * .flatMap(ref -> { ResponseBody<Metadata, AsalRujukanList> r = new
	 * ResponseBody<>(er.getMetaData(),ref); return Mono.just(r); }); } catch
	 * (Exception e) { log.info(er.getMetaData().getMessage()); return Mono.empty();
	 * } }), ResponseBody.class);
	 * 
	 * }
	 */
	public Mono<ServerResponse> suplesisep(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		// {Base URL}/{Service Name}/sep/JasaRaharja/Suplesi/{Parameter
		// 1}/tglPelayanan/{Parameter 2}
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/sep/JasaRaharja/Suplesi/".concat(request.queryParam("noka").orElse("")).concat("/tglPelayanan/")
						.concat(request.queryParam("tglsep").orElse(LocalDate.now().toString())))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_FORM_URLENCODED).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						ResponseBody<Metadata, ListJasra> r = new ResponseBody<>(er.getMetaData(),
								objectMapper.readValue(json, ListJasra.class));
//										return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(Mono.just(r),
//												r.getClass());
						return Mono.just(r);
					} catch (Exception e) {
						e.printStackTrace();
						return Mono.empty(); // ServerResponse.noContent().build();
					}
				}), ResponseBody.class);
	}
	
	private record HistoryKunj(
            String diagnosa,
            String jnsPelayanan,
            String kelasRawat,
            String namaPeserta,
            String noKartu,
            String noSep,
            String noRujukan,
            String poli,
            String ppkPelayanan,
            String tglPlgSep,
            String tglSep			
			) {}
	
	public Mono<ServerResponse> getHistory(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final var noKartu = request.queryParam("nokar").orElse("");
		final var tgAw = request.queryParam("tgb").orElse("");
		final var tgAk = request.queryParam("tge").orElse("");

///monitoring/HistoriPelayanan/NoKartu/{Parameter 1}/tglMulai/{Parameter 2}/tglAkhir/{Parameter 3}		
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.GET)
				.uri("/monitoring/HistoriPelayanan/NoKartu/".concat(noKartu)
						.concat("/tglMulai/").concat(tgAw)
						.concat("/tglAkhir/").concat(tgAk))
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_JSON)		
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					try {
						ObjectMapper objMap = new ObjectMapper();
						objMap.registerModule(new JavaTimeModule());
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						List<HistoryKunj> lstHistory = new ArrayList<>();
						var jsNode = objMap
								.readTree(Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()))
								.findPath("histori");
						if (jsNode.isArray()) {
							jsNode.forEach(jNode->{
								lstHistory.add(new HistoryKunj(
										jsNode.findValue("diagnosa").asText(), 
										jsNode.findValue("jnsPelayanan").asText(), 
										jsNode.findValue("kelasRawat").asText(), 
										jsNode.findValue("namaPeserta").asText(), 
										jsNode.findValue("noKartu").asText(), 
										jsNode.findValue("noSep").asText(), 
										jsNode.findValue("noRujukan").asText(), 
										jsNode.findValue("poli").asText(), 
										jsNode.findValue("ppkPelayanan").asText(), 
										jsNode.findValue("tglPlgSep").asText(), 
										jsNode.findValue("tglSep").asText() 
										));
							});
						}
						ResponseBody<Metadata, List<HistoryKunj>> r = new ResponseBody<>(er.getMetaData(), lstHistory);
						return Mono.just(r);
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "Response Error");
						return Mono.just(r);					
					}
				}), ResponseBody.class);
	}
	
	public Mono<ServerResponse> getHistoriPelayananPeserta(ServerRequest request) {		 
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		final String uri = request.queryParam("ref").orElse("");
		Metadata metaData = new Metadata();
		
		return client.get().uri(uri)
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.accept(MediaType.APPLICATION_JSON)
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						ObjectMapper objectMapper = new ObjectMapper();						
						objectMapper.registerModule(new JavaTimeModule());
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						metaData.setCode(er.getMetaData().getCode());
						metaData.setMessage(er.getMetaData().getMessage());
						ListMapHistori listMapHistori = objectMapper.readValue(json, ListMapHistori.class);
						historiPelayananRepository.deleteAll();
						for(MapHistori mapHistori : listMapHistori.getHistori()) {							
							HistoriPelayanan p = new HistoriPelayanan();
							p.setDiagnosa(mapHistori.getDiagnosa());
							p.setJnspelayanan(mapHistori.getJnsPelayanan());
							p.setKelasrawat(mapHistori.getKelasRawat());
							p.setNamapeserta(mapHistori.getNamaPeserta());
							p.setNokartu(mapHistori.getNoKartu());
							p.setNosep(mapHistori.getNoSep());
							p.setNorujukan(mapHistori.getNoRujukan());
							p.setPoli(mapHistori.getPoli());
							p.setPpkpelayanan(mapHistori.getPpkPelayanan());
							p.setTglplgsep(mapHistori.getTglPlgSep());
							p.setTglsep(mapHistori.getTglSep());
							p.setFlag(mapHistori.getFlag());
							p.setAsuransi(mapHistori.getAsuransi());
							p.setPolitujsep(mapHistori.getPoliTujSep());
							historiPelayananRepository.save(p).subscribe();
						}						
						return ServerResponse.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData,listMapHistori)),ResponseBody.class);						
						
					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}
					
				});
		
	}
	
	public Mono<ServerResponse> getHistorySukonLog(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final var bulan = request.queryParam("bulan").orElse("");
		final var tahun = request.queryParam("tahun").orElse("");
		final var noka = request.queryParam("noka").orElse("");
		final var filter = request.queryParam("filter").orElse("");
		
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.GET)
				.uri("/RencanaKontrol/ListRencanaKontrol/Bulan/".concat(bulan)
						.concat("/Tahun/").concat(tahun)
						.concat("/Nokartu/").concat(noka)
				        .concat("/filter/").concat(filter))
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_JSON)		
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					try {
						ObjectMapper objMap = new ObjectMapper();
						objMap.registerModule(new JavaTimeModule());
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						List<HistorySukon> lstHistory = new ArrayList<>();
						var jsNode = objMap
								.readTree(Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()))
								.findPath("list");
						if (jsNode.isArray()) {
							jsNode.forEach(jNode->{
								lstHistory.add(new HistorySukon(
										jsNode.findValue("noSuratKontrol").asText(), 
										jsNode.findValue("jnsPelayanan").asText(), 
										jsNode.findValue("jnsKontrol").asText(), 
										jsNode.findValue("namaJnsKontrol").asText(), 
										jsNode.findValue("tglRencanaKontrol").asText(), 
										jsNode.findValue("tglTerbitKontrol").asText()//, 
										));
							});
						} 
						ResponseBody<Metadata, List<HistorySukon>> r = new ResponseBody<>(er.getMetaData(), lstHistory);
						return Mono.just(r);
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "Response Error");
						return Mono.just(r);					
					}
				}), ResponseBody.class);
	}
	
	private record HistorySukon(
            String noSuratKontrol,
            String jnsPelayanan,
            String jnsKontrol,
            String namaJnsKontrol,
            String tglRencanaKontrol,
            String tglTerbitKontrol//,
  //          String noSepAsalKontrol,
  //          String noRujukan,
  //          String poli,
  //          String ppkPelayanan,
  //          String tglPlgSep,
  //          String tglSep			
			) {}
	
	
	public Mono<ServerResponse> getHistorySukon(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final var tgAw = request.queryParam("tgAw").orElse("");
		final var tgAk = request.queryParam("tgAk").orElse("");
		final var filter = request.queryParam("filter").orElse("");
		
		var msg = """
			    { "metaData": { "code": "%s", "message": "%s" }, "response": %s	}				
				""";
///monitoring/HistoriPelayanan/NoKartu/{Parameter 1}/tglMulai/{Parameter 2}/tglAkhir/{Parameter 3}		
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.GET)
				.uri("/RencanaKontrol/ListRencanaKontrol/tglAwal/".concat(tgAw)
						.concat("/tglAkhir/").concat(tgAk)
				        .concat("/filter/").concat(filter))
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_JSON)		
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					try {
						ObjectMapper objMap = new ObjectMapper();
						objMap.registerModule(new JavaTimeModule());
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
					//	List<HistorySukon> lstHistory = new ArrayList<>();
					//	var jsNode = objMap
					//			.readTree(Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()))
					//			.findPath("list");
						final var jsNode = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						final var msgRespo = msg.formatted(String.valueOf(er.getMetaData().getCode()),
								er.getMetaData().getMessage(),jsNode);
						return Mono.just(msgRespo);
						/*				if (jsNode.isArray()) {
							jsNode.forEach(jNode->{
								lstHistory.add(new HistorySukon(
										jsNode.findValue("noSuratKontrol").asText(), 
										jsNode.findValue("jnsPelayanan").asText(), 
										jsNode.findValue("jnsKontrol").asText(), 
										jsNode.findValue("namaJnsKontrol").asText(), 
										jsNode.findValue("tglRencanaKontrol").asText(), 
										jsNode.findValue("tglTerbitKontrol").asText()//, 
							//			jsNode.findValue("noRujukan").asText(), 
							//			jsNode.findValue("poli").asText(), 
							//			jsNode.findValue("ppkPelayanan").asText(), 
							//			jsNode.findValue("tglPlgSep").asText(), 
							//			jsNode.findValue("tglSep").asText() 
										));
							});
						} */
					//	ResponseBody<Metadata, List<HistorySukon>> r = new ResponseBody<>(er.getMetaData(), lstHistory);
				//		return Mono.just(r);
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						final var msgRespo = msg.formatted(String.valueOf(er.getMetaData().getCode()),
								er.getMetaData().getMessage(),"...");
						return Mono.just(msgRespo);		
					//	ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "Response Error");
					//	return Mono.just(r);					
					}
				}),  String.class); 	
			//	}), ResponseBody.class);
	}
	
	public Mono<ServerResponse> getHistoriSukon(ServerRequest request) {		 
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		final String uri = request.queryParam("ref").orElse("");
		Metadata metaData = new Metadata();
		
		return client.get().uri(uri)
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.accept(MediaType.APPLICATION_JSON)
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						ObjectMapper objectMapper = new ObjectMapper();						
						objectMapper.registerModule(new JavaTimeModule());
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						metaData.setCode(er.getMetaData().getCode());
						metaData.setMessage(er.getMetaData().getMessage());
						ListMapHistoriSukon listMapHistorisukon = objectMapper.readValue(json, ListMapHistoriSukon.class);
						historiSukonRepository.deleteAll();
						for(MapHistoriSukon mapHistori : listMapHistorisukon.getList()) {							
							HistoriSukon p = new HistoriSukon();
							p.setNoSuratKontrol(mapHistori.getNoSuratKontrol());
							p.setJnsPelayanan(mapHistori.getJnsPelayanan());
							p.setJnsKontrol(mapHistori.getJnsKontrol());
							p.setNamaJnsKontrol(mapHistori.getNamaJnsKontrol());
							p.setTglRencanaKontrol(mapHistori.getTglRencanaKontrol());
							p.setTglTerbitKontrol(mapHistori.getTglTerbitKontrol());
							p.setNoSepAsalKontrol(mapHistori.getNoSepAsalKontrol());
							p.setPoliAsal(mapHistori.getPoliAsal());
							p.setPoliTujuan(mapHistori.getPoliTujuan());
							p.setNamaPoliTujuan(mapHistori.getNamaPoliTujuan());
							p.setTglSEP(mapHistori.getTglSEP());
							p.setKodeDokter(mapHistori.getKodeDokter());
							p.setNamaDokter(mapHistori.getNamaDokter());
							p.setNoKartu(mapHistori.getNoKartu());
							p.setNama(mapHistori.getNama());
							p.setTerbitSEP(mapHistori.getTerbitSEP());
							historiSukonRepository.save(p).subscribe();
						}						
						return ServerResponse.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData,listMapHistorisukon)),ResponseBody.class);						
						
					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}
					
				});
		
	}
	
	public Mono<ServerResponse> getHistoriSukonWeb(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final var bln = request.queryParam("bln").orElse("");
		final var thn = request.queryParam("thn").orElse("");
		final var noka = request.queryParam("noka").orElse("");
		final var filter = request.queryParam("filter").orElse("");
		
		var msg = """
			    { "metaData": { "code": "%s", "message": "%s" }, "response": %s	}				
				""";
///monitoring/HistoriPelayanan/NoKartu/{Parameter 1}/tglMulai/{Parameter 2}/tglAkhir/{Parameter 3}	
///RencanaKontrol/ListRencanaKontrol/Bulan/{parameter 1}/Tahun/{parameter 2}/Nokartu/{parameter 3}/filter/{parameter 4}		
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.GET)
			//	.uri("/RencanaKontrol/ListRencanaKontrol/tglAwal/".concat(tgAw)
			//			.concat("/tglAkhir/").concat(tgAk)
			//	        .concat("/filter/").concat(filter))
				.uri("/RencanaKontrol/ListRencanaKontrol/Bulan/".concat(bln)
						.concat("/Tahun/").concat(thn)
						.concat("/Nokartu/").concat(noka)
				        .concat("/filter/").concat(filter))
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_JSON)		
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					try {
						ObjectMapper objMap = new ObjectMapper();
						objMap.registerModule(new JavaTimeModule());
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						final var jsNode = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						final var msgRespo = msg.formatted(String.valueOf(er.getMetaData().getCode()),
								er.getMetaData().getMessage(),jsNode);
						return Mono.just(msgRespo);
					
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						final var msgRespo = msg.formatted(String.valueOf(er.getMetaData().getCode()),
								er.getMetaData().getMessage(),"...");
						return Mono.just(msgRespo);					
					}
				}),  String.class); 	

	}


}
