package com.generik.dev.vclaim.handlers;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
//import org.springframework.util.Base64Utils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.generik.dev.vclaim.entities.RespPxCtrl;
import com.generik.dev.vclaim.entities.LogDelCtrl;
import com.generik.dev.vclaim.entities.RencanaKontrol;
import com.generik.dev.vclaim.models.EncryptedResponse;
import com.generik.dev.vclaim.models.ListKontrolModel;
import com.generik.dev.vclaim.models.Metadata;
import com.generik.dev.vclaim.models.RequestBody;
import com.generik.dev.vclaim.models.ResponseBody;
import com.generik.dev.vclaim.models.RencanaKontrol.RenKontrolModel;
import com.generik.dev.vclaim.models.rekon.PayLoadDeleteRekon;
import com.generik.dev.vclaim.models.rekon.PayLoadUpdateRekon;
import com.generik.dev.vclaim.models.rekon.PxCtrl;
import com.generik.dev.vclaim.models.rekon.RequestReKon;
import com.generik.dev.vclaim.models.rekon.RequestReKonSpri;
import com.generik.dev.vclaim.models.rekon.ResponseReKon;
import com.generik.dev.vclaim.models.rekon.ResponseSpri;
import com.generik.dev.vclaim.models.rekon.ResultFindCtrl;
import com.generik.dev.vclaim.repositories.EditRekonRepository;
import com.generik.dev.vclaim.repositories.LogDelCtrlRepository;
import com.generik.dev.vclaim.repositories.PxRequestCtrlRepository;
import com.generik.dev.vclaim.repositories.PxResponseCtrlRepository;
import com.generik.dev.vclaim.repositories.RequestSpriRepository;
import com.generik.dev.vclaim.repositories.RencanaKontrolRepository;
import com.generik.dev.vclaim.utils.AesKeySpec;
import com.generik.dev.vclaim.utils.Enc;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class ReKonHandlers {
	//prod
	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/vclaim-rest/RencanaKontrol";
	static final String CONSUMERID = "12029";
	static final String CONSUMERSECRETKEY = "7eU769CF82";
	static final String USERKEY = "463992342d5c3c504f8389f29a618fc2";
	
	//dev	
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev/RencanaKontrol";
//	static final String CONSUMERID = "5733";
//	static final String CONSUMERSECRETKEY = "2vSA8CEB35";
//	static final String USERKEY = "388e9a836fa9a706cdbab3df5d4993c5";

//	static final String CONSUMERID = "14657";
//	static final String CONSUMERSECRETKEY = "3gS7D5C080";
//	static final String USERKEY = "39c211155e1be6e6b3fea502b15289cf";

	final WebClient client = WebClient.builder().baseUrl(BASEURL).build();
	private ResponseBody<Metadata, ResponseReKon> resp_vc = new ResponseBody<>();

	@Autowired
	PxRequestCtrlRepository pxRequestCtrlRepository;
	@Autowired
	PxResponseCtrlRepository pxResponseCtrlRepository;
	@Autowired
	EditRekonRepository editRekonRepository;
	@Autowired
	RequestSpriRepository requestSpriRepository;
	@Autowired
	RencanaKontrolRepository rencanaKontrolRepository;
	@Autowired
	LogDelCtrlRepository logDelCtrlRepository;

	public static String generateHmacSHA256Signature(String data, String key) {
		byte[] hmacData = null;

		try {
			SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(secretKey);
			hmacData = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
			return Base64.encodeBase64String(hmacData);

		} catch (Exception e) { // catch (UnsupportedEncodingException e) {
			return e.getMessage();
		}
	}

	private String getUnixTime() {
		final Long unixTime = Calendar.getInstance(TimeZone.getTimeZone("GMT+7")).getTimeInMillis() / 1000L;
		return Long.toString(unixTime);
	}

	public Mono<ServerResponse> getCtrlLetter(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));

// insert first from client side
		Mono<String> payLoad = pxRequestCtrlRepository.findById(pxid).flatMap(req -> {
			PxCtrl px_ctrl = new PxCtrl(
					req.getNoSEP(), 
					req.getKodeDokter(), 
					req.getPoliKontrol(),
					req.getTglRencanaKontrol().toString(), 
					req.getUser()
			);
			
			RequestBody<PxCtrl> requestSep = new RequestBody<>(px_ctrl);
			ObjectMapper reqMapper = new ObjectMapper();
			reqMapper.registerModule(new JavaTimeModule());
			try {
				log.info(reqMapper.writeValueAsString(requestSep));
				return Mono.just(reqMapper.writeValueAsString(requestSep));
			} catch (JsonProcessingException e) {
				log.info(e.getMessage());
				return Mono.just("OBJECT MAPPER ERROR");
			}
		});

