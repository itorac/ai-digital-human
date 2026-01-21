package com.ai.digital.common.constants;

public class Constants {

    public static final String SUCCESS = "success";


    /**
     * 成功标记
     */
    public static final Integer HTTP_SUCCESS = 200;

    /**
     * 失败标记
     */
    public static final Integer HTTP_FAIL = 500;


    /**
     * 当前登录系统的用户信息 及用户所属的医院
     */
    public static final String SUBJECT = "subject";

    /**
     * jwt 医院与用户id的分隔符
     */
    public static final String SPLIT_STRING = "卍卍";


    /**
     * jwt adh登录来源的 标识符
     */
    public static final String SOURCEMODE_ADH = "adh";


    /**
     * subject
     */
    public static final String CURRENTUSERINFO = "subject";


    /**
     * 存放Authorization的header字段
     */
    public static final String AUTHORIZATION = "token";

    /**
     * session存储当前登录用户字段名
     */
    public static final String CURRENT_USER = "CURRENT_USER";


    /**
     * 当前用户键前缀 例：currUser:12
     */
    public static final String CURRENTUSER_KEY_PREFIX = "currUser:";

    /**
     * 当前用户可以访问的url资源键前缀 例：currUserResource:12
     */
    public static final String CURRENTUSER_RESOURCE_PREFIX = "currUserResource:";


    /**
     * 默认分页参数：起始数据条数
     */
    public static final String DEFAULT_PAGE_START = "offset";

    /**
     * 默认分页参数：页条数大小
     */
    public static final String DEFAULT_PAGE_LIMIT = "limit";

    /**
     * 默认返回前端分页数据集合属性标识
     */
    public static final String DEFAULT_READER_ROOT = "rows";

    /**
     * 默认返回前端分页总条数属性标识
     */
    public static final String DEFAULT_READER_TOTALPROPERTY = "total";

    /**
     * ExtJs JsonReader root 属性名
     */
    public static final String EXT_READER_ROOT = "result";

    /**
     * ExtJs JsonReader totalProperty 属性名
     */
    public static final String EXT_READER_TOTALPROPERTY = "pageCount";

    /**
     * EasyUI JsonReader root 属性名
     */
    public static final String EASYUI_READER_ROOT = "rows";

    /**
     * EasyUI JsonReader totalProperty 属性名
     */
    public static final String EASYUI_READER_TOTALPROPERTY = "total";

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

    /**
     * 读操作
     */
    public static final int READ = 0;

    /**
     * 写操作
     */
    public static final int WRITE = 1;

    /**
     * 导出文件类型-PDF
     */
    public static final String EXPORT_TYPE_PDF = "pdf";

    /**
     * 导出文件类型-HTML
     */
    public static final String EXPORT_TYPE_HTML = "html";

    /**
     * 导出文件类型-EXCEL
     */
    public static final String EXPORT_TYPE_EXCEL = "excel";

    /**
     * 导出文件类型-WORD
     */
    public static final String EXPORT_TYPE_WORD = "word";

    /**
     * 导出文件类型-PPT
     */
    public static final String EXPORT_TYPE_PPT = "ppt";

    /**
     * Web工程内Session在线用户
     */
    public static final String WEB_RTUSER = "rtUser";

    /**
     * username
     */
    public static final String USERNAME = "username";

    /**
     * password
     */
    public static final String PASSWORD = "password";
}

	