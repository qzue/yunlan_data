package com.yunlan.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlan.system.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT id, username, password, real_name, phone, email, avatar, dept_id, position_name, status, "
            + "token_version, deleted "
            + "FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser selectByUsername(@Param("username") String username);
}
