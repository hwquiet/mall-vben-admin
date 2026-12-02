package com.taichu.yingjiguanli.common.i18n;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 多语言配置
 *
 * @author hwquiet
 * @since 2026-12-02
 */
@Configuration
@RequiredArgsConstructor
public class I18nConfig implements WebMvcConfigurer {

    private final I18nInterceptor i18nInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 必须最先执行，保证后续拦截器/异常处理能拿到当前请求语言
        registry.addInterceptor(i18nInterceptor)
                .addPathPatterns("/**")
                .order(Ordered.HIGHEST_PRECEDENCE);
    }

    /**
     * 国际化消息源
     *
     * <p>默认使用 i18n/messages.properties (中文)，英语使用 messages_en.properties。</p>
     */
    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasenames("i18n/messages");
        source.setDefaultEncoding("UTF-8");
        source.setFallbackToSystemLocale(false);
        source.setUseCodeAsDefaultMessage(true);
        return source;
    }
}
