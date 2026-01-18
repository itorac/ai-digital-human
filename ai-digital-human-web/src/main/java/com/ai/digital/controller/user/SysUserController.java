package com.ai.digital.controller.user;

import cn.hutool.core.bean.BeanUtil;
import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.common.utils.MD5;
import com.ai.digital.common.utils.PageConverter;
import com.ai.digital.dto.user.SysUserRequest;
import com.ai.digital.dto.user.SysUserResponse;
import com.ai.digital.entity.user.SysUser;
import com.ai.digital.service.user.SysUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;


    // 初始化测试数据
    @GetMapping("/init")
    public ResultResponse<String> initData(@RequestParam(defaultValue = "10000") int max) {
        List<SysUser> insertList = Lists.newArrayList();
        for (int i = 1; i <= max; i++) {
            String username = "user" + i;
            SysUser tempUser = sysUserService.getOne(Wrappers.lambdaQuery(SysUser.class).eq(SysUser::getUsername, username), false);
            if (tempUser == null) {
                tempUser = new SysUser();
                tempUser.setUsername(username);
                tempUser.setCnName(username);
                tempUser.setPassword(MD5.md5("user" + i, tempUser.getUsername()));
                tempUser.setEmail("user" + i + "@sina.com");
                insertList.add(tempUser);
            }
        }
        List<List<SysUser>> partitions = Lists.partition(insertList, 500);
        partitions.forEach(x -> {
            sysUserService.saveBatch(x);
        });
        log.info("数据初始化成功,一共初始化了{}条用户数据", max);
        return ResultResponse.success("数据初始化成功,一共初始化了" + max + "条用户数据");
    }


    /**
     * 创建账号
     *
     * @param sysUserRequest 用户
     * @return Result<SysUser>
     */
    @PostMapping("/create")
    public ResultResponse<SysUser> create(@RequestBody SysUserRequest sysUserRequest) {
        SysUser tempUser = sysUserService.getOne(Wrappers.lambdaQuery(SysUser.class).eq(SysUser::getUsername, sysUserRequest.getUsername()), false);
        if (tempUser != null) {
            log.warn("{}已经存在,请换个账号", sysUserRequest.getUsername());
            return ResultResponse.fail(sysUserRequest.getUsername() + "已经存在,请换个账号");
        }
        SysUser querySysUser = sysUserService.create(sysUserRequest.getUsername(), sysUserRequest.getCnName(), MD5.md5(sysUserRequest.getPassword(), sysUserRequest.getUsername()), sysUserRequest.getEmail()); // MyBatis-Plus 内置方法
        return ResultResponse.success(querySysUser);
    }

    /**
     * 更新
     *
     * @param sysUserRequest 用户
     * @return 返回boolean
     */
    @PostMapping("/update")
    public ResultResponse<Boolean> update(@RequestBody SysUserRequest sysUserRequest) {
        if (sysUserRequest == null || sysUserRequest.getId() == null) {
            log.warn("参数异常,请检查!");
            return ResultResponse.fail("参数异常,请检查!");
        }
        SysUser tempUser = sysUserService.getById(sysUserRequest.getId());
        if (tempUser == null) {
            log.warn("{}不存在,请换个账号!", sysUserRequest.getUsername());
            return ResultResponse.fail(sysUserRequest.getUsername() + "不存在,请换个账号!");
        }
        SysUser updateUser = new SysUser();
        updateUser.setCnName(sysUserRequest.getCnName());
        updateUser.setEmail(sysUserRequest.getEmail());
        updateUser.setId(sysUserRequest.getId());
        return ResultResponse.success(sysUserService.updateById(updateUser));
    }


    /**
     * @param id 参数
     * @return SysUser
     */
    @GetMapping("/id/{id}")
    public ResultResponse<SysUserResponse> get(@PathVariable Long id) {
        SysUser sysUser = sysUserService.getById(id);
        SysUserResponse sysUserResponse = BeanUtil.copyProperties(sysUser, SysUserResponse.class);
        sysUserResponse.setCreatedAt(sysUser.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        sysUserResponse.setUpdatedAt(sysUser.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return ResultResponse.success(sysUserResponse);
    }


    // 简单分页（全表）
    @GetMapping("/getPage")
    public ResultResponse<IPage<SysUserResponse>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResultResponse.success(sysUserService.getPage(page, size));
    }

    // 简单分页（全表）
    @GetMapping("/page")
    public ResultResponse<Page<SysUserResponse>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        Page<SysUser> pageParam = new Page<>(page, size);
        return ResultResponse.success(PageConverter.convert(sysUserService.page(pageParam), SysUserResponse.class));
    }

    // 分页 + 条件查询
    @GetMapping("/search")
    public ResultResponse<Page<SysUserResponse>> searchPage(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String username) {
        Page<SysUser> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.lambdaQuery(SysUser.class)
                .like(StringUtils.hasText(username), SysUser::getUsername, username)
                .orderByAsc(SysUser::getId);
        return ResultResponse.success(PageConverter.convert(sysUserService.page(pageParam, wrapper), SysUserResponse.class));
    }

}
