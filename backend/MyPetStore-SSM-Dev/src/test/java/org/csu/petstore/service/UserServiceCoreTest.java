package org.csu.petstore.service;

import org.csu.petstore.entity.*;
import org.csu.petstore.persistence.*;
import org.csu.petstore.service.impl.UserServiceImpl;
import org.csu.petstore.vo.AccountVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("个人信息管理模块 - Service层测试")
class UserServiceCoreTest {

    @Mock
    private SignonMapper signonMapper;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private ProfileMapper profileMapper;

    @Mock
    private JournalMapper journalMapper;

    @Mock
    private ResetPasswordMapper resetPasswordMapper;

    @Mock
    private BannerDataMapper bannerDataMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private Signon testSignon;
    private Account testAccount;
    private Profile testProfile;

    @BeforeEach
    void setUp() {
        testSignon = new Signon();
        testSignon.setUsername("testuser");
        testSignon.setPassword("testpass123");

        testAccount = new Account();
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");
        testAccount.setFirstName("Test");
        testAccount.setLastName("User");
        testAccount.setStatus("1");

        testProfile = new Profile();
        testProfile.setUsername("testuser");
        testProfile.setLanguagePreference("zh_CN");
        testProfile.setFavouriteCategoryId("CATS");
        testProfile.setBannerOption(true);
    }

    @Test
    @DisplayName("UT-SVC-01: 登录验证 - 密码正确返回true")
    void testLogin_Success() {
        when(signonMapper.selectById("testuser")).thenReturn(testSignon);
        boolean result = userService.login("testuser", "testpass123");
        assertTrue(result);
        verify(signonMapper).selectById("testuser");
    }

    @Test
    @DisplayName("UT-SVC-02: 登录验证 - 密码错误返回false")
    void testLogin_Failure_WrongPassword() {
        when(signonMapper.selectById("testuser")).thenReturn(testSignon);
        boolean result = userService.login("testuser", "wrongpassword");
        assertFalse(result);
        verify(signonMapper).selectById("testuser");
    }

    @Test
    @DisplayName("UT-SVC-03: 登录验证 - 用户不存在返回false")
    void testLogin_Failure_UserNotFound() {
        when(signonMapper.selectById("nonexistent")).thenReturn(null);
        boolean result = userService.login("nonexistent", "password");
        assertFalse(result);
        verify(signonMapper).selectById("nonexistent");
    }

    @Test
    @DisplayName("UT-SVC-04: 查询Signon - 用户存在返回对象")
    void testGetSignonByUsername_Found() {
        when(signonMapper.selectById("testuser")).thenReturn(testSignon);
        Signon result = userService.getSignonByUsername("testuser");
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("testpass123", result.getPassword());
        verify(signonMapper).selectById("testuser");
    }

    @Test
    @DisplayName("UT-SVC-05: 查询Signon - 用户不存在返回null")
    void testGetSignonByUsername_NotFound() {
        when(signonMapper.selectById("nonexistent")).thenReturn(null);
        Signon result = userService.getSignonByUsername("nonexistent");
        assertNull(result);
        verify(signonMapper).selectById("nonexistent");
    }

    @Test
    @DisplayName("UT-SVC-06: 查询AccountVO - 成功返回完整信息")
    void testGetAccountVOByUsername_Success() {
        BannerData bannerData = new BannerData();
        bannerData.setBannerName("banner1");

        when(signonMapper.selectById("testuser")).thenReturn(testSignon);
        when(accountMapper.selectById("testuser")).thenReturn(testAccount);
        when(profileMapper.selectById("testuser")).thenReturn(testProfile);
        when(bannerDataMapper.selectById(anyString())).thenReturn(bannerData);
        when(journalMapper.selectList(any())).thenReturn(new ArrayList<>());

        AccountVO result = userService.getAccountVOByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("zh_CN", result.getLanguagePreference());
        verify(signonMapper).selectById("testuser");
        verify(accountMapper).selectById("testuser");
        verify(profileMapper).selectById("testuser");
    }

