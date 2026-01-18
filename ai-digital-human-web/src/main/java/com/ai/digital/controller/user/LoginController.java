package com.ai.digital.controller.user;
import cn.hutool.core.bean.BeanUtil;
import com.ai.digital.common.constants.Constants;
import com.ai.digital.common.exception.BusinessException;
import com.ai.digital.common.redis.RedisService;
import com.ai.digital.common.response.CurrentSysUserPojo;
import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.common.utils.*;
import com.ai.digital.dto.user.SysUserRequest;
import com.ai.digital.entity.user.SysUser;
import com.ai.digital.service.user.SysUserService;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Slf4j
@RestController
@RequestMapping("/user")
public class LoginController {

    @Autowired
    private LoginUtils loginUtils;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private RedisService redisService;


    /**
     * 滑块图片验证
     */
    @RequestMapping("/slide")
    public ResultResponse<?> getSlide() {

        if (loginUtils.getAuthCaptchaPath() == null) {
            throw new BusinessException("系统异常");
        }
        Random random = new Random();
        int num = random.nextInt(404 + 1);
        String imagePath = loginUtils.getAuthCaptchaPath() + num + ".png";
        log.info(" 获取图片验证码，图片路径为{}", imagePath);
        Captcha captcha = CaptchaUtil.createCaptcha(imagePath);
        if (captcha == null) {
            throw new BusinessException("验证码错误");
        }
        // 生成注册token
        String captchaToken = captcha.getCaptchaToken();
        // redis中保存x偏移量，保存时间5分钟
        redisService.set(captchaToken, captcha.getX(), loginUtils.getExTime());
        captcha.setX(null);
        return ResultResponse.success(captcha);
    }

    /**
     * 登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 返回Result<Boolean>
     */
    @PostMapping("/login")
    public ResultResponse<Map<String, Object>> login(@RequestParam String username, @RequestParam String password) {

        SysUser tempUser = sysUserService.getOne(Wrappers.lambdaQuery(SysUser.class).eq(SysUser::getUsername, username), false);
        if (tempUser == null) {
            log.warn("{}账号不存在,请注册！", username);
            return ResultResponse.fail(username + "账号不存在,请注册！");
        }
        String queryPwd = MD5.md5(password, username);
        if (!queryPwd.equals(tempUser.getPassword())) {
            log.warn("密码错误,请重新输入！");
            return ResultResponse.fail("密码错误,请重新输入！");
        }
        SysUser sysUser = sysUserService.getOne(Wrappers.lambdaQuery(SysUser.class).eq(SysUser::getUsername, username).eq(SysUser::getPassword, queryPwd), false);
        if (sysUser != null) {
            Map<String, Object> map = new HashMap<>(16);
            String token = StringUtil.getUUID();
            map.put("token", token);
            map.put("username", sysUser.getUsername());
            map.put("cnName", sysUser.getCnName());
            map.put("id", sysUser.getId());
            String jwtToken = buildJwtAndCurrentUser(sysUser, token);
            map.put("authToken", jwtToken);
            return ResultResponse.success(map);
        } else {
            return ResultResponse.fail("账号或者密码有误,请重新输入！");
        }
    }


    /**
     * @param sysUser 用户
     * @param token   token
     * @return 返回jwtToken
     */
    private String buildJwtAndCurrentUser(SysUser sysUser, String token) {
        //登录成功后，生成jwt，返回给前端， 所有登录后的请求，需要带jwt 获取当前用户
        CurrentSysUserPojo currentUserPojo = BeanUtil.copyProperties(sysUser, CurrentSysUserPojo.class);
        currentUserPojo.setRootToken(token);
        if (sysUser.getUsername().equalsIgnoreCase("admin")) {
            currentUserPojo.setSuperAdmin(1);
        }
        currentUserPojo.setSourceMode("adh");
        //把当前用户的id 放入到 jwtr subject中
        String jwtToken = JWTUtils.create(sysUser.getId() + Constants.SPLIT_STRING + sysUser.getUsername(), JWTUtils.DEFAULT_EXPIRATION_MILLIS * 16);
        String userRedisKey = Constants.CURRENTUSER_KEY_PREFIX + sysUser.getUsername();
        log.info("=========jwt:{},-------subject:{}----userRedisKey:{}", jwtToken, sysUser.getId() + Constants.SPLIT_STRING + sysUser.getUsername(),userRedisKey);
        //当前用户 超时为 session的token 超时时间
        redisService.set(userRedisKey, JSON.toJSONString(currentUserPojo), JWTUtils.DEFAULT_EXPIRATION_MILLIS * 16);
        return jwtToken;
    }


    /**
     * 更新
     *
     * @param sysUserRequest 用户
     * @return 返回boolean
     */
    @PostMapping("/updatePwd")
    public ResultResponse<Boolean> updatePwd(@RequestBody SysUserRequest sysUserRequest) {
        if (sysUserRequest == null || sysUserRequest.getId() == null) {
            log.warn("参数异常,请检查!");
            return ResultResponse.fail("参数异常,请检查!");
        }
        SysUser tempUser = sysUserService.getById(sysUserRequest.getId());
        if (tempUser == null) {
            log.warn("{}不存在,请换个账号!", sysUserRequest.getUsername());
            return ResultResponse.fail(sysUserRequest.getUsername() + "不存在,请换个账号!");
        }
        if (!sysUserRequest.getPassword().equals(sysUserRequest.getConfirmPassword())) {
            log.warn("两次输入的密码不一致");
            return ResultResponse.fail("两次输入的密码不一致!");
        }
        SysUser updateUser = new SysUser();
        updateUser.setPassword(MD5.md5(sysUserRequest.getPassword(), sysUserRequest.getUsername()));
        updateUser.setId(sysUserRequest.getId());
        return ResultResponse.success(sysUserService.updateById(updateUser));
    }
}