// get response and save to backend
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.POST).uri("/insert").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
							ObjectMapper objMap = new ObjectMapper();
							objMap.registerModule(new JavaTimeModule());
							try {
								final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
								final AesKeySpec aesKey = Enc.generateKey(concatKey);
								final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
								log.info(json);
								return Mono.just(objMap.readValue(json, ResponseReKon.class))
										.flatMap(rekon -> pxResponseCtrlRepository
												.findByNoSuratKontrol(rekon.getNoSuratKontrol()).hasElement()
												.flatMap(found -> {
													if (Boolean.FALSE.equals(found)) {
														return pxResponseCtrlRepository
																.save(new RespPxCtrl(rekon.getNoSuratKontrol(),
																		LocalDate.parse(rekon.getTglRencanaKontrol()),
																		rekon.getNamaDokter(), rekon.getNoKartu(),
																		rekon.getNama(), rekon.getKelamin(),
																		LocalDate.parse(rekon.getTglLahir()),
																		rekon.getNamaDiagnosa(), pxid))
																.flatMap(rentity -> {
																	ResponseBody<Metadata, RespPxCtrl> r = new ResponseBody<>(
																			er.getMetaData(), rentity);
																	return Mono.just(r);
																});
													} else {
														return pxResponseCtrlRepository
																.findByNoSuratKontrol(rekon.getNoSuratKontrol())
																.flatMap(ctrl -> {
																	ctrl.setAppoId(pxid);
																	ctrl.setKelamin(rekon.getKelamin());
																	ctrl.setNama(rekon.getNama());
																	ctrl.setNamaDiagnosa(rekon.getNamaDiagnosa());
																	ctrl.setNamaDokter(rekon.getNamaDokter());
																	ctrl.setNoKartu(rekon.getNoKartu());
																	ctrl.setNoSuratKontrol(rekon.getNoSuratKontrol());
																	ctrl.setTglLahir(
																			LocalDate.parse(rekon.getTglLahir()));
																	ctrl.setTglRencanaKontrol(LocalDate
																			.parse(rekon.getTglRencanaKontrol()));
																	return pxResponseCtrlRepository.save(ctrl)
																			.flatMap(rentity -> {
																				ResponseBody<Metadata, RespPxCtrl> r = new ResponseBody<>(
																						er.getMetaData(), rentity);
																				return Mono.just(r);
																			});
																});
													}
												}));
							} catch (Exception e) {
								log.info(e.getMessage());
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(),
										"Insert Failed...");
								return Mono.just(r);
							}
						}), ResponseBody.class);

	}

	public Mono<ServerResponse> insertSpri(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));

		Mono<String> payLoad = requestSpriRepository.findById(pxid).flatMap(req -> {
			RequestReKonSpri spri = new RequestReKonSpri();
			spri.setKodeDokter(req.getKodeDokter());
			spri.setNoKartu(req.getNoKartu());
			spri.setPoliKontrol(req.getPoliKontrol());
			spri.setTglRencanaKontrol(req.getTglRencanaKontrol().toString());
			spri.setUser(req.getUser());
			RequestBody<RequestReKonSpri> requestTo = new RequestBody<>(spri);
			ObjectMapper reqMapper = new ObjectMapper();
			reqMapper.registerModule(new JavaTimeModule());
			try {
				log.info(reqMapper.writeValueAsString(requestTo));
				return Mono.just(reqMapper.writeValueAsString(requestTo));
			} catch (JsonProcessingException e) {
				e.printStackTrace();
				return Mono.just("OBJECT MAPPER ERROR");
			}
		});

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.POST).uri("/InsertSPRI").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
							final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
							ObjectMapper objMap = new ObjectMapper();
							objMap.registerModule(new JavaTimeModule());
							try {
								final AesKeySpec aesKey = Enc.generateKey(concatKey);
								final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
								return Mono.just(objMap.readValue(json, ResponseSpri.class))
										.flatMap(spri -> pxResponseCtrlRepository.findByNoSuratKontrol(spri.getNoSPRI())
												.hasElement().flatMap(found -> {
													if (Boolean.FALSE.equals(found)) {
														return pxResponseCtrlRepository
																.save(new RespPxCtrl(spri.getNoSPRI(),
																		LocalDate.parse(spri.getTglRencanaKontrol()),
																		spri.getNamaDokter(), spri.getNoKartu(),
																		spri.getNama(), spri.getKelamin(),
																		LocalDate.parse(spri.getTglLahir()),
																		spri.getNamaDiagnosa(), pxid))
																.flatMap(spinap -> {
																	ResponseBody<Metadata, RespPxCtrl> r = new ResponseBody<>(
																			er.getMetaData(), spinap);
																	return Mono.just(r);
																});
													} else {
														return pxResponseCtrlRepository
																.findByNoSuratKontrol(spri.getNoSPRI())
																.flatMap(ctrl -> {
																	ctrl.setAppoId(pxid);
																	ctrl.setKelamin(spri.getKelamin());
																	ctrl.setNama(spri.getNama());
																	ctrl.setNamaDiagnosa(spri.getNamaDiagnosa());
																	ctrl.setNamaDokter(spri.getNamaDokter());
																	ctrl.setNoKartu(spri.getNoKartu());
																	ctrl.setNoSuratKontrol(spri.getNoSPRI());
																	ctrl.setTglLahir(
																			LocalDate.parse(spri.getTglLahir()));
																	ctrl.setTglRencanaKontrol(LocalDate
																			.parse(spri.getTglRencanaKontrol()));
																	return pxResponseCtrlRepository.save(ctrl)
																			.flatMap(rentity -> {
																				ResponseBody<Metadata, RespPxCtrl> r = new ResponseBody<>(
																						er.getMetaData(), rentity);
																				return Mono.just(r);
																			});
																});
													}
												}));
							} catch (Exception e) {
								log.info(e.getMessage());
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(),
										"Insert SPRI Failed...");
								return Mono.just(r);
							}

						}), ResponseBody.class);

	}

	public Mono<ServerResponse> updateCtrlLetter(ServerRequest request) {

		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));

		Mono<String> payLoad = editRekonRepository.findById(pxid).flatMap(req -> {
			PayLoadUpdateRekon plur = new PayLoadUpdateRekon();
			plur.setKodeDokter(req.getKodeDokter());
			plur.setNoSEP(req.getNoSEP());
			plur.setNoSuratKontrol(req.getNoSuratKontrol());
			plur.setPoliKontrol(req.getPoliKontrol());
			plur.setTglRencanaKontrol(req.getTglRencanaKontrol().toString());
			plur.setUser(req.getUser());
			RequestBody<PayLoadUpdateRekon> requestSep = new RequestBody<>(plur);
			ObjectMapper reqMapper = new ObjectMapper();
			try {
				log.info(reqMapper.writeValueAsString(requestSep));
				return Mono.just(reqMapper.writeValueAsString(requestSep));
			} catch (JsonProcessingException e) {
				log.info(e.getMessage());
				return Mono.empty();
			}
		});

