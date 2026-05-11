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
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
//import org.springframework.util.Base64Utils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.generik.dev.vclaim.entities.RespSep;
import com.generik.dev.vclaim.entities.RujukIntern;
import com.generik.dev.vclaim.models.EncryptedResponse;
import com.generik.dev.vclaim.models.Metadata;
import com.generik.dev.vclaim.models.PayLoadBdFg;
import com.generik.dev.vclaim.models.RequestBody;
import com.generik.dev.vclaim.models.ResponseBody;
import com.generik.dev.vclaim.models.reference.ListRujIntern;
import com.generik.dev.vclaim.models.reference.ListRujIntern.SepIntern;
import com.generik.dev.vclaim.models.sep.CobPx;
import com.generik.dev.vclaim.models.sep.JamEdit;
import com.generik.dev.vclaim.models.sep.Jaminan;
import com.generik.dev.vclaim.models.sep.KatarakPx;
import com.generik.dev.vclaim.models.sep.KlsRawat;
import com.generik.dev.vclaim.models.sep.LokasiLaka;
import com.generik.dev.vclaim.models.sep.PayLoadDeleteSep;
import com.generik.dev.vclaim.models.sep.PayLoadDeleteSepIntern;
import com.generik.dev.vclaim.models.sep.PayLoadTglPlg;
import com.generik.dev.vclaim.models.sep.PayLoadUpdateSep;
import com.generik.dev.vclaim.models.sep.Penjamin;
import com.generik.dev.vclaim.models.sep.Poli;
import com.generik.dev.vclaim.models.sep.RequestSep;
import com.generik.dev.vclaim.models.sep.ResponseSep;
import com.generik.dev.vclaim.models.sep.Rujukan;
import com.generik.dev.vclaim.models.sep.SearchSep;
import com.generik.dev.vclaim.models.sep.Sep;
import com.generik.dev.vclaim.models.sep.Skdp;
import com.generik.dev.vclaim.models.sep.SuplesiPx;
import com.generik.dev.vclaim.models.sep.TSep;
import com.generik.dev.vclaim.repositories.BackFingerRepository;
import com.generik.dev.vclaim.repositories.KlsRawatRepository;
import com.generik.dev.vclaim.repositories.RequestSepRepository;
import com.generik.dev.vclaim.repositories.ResponseSepRepository;
import com.generik.dev.vclaim.repositories.SepInternRepository;
import com.generik.dev.vclaim.repositories.UpdTPlgRepository;
import com.generik.dev.vclaim.utils.Enc;

