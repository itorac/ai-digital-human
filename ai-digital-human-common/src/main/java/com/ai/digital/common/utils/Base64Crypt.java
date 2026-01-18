package com.ai.digital.common.utils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Base64;

public class Base64Crypt implements Crypto {
	
	private String decode(String str, String key) {
		if (str == null || "".equals(str)) {
			return null;
		}
		try {
			return new String(Base64.getDecoder().decode(str), CHARSET_UTF8);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

	private String encode(String str, String key) {
		if (str == null || "".equals(str)) {
			return null;
		}
		try {
			return Base64.getEncoder().encodeToString(str.getBytes(CHARSET_UTF8));
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public String desgo(String in, String key, boolean type) {
		if (type) {
			return this.encode(in, key);
		} else {
			return this.decode(in, key);
		}
	}
}