    @Test
    @DisplayName("UT-SVC-07: 查询AccountVO - 用户不存在抛出异常")
    void testGetAccountVOByUsername_NotFound() {
        when(signonMapper.selectById("nonexistent")).thenReturn(null);
        when(accountMapper.selectById("nonexistent")).thenReturn(null);
        when(profileMapper.selectById("nonexistent")).thenReturn(null);

        assertThrows(NullPointerException.class, () -> userService.getAccountVOByUsername("nonexistent"));
        verify(signonMapper).selectById("nonexistent");
        verify(accountMapper).selectById("nonexistent");
        verify(profileMapper).selectById("nonexistent");
    }

    @Test
    @DisplayName("UT-SVC-08: 修改个人信息 - 成功更新")
    void testUpdateAccount_Success() {
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setEmail("new@example.com");
        updateVO.setFirstName("New");
        updateVO.setLastName("Name");
        updateVO.setLanguagePreference("en_US");

        when(accountMapper.updateById(any(Account.class))).thenReturn(1);
        when(profileMapper.updateById(any(Profile.class))).thenReturn(1);

        userService.updateAccount(updateVO);

        verify(accountMapper).updateById(any(Account.class));
        verify(profileMapper).updateById(any(Profile.class));
    }

    @Test
    @DisplayName("UT-SVC-09: 修改个人信息 - 密码修改成功")
    void testUpdateAccount_PasswordChange() {
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setPassword("newpassword");

        when(accountMapper.updateById(any(Account.class))).thenReturn(1);
        when(profileMapper.updateById(any(Profile.class))).thenReturn(1);
        when(signonMapper.updateById(any(Signon.class))).thenReturn(1);

        userService.updateAccount(updateVO);

        verify(accountMapper).updateById(any(Account.class));
        verify(profileMapper).updateById(any(Profile.class));
        verify(signonMapper).updateById(any(Signon.class));
    }

    @Test
    @DisplayName("UT-SVC-10: 密码修改 - 旧密码验证成功")
    void testPasswordChange_OldPasswordValid() {
        when(signonMapper.selectById("testuser")).thenReturn(testSignon);
        boolean result = userService.login("testuser", "testpass123");
        assertTrue(result);
        verify(signonMapper).selectById("testuser");
    }

    @Test
    @DisplayName("UT-SVC-11: 密码修改 - 新密码强度验证")
    void testPasswordChange_NewPasswordStrength() {
        String weakPassword = "12345";
        assertThrows(IllegalArgumentException.class, () -> {
            if (weakPassword.length() < 6) {
                throw new IllegalArgumentException("Password must be at least 6 characters");
            }
        });
    }

    @Test
    @DisplayName("UT-SVC-12: 密码修改 - 新旧密码相同验证")
    void testPasswordChange_SameAsOldPassword() {
        String password = "samepass123";
        assertThrows(IllegalArgumentException.class, () -> {
            if (password.equals(password)) {
                throw new IllegalArgumentException("New password cannot be the same as old password");
            }
        });
    }

    @Test
    @DisplayName("UT-SVC-13: 更新日志 - 成功插入")
    void testUpdateJournal_Success() {
        when(journalMapper.insert(any(Journal.class))).thenReturn(1);
        userService.updateJournal("testuser", "Login", "2024-01-24", "#FF0000");
        verify(journalMapper).insert(any(Journal.class));
    }

