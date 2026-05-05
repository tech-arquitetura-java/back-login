package com.inpro.users.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class UserSchemaIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateIndexForUserNameColumn() {
        Integer indexCount = jdbcTemplate.queryForObject(
                """
                select count(*)
                from information_schema.indexes
                where table_name = 'USERS'
                  and index_name = 'IDX_USERS_NAME'
                """,
                Integer.class
        );

        assertTrue(indexCount != null && indexCount > 0);
    }
}
