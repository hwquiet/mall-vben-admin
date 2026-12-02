package com.taichu.yingjiguanli.common.i18n;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 多语言请求拦截器
 *
 * <p>从请求参数 lang 或请求头 Accept-Language 中解析语言，
 * 写入 {@link I18nContext}，请求结束后清理。</p>
 *
 * @author hwquiet
 * @since 2026-12-02
 */
@Component
public class I18nInterceptor implements HandlerInterceptor {

    /**
     * 请求参数中指定语言的字段名
     */
    private static final String LANG_PARAM = "lang";

    /**
     * 请求头中的语言字段名
     */
    private static final String LANG_HEADER = "Accept-Language";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String locale = request.getParameter(LANG_PARAM);
        if (!StringUtils.hasText(locale)) {
            locale = request.getHeader(LANG_HEADER);
        }
        I18nContext.setLocale(I18nContext.normalize(locale));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        I18nContext.clear();
    }
}
