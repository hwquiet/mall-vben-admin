package com.taichu.yingjiguanli.common.i18n.repository;

import com.taichu.yingjiguanli.common.i18n.entity.SysI18n;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 多语言翻译数据访问接口
 *
 * @author hwquiet
 * @since 2026-12-02
 */
@Repository
public interface SysI18nRepository extends JpaRepository<SysI18n, Long> {

    /**
     * 批量查询指定资源的翻译
     *
     * @param resourceType 资源类型
     * @param fieldName    字段名
     * @param locale       语言
     * @param resourceIds  资源ID集合
     * @return 翻译列表
     */
    @Query("""
            SELECT t FROM SysI18n t
            WHERE t.resourceType = :resourceType
            AND t.fieldName = :fieldName
            AND t.locale = :locale
            AND t.resourceId IN :resourceIds
            """)
    List<SysI18n> findTranslations(
            @Param("resourceType") String resourceType,
            @Param("fieldName") String fieldName,
            @Param("locale") String locale,
            @Param("resourceIds") Collection<Long> resourceIds);

    /**
     * 查询单个资源的翻译
     *
     * @param resourceType 资源类型
     * @param resourceId   资源ID
     * @param fieldName    字段名
     * @param locale       语言
     * @return 翻译
     */
    Optional<SysI18n> findByResourceTypeAndResourceIdAndFieldNameAndLocale(
            String resourceType, Long resourceId, String fieldName, String locale);
}
