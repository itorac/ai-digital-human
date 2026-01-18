package com.ai.digital.common.utils;

import java.util.ArrayList;
import java.util.List;

public class DBKeyUtils {
	
	private static final String KEY = "mm@Rule";

	private static Crypto crypto = CryptoFactory.createCrypto(CryptoFactory.AES);


	public static String encodeKey(String ori) {
		return crypto.desgo(ori, KEY, true);
	}


	public static String encodeKey(String ori,String scrKey) {
		return crypto.desgo(ori, scrKey, true);
	}


	public static String decodeKey(String ori) {
		return crypto.desgo(ori, KEY, false);
	}


	public static String decodeKey(String ori,String scrKey) {
		return crypto.desgo(ori, scrKey, false);
	}

}
