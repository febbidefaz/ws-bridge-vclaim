package com.generik.dev.vclaim.handlers;

import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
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
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
//import org.springframework.util.Base64Utils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.generik.dev.vclaim.entities.RespPerujukTo;
//import com.generik.dev.vclaim.entities.RespICareTo;
import com.generik.dev.vclaim.models.EncryptedResponse;
import com.generik.dev.vclaim.models.Metadata;
import com.generik.dev.vclaim.models.RequestBody;
import com.generik.dev.vclaim.models.ResponseBody;
import com.generik.dev.vclaim.models.rujukto.PayLoadDeleteRujukanTo;
import com.generik.dev.vclaim.models.rujukto.RequestTo;
import com.generik.dev.vclaim.models.rujukto.ResponseRujTo;
import com.generik.dev.vclaim.models.rujukto.RujukanTo;
import com.generik.dev.vclaim.models.rujukto.TRujukan;
//import com.generik.dev.vclaim.models.icare.ResponseIC;
import com.generik.dev.vclaim.models.icare.TICare;
import com.generik.dev.vclaim.models.icare.UrlModel;
//import com.generik.dev.vclaim.models.rujukfrom.AsalRujukan;
//import com.generik.dev.vclaim.models.icare.RequestToIC;
//import com.generik.dev.vclaim.models.icare.ICareTo;
import com.generik.dev.vclaim.repositories.ResponseRujukToRepository;
import com.generik.dev.vclaim.repositories.ToPerujukRepository;
import com.generik.dev.vclaim.repositories.ResponseICareToRepository;
import com.generik.dev.vclaim.repositories.ToICareRepository;

