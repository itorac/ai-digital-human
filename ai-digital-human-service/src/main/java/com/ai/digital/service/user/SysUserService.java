package com.ai.digital.service.user;

import com.ai.digital.dto.user.SysUserResponse;
import com.ai.digital.entity.user.SysUser;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

public interface SysUserService extends IService<SysUser> {

    /**
     * 创建账号
     *
     * @param username 用户名
     * @param password 密码
     * @param email    email
     * @return 返回SysUser
     */
    SysUser create(String username,String cnName, String password, String email);

    /**
     * 分页
     *
     * @param pageNum  页面
     * @param pageSize 条数
     * @return 返回IPage<SysUserResponse>
     */
    IPage<SysUserResponse> getPage(int pageNum, int pageSize);
}
