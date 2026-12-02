package com.taichu.yingjiguanli.modules.sys.service.impl;

import com.taichu.yingjiguanli.common.BusinessException;
import com.taichu.yingjiguanli.common.i18n.I18nService;
import com.taichu.yingjiguanli.modules.sys.dto.*;
import com.taichu.yingjiguanli.modules.sys.entity.SysDept;
import com.taichu.yingjiguanli.modules.sys.entity.SysMenu;
import com.taichu.yingjiguanli.modules.sys.entity.SysRole;
import com.taichu.yingjiguanli.modules.sys.repository.SysDeptRepository;
import com.taichu.yingjiguanli.modules.sys.repository.SysMenuRepository;
import com.taichu.yingjiguanli.modules.sys.repository.SysRoleRepository;
import com.taichu.yingjiguanli.modules.sys.service.SysRoleService;
import com.taichu.yingjiguanli.modules.sys.vo.RoleVO;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 *
 * @author CX
 * @since 2026-01-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleRepository roleRepository;
    private final SysMenuRepository menuRepository;
    private final SysDeptRepository deptRepository;
    private final I18nService i18nService;

    @Override
    @Transactional
    public RoleVO create(RoleCreateDTO dto) {
        log.info("创建角色: roleCode={}", dto.getRoleCode());

        // 检查角色编码是否已存在
        if (roleRepository.existsByRoleCodeAndDelFlag(dto.getRoleCode(), 0)) {
            throw new BusinessException("error.role.code-exists");
        }

        // 创建角色实体
        SysRole role = new SysRole();
        role.setRoleName(dto.getRoleName());
        role.setRoleCode(dto.getRoleCode());
        role.setDataScope(dto.getDataScope() != null ? dto.getDataScope() : 1);
        role.setSort(dto.getSort() != null ? dto.getSort() : 0);
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        role.setRemark(dto.getRemark());
        role.setDelFlag(0);

        // 设置菜单 (自动补全上级目录/菜单，避免只分配按钮权限时菜单树断裂)
        if (dto.getMenuIds() != null && !dto.getMenuIds().isEmpty()) {
            role.setMenus(resolveMenusWithAncestors(dto.getMenuIds()));
        }

        // 设置数据权限部门 (自定义模式)
        if (dto.getDataScope() != null && dto.getDataScope() == 5
                && dto.getDeptIds() != null && !dto.getDeptIds().isEmpty()) {
            Set<SysDept> depts = new HashSet<>(deptRepository.findAllById(dto.getDeptIds()));
            role.setDepts(depts);
        }

        // 保存角色
        SysRole savedRole = roleRepository.save(role);
        log.info("角色创建成功: id={}", savedRole.getId());

        return convertToVO(savedRole);
    }

    @Override
    @Transactional
    public RoleVO update(Long id, RoleUpdateDTO dto) {
        log.info("更新角色: id={}", id);

        // 查找角色
        SysRole role = roleRepository.findById(id)
                .filter(r -> r.getDelFlag() == 0)
                .orElseThrow(() -> new BusinessException(404, "error.role.not-found"));

        // 禁止修改 admin 角色编码
        if ("admin".equals(role.getRoleCode())) {
            log.warn("尝试修改管理员角色: id={}", id);
        }

        // 更新属性
        if (StringUtils.hasText(dto.getRoleName())) {
            role.setRoleName(dto.getRoleName());
        }
        if (dto.getDataScope() != null) {
            role.setDataScope(dto.getDataScope());
        }
        if (dto.getSort() != null) {
            role.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            role.setStatus(dto.getStatus());
        }
        if (dto.getRemark() != null) {
            role.setRemark(dto.getRemark());
        }

        // 更新菜单 (自动补全上级目录/菜单，避免只分配按钮权限时菜单树断裂)
        if (dto.getMenuIds() != null) {
            role.setMenus(resolveMenusWithAncestors(dto.getMenuIds()));
        }

        // 更新数据权限部门
        if (dto.getDeptIds() != null) {
            if (dto.getDataScope() != null && dto.getDataScope() == 5) {
                Set<SysDept> depts = new HashSet<>(deptRepository.findAllById(dto.getDeptIds()));
                role.setDepts(depts);
            } else {
                role.setDepts(new HashSet<>());
            }
        }

        // 保存角色
        SysRole savedRole = roleRepository.save(role);
        log.info("角色更新成功: id={}", id);

        return convertToVO(savedRole);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("删除角色: id={}", id);

        // 检查角色是否存在
        SysRole role = roleRepository.findById(id)
                .filter(r -> r.getDelFlag() == 0)
                .orElseThrow(() -> new BusinessException(404, "error.role.not-found"));

        // 禁止删除 admin 角色
        if ("admin".equals(role.getRoleCode())) {
            throw new BusinessException("error.role.admin-delete");
        }

        // 软删除
        roleRepository.softDelete(id);
        log.info("角色删除成功: id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoleVO> findById(Long id) {
        return roleRepository.findById(id)
                .filter(r -> r.getDelFlag() == 0)
                .map(role -> {
                    // 详情页需要包含关联数据
                    RoleVO vo = convertToVO(role, true);
                    vo.setRoleName(i18nService.translate(
                            I18nService.RESOURCE_ROLE, role.getId(),
                            I18nService.FIELD_ROLE_NAME, role.getRoleName()));
                    return vo;
                });
    }

    @Override
    public Page<RoleVO> findPage(RoleQueryDTO query) {
        log.info("分页查询角色: {}", query);

        // 构建查询条件
        Specification<SysRole> spec = (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 未删除
            predicates.add(cb.equal(root.get("delFlag"), 0));

            // 角色名称模糊搜索
            if (StringUtils.hasText(query.getRoleName())) {
                predicates.add(cb.like(root.get("roleName"), "%" + query.getRoleName() + "%"));
            }

            // 角色编码模糊搜索
            if (StringUtils.hasText(query.getRoleCode())) {
                predicates.add(cb.like(root.get("roleCode"), "%" + query.getRoleCode() + "%"));
            }

            // 状态筛选
            if (query.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), query.getStatus()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 分页查询
        PageRequest pageRequest = PageRequest.of(
                query.getPage() != null ? query.getPage() : 0,
                query.getSize() != null ? query.getSize() : 10,
                Sort.by(Sort.Direction.ASC, "sort")
        );

        Page<SysRole> page = roleRepository.findAll(spec, pageRequest);

        // 批量加载角色名称翻译
        Map<Long, String> translations = loadRoleNameTranslations(page.getContent());

        return page.map(role -> {
            RoleVO vo = convertToVO(role);
            vo.setRoleName(translations.getOrDefault(role.getId(), role.getRoleName()));
            return vo;
        });
    }

    @Override
    public List<RoleVO> findAll() {
        List<SysRole> roles = roleRepository.findByDelFlagOrderBySortAsc(0);

        // 批量加载角色名称翻译
        Map<Long, String> translations = loadRoleNameTranslations(roles);

        return roles.stream()
                .map(role -> {
                    RoleVO vo = convertToVO(role);
                    vo.setRoleName(translations.getOrDefault(role.getId(), role.getRoleName()));
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 批量加载角色名称翻译
     *
     * @param roles 角色列表
     * @return 角色ID -> 当前语言下的名称
     */
    private Map<Long, String> loadRoleNameTranslations(List<SysRole> roles) {
        return i18nService.getTranslations(
                I18nService.RESOURCE_ROLE,
                I18nService.FIELD_ROLE_NAME,
                roles.stream().map(SysRole::getId).collect(Collectors.toList()));
    }

    @Override
    @Transactional
    public void assignMenus(Long id, RoleMenuDTO dto) {
        log.info("分配角色菜单: id={}, menuIds={}", id, dto.getMenuIds());

        // 查找角色
        SysRole role = roleRepository.findById(id)
                .filter(r -> r.getDelFlag() == 0)
                .orElseThrow(() -> new BusinessException(404, "error.role.not-found"));

        // 获取菜单 (自动补全上级目录/菜单，避免只分配按钮权限时菜单树断裂)
        Set<SysMenu> menus = resolveMenusWithAncestors(dto.getMenuIds());

        // 更新角色菜单
        role.setMenus(menus);
        roleRepository.save(role);
        log.info("角色菜单分配成功: id={}", id);
    }

    @Override
    @Transactional
    public void setDataScope(Long id, RoleDataScopeDTO dto) {
        log.info("设置角色数据权限: id={}, dataScope={}", id, dto.getDataScope());

        // 查找角色
        SysRole role = roleRepository.findById(id)
                .filter(r -> r.getDelFlag() == 0)
                .orElseThrow(() -> new BusinessException(404, "error.role.not-found"));

        // 设置数据权限范围
        role.setDataScope(dto.getDataScope());

        // 设置自定义部门
        if (dto.getDataScope() == 5) {
            if (dto.getDeptIds() != null && !dto.getDeptIds().isEmpty()) {
                Set<SysDept> depts = new HashSet<>(deptRepository.findAllById(dto.getDeptIds()));
                role.setDepts(depts);
            }
        } else {
            // 非自定义模式，清空部门
            role.setDepts(new HashSet<>());
        }

        roleRepository.save(role);
        log.info("角色数据权限设置成功: id={}", id);
    }

    @Override
    public List<String> findRoleCodesByUserId(Long userId) {
        return roleRepository.findRoleCodesByUserId(userId);
    }

    @Override
    public List<SysRole> findRolesByUserId(Long userId) {
        return roleRepository.findRolesByUserId(userId);
    }

    /**
     * 解析菜单集合，并自动补全所有上级目录/菜单
     *
     * <p>权限树中勾选按钮时会同时提交按钮ID，若仅保存按钮而不保存其上级菜单，
     * 用户登录后无法构建出完整菜单树，会导致整个页面菜单丢失。
     * 因此保存角色菜单时统一向上补齐父级链路。</p>
     *
     * @param menuIds 提交的菜单ID列表
     * @return 包含所有上级菜单的菜单集合
     */
    private Set<SysMenu> resolveMenusWithAncestors(List<Long> menuIds) {
        if (menuIds == null || menuIds.isEmpty()) {
            return new HashSet<>();
        }

        // 查询直接分配的菜单
        Set<SysMenu> menus = new HashSet<>(menuRepository.findAllById(menuIds));
        Set<Long> visitedIds = menus.stream()
                .map(SysMenu::getId)
                .collect(Collectors.toSet());

        // 逐级向上补全父菜单，直到顶级菜单 (parentId = 0)
        Deque<SysMenu> queue = new ArrayDeque<>(menus);
        while (!queue.isEmpty()) {
            SysMenu menu = queue.poll();
            Long parentId = menu.getParentId();

            // parentId 为 0 表示已到顶级，visitedIds 用于避免重复处理
            if (parentId == null || parentId == 0L || !visitedIds.add(parentId)) {
                continue;
            }

            menuRepository.findById(parentId).ifPresent(parent -> {
                menus.add(parent);
                queue.add(parent);
            });
        }

        return menus;
    }

    /**
     * 将角色实体转换为视图对象 (不包含关联数据，用于列表查询)
     *
     * @param role 角色实体
     * @return 角色视图对象
     */
    private RoleVO convertToVO(SysRole role) {
        return convertToVO(role, false);
    }

    /**
     * 将角色实体转换为视图对象
     *
     * @param role            角色实体
     * @param includeRelation 是否包含关联数据 (菜单、部门)
     * @return 角色视图对象
     */
    private RoleVO convertToVO(SysRole role, boolean includeRelation) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setRoleName(role.getRoleName());
        vo.setRoleCode(role.getRoleCode());
        vo.setDataScope(role.getDataScope());
        vo.setDataScopeDesc(RoleVO.getDataScopeDesc(role.getDataScope()));
        vo.setSort(role.getSort());
        vo.setStatus(role.getStatus());
        vo.setRemark(role.getRemark());
        vo.setCreatedAt(role.getCreateTime());
        vo.setUpdatedAt(role.getUpdateTime());

        // 设置关联数据 (仅在需要时获取，避免懒加载异常)
        if (includeRelation) {
            // 设置菜单ID列表
            if (role.getMenus() != null && !role.getMenus().isEmpty()) {
                List<Long> menuIds = role.getMenus().stream()
                        .map(SysMenu::getId)
                        .collect(Collectors.toList());
                vo.setMenuIds(menuIds);
            } else {
                vo.setMenuIds(Collections.emptyList());
            }

            // 设置部门ID列表
            if (role.getDepts() != null && !role.getDepts().isEmpty()) {
                List<Long> deptIds = role.getDepts().stream()
                        .map(SysDept::getId)
                        .collect(Collectors.toList());
                vo.setDeptIds(deptIds);
            } else {
                vo.setDeptIds(Collections.emptyList());
            }
        } else {
            vo.setMenuIds(Collections.emptyList());
            vo.setDeptIds(Collections.emptyList());
        }

        return vo;
    }
}
