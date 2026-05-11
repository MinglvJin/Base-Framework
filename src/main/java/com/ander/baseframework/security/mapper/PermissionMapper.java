package com.ander.baseframework.security.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ander.baseframework.security.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.Set;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    @Select("""
            SELECT DISTINCT p.code
            FROM sys_user u
            JOIN sys_user_role ur ON u.id = ur.user_id
            JOIN sys_role_permission rp ON ur.role_id = rp.role_id
            JOIN sys_permission p ON rp.permission_id = p.id
            WHERE u.id = #{userId} AND u.enabled = true
            """)
    Set<String> selectPermissionCodesByUserId(@Param("userId") Long userId);
}
