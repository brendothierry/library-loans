package com.libraryloans.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.libraryloans.domain.Book;
import com.libraryloans.domain.Loan;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;

@Service

public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    public CacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void cacheBookStatus(Book book) {
        String key = "book:status:" + book.getId();
        redisTemplate.opsForValue().set(key, book.getStatus().name(), Duration.ofHours(1));
    }

    public String getCachedBookStatus(Long bookId) {
        String key = "book:status:" + bookId;
        Object status = redisTemplate.opsForValue().get(key);
        return status != null ? status.toString() : null;
    }

    public void cacheLastLoan(Long bookId, Loan loan) {
        String key = "book:lastLoan:" + bookId;
        redisTemplate.opsForValue().set(key, loan, Duration.ofHours(1));
    }

    public Loan getCachedLastLoan(Long bookId) {
        String key = "book:lastLoan:" + bookId;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached == null) return null;

        if (cached instanceof LinkedHashMap map) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            return mapper.convertValue(map, Loan.class);
        }

        return (Loan) cached;
    }


}
