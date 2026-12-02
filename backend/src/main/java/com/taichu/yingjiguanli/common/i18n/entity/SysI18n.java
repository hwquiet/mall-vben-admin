package com.taichu.yingjiguanli.common.i18n.entity;

import com.taichu.yingjiguanli.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.Comment;

/**
 * 多语言翻译实体
 *
 * <p>存放非默认语言(默认 zh-CN)的翻译内容，业务表原字段作为兜底。</p>
 *
 * @author hwquiet
 * @since 2026-12-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_i18n", indexes = {
        @Index(name = "idx_i18n_lookup", columnList = "resource_type,field_name,locale,resource_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_i18n",
                columnNames = {"resource_type", "resource_id", "field_name", "locale"})
})
@Comment("多语言翻译表")
public class SysI18n extends BaseEntity {

    /**
     * 资源类型 (menu/role/dept)
     */
    @Column(name = "resource_type", nullable = false, length = 50)
    @Comment("资源类型: menu/role/dept")
    private String resourceType;

    /**
     * 资源ID
     */
    @Column(name = "resource_id", nullable = false)
    @Comment("资源ID")
    private Long resourceId;

    /**
     * 字段名 (menu_name/role_name/dept_name)
     */
    @Column(name = "field_name", nullable = false, length = 50)
    @Comment("字段名: menu_name/role_name/dept_name")
    private String fieldName;

    /**
     * 语言 (zh-CN/en-US)
     */
    @Column(nullable = false, length = 20)
    @Comment("语言: zh-CN/en-US")
    private String locale;

    /**
     * 翻译内容
     */
    @Column(nullable = false, length = 2000)
    @Comment("翻译内容")
    private String content;
}
