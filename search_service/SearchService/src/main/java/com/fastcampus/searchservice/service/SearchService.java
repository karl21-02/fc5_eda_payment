package com.fastcampus.searchservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchService {

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    // tag(keyword) -> 1, 2, 3, 4, 5 (prdId) (Set)

    public void addTagCache(Long productId, List<String> tags) {
        var ops = stringRedisTemplate.opsForSet();

        tags.forEach(tag -> {
            ops.add(tag, productId.toString());
        });
    }

    public void removeTagCache(Long productId, List<String> tags) {
        var ops = stringRedisTemplate.opsForSet();

        tags.forEach(tag -> {
            ops.remove(tag, productId.toString());
        });
    }

    public List<Long> getProductIdsByTag(String tag) {
        var ops = stringRedisTemplate.opsForSet();

        var values = ops.members(tag);
        if (values != null) {
            return values.stream().map(Long::valueOf).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}