import lombok.extern.slf4j.Slf4j;
import com.generik.dev.vclaim.utils.AesKeySpec;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class SepHandlers {
	
	// produc
		static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/vclaim-rest";
		static final String CONSUMERID = "12029";
		static final String CONSUMERSECRETKEY = "7eU769CF82";
		static final String USERKEY = "463992342d5c3c504f8389f29a618fc2";

		//dev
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
	RequestSepRepository reqSepRepo;
	@Autowired
	ResponseSepRepository respSepRepo;
	@Autowired
	KlsRawatRepository klsRawatRepo;
	@Autowired
	SepInternRepository sepInternRepo;
	@Autowired
	UpdTPlgRepository updTPlgRepo;
	@Autowired
	BackFingerRepository backFingerRepo;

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

	private String isNull(LocalDate t) {
		if (t != null) {
			return t.toString();
		} else {
			return "";
		}
	}

	private String setEmpty(String s) {
		if (s != null) {
			return s;
		} else {
			return "";
		}
	}
	

	public Mono<ServerResponse> insertSep(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		final long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));
		Mono<String> payLoad = reqSepRepo.findById(pxid).flatMap(req -> {
			TSep t_sep = new TSep(req.getNoKartu(), isNull(req.getTglSep()), req.getPpkPelayanan(),
					req.getJnsPelayanan(),
					new KlsRawat(
							req.getKlsRawatHak(), req.getKlsRawatNaik(), req.getPembiayaan(), req.getPenanggungJawab()),
					req.getNoMR(),
					new Rujukan(setEmpty(req.getAsalRujukan()), isNull(req.getTglRujukan()), req.getNoRujukan(),
							setEmpty(req.getPpkRujukan())),
					req.getCatatan(), req.getDiagAwal(), new Poli(req.getPoliTujuan(), req.getPoliEksekutif()),
					new CobPx(req.getCob()), new KatarakPx(req.getKatarak()),
					new Jaminan(req.getLakaLantas(), req.getNoLP(),
							new Penjamin(isNull(req.getTglKejadian()), req.getKeterangan(),
									new SuplesiPx(req.getSuplesi(), req.getNoSepSuplesi(),
											new LokasiLaka(req.getKdPropinsi(), req.getKdKabupaten(),
													req.getKdKecamatan())))),
					req.getTujuanKunj(), setEmpty(req.getFlagProcedure()), setEmpty(req.getKdPenunjang()),
					setEmpty(req.getAssesmentPel()), new Skdp(setEmpty(req.getNoSurat()), setEmpty(req.getKodeDPJP())),
					setEmpty(req.getDpjpLayan()), setEmpty(req.getNoTelp()), req.getUser());

			RequestSep<TSep> t_request = new RequestSep<>(t_sep);
			RequestBody<RequestSep<TSep>> requestBody = new RequestBody<>(t_request);
			ObjectMapper reqMapper = new ObjectMapper();
			reqMapper.registerModule(new JavaTimeModule());
			try {
				String json = reqMapper.writeValueAsString(requestBody);
				log.info(json);
				return Mono.just(json);
			} catch (JsonProcessingException e) {
				log.info(e.getMessage());
				return Mono.empty();
			}
		});

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.POST)
						.uri("/SEP/2.0/insert")
						.header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp)
						.header("X-signature", signature)
						.header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.body(payLoad,String.class)
						.retrieve()
						.bodyToMono(EncryptedResponse.class)
						.flatMap(er -> {
							ObjectMapper objMap = new ObjectMapper();
							objMap.registerModule(new JavaTimeModule());
							try {
								final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
								final AesKeySpec aesKey = Enc.generateKey(concatKey);
								log.info(er.getResponse());
								String json = objMap
										.readTree(Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()))
										.findPath("sep").toString();
								log.info(json);
								return Mono.just(objMap.readValue(json, Sep.class)).flatMap(sep -> {
									if (sep.getNoSep() != null) {
										return respSepRepo.findByNoSep(sep.getNoSep()).hasElement().flatMap(found -> {
											if (Boolean.FALSE.equals(found)) {
												respSepRepo.save(new RespSep(pxid, sep.getNoSep(),
														LocalDate.parse(sep.getTglSep()), 
														sep.getJnsPelayanan(),
														sep.getKelasRawat(), 
														sep.getDiagnosa(), 
														sep.getNoRujukan(),
														sep.getPoli(), 
														sep.getPoliEksekutif(), 
														sep.getCatatan(),
														sep.getPenjamin(),
														sep.getPeserta().getNoKartu(),
														sep.getPeserta().getNama(),
														LocalDate.parse(sep.getPeserta().getTglLahir()),
														sep.getPeserta().getNoMr(), sep.getPeserta().getKelamin(),
														sep.getPeserta().getJnsPeserta(),
														sep.getPeserta().getHakKelas(), 
														sep.getPeserta().getAsuransi(),
														sep.getPeserta().getStatusPRB(),
														sep.getPeserta().getPotensiPRB(),
														sep.getPeserta().getKdStatusPRB(),
														setEmpty(sep.getInformasi().getDinsos()),
														setEmpty(sep.getInformasi().getProlanisPRB()),
														setEmpty(sep.getInformasi().getNoSKTM()))).subscribe();
												ResponseSep<Sep> r = new ResponseSep<>(sep);
												return Mono.just(new ResponseBody<>(er.getMetaData(), r));
											} else {
												return respSepRepo.findByNoSep(sep.getNoSep()).flatMap(respo -> {
													respo.setAsuransi(sep.getPeserta().getAsuransi());
													respo.setCatatan(sep.getCatatan());
													respo.setDiagnosa(sep.getDiagnosa());
													respo.setDinsos(sep.getInformasi().getDinsos());
													respo.setHakKelas(sep.getPeserta().getHakKelas());
													respo.setJnsPelayanan(sep.getJnsPelayanan());
													respo.setJnsPeserta(sep.getPeserta().getJnsPeserta());
													respo.setKelamin(sep.getPeserta().getKelamin());
													respo.setKelasRawat(sep.getKelasRawat());
													respo.setNama(sep.getPeserta().getNama());
													respo.setNoKartu(sep.getPeserta().getNoKartu());
													respo.setNoMr(sep.getPeserta().getNoMr());
													respo.setNoRujukan(sep.getNoRujukan());
													respo.setNoSep(sep.getNoSep());
													respo.setNoSKTM(sep.getInformasi().getNoSKTM());
													respo.setPenjamin(sep.getPenjamin());
													respo.setPoli(sep.getPoli());
													respo.setPoliEksekutif(sep.getPoliEksekutif());
													respo.setProlanisPRB(sep.getInformasi().getProlanisPRB());
													respo.setSepId(pxid);
													respo.setTglLahir(LocalDate.parse(sep.getPeserta().getTglLahir()));
													respo.setTglSep(LocalDate.parse(sep.getTglSep()));
													respo.setStatusPRB(sep.getPeserta().getStatusPRB());
													respo.setPotensiPRB(sep.getPeserta().getPotensiPRB());
													respo.setKdStatusPRB(sep.getPeserta().getKdStatusPRB());
													respSepRepo.save(respo).subscribe();
													ResponseSep<Sep> r = new ResponseSep<>(sep);
													return Mono.just(new ResponseBody<>(er.getMetaData(), r));
												});
											}
										});
									} else {
										return Mono.empty();
									}
								});
							} catch (Exception e) {
								log.info(e.getMessage());
//								log.info("code :" + er.getMetaData().getCode() + " Message :"
//										+ er.getMetaData().getMessage());
								ResponseSep<Sep> r = new ResponseSep<>();
								return Mono.just(new ResponseBody<>(er.getMetaData(), r));
							}
						}), ResponseBody.class);
	}
	
	public Mono<ServerResponse> insertSepWeb(ServerRequest request) {
	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID.concat("&").concat(timestamp);
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

	    Mono<String> payLoad = request.bodyToMono(new ParameterizedTypeReference<RequestBody<RequestSep<TSep>>>() {})
	        .flatMap(requestBody -> {
	            ObjectMapper reqMapper = new ObjectMapper();
	            reqMapper.registerModule(new JavaTimeModule());
	            try {
	                String json = reqMapper.writeValueAsString(requestBody);
	                log.info("Payload JSON: {}", json);
	                return Mono.just(json);
	            } catch (JsonProcessingException e) {
	                log.error("JSON serialization error: {}", e.getMessage());
	                return Mono.empty();
	            }
	        });

	    return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
	            .body(client.method(HttpMethod.POST)
	                .uri("/SEP/2.0/insert")
	                .header("X-cons-id", CONSUMERID)
	                .header("X-timestamp", timestamp)
	                .header("X-signature", signature)
	                .header("user_key", USERKEY)
	                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
	                .body(payLoad, String.class)
	                .retrieve()
	                .bodyToMono(EncryptedResponse.class)
	                .flatMap(er -> {
	                    ObjectMapper objMap = new ObjectMapper();
	                    objMap.registerModule(new JavaTimeModule());
	                    try {
	                        final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
	                        final AesKeySpec aesKey = Enc.generateKey(concatKey);
	                        String json = objMap
	                                .readTree(Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()))
	                                .findPath("sep").toString();
	                        log.info(json);
	                        Sep sep = objMap.readValue(json, Sep.class);

	                        ResponseSep<Sep> r = new ResponseSep<>(sep);
	                        return Mono.just(new ResponseBody<>(er.getMetaData(), r));
	                    } catch (Exception e) {
	                        log.error("Decryption/Parsing Error: {}", e.getMessage());
	                        return Mono.just(new ResponseBody<>(er.getMetaData(), new ResponseSep<>()));
	                    }
	                }), ResponseBody.class);
	}