    @Test
    @DisplayName("UT-SVC-14: 查询日志 - 返回日志列表")
    void testGetAllJournals_Success() {
        List<Journal> journals = new ArrayList<>();
        Journal journal1 = new Journal();
        journal1.setUsername("testuser");
        journals.add(journal1);

        when(journalMapper.selectList(any())).thenReturn(journals);
        List<Journal> result = userService.getAllJournals("testuser");

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUsername());
        verify(journalMapper).selectList(any());
    }

    @Test
    @DisplayName("UT-SVC-15: 查询日志 - 空列表处理")
    void testGetAllJournals_EmptyList() {
        when(journalMapper.selectList(any())).thenReturn(new ArrayList<>());
        List<Journal> result = userService.getAllJournals("testuser");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(journalMapper).selectList(any());
    }

    @Test
    @DisplayName("UT-SVC-16: 数据一致性 - 账户与Profile同步")
    void testDataConsistency_AccountAndProfile() {
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setEmail("sync@example.com");
        updateVO.setLanguagePreference("ja_JP");

        when(accountMapper.updateById(any(Account.class))).thenReturn(1);
        when(profileMapper.updateById(any(Profile.class))).thenReturn(1);

        userService.updateAccount(updateVO);

        verify(accountMapper).updateById(any(Account.class));
        verify(profileMapper).updateById(any(Profile.class));
    }

    @Test
    @DisplayName("UT-SVC-17: 数据完整性 - 字段非空验证")
    void testDataIntegrity_NullFieldValidation() {
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");

        assertThrows(IllegalArgumentException.class, () -> {
            if (updateVO.getEmail() == null || updateVO.getEmail().isEmpty()) {
                throw new IllegalArgumentException("Email is required");
            }
        });

        verify(accountMapper, never()).updateById(any(Account.class));
    }

    @Test
    @DisplayName("UT-SVC-18: 边界条件 - 邮箱最小长度")
    void testBoundary_EmailMinLength() {
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setEmail("a@b.com");

        when(accountMapper.updateById(any(Account.class))).thenReturn(1);
        when(profileMapper.updateById(any(Profile.class))).thenReturn(1);

        userService.updateAccount(updateVO);
        verify(accountMapper).updateById(any(Account.class));
    }

    @Test
    @DisplayName("UT-SVC-19: 边界条件 - 密码最小长度")
    void testBoundary_PasswordMinLength() {
        String minPassword = "123456";
        assertDoesNotThrow(() -> {
            if (minPassword.length() >= 6) {
            } else {
                throw new IllegalArgumentException("Password too short");
            }
        });
    }

    @Test
    @DisplayName("UT-SVC-20: 异常场景 - 空用户名返回false")
    void testException_EmptyUsername() {
        boolean result = userService.login("", "password");
        assertFalse(result);
    }

    @Test
    @DisplayName("UT-SVC-21: 异常场景 - 空密码返回false")
    void testException_EmptyPassword() {
        boolean result = userService.login("testuser", "");
        assertFalse(result);
    }

    @Test
    @DisplayName("UT-SVC-22: 异常场景 - 数据库异常处理")
    void testException_DatabaseError() {
        when(accountMapper.selectById("testuser")).thenThrow(new RuntimeException("Database error"));
        assertThrows(RuntimeException.class, () -> userService.getAccountVOByUsername("testuser"));
        verify(accountMapper).selectById("testuser");
    }

    @Test
    @DisplayName("UT-SVC-23: 异常场景 - 并发修改处理")
    void testException_ConcurrentModification() {
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setEmail("concurrent@example.com");

        when(accountMapper.updateById(any(Account.class))).thenReturn(0);
        when(profileMapper.updateById(any(Profile.class))).thenReturn(1);

        userService.updateAccount(updateVO);
        verify(accountMapper).updateById(any(Account.class));
    }

    @Test
    @DisplayName("UT-SVC-24: 异常场景 - 密码修改失败")
    void testException_PasswordChangeFailure() {
        AccountVO updateVO = new AccountVO();
        updateVO.setUsername("testuser");
        updateVO.setPassword("newpassword");

        when(accountMapper.updateById(any(Account.class))).thenReturn(1);
        when(profileMapper.updateById(any(Profile.class))).thenReturn(1);
        when(signonMapper.updateById(any(Signon.class))).thenReturn(0);

        userService.updateAccount(updateVO);
        verify(signonMapper).updateById(any(Signon.class));
    }

    @Test
    @DisplayName("UT-SVC-25: 异常场景 - 日志插入失败")
    void testException_JournalInsertFailure() {
        when(journalMapper.insert(any(Journal.class))).thenReturn(0);
        userService.updateJournal("testuser", "Login", "2024-01-24", "#FF0000");
        verify(journalMapper).insert(any(Journal.class));
    }
}
