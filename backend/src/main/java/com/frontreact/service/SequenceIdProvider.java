package com.frontreact.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SequenceIdProvider implements IdProvider {

    private final JdbcTemplate jdbcTemplate;

    public SequenceIdProvider(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long nextSequence(String sequenceName) {
        String sql = "SELECT nextval('%s')".formatted(sequenceName);
        return jdbcTemplate.queryForObject(sql, Long.class);
    }
}
