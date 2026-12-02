package com.taichu.yingjiguanli.common.i18n;

/**
 * 当前请求语言上下文
 *
 * <p>由 {@link I18nInterceptor} 在请求开始时写入，请求结束时清理。</p>
 *
 * @author hwquiet
 * @since 2026-12-02
 */
public final class I18nContext {

    /**
     * 默认语言 (业务表原字段内容即该语言)
     */
    public static final String DEFAULT_LOCALE = "zh-CN";

    /**
     * 英语
     */
    public static final String EN_LOCALE = "en-US";

    /**
     * 当前请求语言
     */
    private static final ThreadLocal<String> LOCALE = new ThreadLocal<>();

    private I18nContext() {
    }

    /**
     * 设置当前请求语言
     */
    public static void setLocale(String locale) {
        LOCALE.set(locale);
    }

    /**
     * 获取当前请求语言，未设置时返回默认语言
     */
    public static String getLocale() {
        String locale = LOCALE.get();
        return locale != null ? locale : DEFAULT_LOCALE;
    }

    /**
     * 清理当前请求语言
     */
    public static void clear() {
        LOCALE.remove();
    }

    /**
     * 规范化语言标识
     *
     * @param locale 原始语言标识，如 en、en-US、zh、zh-CN
     * @return 规范化后的语言标识
     */
    public static String normalize(String locale) {
        if (locale == null || locale.isBlank()) {
            return DEFAULT_LOCALE;
        }
        // Accept-Language 可能形如 "en-US,en;q=0.9"，取第一个
        String first = locale.split(",")[0].trim().toLowerCase();
        if (first.startsWith("en")) {
            return EN_LOCALE;
        }
        if (first.startsWith("zh")) {
            return DEFAULT_LOCALE;
        }
        return DEFAULT_LOCALE;
    }
}