/*
	public Mono<ServerResponse> findSep(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		Mono<ResponseBody<Metadata, SearchSep>> respvc = client.method(HttpMethod.GET)
				.uri("/SEP/".concat(request.queryParam("nosep").orElse(""))).header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_FORM_URLENCODED).retrieve().bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					ObjectMapper objMap = new ObjectMapper();
					objMap.registerModule(new JavaTimeModule());
					log.info(er.getResponse());
					try {
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						ResponseBody<Metadata, SearchSep> r = new ResponseBody<>(er.getMetaData(),
								objMap.readValue(json, SearchSep.class));
						return Mono.just(r);
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						ResponseBody<Metadata, SearchSep> r = new ResponseBody<>(er.getMetaData(), new SearchSep());
						return Mono.just(r);
					}
				});
		return ServerResponse.ok().body(respvc, ResponseBody.class);
	}
*/
	
	public Mono<ServerResponse> findSep(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		Mono<ResponseBody<Metadata, SearchSep>> respvc = client.method(HttpMethod.GET)
				.uri("/SEP/".concat(request.queryParam("nosep").orElse("")))
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					ObjectMapper objMap = new ObjectMapper();
					objMap.registerModule(new JavaTimeModule());
					log.info(er.getResponse());
					try {
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						ResponseBody<Metadata, SearchSep> r = new ResponseBody<>(er.getMetaData(),
								objMap.readValue(json, SearchSep.class));						
						return Mono.just(r);
/*								
								.flatMap(re->							
							respSepRepo.findByNoSep(re.getResponse().getNoSep())
									.flatMap(fsep->{
										fsep.setAsuransi(re.getResponse().getPeserta().getAsuransi());
										fsep.setCatatan(re.getResponse().getCatatan());
										fsep.setDiagnosa(re.getResponse().getDiagnosa());
									//	fsep.setHakKelas(re.getResponse().getPeserta().getHakKelas());
									//	fsep.setJnsPelayanan(re.getResponse().getJnsPelayanan());
										fsep.setJnsPeserta(re.getResponse().getPeserta().getJnsPeserta());
										fsep.setKelamin(re.getResponse().getPeserta().getKelamin());
										fsep.setKelasRawat(re.getResponse().getKelasRawat());
									//	fsep.setNama(re.getResponse().getPeserta().getNama());
									//	fsep.setNoKartu(re.getResponse().getPeserta().getNoKartu());
										fsep.setNoMr(re.getResponse().getPeserta().getNoMr());
									//	fsep.setNoRujukan(re.getResponse().getNoRujukan());
									//	fsep.setNoSep(re.getResponse().getNoSep());
										fsep.setPenjamin(re.getResponse().getPenjamin());
										fsep.setPoli(re.getResponse().getPoli());
										fsep.setPoliEksekutif(re.getResponse().getPoliEksekutif());
										respSepRepo.save(fsep).subscribe();
										return Mono.just(re);
									})
						);
						*/
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						ResponseBody<Metadata, SearchSep> r = new ResponseBody<>(er.getMetaData(), new SearchSep());
						return Mono.just(r);
					}
				});
		return ServerResponse.ok().body(respvc, ResponseBody.class);
	} 
	
	public Mono<ServerResponse> findSepRuj(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		Mono<ResponseBody<Metadata, SearchSep>> respvc = client.method(HttpMethod.GET)
				.uri("/rujukan/lastsep/norujukan/".concat(request.queryParam("norujukan").orElse("")))
				.header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp)
				.header("X-signature", signature)
				.header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.retrieve()
				.bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					ObjectMapper objMap = new ObjectMapper();
					objMap.registerModule(new JavaTimeModule());
					log.info(er.getResponse());
					try {
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						ResponseBody<Metadata, SearchSep> r = new ResponseBody<>(er.getMetaData(),
								objMap.readValue(json, SearchSep.class));						
						return Mono.just(r);
/*								
								.flatMap(re->							
							respSepRepo.findByNoSep(re.getResponse().getNoSep())
									.flatMap(fsep->{
										fsep.setAsuransi(re.getResponse().getPeserta().getAsuransi());
										fsep.setCatatan(re.getResponse().getCatatan());
										fsep.setDiagnosa(re.getResponse().getDiagnosa());
									//	fsep.setHakKelas(re.getResponse().getPeserta().getHakKelas());
									//	fsep.setJnsPelayanan(re.getResponse().getJnsPelayanan());
										fsep.setJnsPeserta(re.getResponse().getPeserta().getJnsPeserta());
										fsep.setKelamin(re.getResponse().getPeserta().getKelamin());
										fsep.setKelasRawat(re.getResponse().getKelasRawat());
									//	fsep.setNama(re.getResponse().getPeserta().getNama());
									//	fsep.setNoKartu(re.getResponse().getPeserta().getNoKartu());
										fsep.setNoMr(re.getResponse().getPeserta().getNoMr());
									//	fsep.setNoRujukan(re.getResponse().getNoRujukan());
									//	fsep.setNoSep(re.getResponse().getNoSep());
										fsep.setPenjamin(re.getResponse().getPenjamin());
										fsep.setPoli(re.getResponse().getPoli());
										fsep.setPoliEksekutif(re.getResponse().getPoliEksekutif());
										respSepRepo.save(fsep).subscribe();
										return Mono.just(re);
									})
						);
						*/
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						ResponseBody<Metadata, SearchSep> r = new ResponseBody<>(er.getMetaData(), new SearchSep());
						return Mono.just(r);
					}
				});
		return ServerResponse.ok().body(respvc, ResponseBody.class);
	} 
	
	
	public Mono<ServerResponse> updateSep(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final String nosep = request.queryParam("nosep").orElse("");

		Mono<String> payLoad = respSepRepo.findByNoSep(nosep).flatMap(re -> {
			PayLoadUpdateSep t_sep = new PayLoadUpdateSep();
			t_sep.setNoSep(re.getNoSep());
			return reqSepRepo.findById(re.getSepId()).flatMap(req -> {
				t_sep.setCatatan(req.getCatatan());
				t_sep.setCob(new CobPx(req.getCob()));
				t_sep.setDiagAwal(req.getDiagAwal());
				t_sep.setDpjpLayan(req.getDpjpLayan());
				t_sep.setJaminan(new JamEdit(req.getLakaLantas(),
						new Penjamin(isNull(req.getTglKejadian()), setEmpty(req.getKeterangan()),
								new SuplesiPx(setEmpty(req.getSuplesi()), setEmpty(req.getNoSepSuplesi()),
										new LokasiLaka(setEmpty(req.getKdPropinsi()), setEmpty(req.getKdKabupaten()),
												setEmpty(req.getKdKecamatan()))))));
				t_sep.setKatarak(new KatarakPx(req.getKatarak()));
				t_sep.setKlsRawat(new KlsRawat(req.getKlsRawatHak(), req.getKlsRawatNaik(), req.getPembiayaan(),
						req.getPenanggungJawab()));
				t_sep.setNoMR(req.getNoMR());
				t_sep.setNoTelp(req.getNoTelp());
				t_sep.setPoli(new Poli(req.getPoliTujuan(), req.getPoliEksekutif()));
				t_sep.setUser(req.getUser());
				RequestSep<PayLoadUpdateSep> t_request = new RequestSep<>(t_sep);
				RequestBody<RequestSep<PayLoadUpdateSep>> requestBody = new RequestBody<>(t_request);
				ObjectMapper reqMapper = new ObjectMapper();
				reqMapper.registerModule(new JavaTimeModule());
				try {
					String json = reqMapper.writeValueAsString(requestBody);
					log.info(json);
					return Mono.just(json);
				} catch (JsonProcessingException e) {
					log.info(e.getMessage());
					return Mono.empty();
				}
			});
		});

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.PUT).uri("/SEP/2.0/update").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
//							log.info(er.getResponse());
							try {
								final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
								final AesKeySpec aesKey = Enc.generateKey(concatKey);
								String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), json);
								log.info(er.getMetaData().getMessage());
								return Mono.just(r);
							} catch (Exception e) {
								log.info(e.getMessage().concat(" Message :").concat(er.getMetaData().getMessage()));
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "...");
								return Mono.just(r);
							}
						}), ResponseBody.class);
	}

	
	public Mono<ServerResponse> deleteSepManual(ServerRequest request) {
		    final String timestamp = getUnixTime();
		    final String salt = CONSUMERID.concat("&").concat(timestamp);
		    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		    final String nosep = request.queryParam("nosep").orElse("");
		    final String user  = request.queryParam("user").orElse("EDP"); // ✅ default EDP

		    ObjectMapper reqMapper = new ObjectMapper();
		    reqMapper.registerModule(new JavaTimeModule());

		    // ✅ TANPA CEK DB: payload langsung dibentuk dari param
		    Mono<String> payLoad = Mono.fromCallable(() -> {
		        PayLoadDeleteSep t_sep = new PayLoadDeleteSep();
		        t_sep.setNoSep(nosep);
		        t_sep.setUser(user);

		        RequestSep<PayLoadDeleteSep> t_request = new RequestSep<>(t_sep);
		        RequestBody<RequestSep<PayLoadDeleteSep>> requestSep = new RequestBody<>(t_request);

		        String json = reqMapper.writeValueAsString(requestSep);
		        log.info("[VCLAIM][DELETE SEP][REQUEST] {}", json);
		        return json;
		    });

		    return ServerResponse.ok()
		        .contentType(MediaType.APPLICATION_JSON)
		        .body(
		            client.method(HttpMethod.DELETE)
		                .uri("/SEP/2.0/delete")
		                .header("X-cons-id", CONSUMERID)
		                .header("X-timestamp", timestamp)
		                .header("X-signature", signature)
		                .header("user_key", USERKEY)
		                .contentType(MediaType.APPLICATION_FORM_URLENCODED) // ✅ tetap seperti versi Anda
		                .body(payLoad, String.class)                       // ✅ tetap seperti versi Anda
		                .retrieve()
		                .bodyToMono(EncryptedResponse.class)
		                .flatMap(er -> {
		                    ResponseBody<Metadata, String> r =
		                        new ResponseBody<>(er.getMetaData(), "DELETE SEP REQUESTED");
		                    return Mono.just(r);
		                }),
		            ResponseBody.class
		        );
		}



	
	public Mono<ServerResponse> deleteSep(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final String nosep = request.queryParam("nosep").orElse("");

		Mono<String> payLoad = respSepRepo.findByNoSep(nosep).hasElement().flatMap(found -> {
			if (Boolean.TRUE.equals(found)) {
				return respSepRepo.findByNoSep(nosep).flatMap(re -> reqSepRepo.findById(re.getSepId()).flatMap(req -> {
					PayLoadDeleteSep t_sep = new PayLoadDeleteSep();
					t_sep.setNoSep(re.getNoSep());
					t_sep.setUser(req.getUser());
					RequestSep<PayLoadDeleteSep> t_request = new RequestSep<>(t_sep);
					RequestBody<RequestSep<PayLoadDeleteSep>> requestSep = new RequestBody<>(t_request);
					ObjectMapper reqMapper = new ObjectMapper();
					try {
						return Mono.just(reqMapper.writeValueAsString(requestSep));
					} catch (JsonProcessingException e) {
						return Mono.just(e.getMessage());
					}
				}));
			} else {
				return Mono.empty();
			}
		});

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.DELETE).uri("/SEP/2.0/delete").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
							ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "...");
							return Mono.just(r);
						}), ResponseBody.class);
	}

	public Mono<ServerResponse> listLakaInduk(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/sep/KllInduk/List/".concat(request.queryParam("nokar").orElse("")))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_FORM_URLENCODED).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					log.info(er.getResponse());
					try {
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						log.info(er.getMetaData().getMessage());
						return Mono.just(json);
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), String.class);

	}

