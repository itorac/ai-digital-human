package com.ai.digital.common.redis;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.*;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class RedisService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 写入缓存
     *
     * @param key
     * @param value
     * @return
     */
    public boolean set(final String key, Object value) {
        if(null == redisTemplate) return false;
        ValueOperations<String, Object> operations = redisTemplate.opsForValue();
        operations.set(key, value);
        return false;
    }

    /**
     * 写入缓存设置时效时间
     *
     * @param key
     * @param value
     * @return
     */
    public void set(final String key, Object value, Long expireTime) {
        if(null == redisTemplate) return;
        ValueOperations<String, Object> operations = redisTemplate.opsForValue();
        operations.set(key, value);
        redisTemplate.expire(key, expireTime, TimeUnit.SECONDS);
    }

    /**
     * 批量删除对应的value
     *
     * @param keys
     */
    public void remove(final String... keys) {
        if(null == redisTemplate) return;
        for (String key : keys) {
            remove(key);
        }
    }

    /**
     * 批量删除key
     *
     * @param pattern
     */
    public void removePattern(final String pattern) {
        if(null == redisTemplate) return;
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys.size() > 0) {
            redisTemplate.delete(keys);
        }
    }

    /**
     * 删除对应的value
     *
     * @param key
     */
    public void remove(final String key) {
        if(null == redisTemplate) return;
        if (hasKey(key)) {
//            redisTemplate.delete(key);
            String newKey = key+"#new";
            redisTemplate.rename(key, newKey);
            redisTemplate.expire(newKey,10, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 删除hash key
     * @param key
     * @param hashKey
     */
    public void remove(String key, String hashKey) {
        if(null == redisTemplate) return;
        redisTemplate.opsForHash().delete(key, hashKey);
    }

    /**
     * 判断缓存中是否有对应的value
     *
     * @param key
     * @return
     */
    public boolean hasKey(final String key) {
        if(null == redisTemplate) return false;
        return redisTemplate.hasKey(key);
    }

    /**
     * 判断指定key的hashkey是否存在
     *
     * @param key
     * @return
     */
    public boolean hasKey(String key, String hashKey) {
        if(null == redisTemplate) return false;
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    /**
     * 读取缓存
     *
     * @param key
     * @return
     */
    public Object get(final String key) {
        if(null == redisTemplate) return null;
        ValueOperations<String, Object> operations = redisTemplate.opsForValue();
        return operations.get(key);
    }

    /**
     * 哈希 添加
     *
     * @param key
     * @param hashKey
     * @param value
     */
    public void hmSet(String key, Object hashKey, Object value) {
        if(null == redisTemplate) return;
        HashOperations<String, Object, Object> hash = redisTemplate.opsForHash();
        hash.put(key, hashKey, value);
    }

    /**
     * 哈希 添加(带失效时间)
     *
     * @param key
     * @param hashKey
     * @param value
     */
    public void hmSet(String key, Object hashKey, Object value , Long expireTime) {
        if(null == redisTemplate) return;
        HashOperations<String, Object, Object> hash = redisTemplate.opsForHash();
        hash.put(key, hashKey, value);
        redisTemplate.expire(key, expireTime, TimeUnit.SECONDS);
    }


    public void hmSetAll(String key, Map map , Long expireTime) {
        if(null == redisTemplate) return;
        HashOperations<String, Object, Object> hash = redisTemplate.opsForHash();
        hash.putAll(key, map);
        redisTemplate.expire(key, expireTime, TimeUnit.SECONDS);
    }

    public void hmSetAll(String key, Map map) {
        if(null == redisTemplate) return;
        HashOperations<String, Object, Object> hash = redisTemplate.opsForHash();
        hash.putAll(key, map);
    }
    /**
     * 哈希获取数据
     *
     * @param key
     * @param hashKey
     * @return
     */
    public Object hmGet(String key, Object hashKey) {
        if(null == redisTemplate) return null;
        HashOperations<String, Object, Object> hash = redisTemplate.opsForHash();
        return hash.get(key, hashKey);
    }
    /**
     * 哈希获取指定key的所有字段和值
     *
     * @param key
     * @return
     */
    public Map<Object, Object> hmGetAll(String key) {
        if(null == redisTemplate) return null;
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 哈希获取指定key的所有字段和值
     *
     * @param key
     * @return
     */
    public Map<Object, Object> hmGetAllKeys(String key) {
        if(null == redisTemplate) return null;
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 哈希获取指定key以及field,获取对应的数据
     *
     * @param key
     * @return
     */
    public Map<String, Object> hmGetByFields(String key , Set<String> fields) {
        if(null == redisTemplate) return null;
        //获取哈希结果
        List list = redisTemplate.opsForHash().multiGet(key, Collections.singleton(fields));
        if(CollectionUtils.isEmpty(list)){
            return new HashMap<>();
        }
        Map<String,Object> map = new HashMap<>();
        int i = 0;
        for (String field : fields) {
            Object o = list.get(i++);
            if(null != o) map.put(field,o);
        }
        return map;
    }

    /**
     *
     * @param key
     * @param value
     * @param expireTime
     * @return
     */
    public boolean setNX(String key, String value, Long expireTime){
        if(null == redisTemplate) return false;
        String idName = Thread.currentThread().getId()+"_"+Thread.currentThread().getName();
        return redisTemplate.opsForValue().setIfAbsent(key, idName, expireTime, TimeUnit.SECONDS);
    }

    /**
     * 列表添加
     *
     * @param k
     * @param v
     */
    public void lPush(String k, Object v) {
        if(null == redisTemplate) return;
        ListOperations<String, Object> list = redisTemplate.opsForList();
        list.leftPush(k, v);
    }

    /**
     * 列表添加 多个数据
     *
     * @param k
     * @param v
     */
    public void lPushAll(String k, Object... v) {
        if(null == redisTemplate) return;
        ListOperations<String, Object> list = redisTemplate.opsForList();
        list.leftPushAll(k, v);
    }

    /**
     * 列表获取元素
     *
     * @param k
     */
    public Object rPop(String k) {
        if(null == redisTemplate) return null;
        ListOperations<String, Object> list = redisTemplate.opsForList();
        return list.rightPop(k);
    }

    /**
     * 列表获取
     *
     * @param k
     * @param l
     * @param l1
     * @return
     */
    public List<Object> lRange(String k, long l, long l1) {
        if(null == redisTemplate) return null;
        ListOperations<String, Object> list = redisTemplate.opsForList();
        return list.range(k, l, l1);
    }

    /**
     * 删除列表指定位置元素
     *
     * @return
     */
    public Object lRemove(String k) {
        if(null == redisTemplate) return null;
        ListOperations<String, Object> list = redisTemplate.opsForList();
        return list.leftPop(k);
    }

    /**
     * 集合添加
     *
     * @param key
     * @param value
     */
    public void add(String key, Object value) {
        if(null == redisTemplate) return;
        SetOperations<String, Object> set = redisTemplate.opsForSet();
        set.add(key, value);
    }

    /**
     * 集合获取
     *
     * @param key
     * @return
     */
    public Set<Object> setMembers(String key) {
        if(null == redisTemplate) return null;
        SetOperations<String, Object> set = redisTemplate.opsForSet();
        return set.members(key);
    }

    /**
     * 有序集合添加
     *
     * @param key
     * @param value
     * @param scoure
     */
    public void zAdd(String key, Object value, double scoure) {
        if(null == redisTemplate) return;
        ZSetOperations<String, Object> zset = redisTemplate.opsForZSet();
        zset.add(key, value, scoure);
    }

    /**
     * 有序集合获取
     *
     * @param key
     * @param scoure
     * @param scoure1
     * @return
     */
    public Set<Object> rangeByScore(String key, double scoure, double scoure1) {
        if(null == redisTemplate) return null;
        ZSetOperations<String, Object> zset = redisTemplate.opsForZSet();
        return zset.rangeByScore(key, scoure, scoure1);
    }


    /**
     * 获取指定库中符合表达式的keys
     * @param index
     * @param regex
     * @return
     */
    public List<String> lkeysByRegexAndIndex(int index, String regex){
        if(null == redisTemplate) return null;
        RedisConnection redisConnection = redisTemplate.getConnectionFactory().getConnection();
        redisConnection.select(index);
        Set<byte[]> redisKeys = redisConnection.keys(regex.getBytes());
        List<String> valuesList = new ArrayList<>();
        for (byte[] key:redisKeys) {
            Set<byte[]> re = redisConnection.sMembers(key);
            for (byte[] data : re) {
                valuesList.add(new String(data, 0, data.length));
            }
        }
        redisConnection.close();
        return valuesList;
    }

    /**
     * 发布订阅
     * @param channel
     * @param message
     */
    public void convertAndSend(String channel, Object message) {
        if(null == redisTemplate) return;
        redisTemplate.convertAndSend(channel, message);
    }

    /**
     * 获取超时时间
     * @param key
     * @return
     */
    public Long getExpire(String key){
        if(null == redisTemplate) return -2L;
        return redisTemplate.getExpire(key);
    }

    public Set keys(String key){
        if(null == redisTemplate) return new HashSet();
        Set keys = redisTemplate.keys(key);
        return keys;
    }

    /**
     * 自增
     * @param key
     * @param delta
     * @return
     */
    public Long incrKey(String key, int delta){
        if(null == redisTemplate) return null;
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 自增+1
     * @param key
     * @return
     */
    public Long incrKey(String key){
        if(null == redisTemplate) return null;
        return redisTemplate.opsForValue().increment(key);
    }

    /**
     * 给key赋超时时间
     *
     * @param key
     * @param expireTime
     * @param seconds
     */
    public void expire(String key, Long expireTime, TimeUnit seconds){
        if(null == redisTemplate) return;
        redisTemplate.expire(key, expireTime, TimeUnit.SECONDS);
    }
}