// {BASE URL}/{Service Name}/RencanaKontrol/noSuratKontrol/{parameter}

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.PUT).uri("/Update").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
							ObjectMapper objMap = new ObjectMapper();
							resp_vc.setMetaData(er.getMetaData());
							try {
								final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
								final AesKeySpec aesKey = Enc.generateKey(concatKey);
								final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
								resp_vc.setResponse(objMap.readValue(json, ResponseReKon.class));
							} catch (Exception e) {
								ResponseReKon rpc = new ResponseReKon();
								rpc.setNoSuratKontrol(er.getMetaData().getMessage());
								resp_vc.setResponse(rpc);
							}
							return Mono.just(resp_vc);
						}), ResponseBody.class);

	}

	public Mono<ServerResponse> searchCtrlLetter(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

// {BASE URL}/{Service Name}/RencanaKontrol/noSuratKontrol/{parameter}

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/noSuratKontrol/".concat(request.queryParam("nokon").orElse(""))).header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_FORM_URLENCODED).retrieve().bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					ObjectMapper objMap = new ObjectMapper();
					resp_vc.setMetaData(er.getMetaData());
					try {
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						ResponseBody<Metadata, ResultFindCtrl> r = new ResponseBody<>(er.getMetaData(),
								objMap.readValue(json, ResultFindCtrl.class));
						return Mono.just(r);
					} catch (Exception e) {
						log.info(e.getMessage());
						ResponseBody<Metadata, ResultFindCtrl> r = new ResponseBody<>(er.getMetaData(),
								new ResultFindCtrl());
						return Mono.just(r);
					}
				}), ResponseBody.class);

	}
	
	private Mono<LogDelCtrl> saveAuditLog(
	        String aksi,
	        String noru,
	        LocalDateTime waktu,
	        String status,
	        String keterangan,
	        String payload,
	        String responseData,
	        String user) {

		LogDelCtrl logDb = new LogDelCtrl();
	    logDb.setAksi(aksi);
	    logDb.setNoSuratKontrol(noru);
	    logDb.setWaktu(waktu);
	    logDb.setStatus(status);
	    logDb.setKeterangan(keterangan);
	    logDb.setPayload(payload);
	    logDb.setResponseData(responseData);
	    logDb.setCreatedAt(LocalDateTime.now());
	    logDb.setUserName(user);

	    return logDelCtrlRepository.save(logDb);
	}
	
	public Mono<ServerResponse> deleteCtrlLetter(ServerRequest request) {

	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID.concat("&").concat(timestamp);
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
	    final long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));
	    final String user = "ByAdmin";

	    final LocalDateTime now = LocalDateTime.now();
	    final String dateTime = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

	    log.info("=== DELETE SURAT KONTROL BPJS BY PXID ===");
	    log.info("Waktu   : {}", dateTime);
	    log.info("User    : {}", user);
	    log.info("PxId    : {}", pxid);

	    PayLoadDeleteRekon t_suratkontrol = new PayLoadDeleteRekon();

	    Mono<String> payLoadMono = pxResponseCtrlRepository.findByAppoId(pxid)
	            .switchIfEmpty(Mono.error(new RuntimeException("Data surat kontrol tidak ditemukan untuk pxid: " + pxid)))
	            .flatMap(req -> {
	                t_suratkontrol.setNoSuratKontrol(req.getNoSuratKontrol());
	                t_suratkontrol.setUser(user);

	                RequestReKon<PayLoadDeleteRekon> r = new RequestReKon<>(t_suratkontrol);
	                RequestBody<RequestReKon<PayLoadDeleteRekon>> requestbody = new RequestBody<>(r);
	                ObjectMapper reqMapper = new ObjectMapper();

	                try {
	                    String payload = reqMapper.writeValueAsString(requestbody);
	                    log.info("NoSurat : {}", t_suratkontrol.getNoSuratKontrol());
	                    log.info("Payload : {}", payload);
	                    return Mono.just(payload);
	                } catch (JsonProcessingException e) {
	                    log.error("ERROR [{}] user={} pxid={} -> {}", dateTime, user, pxid, e.getMessage(), e);

	                    return saveAuditLog(
	                            "DELETE_SURAT_KONTROL",
	                            t_suratkontrol.getNoSuratKontrol(),
	                            now,
	                            "FAILED",
	                            "Gagal membuat payload JSON. pxid=" + pxid,
	                            null,
	                            null,
	                            user
	                    ).then(Mono.error(e));
	                }
	            });

	    return payLoadMono.flatMap(payload ->
	            client.method(HttpMethod.DELETE)
	                    .uri("/Delete")
	                    .header("X-cons-id", CONSUMERID)
	                    .header("X-timestamp", timestamp)
	                    .header("X-signature", signature)
	                    .header("user_key", USERKEY)
	                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	                    .bodyValue(payload)
	                    .retrieve()
	                    .bodyToMono(EncryptedResponse.class)

	                    .flatMap(er -> {
	                        String responseText = String.valueOf(er.getMetaData());

	                        log.info("SUCCESS [{}] user={} pxid={} noru={} -> {}",
	                                dateTime,
	                                user,
	                                pxid,
	                                t_suratkontrol.getNoSuratKontrol(),
	                                responseText);

	                        return saveAuditLog(
	                                "DELETE_SURAT_KONTROL",
	                                t_suratkontrol.getNoSuratKontrol(),
	                                now,
	                                "SUCCESS",
	                                "Delete berhasil. pxid=" + pxid,
	                                payload,
	                                responseText,
	                                user
	                        ).thenReturn(new ResponseBody<Metadata, String>(
	                                er.getMetaData(),
	                                t_suratkontrol.getNoSuratKontrol()
	                        ));
	                    })

	                    .onErrorResume(err -> {
	                        log.error("FAILED [{}] user={} pxid={} noru={} -> {}",
	                                dateTime,
	                                user,
	                                pxid,
	                                t_suratkontrol.getNoSuratKontrol(),
	                                err.getMessage(),
	                                err);

	                        return saveAuditLog(
	                                "DELETE_SURAT_KONTROL",
	                                t_suratkontrol.getNoSuratKontrol(),
	                                now,
	                                "FAILED",
	                                err.getMessage() + " | pxid=" + pxid,
	                                payload,
	                                null,
	                                user
	                        ).then(Mono.error(err));
	                    })

	                    .flatMap(response ->
	                            ServerResponse.ok()
	                                    .contentType(MediaType.APPLICATION_JSON)
	                                    .bodyValue(response)
	                    )
	    );
	}
	
	public Mono<ServerResponse> deleteCtrlLetterUser(ServerRequest request) {

	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID.concat("&").concat(timestamp);
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
	    final long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));
	    final String user = request.queryParam("user").orElse("ByAdmin");

	    final LocalDateTime now = LocalDateTime.now();
	    final String dateTime = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

	    log.info("=== DELETE SURAT KONTROL BPJS BY PXID ===");
	    log.info("Waktu   : {}", dateTime);
	    log.info("User    : {}", user);
	    log.info("PxId    : {}", pxid);

	    PayLoadDeleteRekon t_suratkontrol = new PayLoadDeleteRekon();

	    Mono<String> payLoadMono = pxResponseCtrlRepository.findByAppoId(pxid)
	            .switchIfEmpty(Mono.error(new RuntimeException("Data surat kontrol tidak ditemukan untuk pxid: " + pxid)))
	            .flatMap(req -> {
	                t_suratkontrol.setNoSuratKontrol(req.getNoSuratKontrol());
	                t_suratkontrol.setUser(user);

	                RequestReKon<PayLoadDeleteRekon> r = new RequestReKon<>(t_suratkontrol);
	                RequestBody<RequestReKon<PayLoadDeleteRekon>> requestbody = new RequestBody<>(r);
	                ObjectMapper reqMapper = new ObjectMapper();

	                try {
	                    String payload = reqMapper.writeValueAsString(requestbody);
	                    log.info("NoSurat : {}", t_suratkontrol.getNoSuratKontrol());
	                    log.info("Payload : {}", payload);
	                    return Mono.just(payload);
	                } catch (JsonProcessingException e) {
	                    log.error("ERROR [{}] user={} pxid={} -> {}", dateTime, user, pxid, e.getMessage(), e);

	                    return saveAuditLog(
	                            "DELETE_SURAT_KONTROL",
	                            t_suratkontrol.getNoSuratKontrol(),
	                            now,
	                            "FAILED",
	                            "Gagal membuat payload JSON. pxid=" + pxid,
	                            null,
	                            null,
	                            user
	                    ).then(Mono.error(e));
	                }
	            });

	    return payLoadMono.flatMap(payload ->
	            client.method(HttpMethod.DELETE)
	                    .uri("/Delete")
	                    .header("X-cons-id", CONSUMERID)
	                    .header("X-timestamp", timestamp)
	                    .header("X-signature", signature)
	                    .header("user_key", USERKEY)
	                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	                    .bodyValue(payload)
	                    .retrieve()
	                    .bodyToMono(EncryptedResponse.class)

	                    .flatMap(er -> {
	                        String responseText = String.valueOf(er.getMetaData());

	                        log.info("SUCCESS [{}] user={} pxid={} noru={} -> {}",
	                                dateTime,
	                                user,
	                                pxid,
	                                t_suratkontrol.getNoSuratKontrol(),
	                                responseText);

	                        return saveAuditLog(
	                                "DELETE_SURAT_KONTROL",
	                                t_suratkontrol.getNoSuratKontrol(),
	                                now,
	                                "SUCCESS",
	                                "Delete berhasil. pxid=" + pxid,
	                                payload,
	                                responseText,
	                                user
	                        ).thenReturn(new ResponseBody<Metadata, String>(
	                                er.getMetaData(),
	                                t_suratkontrol.getNoSuratKontrol()
	                        ));
	                    })

	                    .onErrorResume(err -> {
	                        log.error("FAILED [{}] user={} pxid={} noru={} -> {}",
	                                dateTime,
	                                user,
	                                pxid,
	                                t_suratkontrol.getNoSuratKontrol(),
	                                err.getMessage(),
	                                err);

	                        return saveAuditLog(
	                                "DELETE_SURAT_KONTROL",
	                                t_suratkontrol.getNoSuratKontrol(),
	                                now,
	                                "FAILED",
	                                err.getMessage() + " | pxid=" + pxid,
	                                payload,
	                                null,
	                                user
	                        ).then(Mono.error(err));
	                    })

	                    .flatMap(response ->
	                            ServerResponse.ok()
	                                    .contentType(MediaType.APPLICATION_JSON)
	                                    .bodyValue(response)
	                    )
	    );
	}

	public Mono<ServerResponse> deleteCtrlLetterOld(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));

		PayLoadDeleteRekon t_suratkontrol = new PayLoadDeleteRekon();
		Mono<String> payLoad = pxResponseCtrlRepository.findByAppoId(pxid).flatMap(req -> {
//			PayLoadDeleteRekon t_suratkontrol = new PayLoadDeleteRekon();
			t_suratkontrol.setNoSuratKontrol(req.getNoSuratKontrol());
			t_suratkontrol.setUser("ByAdmin");
			RequestReKon<PayLoadDeleteRekon> r = new RequestReKon<>(t_suratkontrol);
			RequestBody<RequestReKon<PayLoadDeleteRekon>> requestbody = new RequestBody<>(r);
			ObjectMapper reqMapper = new ObjectMapper();
			try {
				log.info(reqMapper.writeValueAsString(requestbody));

				return Mono.just(reqMapper.writeValueAsString(requestbody));
			} catch (JsonProcessingException e) {
				log.info(e.getMessage());
				return Mono.just("OBJECT MAPPER ERROR");
			}
		});