import com.generik.dev.vclaim.utils.AesKeySpec;
import com.generik.dev.vclaim.utils.Enc;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class ToPerujukHandlers {

	//dev	
//	static final String BASEURL = "https://apijkn-dev.bpjs-kesehatan.go.id/vclaim-rest-dev";
//	static final String CONSUMERID = "5733";
//	static final String CONSUMERSECRETKEY = "2vSA8CEB35";
//	static final String USERKEY = "388e9a836fa9a706cdbab3df5d4993c5";
	
	//prod Vklaim
	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/vclaim-rest";
	static final String CONSUMERID = "12029";
	static final String CONSUMERSECRETKEY = "7eU769CF82";
	static final String USERKEY = "463992342d5c3c504f8389f29a618fc2";
	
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

	
	// produc tdk di pkai Icare
//	static final String BASEURL = "https://apijkn.bpjs-kesehatan.go.id/wsihs";
//	static final String CONSUMERID = "12029";
//	static final String CONSUMERSECRETKEY = "7eU769CF82";
//	static final String USERKEY = "463992342d5c3c504f8389f29a618fc2";



	final WebClient client = WebClient.builder().baseUrl(BASEURL).build();

	@Autowired
	ToPerujukRepository toPerujukRepo;
	@Autowired
	ResponseRujukToRepository responseRujukToRepo;
	@Autowired
	ToICareRepository toICareRepo;
	@Autowired
	ResponseICareToRepository responseICareToRepo;
	/*
	@Autowired
	RequestICareRepository requestICareRepo;
	@Autowired
	ResponseICareRepository responseICareRepo;
	*/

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

	public Mono<ServerResponse> getToRujukan(ServerRequest request) {

		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		final long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));

		TRujukan t_rujukan = new TRujukan();
		Mono<String> payLoad = toPerujukRepo.findById(pxid).flatMap(req -> {
			t_rujukan.setCatatan(req.getCatatan());
			t_rujukan.setDiagRujukan(req.getDiagRujukan());
			t_rujukan.setJnsPelayanan(req.getJnsPelayanan());
			t_rujukan.setNoSep(req.getNoSep());
			t_rujukan.setPoliRujukan(req.getPoliRujukan());
			t_rujukan.setPpkDirujuk(req.getPpkDirujuk());
			t_rujukan.setTglRencanaKunjungan(req.getTglRencanaKunjungan().toString());
			t_rujukan.setTglRujukan(req.getTglRujukan().toString());
			t_rujukan.setTipeRujukan(req.getTipeRujukan());
			t_rujukan.setUser(req.getUser());
			RequestTo<TRujukan> t_request = new RequestTo<>(t_rujukan);
			RequestBody<RequestTo<TRujukan>> requestTo = new RequestBody<>(t_request);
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
				.body(client.method(HttpMethod.POST).uri("/Rujukan/2.0/insert").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class).flatMap(er -> {
							ObjectMapper objMap = new ObjectMapper();
							objMap.registerModule(new JavaTimeModule());
							objMap.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
							try {
								final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
								final AesKeySpec aesKey = Enc.generateKey(concatKey);
								final String json = objMap
										.readTree(Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv()))
										.findPath("rujukan").toString();
								return Mono.just(objMap.readValue(json, RujukanTo.class)).flatMap(
										diruj -> responseRujukToRepo.findByAppoId(pxid).hasElement().flatMap(found -> {
											if (Boolean.FALSE.equals(found)) {
												RespPerujukTo rujto = new RespPerujukTo();
												rujto.setAppoId(pxid);
												rujto.setJnsPelayanan(t_rujukan.getJnsPelayanan());
												rujto.setNama(diruj.getPeserta().getNama());
												rujto.setNamaPpkDirujuk(diruj.getTujuanRujukan().getNama());
												rujto.setNoKartu(diruj.getPeserta().getNoKartu());
												rujto.setNoRujukan(diruj.getNoRujukan());
												rujto.setNoSep(t_rujukan.getNoSep());
												rujto.setPpkDirujuk(diruj.getTujuanRujukan().getKode());
												rujto.setTglRujukan(LocalDate.parse(diruj.getTglRujukan()));
												responseRujukToRepo.save(rujto).subscribe();
											}
											ResponseRujTo<RujukanTo> rto = new ResponseRujTo<>(diruj);
											ResponseBody<Metadata, ResponseRujTo<RujukanTo>> r = new ResponseBody<>(
													er.getMetaData(), rto);
											return Mono.just(r);
										}));
							} catch (Exception e) {
//								e.printStackTrace();
								log.info(er.getMetaData().getMessage());
								ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "...");
								return Mono.just(r);
							}
						}), ResponseBody.class);
	}

		
	public Mono<ServerResponse> getToICare(ServerRequest request) {

		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
			
		TICare t_icare = new TICare();
		t_icare.setParam(request.queryParam("param").orElse(""));
		t_icare.setKodedokter(Long.valueOf(request.queryParam("kodedokter").orElse("0L")));
		
/*		Mono<String> payLoad;
		ObjectMapper reqMapper = new ObjectMapper();
		reqMapper.registerModule(new JavaTimeModule());
		try {
			log.info(reqMapper.writeValueAsString(t_icare));
			 payLoad = Mono.just(reqMapper.writeValueAsString(t_icare));
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			 payLoad = Mono.just("OBJECT MAPPER ERROR");
		}
*/
		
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
	
	
	public Mono<ServerResponse> listRujukanTo(ServerRequest request) {

		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);

		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(client.method(HttpMethod.GET)
				.uri("/Rujukan/Keluar/List".concat("/tglMulai/")
						.concat(request.queryParam("tglaw").orElse(LocalDate.now().toString())).concat("/tglAkhir/")
						.concat(request.queryParam("tglak").orElse(LocalDate.now().toString())))
				.header("X-cons-id", CONSUMERID).header("X-timestamp", timestamp).header("X-signature", signature)
				.header("user_key", USERKEY).contentType(MediaType.APPLICATION_FORM_URLENCODED).retrieve()
				.bodyToMono(EncryptedResponse.class).flatMap(er -> {
					try {
						final String concatKey = CONSUMERID.concat(CONSUMERSECRETKEY).concat(timestamp);
						final AesKeySpec aesKey = Enc.generateKey(concatKey);
						final String json = Enc.decrypt(er.getResponse(), aesKey.getKey(), aesKey.getIv());
						return Mono.just(json);
					} catch (Exception e) {
						log.info(er.getMetaData().getMessage());
						return Mono.empty();
					}
				}), String.class);
	}

	public Mono<ServerResponse> deleteToRujukan(ServerRequest request) {
		final String timestamp = getUnixTime();
		final String salt = CONSUMERID.concat("&").concat(timestamp);
		final String signature = generateHmacSHA256Signature(salt, CONSUMERSECRETKEY);
		long pxid = Long.parseLong(request.queryParam("pxid").orElse("0"));

		Mono<String> payLoad = responseRujukToRepo.findByAppoId(pxid).hasElement().flatMap(found -> {
			if (Boolean.TRUE.equals(found)) {
				return responseRujukToRepo.findByAppoId(pxid).flatMap(re -> {
					PayLoadDeleteRujukanTo t_ruj = new PayLoadDeleteRujukanTo();
					t_ruj.setNoRujukan(re.getNoRujukan());
					t_ruj.setUser("by-admin");
					RequestTo<PayLoadDeleteRujukanTo> t_rujukan = new RequestTo<>(t_ruj);
					RequestBody<RequestTo<PayLoadDeleteRujukanTo>> requestRuj = new RequestBody<>(t_rujukan);
					ObjectMapper reqMapper = new ObjectMapper();
					try {
						return Mono.just(reqMapper.writeValueAsString(requestRuj));
					} catch (JsonProcessingException e) {
						return Mono.just(e.getMessage());
					}
				});

			} else {
				return Mono.empty();
			}
		});
		return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
				.body(client.method(HttpMethod.DELETE).uri("/Rujukan/delete").header("X-cons-id", CONSUMERID)
						.header("X-timestamp", timestamp).header("X-signature", signature).header("user_key", USERKEY)
						.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(payLoad, String.class).retrieve()
						.bodyToMono(EncryptedResponse.class)
						.flatMap(er->{
							ResponseBody<Metadata, String> r = new ResponseBody<>(er.getMetaData(), "...");
							return Mono.just(r);							
						}), ResponseBody.class);
	}
}
