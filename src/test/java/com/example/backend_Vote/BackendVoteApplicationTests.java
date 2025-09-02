package com.example.backend_Vote;

import com.example.backend_Vote.Component.JwtProperties;
import com.example.backend_Vote.Component.JwtUtil;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BackendVoteApplicationTests {
    public static void main(String[] args) {
        SpringApplication.run(BackendVoteApplicationTests.class, args);
    }

	@Test
	void contextLoads() {
	}

    @Nested
    class JwtPropertiesTest {

        @Autowired
        private JwtProperties jwtProperties;

        @Test
        void testPropertiesInjection() {
            assertNotNull(jwtProperties.getSecret());
            assertEquals(86400000, jwtProperties.getExpirationMs());
        }
    }

    @Nested
    class JwtUtilTest {

        @Autowired
        private JwtUtil jwtUtil;

        @Test
        void testTokenGeneration() {
            UserDetails userDetails = new User("test@univ.fr", "password",
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_ETUDIANT")));

            String token = jwtUtil.generateToken(userDetails);
            assertNotNull(token);
            assertTrue(jwtUtil.validateToken(token, userDetails));
        }
    }

}
