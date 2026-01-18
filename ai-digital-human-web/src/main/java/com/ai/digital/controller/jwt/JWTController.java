package com.ai.digital.controller.jwt;
import java.util.Map;
import cn.hutool.core.util.StrUtil;
import com.ai.digital.common.annotation.Authorization;
import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.common.utils.JWTUtils;
import com.ai.digital.common.utils.JsonTools;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping(value = "/jwt")
public class JWTController {

    /**
     * 根据旧token换取新token<br>
     *
     * @param tokenJson token
     * @return ResultResponse<String>
     */
    @Authorization
    @PostMapping(value = "/refresh")
    public ResultResponse<String> refreshJwtToken(@RequestBody  String tokenJson) {
        @SuppressWarnings("unchecked")
        Map<String, String> map = JsonTools.json2obj(tokenJson, Map.class);
        if (map == null || map.isEmpty() || !map.containsKey("token")) {
            return ResultResponse.fail("jwt参数异常,jwt:" + tokenJson);
        }
        String newToken = JWTUtils.refresh((String) map.get("token"));
        if (StrUtil.isEmpty(newToken)) {
            return ResultResponse.fail("newToken为空");
        }
        return ResultResponse.success(newToken);
    }

}
