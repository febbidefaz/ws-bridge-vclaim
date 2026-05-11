package com.generik.dev.vclaim.utils;

import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class Enc {

	static final String ALGORITHM = "AES/CBC/PKCS5Padding";
	static final int IV_LENGTH = 0x10;

	private Enc() {
		super();
	}

	public static AesKeySpec generateKey(String key) throws NoSuchAlgorithmException {

		MessageDigest digest = MessageDigest.getInstance("SHA-256");
		byte[] hashKey = digest.digest(key.getBytes(StandardCharsets.UTF_8));

		SecureRandom random = new SecureRandom();
		byte[] hashIv = new byte[IV_LENGTH];
		random.nextBytes(hashIv);
		System.arraycopy(hashKey, 0, hashIv, 0, IV_LENGTH);

		AesKeySpec aesKeySpec = new AesKeySpec();
		SecretKeySpec secretKey = new SecretKeySpec(hashKey, "AES");
		IvParameterSpec secretIv = new IvParameterSpec(hashIv);
		aesKeySpec.setKey(secretKey);
		aesKeySpec.setIv(secretIv);
		return aesKeySpec;
	}

	public static String decrypt(String cipherText, SecretKeySpec key, IvParameterSpec iv)
			throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException,
			InvalidKeyException, BadPaddingException, IllegalBlockSizeException {

		Cipher cipher = Cipher.getInstance(ALGORITHM);
		cipher.init(Cipher.DECRYPT_MODE, key, iv);
		byte[] plainText = cipher.doFinal(Base64.getDecoder().decode(cipherText));
		return LZString.decompressFromEncodedURIComponent(new String(plainText, StandardCharsets.UTF_8));
	}
}
