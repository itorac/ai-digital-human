package com.ai.digital.common.utils;

public class CryptoFactory {
	/**
	 * 采用AES加密算法
	 */
	public static String AES = "AES";
	/**
	 * 采用sdes加密算法类
	 */
	public static String SDES = "SDES";
	/**
	 * BASE64编码
	 */
	public static final String BASE64 = "BASE64";
	/**
	 * 3DES with BASE64
	 * 与总线的加解密方式
	 */
	public static final String THREE_DES_BASE64 = "3desbase64";
	
	/**
	 * 基于口令保护 实现加解密
	 */
	public static String KEY_PWD_PBEWithMD5AndDES = "KEY_PWD_PBEWithMD5AndDES";
	
	/**
	 * 基于随机口令保护 实现加解密
	 */
	public static String KEY_RANDOM_PBEWithMD5AndDES = "KEY_RANDOM_PBEWithMD5AndDES";


	public static Crypto createCrypto(String cryptType) {
		if (BASE64.equals(cryptType)) {
			return new Base64Crypt();

		} else if (AES.equals(cryptType)) {
			return new AES256();
		} else {
			return new AES256();
		}
	}


	
}
