package com.ai.digital.controller.redis;
import com.ai.digital.common.redis.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * redis操作
 */
@Slf4j
@RestController
public class RedisController {


    @Autowired
    private RedisService redisService;


    @GetMapping
    public String hello() {
        return "Hello,World!";
    }


    /**
     * @param key key
     * @param val val
     * @return 返回字符串
     */
    @GetMapping("/setKey")
    public String setRedisByKey(@RequestParam("key") String key, @RequestParam("val") String val) {
        boolean bool = redisService.set(key, val);
        if (bool) {
            return "保存key成功,key:" + key + ",val:" + val;
        } else {
            return "操作redis异常";
        }
    }

    /**
     * 获取数据
     *
     * @param key key
     * @return String
     */
    @GetMapping("/getKey")
    public String getRedisByKey(@RequestParam("key") String key) {
        return redisService.get(key).toString();
    }

    /**
     * 单机测试
     *
     * @return 字符串
     */
    @GetMapping("/useCache")
    public String useCache() {
        // 使用 Lettuce (通过 StringRedisTemplate)
        redisService.set("simple-key", "simple-value", 5000L);
        return "Cache set with Lettuce via StringRedisTemplate: " + redisService.get("simple-key");
    }

}
