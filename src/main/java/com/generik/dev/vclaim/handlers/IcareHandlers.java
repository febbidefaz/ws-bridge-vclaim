package com.generik.dev.vclaim.handlers;

import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
//import java.time.LocalDate;
import java.util.Calendar;
import java.util.TimeZone;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.Mac;
import javax.crypto.NoSuchPaddingException;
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
//import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
//import com.generik.dev.vclaim.entities.RespPerujukTo;
//import com.generik.dev.vclaim.entities.RespICareTo;
import com.generik.dev.vclaim.models.EncryptedResponse;
import com.generik.dev.vclaim.models.Metadata;
//import com.generik.dev.vclaim.models.RequestBody;
import com.generik.dev.vclaim.models.ResponseBody;
/*import com.generik.dev.vclaim.models.rujukto.PayLoadDeleteRujukanTo;
import com.generik.dev.vclaim.models.rujukto.RequestTo;
import com.generik.dev.vclaim.models.rujukto.ResponseRujTo;
import com.generik.dev.vclaim.models.rujukto.RujukanTo;
import com.generik.dev.vclaim.models.rujukto.TRujukan; */
//import com.generik.dev.vclaim.models.icare.ResponseIC;
import com.generik.dev.vclaim.models.icare.TICare;
import com.generik.dev.vclaim.models.icare.UrlModel;
//import com.generik.dev.vclaim.models.rujukfrom.AsalRujukan;
//import com.generik.dev.vclaim.models.icare.RequestToIC;
//import com.generik.dev.vclaim.models.icare.ICareTo;
import com.generik.dev.vclaim.repositories.ResponseRujukToRepository;
import com.generik.dev.vclaim.repositories.ToPerujukRepository;
import com.generik.dev.vclaim.repositories.DokterRepository;
import com.generik.dev.vclaim.repositories.ResponseICareToRepository;
import com.generik.dev.vclaim.repositories.ToICareRepository;

