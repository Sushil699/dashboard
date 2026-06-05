package com.collaborative.whiteboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tracks who is currently on a board using Redis hashes (userId → username). Keys expire unless refreshed.
 */
@Service
@RequiredArgsConstructor
public class ActiveUserService {

    private static final String PREFIX = "board:presence:";
    private static final Duration TTL = Duration.ofMinutes(2);

    private final StringRedisTemplate stringRedisTemplate;

    public void heartbeat(Long boardId, Long userId, String username) {
        String key = PREFIX + boardId;
        stringRedisTemplate.opsForHash().put(key, userId.toString(), username);
        stringRedisTemplate.expire(key, TTL);
    }

    public void leave(Long boardId, Long userId) {
        stringRedisTemplate.opsForHash().delete(PREFIX + boardId, userId.toString());
    }

    public Map<String, String> activeUsers(Long boardId) {
        Map<Object, Object> raw = stringRedisTemplate.opsForHash().entries(PREFIX + boardId);
        if (raw.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> out = new HashMap<>();
        raw.forEach((k, v) -> out.put(String.valueOf(k), String.valueOf(v)));
        return out;
    }
}