//{Base URL}/{Service Name}/sep/JasaRaharja/Suplesi/{Parameter 1}/tglPelayanan/{Parameter 2}	

	public Mono<ServerResponse> jasaRaharjaSuplesi(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/sep/JasaRaharja/Suplesi/".concat(request.queryParam("nokar").orElse("")).concat("/tglPelayanan/")
						.concat(request.queryParam("tglpel").orElse(LocalDate.now().toString())))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_FORM_URLENCODED).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					log.info(er.getResponse());
					try {
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						log.info(er.getMetaData().getMessage());
						return Mono.just(json);
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), String.class);
	}

	public Mono<ServerResponse> getSepIntern(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		Mono<ResponseBody<Metadata, ListRujIntern>> respvc = client.method(HttpMethod.GET)
				.uri("/SEP/Internal/".concat(request.queryParam("nosep").orElse(""))).header("X-cons-id", CONSUMERID)
				.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
				.contentType(MediaType.APPLICATION_FORM_URLENCODED).retrieve().bodyToMono(EncryptedResponse.class)
				.flatMap(er -> {
					ObjectMapper objMap = new ObjectMapper();
					objMap.registerModule(new JavaTimeModule());
					objMap.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
//					log.info(er.getResponse());
					try {
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						ResponseBody<Metadata, ListRujIntern> r = new ResponseBody<>(er.getMetaData(),
								objMap.readValue(json, ListRujIntern.class));
						List<SepIntern> lst = new ArrayList<>(r.getResponse().getList());
						List<RujukIntern> rujs = new ArrayList<>();
						for (SepIntern s : lst) {
							RujukIntern ruj = new RujukIntern();
							ruj.setKdPoliTuj(s.getKdpolituj());
							ruj.setNoSep(s.getNosep());
							ruj.setNoSurat(s.getNosurat());
							ruj.setTglRujukanInternal(LocalDate.parse(s.getTglrujukinternal()));
							ruj.setUser(s.getFuser());
							rujs.add(ruj);
						}
						sepInternRepo.deleteByNoSep(request.queryParam("nosep").orElse("")).subscribe();
						sepInternRepo.saveAll(rujs).subscribe();
						return Mono.just(r);
					} catch (Exception e) {
//						e.printStackTrace();
						log.info(er.getMetaData().getMessage());
						ResponseBody<Metadata, ListRujIntern> r = new ResponseBody<>(er.getMetaData(),
								new ListRujIntern());
						return Mono.just(r);
					}
				});
		return ServerResponse.ok().body(respvc, ResponseBody.class);
	}

	public Mono<ServerResponse> deleteSepIntern(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		long id = Long.parseLong(request.queryParam("id").orElse("0L"));

		Mono<String> payLoad = sepInternRepo.findById(id).hasElement().flatMap(found -> {
			if (Boolean.TRUE.equals(found)) {
				return sepInternRepo.findById(id).flatMap(re -> {
					PayLoadDeleteSepIntern t_sep = new PayLoadDeleteSepIntern();
					t_sep.setKdPoliTuj(re.getKdPoliTuj());
					t_sep.setNoSep(re.getNoSep());
					t_sep.setNoSurat(re.getNoSurat());
					t_sep.setTglRujukanInternal(re.getTglRujukanInternal().toString());
					t_sep.setUser(re.getUser());
					RequestSep<PayLoadDeleteSepIntern> t_request = new RequestSep<>(t_sep);
					RequestBody<RequestSep<PayLoadDeleteSepIntern>> requestSep = new RequestBody<>(t_request);
					log.info(t_sep.getNoSep());
					ObjectMapper reqMapper = new ObjectMapper();
					try {
						return Mono.just(reqMapper.writeValueAsString(requestSep));
					} catch (JsonProcessingException e) {
						return Mono.just(e.getMessage());
					}
				});
			} else {
				return Mono.empty();
			}
		});

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.DELETE).uri("/SEP/Internal/delete").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
							ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "...");
							return Mono.just(r);
						}), ResponseBody.class);
	}

	public Mono<ServerResponse> updateTglPlg(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final long id = Long.parseLong(request.queryParam("id").orElse("0L"));

		Mono<String> payLoad = updTPlgRepo.findById(id).flatMap(re -> {
			PayLoadTglPlg t_sep = new PayLoadTglPlg();
			t_sep.setNoLPManual(setEmpty(re.getNoLPManual()));
			t_sep.setNoSep(re.getNoSep());
			t_sep.setNoSuratMeninggal(setEmpty(re.getNoSuratMeninggal()));
			t_sep.setStatusPulang(re.getStatusPulang());
			t_sep.setTglMeninggal(isNull(re.getTglMeninggal()));
			t_sep.setTglPulang(isNull(re.getTglPulang()));
			t_sep.setUser(re.getUser());
			RequestSep<PayLoadTglPlg> t_request = new RequestSep<>(t_sep);
			RequestBody<RequestSep<PayLoadTglPlg>> requestBody = new RequestBody<>(t_request);
			ObjectMapper reqMapper = new ObjectMapper();
			reqMapper.registerModule(new JavaTimeModule());
			try {
				String json = reqMapper.writeValueAsString(requestBody);
				log.info(json);
				return Mono.just(json);
			} catch (JsonProcessingException e) {
				log.info(e.getMessage());
				return Mono.empty();
			}
		});

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.PUT).uri("/SEP/2.0/updtglplg").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
//							log.info(er.getResponse());
							try {
								final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
								final AesKeySpec aesKey = Enc.generateKey(concatKey);
								String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), json);
								log.info(er.getMetaData().getMessage());
								return Mono.just(r);
							} catch (Exception e) {
								log.info(e.getMessage().concat(" Message :").concat(er.getMetaData().getMessage()));
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "...");
								return Mono.just(r);
							}
						}), ResponseBody.class);
	}
	
	public Mono<ServerResponse> updateTglPlg1(ServerRequest request) {
	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID.concat("&").concat(timestamp);
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
	    final long id = Long.parseLong(request.queryParam("id").orElse("0"));

	    // Build payload JSON
	    Mono<String> payLoad = updTPlgRepo.findById(id)
	        .switchIfEmpty(Mono.error(new IllegalArgumentException("Data update tgl pulang tidak ditemukan. id=" + id)))
	        .flatMap(re -> {
	            PayLoadTglPlg t_sep = new PayLoadTglPlg();
	            t_sep.setNoLPManual(setEmpty(re.getNoLPManual()));
	            t_sep.setNoSep(re.getNoSep());
	            t_sep.setNoSuratMeninggal(setEmpty(re.getNoSuratMeninggal()));
	            t_sep.setStatusPulang(re.getStatusPulang());
	            t_sep.setTglMeninggal(isNull(re.getTglMeninggal()));
	            t_sep.setTglPulang(isNull(re.getTglPulang()));
	            t_sep.setUser(re.getUser());

	            RequestSep<PayLoadTglPlg> t_request = new RequestSep<>(t_sep);
	            RequestBody<RequestSep<PayLoadTglPlg>> requestBody = new RequestBody<>(t_request);

	            ObjectMapper reqMapper = new ObjectMapper();
	            reqMapper.registerModule(new JavaTimeModule());

	            try {
	                String json = reqMapper.writeValueAsString(requestBody);
	                log.info("Payload updtglplg: {}", json);
	                return Mono.just(json);
	            } catch (JsonProcessingException e) {
	                return Mono.error(e);
	            }
	        });

	    return payLoad.flatMap(jsonBody ->
	        client.method(HttpMethod.PUT)
	            .uri("/SEP/2.0/updtglplg")
	            .header("X-cons-id", CONSUMERID)
	            .header("X-timestamp", timestamp)
	            .header("X-signature", signature)
	            .header("user_key", USERKEY)
	            // ✅ HARUS JSON
	            .contentType(MediaType.APPLICATION_JSON)
	            .accept(MediaType.APPLICATION_JSON)
	            // ✅ kirim JSON string sebagai body
	            .bodyValue(jsonBody)
	            .retrieve()
	            // ✅ ambil body error BPJS kalau 4xx/5xx supaya keliatan penyebabnya
	            .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
	                resp -> resp.bodyToMono(String.class).flatMap(errBody -> {
	                    log.error("BPJS updtglplg HTTP {} body: {}", resp.statusCode(), errBody);
	                    return Mono.error(new RuntimeException("BPJS error: " + errBody));
	                })
	            )
	            .bodyToMono(EncryptedResponse.class)
	            .flatMap(er -> {
	                try {
	                    final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
	                    final AesKeySpec aesKey = Enc.generateKey(concatKey);
	                    String decrypted = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());

	                    ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), decrypted);
	                    log.info("BPJS meta: {} - {}", er.getMetaData().getCode(), er.getMetaData().getMessage());
	                    return ServerResponse.ok()
	                        .contentType(MediaType.APPLICATION_JSON)
	                        .bodyValue(r);

	                } catch (Exception e) {
	                    log.error("Decrypt error: {}", e.getMessage());
	                    ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "DECRYPT_FAILED");
	                    return ServerResponse.ok()
	                        .contentType(MediaType.APPLICATION_JSON)
	                        .bodyValue(r);
	                }
	            })
	    ).onErrorResume(ex ->
	        ServerResponse.status(400)
	            .contentType(MediaType.APPLICATION_JSON)
	            .bodyValue(ex.getMessage())
	    );
	}


	public Mono<ServerResponse> sepBackFinger(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final long id = Long.parseLong(request.queryParam("id").orElse("0L"));
		final long filter = Long.parseLong(request.queryParam("filter").orElse("0L"));
		String strUrl = "/Sep/pengajuanSEP";
		if (filter != 0L) {
			strUrl = "/Sep/aprovalSEP";
		}

		Mono<String> payLoad = backFingerRepo.findById(id).flatMap(re -> {
			PayLoadBdFg t_sep = new PayLoadBdFg();
			t_sep.setJnsPelayanan(re.getJnsPelayanan());
			t_sep.setJnsPengajuan(re.getJnsPengajuan());
			t_sep.setKeterangan(re.getKeterangan());
			t_sep.setNoKartu(re.getNoKartu());
			t_sep.setTglSep(isNull(re.getTglSep()));
			t_sep.setUser(re.getUser());
			RequestSep<PayLoadBdFg> t_request = new RequestSep<>(t_sep);
			RequestBody<RequestSep<PayLoadBdFg>> requestBody = new RequestBody<>(t_request);
			ObjectMapper reqMapper = new ObjectMapper();
			reqMapper.registerModule(new JavaTimeModule());
			try {
				String json = reqMapper.writeValueAsString(requestBody);
				log.info(json);
				return Mono.just(json);
			} catch (JsonProcessingException e) {
				log.info(e.getMessage());
				return Mono.empty();
			}
		});

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.POST).uri(strUrl).header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
//							log.info(er.getResponse());
							try {
								final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
								final AesKeySpec aesKey = Enc.generateKey(concatKey);
								String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), json);
								log.info(er.getMetaData().getMessage());
								return Mono.just(r);
							} catch (Exception e) {
								log.info(e.getMessage().concat(" Message :").concat(er.getMetaData().getMessage()));
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "...");
								return Mono.just(r);
							}
						}), ResponseBody.class);
	}

}
