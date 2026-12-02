package com.taichu.yingjiguanli.modules.sys.service.impl;

import com.taichu.yingjiguanli.common.BusinessException;
import com.taichu.yingjiguanli.common.datascope.DataScopeHelper;
import com.taichu.yingjiguanli.common.i18n.I18nService;
import com.taichu.yingjiguanli.modules.sys.dto.*;
import com.taichu.yingjiguanli.modules.sys.entity.SysDept;
import com.taichu.yingjiguanli.modules.sys.entity.SysRole;
import com.taichu.yingjiguanli.modules.sys.entity.SysUser;
import com.taichu.yingjiguanli.modules.sys.repository.SysDeptRepository;
import com.taichu.yingjiguanli.modules.sys.repository.SysRoleRepository;
import com.taichu.yingjiguanli.modules.sys.repository.SysUserRepository;
import com.taichu.yingjiguanli.modules.sys.service.SysUserService;
import com.taichu.yingjiguanli.modules.sys.vo.UserVO;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 *
 * @author CX
 * @since 2026-01-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final SysDeptRepository deptRepository;
    private final PasswordEncoder passwordEncoder;
    private final DataScopeHelper dataScopeHelper;
    private final I18nService i18nService;

    @Override
    @Transactional
    public UserVO create(UserCreateDTO dto) {
        log.info("创建用户: username={}", dto.getUsername());

        // 检查用户名是否已存在
        if (userRepository.existsByUsernameAndDelFlag(dto.getUsername(), 0)) {
            throw new BusinessException("error.user.username-exists");
        }

        // 创建用户实体
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setAvatar(dto.getAvatar());
        user.setDeptId(dto.getDeptId());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        user.setDelFlag(0);

        // 设置角色
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            Set<SysRole> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));
            user.setRoles(roles);
        }

        // 保存用户
        SysUser savedUser = userRepository.save(user);
        log.info("用户创建成功: id={}", savedUser.getId());

        return convertToVO(savedUser);
    }

    @Override
    @Transactional
    public UserVO update(Long id, UserUpdateDTO dto) {
        log.info("更新用户: id={}", id);

        // 查找当前用户有权操作的用户
        SysUser user = findAccessibleUser(id)
                .orElseThrow(() -> new BusinessException(404, "error.user.not-found"));

        // 更新属性
        if (StringUtils.hasText(dto.getRealName())) {
            user.setRealName(dto.getRealName());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }
        if (dto.getDeptId() != null) {
            user.setDeptId(dto.getDeptId());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }

        // 更新角色
        if (dto.getRoleIds() != null) {
            Set<SysRole> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));
            user.setRoles(roles);
        }

        // 保存用户
        SysUser savedUser = userRepository.save(user);
        log.info("用户更新成功: id={}", id);

        return convertToVO(savedUser);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("删除用户: id={}", id);

        // 检查用户是否存在且在当前用户数据权限范围内
        SysUser user = findAccessibleUser(id)
                .orElseThrow(() -> new BusinessException(404, "error.user.not-found"));

        // 禁止删除 admin 用户
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("error.user.admin-delete");
        }

        // 软删除
        userRepository.softDelete(id);
        log.info("用户删除成功: id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserVO> findById(Long id) {
        // 详情查询与列表查询使用同一套数据权限条件，
        // 防止用户绕过列表直接按 ID 越权读取部门外/他人数据
        return findAccessibleUser(id)
                .map(user -> convertToVO(user, true));  // 详情页需要包含角色数据
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserVO> findPage(UserQueryDTO query) {
        log.info("分页查询用户: {}", query);

        // 构建查询条件
        Specification<SysUser> spec = (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 未删除
            predicates.add(cb.equal(root.get("delFlag"), 0));

            // 用户名模糊搜索
            if (StringUtils.hasText(query.getUsername())) {
                predicates.add(cb.like(root.get("username"), "%" + query.getUsername() + "%"));
            }

            // 真实姓名模糊搜索
            if (StringUtils.hasText(query.getRealName())) {
                predicates.add(cb.like(root.get("realName"), "%" + query.getRealName() + "%"));
            }

            // 手机号模糊搜索
            if (StringUtils.hasText(query.getPhone())) {
                predicates.add(cb.like(root.get("phone"), "%" + query.getPhone() + "%"));
            }

            // 部门筛选
            if (query.getDeptId() != null) {
                predicates.add(cb.equal(root.get("deptId"), query.getDeptId()));
            }

            // 状态筛选
            if (query.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), query.getStatus()));
            }

            // 数据权限过滤
            Predicate dataScopePredicate = dataScopeHelper.buildDataScopePredicate(
                    root, cb, "deptId", "id");
            if (dataScopePredicate != null) {
                predicates.add(dataScopePredicate);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 分页查询
        PageRequest pageRequest = PageRequest.of(
                query.getPage() != null ? query.getPage() : 0,
                query.getSize() != null ? query.getSize() : 10,
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Page<SysUser> page = userRepository.findAll(spec, pageRequest);

        // 列表页也需要返回用户角色，用于展示角色列和编辑回显
        return page.map(user -> convertToVO(user, true));
    }

    @Override
    @Transactional
    public void resetPassword(Long id, ResetPasswordDTO dto) {
        log.info("重置用户密码: id={}", id);

        // 检查用户是否存在且在当前用户数据权限范围内
        findAccessibleUser(id)
                .orElseThrow(() -> new BusinessException(404, "error.user.not-found"));

        // 加密新密码
        String encodedPassword = passwordEncoder.encode(dto.getNewPassword());

        // 更新密码
        userRepository.updatePassword(id, encodedPassword);
        log.info("用户密码重置成功: id={}", id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, UserStatusDTO dto) {
        log.info("更新用户状态: id={}, status={}", id, dto.getStatus());

        // 检查用户是否存在且在当前用户数据权限范围内
        SysUser user = findAccessibleUser(id)
                .orElseThrow(() -> new BusinessException(404, "error.user.not-found"));

        // 禁止禁用 admin 用户
        if ("admin".equals(user.getUsername()) && dto.getStatus() == 0) {
            throw new BusinessException("error.user.admin-disable");
        }

        // 更新状态
        userRepository.updateStatus(id, dto.getStatus());
        log.info("用户状态更新成功: id={}, status={}", id, dto.getStatus());
    }

    @Override
    @Transactional
    public void assignRoles(Long id, UserRoleDTO dto) {
        log.info("分配用户角色: id={}, roleIds={}", id, dto.getRoleIds());

        // 查找当前用户有权操作的用户
        SysUser user = findAccessibleUser(id)
                .orElseThrow(() -> new BusinessException(404, "error.user.not-found"));

        // 获取角色
        Set<SysRole> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));

        // 验证所有角色都存在
        if (roles.size() != dto.getRoleIds().size()) {
            throw new BusinessException("error.user.roles-part-not-found");
        }

        // 更新用户角色
        user.setRoles(roles);
        userRepository.save(user);
        log.info("用户角色分配成功: id={}", id);
    }

    /**
     * 查找当前用户有权访问的用户
     *
     * <p>按 ID 查询时统一附加数据权限条件，与列表查询共用同一套规则
     * (全部数据 / 本部门 / 本部门及下级 / 仅本人 / 自定义部门)。
     * 查不到即代表用户不存在或无权限，调用方按 404 处理，避免泄露数据是否存在。</p>
     *
     * @param id 目标用户ID
     * @return 有权限访问的用户
     */
    private Optional<SysUser> findAccessibleUser(Long id) {
        Specification<SysUser> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("id"), id));
            predicates.add(cb.equal(root.get("delFlag"), 0));

            Predicate dataScopePredicate = dataScopeHelper.buildDataScopePredicate(
                    root, cb, "deptId", "id");
            if (dataScopePredicate != null) {
                predicates.add(dataScopePredicate);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return userRepository.findOne(spec);
    }

    @Override
    public Optional<SysUser> findByUsername(String username) {
        return userRepository.findByUsernameAndDelFlag(username, 0);
    }

    /**
     * 将用户实体转换为视图对象 (不包含角色关联，用于列表查询)
     *
     * @param user 用户实体
     * @return 用户视图对象
     */
    private UserVO convertToVO(SysUser user) {
        return convertToVO(user, false);
    }

    /**
     * 将用户实体转换为视图对象
     *
     * @param user            用户实体
     * @param includeRelation 是否包含关联数据 (角色)
     * @return 用户视图对象
     */
    private UserVO convertToVO(SysUser user, boolean includeRelation) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setDeptId(user.getDeptId());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreateTime());
        vo.setUpdatedAt(user.getUpdateTime());

        // 设置部门名称 (按当前语言翻译)
        if (user.getDeptId() != null) {
            deptRepository.findById(user.getDeptId())
                    .ifPresent(dept -> vo.setDeptName(i18nService.translate(
                            I18nService.RESOURCE_DEPT, dept.getId(),
                            I18nService.FIELD_DEPT_NAME, dept.getDeptName())));
        }

        // 设置角色列表 (仅在需要时获取，避免懒加载异常)
        if (includeRelation) {
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                List<UserVO.RoleVO> roleVOs = user.getRoles().stream()
                        .map(role -> {
                            UserVO.RoleVO roleVO = new UserVO.RoleVO();
                            roleVO.setId(role.getId());
                            roleVO.setRoleName(i18nService.translate(
                                    I18nService.RESOURCE_ROLE, role.getId(),
                                    I18nService.FIELD_ROLE_NAME, role.getRoleName()));
                            roleVO.setRoleCode(role.getRoleCode());
                            return roleVO;
                        })
                        .collect(Collectors.toList());
                vo.setRoles(roleVOs);
            } else {
                vo.setRoles(Collections.emptyList());
            }
        } else {
            vo.setRoles(Collections.emptyList());
        }

        return vo;
    }
}