//		return ServerResponse.ok().body(payLoad,String.class);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.DELETE).uri("/Delete").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
							ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(),
									t_suratkontrol.getNoSuratKontrol());
							return Mono.just(r);
						}).doOnError(Throwable::getMessage), ResponseBody.class);

	}	
	
	public Mono<ServerResponse> deleteCtrlLetterNoruUser(ServerRequest request) {

	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID.concat("&").concat(timestamp);
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
	    final String noru = request.queryParam("noru").orElse("");
	    final String user = request.queryParam("user").orElse("ByAdmin");

	    final LocalDateTime now = LocalDateTime.now();
	    final String dateTime = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

	    log.info("=== DELETE SURAT KONTROL BPJS ===");
	    log.info("Waktu   : {}", dateTime);
	    log.info("User    : {}", user);
	    log.info("NoSurat : {}", noru);

	    PayLoadDeleteRekon t_suratkontrol = new PayLoadDeleteRekon();

	    Mono<String> payLoadMono = Noru(noru).flatMap(req -> {
	        t_suratkontrol.setNoSuratKontrol(noru);
	        t_suratkontrol.setUser(user);

	        RequestReKon<PayLoadDeleteRekon> r = new RequestReKon<>(t_suratkontrol);
	        RequestBody<RequestReKon<PayLoadDeleteRekon>> requestbody = new RequestBody<>(r);

	        ObjectMapper reqMapper = new ObjectMapper();

	        try {
	            String jsonPayload = reqMapper.writeValueAsString(requestbody);
	            log.info("Payload : {}", jsonPayload);
	            return Mono.just(jsonPayload);
	        } catch (JsonProcessingException e) {
	            log.error("ERROR [{}] user={} noru={} -> {}", dateTime, user, noru, e.getMessage(), e);

	            return saveAuditLog(
	                    "DELETE_SURAT_KONTROL",
	                    noru,
	                    now,
	                    "FAILED",
	                    "Gagal membuat payload JSON",
	                    null,
	                    null,
	                    user
	            ).then(Mono.error(e));
	        }
	    });

	    return payLoadMono.flatMap(payload ->
	        client.method(HttpMethod.DELETE)
	                .uri("/Delete")
	                .header("X-cons-id", CONSUMERID)
	                .header("X-timestamp", timestamp)
	                .header("X-signature", signature)
	                .header("user_key", USERKEY)
	                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	                .bodyValue(payload)
	                .retrieve()
	                .bodyToMono(EncryptedResponse.class)

	                .flatMap(er -> {
	                    String responseText = String.valueOf(er.getMetaData());

	                    log.info("SUCCESS [{}] user={} noru={} -> {}",
	                            dateTime, user, noru, responseText);

	                    return saveAuditLog(
	                            "DELETE_SURAT_KONTROL",
	                            noru,
	                            now,
	                            "SUCCESS",
	                            "Delete berhasil",
	                            payload,
	                            responseText,
	                            user
	                    ).thenReturn(
	                            new ResponseBody<Metadata, String>(
	                                    er.getMetaData(),
	                                    t_suratkontrol.getNoSuratKontrol()
	                            )
	                    );
	                })

	                .onErrorResume(err -> {
	                    log.error("FAILED [{}] user={} noru={} -> {}",
	                            dateTime, user, noru, err.getMessage(), err);

	                    return saveAuditLog(
	                            "DELETE_SURAT_KONTROL",
	                            noru,
	                            now,
	                            "FAILED",
	                            err.getMessage(),
	                            payload,
	                            null,
	                            user
	                    ).then(Mono.error(err));
	                })

	                .flatMap(response ->
	                        ServerResponse.ok()
	                                .contentType(MediaType.APPLICATION_JSON)
	                                .bodyValue(response)
	                )
	    );
	}
	
	public Mono<ServerResponse> deleteCtrlLetterNoru(ServerRequest request) {

	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID.concat("&").concat(timestamp);
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
	    final String noru = request.queryParam("noru").orElse("");
	    final String user = "ByAdmin";

	    final LocalDateTime now = LocalDateTime.now();
	    final String dateTime = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

	    log.info("=== DELETE SURAT KONTROL BPJS ===");
	    log.info("Waktu   : {}", dateTime);
	    log.info("User    : {}", user);
	    log.info("NoSurat : {}", noru);

	    PayLoadDeleteRekon t_suratkontrol = new PayLoadDeleteRekon();

	    Mono<String> payLoadMono = Noru(noru).flatMap(req -> {
	        t_suratkontrol.setNoSuratKontrol(noru);
	        t_suratkontrol.setUser(user);

	        RequestReKon<PayLoadDeleteRekon> r = new RequestReKon<>(t_suratkontrol);
	        RequestBody<RequestReKon<PayLoadDeleteRekon>> requestbody = new RequestBody<>(r);

	        ObjectMapper mapper = new ObjectMapper();

	        try {
	            String payload = mapper.writeValueAsString(requestbody);
	            log.info("Payload : {}", payload);
	            return Mono.just(payload);
	        } catch (JsonProcessingException e) {
	            log.error("ERROR [{}] user={} noru={} -> {}", dateTime, user, noru, e.getMessage(), e);

	            return saveAuditLog(
	                    "DELETE_SURAT_KONTROL",
	                    noru,
	                    now,
	                    "FAILED",
	                    e.getMessage(),
	                    null,
	                    null,
	                    user
	            ).then(Mono.error(e));
	        }
	    });

	    return payLoadMono.flatMap(payload ->
	        client.method(HttpMethod.DELETE)
	                .uri("/Delete")
	                .header("X-cons-id", CONSUMERID)
	                .header("X-timestamp", timestamp)
	                .header("X-signature", signature)
	                .header("user_key", USERKEY)
	                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	                .bodyValue(payload)
	                .retrieve()
	                .bodyToMono(EncryptedResponse.class)

	                .flatMap(er -> {
	                    String responseText = String.valueOf(er.getMetaData());

	                    log.info("SUCCESS [{}] user={} noru={} -> {}", dateTime, user, noru, responseText);

	                    return saveAuditLog(
	                            "DELETE_SURAT_KONTROL",
	                            noru,
	                            now,
	                            "SUCCESS",
	                            "Delete berhasil",
	                            payload,
	                            responseText,
	                            user
	                    ).thenReturn(new ResponseBody<Metadata, String>(
	                            er.getMetaData(),
	                            t_suratkontrol.getNoSuratKontrol()
	                    ));
	                })

	                .onErrorResume(err -> {
	                    log.error("FAILED [{}] user={} noru={} -> {}", dateTime, user, noru, err.getMessage(), err);

	                    return saveAuditLog(
	                            "DELETE_SURAT_KONTROL",
	                            noru,
	                            now,
	                            "FAILED",
	                            err.getMessage(),
	                            payload,
	                            null,
	                            user
	                    ).then(Mono.error(err));
	                })

	                .flatMap(response ->
	                        ServerResponse.ok()
	                                .contentType(MediaType.APPLICATION_JSON)
	                                .bodyValue(response)
	                )
	    );
	}
	
	public Mono<ServerResponse> deleteCtrlLetterNoruOld(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final var noru = request.queryParam("noru").orElse("");
		
		PayLoadDeleteRekon t_suratkontrol = new PayLoadDeleteRekon();
		Mono<String> payLoad = Noru(noru).flatMap(req -> { 
			t_suratkontrol.setNoSuratKontrol(noru);
			t_suratkontrol.setUser("ByAdmin");
			RequestReKon<PayLoadDeleteRekon> r = new RequestReKon<>(t_suratkontrol);
			RequestBody<RequestReKon<PayLoadDeleteRekon>> requestbody = new RequestBody<>(r);
			ObjectMapper reqMapper = new ObjectMapper();
			try {
				log.info(reqMapper.writeValueAsString(requestbody));

				return Mono.just(reqMapper.writeValueAsString(requestbody));
			} catch (JsonProcessingException e) {
				log.info(e.getMessage());
				return Mono.just("OBJECT MAPPER ERROR");
			}
		});

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.DELETE).uri("/Delete").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
							ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(),
									t_suratkontrol.getNoSuratKontrol());
							return Mono.just(r);
						}).doOnError(Throwable::getMessage), ResponseBody.class);

	}

	private Mono<String> Noru(String noka) {
		// TODO Auto-generated method stub
		return Mono.just(noka);
	}

	public Mono<ServerResponse> listCtrlLetter(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
//{BASE URL}/{Service Name}/RencanaKontrol/ListRencanaKontrol/tglAwal/{parameter 1}/tglAkhir/{parameter 2}/filter/{parameter 3}
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/ListRencanaKontrol/tglAwal/"
						.concat(request.queryParam("tglaw").orElse(LocalDate.now().toString())).concat("/tglAkhir/")
						.concat(request.queryParam("tglak").orElse(LocalDate.now().toString())).concat("/filter/")
						.concat(request.queryParam("filter").orElse("0")))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_FORM_URLENCODED).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), json);
						return Mono.just(r);
					} catch (Exception e) {
						ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(),
								"List Surat Kontrol Kosong...");
						return Mono.just(r);
					}
				}), ResponseBody.class);

	}
	
	
	public Mono<ServerResponse> searchCtrlLetterSave(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.GET)
				.uri("/noSuratKontrol/".concat(request.queryParam("noSukon").orElse("")))
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_JSON)
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());
					final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
					try {
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						return Mono.just(objectMapper.readValue(json, RenKontrolModel.class))
							.flatMap(ref -> 
							rencanaKontrolRepository.findByNoSukon(ref.getNoSuratKontrol()).hasElement() 
									.flatMap(found -> {
										if (Boolean.FALSE.equals(found)) {
											RencanaKontrol rekon = new RencanaKontrol();
											rekon.setNoSukon(ref.getNoSuratKontrol());
											rekon.setTglSukon(ref.getTglRencanaKontrol());
											rencanaKontrolRepository.save(rekon).subscribe();
										}
										ResponseBody<Metadata, RenKontrolModel> r = new ResponseBody<>(er.getMetaData(),ref);
										return Mono.just(r);
									}));
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
						
					}
				}), ResponseBody.class);
	}
	
	public Mono<ServerResponse> postCtrlLetterWeb(ServerRequest request) {
	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID + "&" + timestamp;
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

	    return request.bodyToMono(PxCtrl.class)
	        .flatMap(pxCtrl -> {
	            RequestBody<PxCtrl> requestSep = new RequestBody<>(pxCtrl);
	            ObjectMapper mapper = new ObjectMapper();
	            mapper.registerModule(new JavaTimeModule());

	            String payload;
	            try {
	                payload = mapper.writeValueAsString(requestSep);
	                log.info(payload);
	            } catch (JsonProcessingException e) {
	                return errorResponse(400, "Gagal memproses request: " + e.getMessage());
	            }

	            return client.method(HttpMethod.POST)
	                .uri("/insert")
	                .header("X-cons-id", CONSUMERID)
	                .header("X-timestamp", timestamp)
	                .header("X-signature", signature)
	                .header("user_key", USERKEY)
	                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	                .bodyValue(payload)
	                .retrieve()
	                .bodyToMono(EncryptedResponse.class)
	                .flatMap(er -> {
	                    try {
	                        final String concatKey = CONSUMERID + CONSUMERSECRETKEY + timestamp;
	                        AesKeySpec aesKey = Enc.generateKey(concatKey);
	                        String decrypted = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
	                        log.info(decrypted);

	                        ObjectMapper objMap = new ObjectMapper();
	                        objMap.registerModule(new JavaTimeModule());

	                        ResponseReKon rekon = objMap.readValue(decrypted, ResponseReKon.class);

	                        RespPxCtrl entity = new RespPxCtrl(
	                            rekon.getNoSuratKontrol(),
	                            LocalDate.parse(rekon.getTglRencanaKontrol()),
	                            rekon.getNamaDokter(),
	                            rekon.getNoKartu(),
	                            rekon.getNama(),
	                            rekon.getKelamin(),
	                            LocalDate.parse(rekon.getTglLahir()),
	                            rekon.getNamaDiagnosa(),
	                            null//Long.parseLong(pxCtrl.getNoSuratKontrol()) // Ganti sesuai kebutuhan
	                        );

	                        return pxResponseCtrlRepository.save(entity)
	                            .flatMap(saved ->
	                                ServerResponse.ok()
	                                    .contentType(MediaType.APPLICATION_JSON)
	                                    .bodyValue(new ResponseBody<>(er.getMetaData(), saved))
	                            );

	                    } catch (Exception e) {
	                        log.error("Decryption or mapping failed", e);
	                        return errorResponse(500, "Insert Failed...");
	                    }
	                });
	        });
	}

	
	/*private Mono<ServerResponse> errorResponse(int code, String message) {
	    Metadata meta = new Metadata();
	    meta.setCode(code);
	    meta.setMessage(message);
	    return ServerResponse.status(code)
	            .contentType(MediaType.APPLICATION_JSON)
	            .bodyValue(new ResponseBody<>(meta, null));
	}*/
	
	private Mono<ServerResponse> errorResponse(int code, String message) {
	    Metadata meta = new Metadata();
	    meta.setCode(code);
	    meta.setMessage(message);

	    // Map 500 -> 200, kode lain tetap apa adanya
	    int httpStatus = (code == 500) ? 200 : code;

	    return ServerResponse.status(httpStatus)
	            .contentType(MediaType.APPLICATION_JSON)
	            .bodyValue(new ResponseBody<>(meta, null));
	}

	public Mono<ServerResponse> updateCtrlLetterWeb(ServerRequest request) {
	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID + "&" + timestamp;
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

	    return request.bodyToMono(PayLoadUpdateRekon.class)
	        .flatMap(updateData -> {
	            RequestBody<PayLoadUpdateRekon> requestUpdate = new RequestBody<>(updateData);
	            ObjectMapper mapper = new ObjectMapper();
	            mapper.registerModule(new JavaTimeModule());

	            String payload;
	            try {
	                payload = mapper.writeValueAsString(requestUpdate);
	                log.info("Update Payload: {}", payload);
	            } catch (JsonProcessingException e) {
	                return errorResponse(400, "Gagal memproses payload JSON: " + e.getMessage());
	            }

	            return client.method(HttpMethod.PUT)
	                .uri("/Update")
	                .header("X-cons-id", CONSUMERID)
	                .header("X-timestamp", timestamp)
	                .header("X-signature", signature)
	                .header("user_key", USERKEY)
	                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	                .bodyValue(payload)
	                .retrieve()
	                .bodyToMono(EncryptedResponse.class)
	                .flatMap(er -> {
	                    ObjectMapper objMap = new ObjectMapper();
	                    objMap.registerModule(new JavaTimeModule());

	                    try {
	                        final String concatKey = CONSUMERID + CONSUMERSECRETKEY + timestamp;
	                        AesKeySpec aesKey = Enc.generateKey(concatKey);
	                        final String decrypted = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
	                        log.info("Decrypted Response: {}", decrypted);

	                        ResponseReKon rekon = objMap.readValue(decrypted, ResponseReKon.class);

	                        return pxResponseCtrlRepository.findByNoSuratKontrol(rekon.getNoSuratKontrol())
	                            .hasElement()
	                            .flatMap(found -> {
	                                RespPxCtrl entity = new RespPxCtrl(
	                                    rekon.getNoSuratKontrol(),
	                                    LocalDate.parse(rekon.getTglRencanaKontrol()),
	                                    rekon.getNamaDokter(),
	                                    rekon.getNoKartu(),
	                                    rekon.getNama(),
	                                    rekon.getKelamin(),
	                                    LocalDate.parse(rekon.getTglLahir()),
	                                    rekon.getNamaDiagnosa(),
	                                    null // appoId tidak tersedia di update
	                                );

	                                Mono<RespPxCtrl> saved = found
	                                    ? pxResponseCtrlRepository.findByNoSuratKontrol(rekon.getNoSuratKontrol())
	                                        .flatMap(existing -> {
	                                            existing.setNamaDokter(rekon.getNamaDokter());
	                                            existing.setNoKartu(rekon.getNoKartu());
	                                            existing.setNama(rekon.getNama());
	                                            existing.setKelamin(rekon.getKelamin());
	                                            existing.setTglLahir(LocalDate.parse(rekon.getTglLahir()));
	                                            existing.setTglRencanaKontrol(LocalDate.parse(rekon.getTglRencanaKontrol()));
	                                            existing.setNamaDiagnosa(rekon.getNamaDiagnosa());
	                                            return pxResponseCtrlRepository.save(existing);
	                                        })
	                                    : pxResponseCtrlRepository.save(entity);

	                                return saved.flatMap(result ->
	                                    ServerResponse.ok()
	                                        .contentType(MediaType.APPLICATION_JSON)
	                                        .bodyValue(new ResponseBody<>(er.getMetaData(), result))
	                                );
	                            });

	                    } catch (Exception e) {
	                        log.error("Decryption or DB update failed", e);
	                        return errorResponse(500, "Update failed: " + e.getMessage());
	                    }
	                });
	        });
	}

	
	public Mono<ServerResponse> deleteCtrlLetterWeb(ServerRequest request) {
	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID + "&" + timestamp;
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

	    return request.bodyToMono(PayLoadDeleteRekon.class)
	        .flatMap(payloadDelete -> {
	            payloadDelete.setUser("ByAdmin"); // Optional: Default user

	            RequestReKon<PayLoadDeleteRekon> wrapped = new RequestReKon<>(payloadDelete);
	            RequestBody<RequestReKon<PayLoadDeleteRekon>> requestBody = new RequestBody<>(wrapped);
	            ObjectMapper mapper = new ObjectMapper();
	            mapper.registerModule(new JavaTimeModule());

	            String jsonPayload;
	            try {
	                jsonPayload = mapper.writeValueAsString(requestBody);
	                log.info("Payload JSON: {}", jsonPayload);
	            } catch (JsonProcessingException e) {
	                return errorResponse(400, "Gagal memproses JSON: " + e.getMessage());
	            }

	            return client.method(HttpMethod.DELETE)
	                .uri("/Delete")
	                .header("X-cons-id", CONSUMERID)
	                .header("X-timestamp", timestamp)
	                .header("X-signature", signature)
	                .header("user_key", USERKEY)
	                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	                .bodyValue(jsonPayload)
	                .retrieve()
	                .bodyToMono(EncryptedResponse.class)
	                .flatMap(er -> {
	                    ResponseBody<Metadata, String> response =
	                        new ResponseBody<>(er.getMetaData(), payloadDelete.getNoSuratKontrol());
	                    return ServerResponse.ok()
	                        .contentType(MediaType.APPLICATION_JSON)
	                        .bodyValue(response);
	                })
	                .onErrorResume(e -> {
	                    log.error("DELETE failed", e);
	                    return errorResponse(500, "Delete Failed: " + e.getMessage());
	                });
	        });
	}
	
	public Mono<ServerResponse> listCtrlLetterWeb(ServerRequest request) {
	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID.concat("&").concat(timestamp);
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

	    return client.method(HttpMethod.GET)
	        .uri("/ListRencanaKontrol/tglAwal/"
	                .concat(request.queryParam("tglaw").orElse(LocalDate.now().toString()))
	                .concat("/tglAkhir/")
	                .concat(request.queryParam("tglak").orElse(LocalDate.now().toString()))
	                .concat("/filter/")
	                .concat(request.queryParam("filter").orElse("0")))
	        .header("X-cons-id", CONSUMERID)
	        .header("X-timestamp", timestamp)
	        .header("X-signature", signature)
	        .header("user_key", USERKEY)
	        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	        .retrieve()
	        .bodyToMono(EncryptedResponse.class)
	        .flatMap(er -> {
	            final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
	            try {
	                final AesKeySpec aesKey = Enc.generateKey(concatKey);
	                final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());

	                ObjectMapper objectMapper = new ObjectMapper();
	                JsonNode root = objectMapper.readTree(json);
	                List<ListKontrolModel> list = objectMapper
	                        .readerForListOf(ListKontrolModel.class)
	                        .readValue(root.path("list"));

	                return ServerResponse.ok()
	                        .contentType(MediaType.APPLICATION_JSON)
	                        .bodyValue(list);
	            } catch (Exception e) {
	                return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                        .bodyValue(Collections.singletonMap("error", "List Surat Kontrol Kosong atau gagal decrypt"));
	            }
	        });
	}

}
