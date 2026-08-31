package org.csu.petstore.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("JwtUtil核心单元测试")
class JwtUtilCoreTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("UT-JWT-01: 生成Token - 成功")
    void testGenerateToken_Success() {
        // When
        String token = jwtUtil.generateToken("testuser");

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("UT-JWT-02: 提取用户名 - 有效Token")
    void testExtractUsername_ValidToken() {
        // Given
        String token = jwtUtil.generateToken("testuser");

        // When
        String username = jwtUtil.extractUsername(token);

        // Then
        assertNotNull(username);
        assertEquals("testuser", username);
    }

    @Test
    @DisplayName("UT-JWT-03: 提取用户名 - 无效Token")
    void testExtractUsername_InvalidToken() {
        // Given
        String invalidToken = "invalid.token.string";

        // When
        String username = jwtUtil.extractUsername(invalidToken);

        // Then
        assertNull(username);
    }

    @Test
    @DisplayName("UT-JWT-04: 提取用户名 - 空Token")
    void testExtractUsername_EmptyToken() {
        // When
        String username = jwtUtil.extractUsername("");

        // Then
        assertNull(username);
    }

    @Test
    @DisplayName("UT-JWT-05: 验证Token - 有效Token")
    void testValidateToken_ValidToken() {
        // Given
        String token = jwtUtil.generateToken("testuser");

        // When
        boolean isValid = jwtUtil.validateToken(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    @DisplayName("UT-JWT-06: 验证Token - 无效Token")
    void testValidateToken_InvalidToken() {
        // Given
        String invalidToken = "invalid.token.string";

        // When
        boolean isValid = jwtUtil.validateToken(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("UT-JWT-07: 验证Token - 空Token")
    void testValidateToken_EmptyToken() {
        // When
        boolean isValid = jwtUtil.validateToken("");

        // Then
        assertFalse(isValid);
    }
}
