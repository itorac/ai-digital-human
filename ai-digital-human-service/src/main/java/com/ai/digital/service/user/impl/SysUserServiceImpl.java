package com.ai.digital.service.user.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.ai.digital.common.utils.PageConverter;
import com.ai.digital.dto.user.SysUserResponse;
import com.ai.digital.mapper.primary.SysUserMapper;
import com.ai.digital.entity.user.SysUser;
import com.ai.digital.service.user.SysUserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    public SysUser create(String username,String cnName, String password, String email) {
        SysUser sysUser = new SysUser();
        sysUser.setUsername(username);
        sysUser.setPassword(password);
        sysUser.setEmail(email);
        sysUser.setCnName(cnName);
        sysUserMapper.insert(sysUser);
        return sysUser;
    }


    public IPage<SysUserResponse> getPage(int pageNum, int pageSize) {
        IPage<SysUser> page = new Page<>(pageNum, pageSize);
        IPage<SysUser> sysUserIPage = sysUserMapper.selectPage(page, new QueryWrapper<>());
        return PageConverter.convert(sysUserIPage, SysUserResponse.class);
    }


    /**
     * @param sourcePage 参数
     * @return 返回IPage
     */
    private IPage<SysUserResponse> convertPage(IPage<SysUser> sourcePage) {
        IPage<SysUserResponse> targetPage = new Page<>();
        targetPage.setCurrent(sourcePage.getCurrent());
        targetPage.setSize(sourcePage.getSize());
        targetPage.setTotal(sourcePage.getTotal());
        // 先批量拷贝 List
        List<SysUserResponse> records = BeanUtil.copyToList(
                sourcePage.getRecords(),  // 源 List
                SysUserResponse.class,    // 目标类
                CopyOptions.create().ignoreError()
        );
        // 再格式化时间字段
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        IntStream.range(0, records.size()).forEach(i -> {
            SysUser src = sourcePage.getRecords().get(i);
            SysUserResponse dest = records.get(i);
            if (src.getCreatedAt() != null) dest.setCreatedAt(src.getCreatedAt().format(formatter));
            if (src.getUpdatedAt() != null) dest.setUpdatedAt(src.getUpdatedAt().format(formatter));
        });
        targetPage.setRecords(records);
        return targetPage;
    }
}
