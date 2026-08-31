package org.csu.petstore.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.csu.petstore.entity.Signon;
import org.csu.petstore.service.UserService;
import org.csu.petstore.security.JwtUtil;
import org.csu.petstore.vo.AccountVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 个人信息管理模块 - Controller层单元测试
 * 测试范围：
 * 1. 用户个人信息查看（GET /api/v1/account/me）
 * 2. 个人信息修改（PUT /api/v1/account/me/info）
 * 3. 登录密码修改（POST /api/v1/auth/resetPsw）
 * 4. 操作日志查看（GET /api/v1/account/me/journals）
 * 5. 登录接口（POST /api/v1/auth/login）与登出后的token失效验证
 * 6. 输入校验（邮箱格式、电话格式、字段长度、必填项等）
 * 7. 鉴权场景（未登录、token过期、token黑名单等）
 */
@WebMvcTest(UserController.class)
@DisplayName("个人信息管理模块 - Controller层测试")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private org.csu.petstore.service.CatalogService catalogService;

    @MockBean
    private org.csu.petstore.service.OrderService orderService;

    @MockBean
    private org.csu.petstore.service.TokenBlackService tokenBlackService;

    @Autowired
    private ObjectMapper objectMapper;

    private String validToken;
    private String expiredToken;
    private String blacklistedToken;

    @BeforeEach
    void setUp() {
        validToken = "valid-jwt-token";
        expiredToken = "expired-jwt-token";
        blacklistedToken = "blacklisted-jwt-token";
    }

    // ========== 1. 登录接口测试 ==========

    @Test
    @DisplayName("UT-01: 登录成功 - 返回有效Token")
    void testLogin_Success() throws Exception {
        // Given
        Signon signon = new Signon();
        signon.setUsername("testuser");
        signon.setPassword("testpass123");

        when(userService.login("testuser", "testpass123")).thenReturn(true);
        when(jwtUtil.generateToken("testuser")).thenReturn(validToken);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signon)))
                .andExpect(status().isOk())
                .andExpect(content().string(validToken));

        verify(userService).login("testuser", "testpass123");
        verify(jwtUtil).generateToken("testuser");
    }

    @Test
    @DisplayName("UT-02: 登录失败 - 密码错误返回401")
    void testLogin_Failure_WrongPassword() throws Exception {
        // Given
        Signon signon = new Signon();
        signon.setUsername("testuser");
        signon.setPassword("wrongpassword");

        when(userService.login("testuser", "wrongpassword")).thenReturn(false);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signon)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid username or password"));

        verify(userService).login("testuser", "wrongpassword");
    }

    @Test
    @DisplayName("UT-03: 登录失败 - 用户不存在返回401")
    void testLogin_Failure_UserNotFound() throws Exception {
        // Given
        Signon signon = new Signon();
        signon.setUsername("nonexistent");
        signon.setPassword("password");

        when(userService.login("nonexistent", "password")).thenReturn(false);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signon)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid username or password"));

        verify(userService).login("nonexistent", "password");
    }

    // ========== 2. 个人信息查看测试 ==========

    @Test
    @DisplayName("UT-04: 查看个人信息 - 成功返回200")
    void testGetUserInfo_Success() throws Exception {
        // Given
        AccountVO accountVO = new AccountVO();
        accountVO.setUsername("testuser");
        accountVO.setEmail("test@example.com");
        accountVO.setFirstName("Test");
        accountVO.setLastName("User");

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        when(userService.getAccountVOByUsername("testuser")).thenReturn(accountVO);

        // When & Then
        mockMvc.perform(get("/api/v1/account/me")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));

        verify(jwtUtil).extractUsername(validToken);
        verify(userService).getAccountVOByUsername("testuser");
    }

    @Test
    @DisplayName("UT-05: 查看个人信息 - 未登录返回401")
    void testGetUserInfo_Failure_NotLoggedIn() throws Exception {
        // When & Then - 不提供token
        mockMvc.perform(get("/api/v1/account/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid token"));

        verify(userService, never()).getSignonByUsername(anyString());
    }

    @Test
    @DisplayName("UT-06: 查看个人信息 - Token无效返回401")
    void testGetUserInfo_Failure_InvalidToken() throws Exception {
        // Given
        when(jwtUtil.extractUsername(blacklistedToken)).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/v1/account/me")
                        .header("Authorization", "Bearer " + blacklistedToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid token"));

        verify(jwtUtil).extractUsername(blacklistedToken);
        verify(userService, never()).getSignonByUsername(anyString());
    }

    @Test
    @DisplayName("UT-07: 查看个人信息 - 用户不存在返回401")
    void testGetUserInfo_Failure_UserNotFound() throws Exception {
        // Given
        when(jwtUtil.extractUsername(validToken)).thenReturn("nonexistent");
        when(userService.getSignonByUsername("nonexistent")).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/v1/account/me")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("user do not exist"));

        verify(userService).getSignonByUsername("nonexistent");
    }

    // ========== 3. 个人信息修改测试 ==========

    @Test
    @DisplayName("UT-08: 修改个人信息 - 成功返回200")
    void testUpdateUserInfo_Success() throws Exception {
        // Given
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setEmail("newemail@example.com");
        updateVO.setFirstName("NewFirst");
        updateVO.setLastName("NewLast");

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        doNothing().when(userService).updateAccount(any(AccountVO.class));
        doNothing().when(userService).updateJournal(anyString(), anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(put("/api/v1/account/me/info")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateVO)))
                .andExpect(status().isOk());

        verify(userService).updateAccount(any(AccountVO.class));
        verify(userService).updateJournal(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("UT-09: 修改个人信息 - 邮箱格式错误返回400")
    void testUpdateUserInfo_Failure_InvalidEmail() throws Exception {
        // Given
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setEmail("invalid-email"); // 缺少@符号

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());

        // When & Then
        mockMvc.perform(put("/api/v1/account/me/info")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateVO)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateAccount(any());
    }

    @Test
    @DisplayName("UT-10: 修改个人信息 - 字段过长返回400")
    void testUpdateUserInfo_FieldTooLong() throws Exception {
        // Given
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setFirstName("a".repeat(100)); // 超过数据库字段长度限制

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());

        // When & Then
        mockMvc.perform(put("/api/v1/account/me/info")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateVO)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateAccount(any());
    }

    @Test
    @DisplayName("UT-11: 修改个人信息 - 必填项缺失返回400")
    void testUpdateUserInfo_MissingRequiredField() throws Exception {
        // Given
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        // 不设置email（必填项）

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());

        // When & Then
        mockMvc.perform(put("/api/v1/account/me/info")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateVO)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateAccount(any());
    }

    @Test
    @DisplayName("UT-12: 修改个人信息 - Token过期返回401")
    void testUpdateUserInfo_Failure_TokenExpired() throws Exception {
        // Given
        when(jwtUtil.extractUsername(expiredToken)).thenReturn(null);

        // When & Then
        mockMvc.perform(put("/api/v1/account/me/info")
                        .header("Authorization", "Bearer " + expiredToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AccountVO())))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid token"));

        verify(userService, never()).updateAccount(any());
    }

    // ========== 4. 密码修改测试 ==========

    @Test
    @DisplayName("UT-13: 修改密码 - 成功返回200")
    void testResetPassword_Success() throws Exception {
        // Given
        String oldPassword = "oldpass123";
        String newPassword = "newpass123";

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        when(userService.login("testuser", oldPassword)).thenReturn(true);
        doNothing().when(userService).updateJournal(anyString(), anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/v1/auth/resetPsw")
                        .header("Authorization", "Bearer " + validToken)
                        .param("oldPassword", oldPassword)
                        .param("newPassword", newPassword))
                .andExpect(status().isOk());

        verify(userService).login("testuser", oldPassword);
        verify(userService).updateJournal(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("UT-14: 修改密码 - 旧密码错误返回401")
    void testResetPassword_Failure_WrongOldPassword() throws Exception {
        // Given
        String oldPassword = "wrongoldpass";
        String newPassword = "newpass123";

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        when(userService.login("testuser", oldPassword)).thenReturn(false);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/resetPsw")
                        .header("Authorization", "Bearer " + validToken)
                        .param("oldPassword", oldPassword)
                        .param("newPassword", newPassword))
                .andExpect(status().isUnauthorized());

        verify(userService).login("testuser", oldPassword);
    }

    @Test
    @DisplayName("UT-15: 修改密码 - 新密码过短返回400")
    void testResetPassword_Failure_NewPasswordTooShort() throws Exception {
        // Given
        String oldPassword = "oldpass123";
        String newPassword = "12345"; // 小于6位

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());

        // When & Then
        mockMvc.perform(post("/api/v1/auth/resetPsw")
                        .header("Authorization", "Bearer " + validToken)
                        .param("oldPassword", oldPassword)
                        .param("newPassword", newPassword))
                .andExpect(status().isBadRequest());

        verify(userService, never()).login(anyString(), anyString());
    }

    @Test
    @DisplayName("UT-16: 修改密码 - 新密码与旧密码相同返回400")
    void testResetPassword_Failure_SameAsOldPassword() throws Exception {
        // Given
        String password = "samepass123";

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());

        // When & Then
        mockMvc.perform(post("/api/v1/auth/resetPsw")
                        .header("Authorization", "Bearer " + validToken)
                        .param("oldPassword", password)
                        .param("newPassword", password))
                .andExpect(status().isBadRequest());

        verify(userService, never()).login(anyString(), anyString());
    }

    // ========== 5. 操作日志查看测试 ==========

    @Test
    @DisplayName("UT-17: 查看操作日志 - 成功返回200")
    void testGetJournals_Success() throws Exception {
        // Given
        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());

        // When & Then
        mockMvc.perform(get("/api/v1/account/me/journals")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());

        verify(jwtUtil).extractUsername(validToken);
        verify(userService).getSignonByUsername("testuser");
    }

    @Test
    @DisplayName("UT-18: 查看操作日志 - 未登录返回401")
    void testGetJournals_Failure_NotLoggedIn() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/account/me/journals"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid token"));

        verify(userService, never()).getSignonByUsername(anyString());
    }

    @Test
    @DisplayName("UT-19: 查看操作日志 - Token在黑名单返回401")
    void testGetJournals_Failure_TokenBlacklisted() throws Exception {
        // Given
        when(jwtUtil.extractUsername(blacklistedToken)).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/v1/account/me/journals")
                        .header("Authorization", "Bearer " + blacklistedToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid token"));

        verify(userService, never()).getSignonByUsername(anyString());
    }

    // ========== 6. 登出与Token失效测试 ==========

    @Test
    @DisplayName("UT-20: 登出 - 成功返回200")
    void testSignOff_Success() throws Exception {
        // Given
        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        doNothing().when(userService).updateJournal(anyString(), anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(delete("/api/v1/auth/tokens/current")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());

        verify(userService).updateJournal(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("UT-21: 登出后使用旧Token - 返回401")
    void testSignOff_InvalidateToken() throws Exception {
        // Given - 先登出
        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        doNothing().when(userService).updateJournal(anyString(), anyString(), anyString(), anyString());

        // When - 登出
        mockMvc.perform(delete("/api/v1/auth/tokens/current")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());

        // Then - 使用旧Token访问应返回401
        when(jwtUtil.extractUsername(validToken)).thenReturn(null); // Token已失效

        mockMvc.perform(get("/api/v1/account/me")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid token"));
    }

    @Test
    @DisplayName("UT-22: 登出 - Token无效返回401")
    void testSignOff_Failure_InvalidToken() throws Exception {
        // Given
        when(jwtUtil.extractUsername(blacklistedToken)).thenReturn(null);

        // When & Then
        mockMvc.perform(delete("/api/v1/auth/tokens/current")
                        .header("Authorization", "Bearer " + blacklistedToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("invalid token"));

        verify(userService, never()).updateJournal(anyString(), anyString(), anyString(), anyString());
    }

    // ========== 7. 边界条件与异常场景测试 ==========

    @Test
    @DisplayName("UT-23: 邮箱格式边界 - 刚好符合格式")
    void testEmailFormat_BoundaryValid() throws Exception {
        // Given
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setEmail("a@b.com"); // 最小有效邮箱格式

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        doNothing().when(userService).updateAccount(any(AccountVO.class));

        // When & Then
        mockMvc.perform(put("/api/v1/account/me/info")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateVO)))
                .andExpect(status().isOk());

        verify(userService).updateAccount(any(AccountVO.class));
    }

    @Test
    @DisplayName("UT-24: 密码边界 - 刚好6位")
    void testPasswordBoundary_MinLength() throws Exception {
        // Given
        String oldPassword = "old123";
        String newPassword = "new123"; // 刚好6位

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        when(userService.login("testuser", oldPassword)).thenReturn(true);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/resetPsw")
                        .header("Authorization", "Bearer " + validToken)
                        .param("oldPassword", oldPassword)
                        .param("newPassword", newPassword))
                .andExpect(status().isOk());

        verify(userService).login("testuser", oldPassword);
    }

    @Test
    @DisplayName("UT-25: 并发修改 - 同一Token多次修改")
    void testConcurrentModification() throws Exception {
        // Given
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setEmail("concurrent@example.com");

        when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
        when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
        doNothing().when(userService).updateAccount(any(AccountVO.class));

        // When - 模拟并发修改（5次连续请求）
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(put("/api/v1/account/me/info")
                            .header("Authorization", "Bearer " + validToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateVO)))
                    .andExpect(status().isOk());
        }

        // Then - 应全部成功
        verify(userService, times(5)).updateAccount(any(AccountVO.class));
    }
}
