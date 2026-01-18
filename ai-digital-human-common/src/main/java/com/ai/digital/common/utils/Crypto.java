package com.ai.digital.common.utils;
public interface Crypto {

	static final int KEY_SIZE = 256; // 256 bits for AES

	String desgo(String in, String key, boolean type);

	/**
	 * UTF-8编码
	 */
	public static final String CHARSET_UTF8 = "UTF-8";

	/**
	 * GBK编码
	 */
	public static final String CHARSET_GBK = "GBK";

	/**
	 * ISO-8859-1编码
	 */
	public static final String CHARSET_ISO8858_1 = "ISO-8859-1";

	/**
	 * GB2312编码
	 */
	public static final String CHARSET_GB2312 = "GB2312";

	/**
	 * 加密
	 */
	public static final boolean ENCRYPT = true;

	/**
	 * 解密
	 */
	public static final boolean DECRYPT = false;

}

	