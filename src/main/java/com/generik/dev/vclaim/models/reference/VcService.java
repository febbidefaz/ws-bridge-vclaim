package com.generik.dev.vclaim.models.reference;

import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.TimeZone;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.springframework.http.MediaType;
//import org.springframework.util.Base64Utils;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.generik.dev.vclaim.models.EncryptedResponse;
import com.generik.dev.vclaim.models.Metadata;
import com.generik.dev.vclaim.models.ResponseBody;
import com.generik.dev.vclaim.utils.AesKeySpec;
import com.generik.dev.vclaim.utils.Enc;

import reactor.core.publisher.Mono;

public class VcService<T> {
	//prod
	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/vclaim-rest";
	static final String CONSUMERID = "12029";
	static final String CONSUMERSECRETKEY = "7eU769CF82";
	static final String USERKEY = "463992342d5c3c504f8389f29a618fc2";
	
	//dev
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev/referensi";
//	static final String CONSUMERID = "5733"; 
//	static final String CONSUMERSECRETKEY = "2vSA8CEB35";
//	static final String USERKEY = "388e9a836fa9a706cdbab3df5d4993c5";
	
	
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev/referensi";
//	static final String CONSUMERID = "31264"; 
//	static final String CONSUMERSECRETKEY = "xu6zblhi49";
//	static final String USERKEY = "5d9f853fcec0929b70498de29a1a8329";

//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev/referensi";
//	static final String CONSUMERID = "14657";  
//	static final String CONSUMERSECRETKEY = "3gS7D5C080";
//	static final String USERKEY = "39c211155e1be6e6b3fea502b15289cf";
	
	final WebClient client = WebClient.builder().baseUrl(BASEURL).build();

	private T response;
	private Metadata metaData;

	public VcService() {
		super();
	}

	public VcService(T response, Metadata metaData) {
		super();
		this.response = response;
		this.metaData = metaData;
	}

	public T getResponse() {
		return response;
	}

	public void setResponse(T response) {
		this.response = response;
	}

	public Metadata getMetaData() {
		return metaData;
	}

	public void setMetaData(Metadata metaData) {
		this.metaData = metaData;
	}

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

	public Mono<ResponseBody<Metadata, T>> getRef(String uri) {

		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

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
						String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						ObjectMapper objectMapper = new ObjectMapper();
						objectMapper.registerModule(new JavaTimeModule());
						setMetaData(er.getMetaData());
						setResponse(objectMapper.readValue(json, new TypeReference<T>() {}));
					} catch (Exception e) {
						e.getMessage();
					}
					return Mono.just(new ResponseBody<>(metaData, response));
				});
	}}