package com.taichu.yingjiguanli.common.i18n;

import com.taichu.yingjiguanli.common.i18n.entity.SysI18n;
import com.taichu.yingjiguanli.common.i18n.repository.SysI18nRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 多语言翻译服务
 *
 * <p>默认语言(zh-CN)直接使用业务表原字段，非默认语言从 sys_i18n 查询，
 * 查询不到时回退到原字段。</p>
 *
 * @author hwquiet
 * @since 2026-12-02
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class I18nService {

    /** 资源类型：菜单 */
    public static final String RESOURCE_MENU = "menu";
    /** 菜单名称字段 */
    public static final String FIELD_MENU_NAME = "menu_name";

    /** 资源类型：角色 */
    public static final String RESOURCE_ROLE = "role";
    /** 角色名称字段 */
    public static final String FIELD_ROLE_NAME = "role_name";

    /** 资源类型：部门 */
    public static final String RESOURCE_DEPT = "dept";
    /** 部门名称字段 */
    public static final String FIELD_DEPT_NAME = "dept_name";

    private final SysI18nRepository i18nRepository;
    private final MessageSource messageSource;

    /**
     * 获取当前请求语言
     */
    public String getCurrentLocale() {
        return I18nContext.getLocale();
    }

    /**
     * 获取国际化消息
     *
     * @param code           消息键
     * @param defaultMessage 消息键不存在时的兜底内容
     * @param args           消息参数
     * @return 当前语言下的消息
     */
    public String getMessage(String code, String defaultMessage, Object... args) {
        return messageSource.getMessage(code, args, defaultMessage, currentLocale());
    }

    /**
     * 解析可能形如 "{code}" 的注解消息
     *
     * <p>用于参数校验注解 message 中填写的国际化消息键。</p>
     *
     * @param message 原始消息
     * @return 解析后的消息
     */
    public String resolveMessage(String message) {
        if (StringUtils.hasText(message) && message.startsWith("{") && message.endsWith("}")) {
            String code = message.substring(1, message.length() - 1);
            return getMessage(code, message);
        }
        return message;
    }

    /**
     * 当前请求语言对应的 Java Locale
     */
    private Locale currentLocale() {
        return Locale.forLanguageTag(I18nContext.getLocale());
    }

    /**
     * 批量获取翻译
     *
     * @param resourceType 资源类型
     * @param fieldName    字段名
     * @param resourceIds  资源ID集合
     * @return 资源ID -> 翻译内容
     */
    public Map<Long, String> getTranslations(String resourceType, String fieldName,
                                             Collection<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return Collections.emptyMap();
        }

        String locale = I18nContext.getLocale();
        // 默认语言直接使用业务表原字段，无需查询翻译表
        if (I18nContext.DEFAULT_LOCALE.equals(locale)) {
            return Collections.emptyMap();
        }

        return i18nRepository.findTranslations(
                        resourceType, fieldName, locale, new LinkedHashSet<>(resourceIds))
                .stream()
                .collect(Collectors.toMap(
                        SysI18n::getResourceId,
                        SysI18n::getContent,
                        (first, second) -> first));
    }

    /**
     * 获取单个翻译，未找到时返回兜底值
     *
     * @param resourceType 资源类型
     * @param resourceId   资源ID
     * @param fieldName    字段名
     * @param fallback     兜底值 (业务表原字段)
     * @return 当前语言下的内容
     */
    public String translate(String resourceType, Long resourceId, String fieldName, String fallback) {
        if (resourceId == null || !StringUtils.hasText(fallback)) {
            return fallback;
        }

        String locale = I18nContext.getLocale();
        if (I18nContext.DEFAULT_LOCALE.equals(locale)) {
            return fallback;
        }

        return i18nRepository
                .findByResourceTypeAndResourceIdAndFieldNameAndLocale(
                        resourceType, resourceId, fieldName, locale)
                .map(SysI18n::getContent)
                .filter(StringUtils::hasText)
                .orElse(fallback);
    }
}
