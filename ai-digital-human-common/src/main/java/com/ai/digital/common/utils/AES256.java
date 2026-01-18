package com.ai.digital.common.utils;

import javax.crypto.*;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class AES256 implements Crypto {

	
	/**
	 *  算法名称
	 */
	private String algorithm = "AES";



	@Override
	public String desgo(String in, String key, boolean type) {
		String str = null;
		if (in != null && !"".equals(in.trim())) {
			if (type) {//加密
				str = aesEncode(in, key);
			} else {//解密
				str = aesDecode(in, key);
			}
		}
		return str;

	}


	private String aesDecode(String in, String key) {
		try {
			byte[] b = Base64.getDecoder().decode(in);
			String src = new String(b, CHARSET_ISO8858_1);
			return decode(src, key);

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}

	}


	private String aesEncode(String in, String key) {
		try {
			String dest =  encode(in, key);
			byte[] sorData = dest.getBytes(CHARSET_ISO8858_1);
			dest = Base64.getEncoder().encodeToString(sorData);
			return dest;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}

	}


	private Key getKey(String strKey) {
		try {
			KeyGenerator keyGenerator = KeyGenerator.getInstance(algorithm);
			SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG" );  //追加防止跨操作系统的密钥对象不同问题
			secureRandom.setSeed(strKey.getBytes());  
			keyGenerator.init(KEY_SIZE,secureRandom);
			Key key = keyGenerator.generateKey();
			return key;
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 解密
	 */
	public String decode(String str, String key) {
		try {
			// base64解码
			byte[] b = Base64.getDecoder().decode(str);
			Cipher cipher = Cipher.getInstance(algorithm);
			cipher.init(Cipher.DECRYPT_MODE, this.getKey(key));
			byte[] byteFina = cipher.doFinal(b);
			return new String(byteFina);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			e.printStackTrace();
		} catch (InvalidKeyException e) {
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
//			e.printStackTrace();
			System.out.println("Input length must be multiple of 16 when decrypting");
		} catch (BadPaddingException e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 加密
	 */
	public String encode(String str, String key) {
		try {
			Cipher cipher = Cipher.getInstance(algorithm);
			cipher.init(Cipher.ENCRYPT_MODE, this.getKey(key));
			byte[] byteFina = cipher.doFinal(str.getBytes());
			// base64编码
			return Base64.getEncoder().encodeToString(byteFina);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			e.printStackTrace();
		} catch (InvalidKeyException e) {
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
			System.out.println("Input length must be multiple of 16 when decrypting");
//			e.printStackTrace();
		} catch (BadPaddingException e) {
			e.printStackTrace();
		}
		return null;
	}

}