import com.generik.dev.vclaim.utils.AesKeySpec;
import com.generik.dev.vclaim.utils.Enc;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class IcareHandlers {

	// dev
	
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev";
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/ihs_dev";


//	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/wsihs";
//	static final String CONSUMERID = "5733";
//	static final String CONSUMERSECRETKEY = "2vSA8CEB35";
//  static final String USERKEY = "388e9a836fa9a706cdbab3df5d4993c5";
	
//	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/wsihs";
//	Kalitidu	
//	static final String CONSUMERID = "21646";
//	static final String CONSUMERSECRETKEY = "1dW0F0699E";
//	static final String USERKEY = "b6557204fa5c27090d155fe11832012c";
	
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/ihs_dev";
//	static final String CONSUMERID =  "5733";  
//	static final String CONSUMERSECRETKEY = "2vSA8CEB35";  
//	static final String USERKEY = "388e9a836fa9a706cdbab3df5d4993c5";

	
	// produc
	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/wsihs";
	static final String CONSUMERID = "12029";
	static final String CONSUMERSECRETKEY = "7eU769CF82";
	static final String USERKEY = "463992342d5c3c504f8389f29a618fc2";



	final WebClient client = WebClient.builder().baseUrl(BASEURL).build();

	@Autowired
	ToPerujukRepository toPerujukRepo;
	@Autowired
	ResponseRujukToRepository responseRujukToRepo;
	@Autowired
	ToICareRepository toICareRepo;
	@Autowired
	ResponseICareToRepository responseICareToRepo;
	@Autowired
	DokterRepository dokterRepository;
	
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

		
	public Mono<ServerResponse> getToICare(ServerRequest request) {

		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
			
		TICare t_icare = new TICare();
		t_icare.setParam(request.queryParam("param").orElse(""));
		t_icare.setKodedokter(Long.valueOf(request.queryParam("kodedokter").orElse("0L")));
			
		Mono<TICare> payLoad=Mono.just(t_icare);
		
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON )
				.body(client.method(HttpMethod.POST)
						.uri("/api/rs/validate")
						.header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp)
						.header("X-signature", signature)
						.header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_JSON)
						.body(payLoad, TICare.class)
						.retrieve()
						.bodyToMono(EncryptedResponse.class)
						.flatMap(er -> {
							try {
								if(er.getResponse()!=null ) {
									final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
									log.info(concatKey);
									final AesKeySpec aesKey = Enc.generateKey(concatKey);
									final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
									ObjectMapper objMap = new ObjectMapper();
									objMap.registerModule(new JavaTimeModule());

									er.setResponse(json);
									String a = er.getResponse();
							//		a = a.replace("url\", "");
									a = a.toString();
									ResponseBody<Metadata, UrlModel> r = null;
									try {
										r = new ResponseBody<>(
												er.getMetaData(), objMap.readValue(er.getResponse(), UrlModel.class));
										//		er.getResponse() 
										//		er.getResponse()
										//		a
										//		);
									} catch (JsonMappingException e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									} catch (JsonProcessingException e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
									return Mono.just(r);
								} else {
									er.setResponse("No url available...");
									ResponseBody<Metadata, String> r = new ResponseBody<>(
											er.getMetaData(), er.getResponse());
									
									return Mono.just(r);
								}
							} catch (InvalidKeyException | NoSuchPaddingException | NoSuchAlgorithmException
									| InvalidAlgorithmParameterException | BadPaddingException
									| IllegalBlockSizeException e) {
									er.setResponse("No url available...");
									ResponseBody<Metadata, String> r = new ResponseBody<>(
											er.getMetaData(), er.getResponse());
									return Mono.just(r);
//								e.printStackTrace();
							}
						}), ResponseBody.class);
	}
	
	public Mono<ServerResponse> getToWebICare(ServerRequest request) {
	    final String timestamp = getUnixTime();
	    final String salt = CONSUMERID + "&" + timestamp;
	    final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

	    String param = request.queryParam("param").orElse("");
	    String kodeDokterStr = request.queryParam("kodedokter").orElse("");

	    Long dokterId;
	    try {
	        dokterId = Long.parseLong(kodeDokterStr);
	    } catch (NumberFormatException e) {
	        return errorResponse(400, "Parameter kodedokter harus berupa angka");
	    }

	    return dokterRepository.findById(dokterId)
	            .flatMap(dokter -> {
	                Long kdBPJS = dokter.getKdBPJS();
	                if (kdBPJS == null) {
	                    return errorResponse(404, "kdBPJS tidak ditemukan untuk dokter ID: " + dokterId);
	                }

	                TICare tICare = new TICare();
	                tICare.setParam(param);
	                tICare.setKodedokter(kdBPJS); // Gunakan kdBPJS dari DB

	                return client.method(HttpMethod.POST)
	                        .uri("/api/rs/validate")
	                        .header("X-cons-id", CONSUMERID)
	                        .header("X-timestamp", timestamp)
	                        .header("X-signature", signature)
	                        .header("user_key", USERKEY)
	                        .contentType(MediaType.APPLICATION_JSON)
	                        .bodyValue(tICare)
	                        .retrieve()
	                        .bodyToMono(EncryptedResponse.class)
	                        .flatMap(er -> {
	                            if (er.getResponse() == null) {
	                                return successResponse(er.getMetaData(), "No url available...");
	                            }
	                            try {
	                                final String concatKey = CONSUMERID + CONSUMERSECRETKEY + timestamp;
	                                AesKeySpec aesKey = Enc.generateKey(concatKey);
	                                String decryptedJson = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());

	                                ObjectMapper objectMapper = new ObjectMapper();
	                                objectMapper.registerModule(new JavaTimeModule());

	                                UrlModel urlModel = objectMapper.readValue(decryptedJson, UrlModel.class);
	                                return successResponse(er.getMetaData(), urlModel);
	                            } catch (Exception e) {
	                                log.error("Gagal mendekripsi atau deserialisasi response", e);
	                                return successResponse(er.getMetaData(), "Gagal mendekripsi response");
	                            }
	                        });
	            })
	            .switchIfEmpty(errorResponse(404, "Dokter dengan ID " + dokterId + " tidak ditemukan"));
	}

	// helper method untuk response error
	private Mono<ServerResponse> errorResponse(int code, String message) {
	    Metadata meta = new Metadata();
	    meta.setCode(code);
	    meta.setMessage(message);
	    return ServerResponse.status(code == 400 ? HttpStatus.BAD_REQUEST : HttpStatus.NOT_FOUND)
	            .contentType(MediaType.APPLICATION_JSON)
	            .bodyValue(new ResponseBody<>(meta, null));
	}

	// helper method untuk response sukses
	private Mono<ServerResponse> successResponse(Metadata meta, Object data) {
	    return ServerResponse.ok()
	            .contentType(MediaType.APPLICATION_JSON)
	            .bodyValue(new ResponseBody<>(meta, data));
	}
}
