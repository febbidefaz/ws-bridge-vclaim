package com.generik.dev.vclaim.handlers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
//import org.springframework.util.Base64Utils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.generik.dev.vclaim.entities.Propinsi;
import com.generik.dev.vclaim.entities.Rujukan;
import com.generik.dev.vclaim.models.EncryptedResponse;
import com.generik.dev.vclaim.models.Metadata;
import com.generik.dev.vclaim.models.ResponseBody;
import com.generik.dev.vclaim.models.reference.ListMapRef;
import com.generik.dev.vclaim.models.reference.ListMapRuj;
import com.generik.dev.vclaim.models.reference.MapRef;
import com.generik.dev.vclaim.models.reference.MapRuj;
import com.generik.dev.vclaim.models.reference.ListMapDiag;
import com.generik.dev.vclaim.models.reference.MapDiag;
import com.generik.dev.vclaim.models.reference.ListMapPoli;
import com.generik.dev.vclaim.models.reference.ListMapFaskes;
import com.generik.dev.vclaim.models.reference.ListMapProcedure;
import com.generik.dev.vclaim.repositories.PropinsiRepository;
import com.generik.dev.vclaim.repositories.RujukanRepository;
import com.generik.dev.vclaim.utils.AesKeySpec;
import com.generik.dev.vclaim.utils.Enc;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class TransferToLocalDatabaseHandler {
	@Autowired 	
	PropinsiRepository propRepo;
	@Autowired 	
	RujukanRepository rujuRepo;
	
	
	
	//prod
	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/vclaim-rest/referensi";
//	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/vclaim-rest/";
	static final String CONSUMERID = "12029";
	static final String CONSUMERSECRETKEY = "7eU769CF82";
	static final String USERKEY = "463992342d5c3c504f8389f29a618fc2";
	
	//dev	
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev/referensi";
//	static final String CONSUMERID = "5733";
//	static final String CONSUMERSECRETKEY = "2vSA8CEB35";
//	static final String USERKEY = "388e9a836fa9a706cdbab3df5d4993c5";
	
	final WebClient client = WebClient.builder().baseUrl(BASEURL).build();	
	//final WebClient client2 = WebClient2.builder().baseUrl(BASEURL2).build();	
	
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
	
	public static <T> List<T> jsonArrayToList(String json, Class<T> elementClass) throws IOException {
	    ObjectMapper objectMapper = new ObjectMapper();
	    CollectionType listType = 
	      objectMapper.getTypeFactory().constructCollectionType(ArrayList.class, elementClass);
	    return objectMapper.readValue(json, listType);
	}	
	
	public Mono<ServerResponse> saveProv(ServerRequest request) {		 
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
						ListMapRef listMapRef = objectMapper.readValue(json, ListMapRef.class);
						propRepo.deleteAll().subscribe();
						for(MapRef mapRef : listMapRef.getList()) {							
							Propinsi p = new Propinsi();
							p.setKode(mapRef.getKode());
							p.setNama(mapRef.getNama());
							propRepo.save(p).subscribe();
						}						
						return ServerResponse.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData,listMapRef)),ResponseBody.class);						
						
					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}
					
				});
		
	}
	
	public Mono<ServerResponse> saveDiag(ServerRequest request) {		 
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
						ListMapDiag listMapRef = objectMapper.readValue(json, ListMapDiag.class);
						propRepo.deleteAll().subscribe();
						for(MapDiag mapRef : listMapRef.getDiagnosa()) {							
							Propinsi p = new Propinsi();
							p.setKode(mapRef.getKode());
							p.setNama(mapRef.getNama());
							propRepo.save(p).subscribe();
						}						
						return ServerResponse.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData,listMapRef)),ResponseBody.class);						
						
					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}
					
				});
		
	}
	
	public Mono<ServerResponse> savePoli(ServerRequest request) {		 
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
						ListMapPoli listMapRef = objectMapper.readValue(json, ListMapPoli.class);
						propRepo.deleteAll().subscribe();
						for(MapDiag mapRef : listMapRef.getPoli()) {							
							Propinsi p = new Propinsi();
							p.setKode(mapRef.getKode());
							p.setNama(mapRef.getNama());
							propRepo.save(p).subscribe();
						}						
						return ServerResponse.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData,listMapRef)),ResponseBody.class);						
						
					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}
					
				});
		
	}
	
	public Mono<ServerResponse> saveFaskes(ServerRequest request) {		 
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
						ListMapFaskes listMapRef = objectMapper.readValue(json, ListMapFaskes.class);
						propRepo.deleteAll().subscribe();
						for(MapDiag mapRef : listMapRef.getFaskes()) {							
							Propinsi p = new Propinsi();
							p.setKode(mapRef.getKode());
							p.setNama(mapRef.getNama());
							propRepo.save(p).subscribe();
						}						
						return ServerResponse.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData,listMapRef)),ResponseBody.class);						
						
					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}
					
				});
		
	}
	
	public Mono<ServerResponse> saveProcedure(ServerRequest request) {		 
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
						ListMapProcedure listMapRef = objectMapper.readValue(json, ListMapProcedure.class);
						propRepo.deleteAll().subscribe();
						for(MapDiag mapRef : listMapRef.getProcedure()) {							
							Propinsi p = new Propinsi();
							p.setKode(mapRef.getKode());
							p.setNama(mapRef.getNama());
							propRepo.save(p).subscribe();
						}						
						return ServerResponse.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData,listMapRef)),ResponseBody.class);						
						
					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}
					
				});
		
	}
	
	public Mono<ServerResponse> saveRujukan(ServerRequest request) {		 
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
						ListMapRuj listMapRuj = objectMapper.readValue(json, ListMapRuj.class);
				//		rujuRepo.deleteAll();
						for(MapRuj mapRuj : listMapRuj.getRujukan()) {							
							Rujukan p = new Rujukan();
							p.setKeluhan(mapRuj.getKeluhan());
							p.setNokunjungan(mapRuj.getNoKunjungan());
					//		p.setTglkunjungan(mapRuj.getTglKunjungan());
							rujuRepo.save(p).subscribe();
						}						
						return ServerResponse.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(Mono.just(new ResponseBody<>(metaData,listMapRuj)),ResponseBody.class);						
						
					} catch (Exception e) {
						log.info(e.getMessage());
						return Mono.empty();
					}
					
				});
		
	}
}