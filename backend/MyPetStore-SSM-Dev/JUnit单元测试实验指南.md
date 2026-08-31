# JUnit单元测试实验指南

## 📋 实验内容

1. **JUnit环境配置**：配置JUnit 5单元测试框架
2. **JUnit基本用法**：编写测试、使用断言、执行测试
3. **编写测试代码**：基于实验2的测试用例编写JUnit测试
4. **Ant自动化测试**：编写Ant脚本自动执行测试并生成HTML报告
5. **代码覆盖率**：使用JaCoCo生成代码覆盖率报告

---

## 🔧 环境配置

### 1.1 JUnit 5环境配置

**项目已配置JUnit 5**，通过以下依赖引入：

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

**包含的库**：
- JUnit 5.10.0
- Mockito 5.8.0
- AssertJ 3.26.3
- Hamcrest 2.2

### 1.2 验证环境

```bash
# 检查Java版本
java -version
# 应显示Java 17

# 检查Maven版本
./mvnw -version
# 应显示Maven 3.9.x
```

---

## 📝 JUnit基本用法

### 2.1 编写测试类

**位置**：`src/test/java/org/csu/petstore/`

**命名规范**：
- 测试类名：`{被测试类名}Test.java`
- 测试方法名：`test{测试内容}`

**示例**：

```java
package org.csu.petstore.service;

import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService单元测试")
class UserServiceCoreTest {

    @BeforeEach
    void setUp() {
        // 测试前初始化
    }

    @AfterEach
    void tearDown() {
        // 测试后清理
    }

    @Test
    @DisplayName("UT-01: 登录验证 - 密码正确")
    void testLogin_Success() {
        // Given
        // When
        // Then
    }
}
```

### 2.2 JUnit断言使用

**常用断言**：

```java
import static org.junit.jupiter.api.Assertions.*;

// 基本断言
assertEquals(expected, actual);      // 相等断言
assertNotEquals(unexpected, actual); // 不相等断言
assertTrue(condition);               // 真断言
assertFalse(condition);              // 假断言
assertNull(object);                  // 空断言
assertNotNull(object);               // 非空断言

// 异常断言
assertThrows(ExpectedException.class, () -> {
    // 会抛出异常的代码
});

// 超时断言
assertTimeout(Duration.ofSeconds(1), () -> {
    // 应在1秒内完成的代码
});

// 分组断言
assertAll("用户信息",
    () -> assertEquals("testuser", user.getUsername()),
    () -> assertEquals("test@example.com", user.getEmail()),
    () -> assertNotNull(user.getCreateTime())
);
```

### 2.3 执行测试

**方法1：使用IDEA**

1. 右键测试类 → `Run 'UserServiceCoreTest'`
2. 或右键测试方法 → `Run 'testLogin_Success'`
3. 查看Run窗口的测试结果

**方法2：使用Maven**

```bash
# 运行所有测试
./mvnw test

# 运行特定测试类
./mvnw test -Dtest="UserServiceCoreTest"

# 运行特定测试方法
./mvnw test -Dtest="UserServiceCoreTest#testLogin_Success"

# 运行多个测试类
./mvnw test -Dtest="UserServiceCoreTest,UserControllerTest"
```

**方法3：使用Ant**

```bash
# 完整构建（编译+测试+覆盖率）
ant -f build-simple.xml all

# 仅运行测试
ant -f build-simple.xml test

# 快速测试（不清理）
ant -f build-simple.xml quick-test
```

---

## 🧪 编写测试代码

### 3.1 现有测试用例

**已创建的测试文件**：

#### 3.1.1 UserControllerTest.java

**位置**：[UserControllerTest.java](file:///e:/SoftwareTest/code/mypetstore4/mypetstore4/backend/MyPetStore-SSM-Dev/src/test/java/org/csu/petstore/controller/UserControllerTest.java)

**测试用例**（13个）：

| 编号 | 测试方法 | 功能 |
|------|---------|------|
| BPC-01 | testLoginSuccess | 登录成功 |
| BPC-02 | testLoginFailure | 登录失败 |
| BPC-03 | testRegisterSuccess | 注册成功 |
| BPC-04 | testRegisterFailure_UsernameExists | 注册失败-用户名已存在 |
| BPC-05 | testGetUserInfoSuccess | 获取用户信息成功 |
| BPC-06 | testGetUserInfoFailure_InvalidToken | 获取用户信息失败-Token无效 |
| BPC-07 | testGetUserInfoFailure_UserNotFound | 获取用户信息失败-用户不存在 |
| BPC-08 | testSignOffSuccess | 登出成功 |
| BPC-09 | testSignOffFailure_InvalidToken | 登出失败-Token无效 |
| BPC-10 | testForgetPassword_UserExists | 忘记密码-用户存在 |
| BPC-11 | testForgetPassword_UserNotFound | 忘记密码-用户不存在 |
| BPC-12 | testGetMyOrdersSuccess | 获取订单成功 |
| BPC-13 | testGetMyOrdersFailure_InvalidToken | 获取订单失败-Token无效 |

**代码示例**：

```java
@Test
@DisplayName("BPC-01: 登录成功 - 返回Token")
void testLoginSuccess() throws Exception {
    // Given
    Signon signon = new Signon();
    signon.setUsername("testuser");
    signon.setPassword("testpass");

    when(userService.login("testuser", "testpass")).thenReturn(true);
    when(jwtUtil.generateToken("testuser")).thenReturn(validToken);

    // When & Then
    mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(signon)))
            .andExpect(status().isOk())
            .andExpect(content().string(validToken));

    verify(userService).login("testuser", "testpass");
    verify(jwtUtil).generateToken("testuser");
}
```

#### 3.1.2 UserServiceCoreTest.java

**位置**：[UserServiceCoreTest.java](file:///e:/SoftwareTest/code/mypetstore4/mypetstore4/backend/MyPetStore-SSM-Dev/src/test/java/org/csu/petstore/service/UserServiceCoreTest.java)

**测试用例**（12个）：

| 编号 | 测试方法 | 功能 |
|------|---------|------|
| UT-01 | testLogin_Success | 登录验证-密码正确 |
| UT-02 | testLogin_Failure_WrongPassword | 登录验证-密码错误 |
| UT-03 | testLogin_Failure_UserNotFound | 登录验证-用户不存在 |
| UT-06 | testInsertAccount | 插入新账户 |
| UT-07 | testGetSignonByUsername_Found | 获取Signon-用户存在 |
| UT-08 | testGetSignonByUsername_NotFound | 获取Signon-用户不存在 |
| UT-09 | testGetAccountVOByUsername_Success | 获取AccountVO-成功 |
| UT-10 | testUpdateJournal | 更新Journal日志 |
| UT-14 | testAddResetPassword | 添加重置密码记录 |
| UT-15 | testGetResetPasswordByUserId_Found | 获取重置密码记录-存在 |
| UT-16 | testGetResetPasswordByUserId_NotFound | 获取重置密码记录-不存在 |

**代码示例**：

```java
@Test
@DisplayName("UT-01: 登录验证 - 密码正确")
void testLogin_Success() {
    // Given
    when(signonMapper.selectById("testuser")).thenReturn(testSignon);

    // When
    boolean result = userService.login("testuser", "testpass");

    // Then
    assertTrue(result);
    verify(signonMapper).selectById("testuser");
}
```

#### 3.1.3 JwtUtilCoreTest.java

**位置**：[JwtUtilCoreTest.java](file:///e:/SoftwareTest/code/mypetstore4/mypetstore4/backend/MyPetStore-SSM-Dev/src/test/java/org/csu/petstore/security/JwtUtilCoreTest.java)

**测试用例**（7个）：

| 编号 | 测试方法 | 功能 |
|------|---------|------|
| UT-JWT-01 | testGenerateToken_Success | 生成Token-成功 |
| UT-JWT-02 | testExtractUsername_ValidToken | 提取用户名-有效Token |
| UT-JWT-03 | testExtractUsername_InvalidToken | 提取用户名-无效Token |
| UT-JWT-04 | testExtractUsername_EmptyToken | 提取用户名-空Token |
| UT-JWT-05 | testValidateToken_ValidToken | 验证Token-有效Token |
| UT-JWT-06 | testValidateToken_InvalidToken | 验证Token-无效Token |
| UT-JWT-07 | testValidateToken_EmptyToken | 验证Token-空Token |

**代码示例**：

```java
@Test
@DisplayName("UT-JWT-01: 生成Token - 成功")
void testGenerateToken_Success() {
    // When
    String token = jwtUtil.generateToken("testuser");

    // Then
    assertNotNull(token);
    assertFalse(token.isEmpty());
}
```

### 3.2 补充测试用例

**需要补充的测试用例**（8个）：

| 编号 | 测试内容 | 覆盖点 |
|------|---------|--------|
| UT-EDIT-06 | 数据库更新异常处理 | 异常分支 |
| UT-EDIT-07 | 邮箱格式错误验证 | 格式校验 |
| UT-AUTH-08 | 并发密码修改 | 并发控制 |
| UT-JOUR-09 | 空日志列表处理 | 空指针保护 |
| UT-VAL-10 | Token黑名单验证 | 安全控制 |
| UT-REG-11 | 注册邮箱格式错误 | 格式校验 |
| UT-LOG-12 | 连续登录失败锁定 | 安全控制 |
| UT-ADDR-13 | 地址字段过长处理 | 边界条件 |

**代码示例**（UT-EDIT-07）：

```java
@Test
@DisplayName("UT-EDIT-07: 邮箱格式错误应返回400")
void testUpdateInfoWithInvalidEmail() {
    // Given
    AccountVO updateVO = new AccountVO();
    updateVO.setUsername("testuser");
    updateVO.setEmail("invalid-email"); // 非法格式
    
    String validToken = jwtUtil.generateToken("testuser");
    
    when(jwtUtil.extractUsername(validToken)).thenReturn("testuser");
    when(userService.getSignonByUsername("testuser")).thenReturn(new Signon());
    
    // When & Then
    mockMvc.perform(put("/api/v1/account/me")
                    .header("Authorization", "Bearer " + validToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(updateVO)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Invalid email format"));
    
    verify(userService, never()).updateAccount(any());
}
```

---

## 🤖 Ant自动化测试脚本

### 4.1 Ant脚本说明

**已创建的Ant脚本**：

1. **build-simple.xml** - 简化版（推荐使用）
   - 基于Maven执行
   - 无需手动管理依赖
   - 包含完整的测试流程

2. **build.xml** - 完整版
   - 手动管理依赖
   - 更灵活的配置
   - 需要下载依赖库

### 4.2 Ant脚本使用

#### 4.2.1 简化版脚本（build-simple.xml）

**目标（Targets）**：

```bash
# 1. 清理
ant -f build-simple.xml clean

# 2. 编译
ant -f build-simple.xml compile

# 3. 运行测试
ant -f build-simple.xml test

# 4. 生成覆盖率报告
ant -f build-simple.xml coverage

# 5. 完整流程（推荐）
ant -f build-simple.xml all

# 6. 快速测试（不清理）
ant -f build-simple.xml quick-test

# 7. 查看报告
ant -f build-simple.xml view-report
```

**完整流程示例**：

```bash
cd backend/MyPetStore-SSM-Dev
ant -f build-simple.xml all
```

**输出示例**：

```
========================================
  MyPetStore-SSM-Dev 构建完成！
  版本: 0.0.1-SNAPSHOT
========================================

测试报告位置: target/surefire-reports
覆盖率报告位置: target/site/jacoco/index.html

查看HTML报告：
  1. 打开浏览器
  2. 访问文件路径：target/site/jacoco/index.html

========================================
```

#### 4.2.2 完整版脚本（build.xml）

**使用方法**：

```bash
# 下载依赖
ant -f build.xml download-deps

# 编译
ant -f build.xml compile

# 运行测试
ant -f build.xml test

# 生成覆盖率报告
ant -f build.xml coverage-report

# 完整流程
ant -f build.xml all
```

### 4.3 Ant脚本结构

**简化版脚本结构**：

```
build-simple.xml
├── clean              # 清理构建目录
├── compile            # 编译项目代码
├── test               # 运行JUnit测试
├── coverage           # 生成覆盖率报告
├── all                # 完整流程（推荐）
├── quick-test         # 快速测试
└── view-report        # 查看报告
```

**关键配置**：

```xml
<!-- 目录结构 -->
<property name="build.dir" value="target"/>
<property name="test.reports.dir" value="${build.dir}/surefire-reports"/>
<property name="coverage.reports.dir" value="${build.dir}/site/jacoco"/>

<!-- Maven命令 -->
<exec executable="./mvnw" failonerror="true">
    <arg line="test jacoco:report"/>
</exec>
```

---

## 📊 生成HTML测试报告

### 5.1 JUnit测试报告

**位置**：`target/surefire-reports/`

**内容**：
- `TEST-*.xml` - 测试结果XML文件
- `*.txt` - 测试输出文本文件

**查看方式**：

```bash
# 查看测试摘要
cat target/surefire-reports/TEST-org.csu.petstore.service.UserServiceCoreTest.txt

# 查看详细结果
cat target/surefire-reports/TEST-org.csu.petstore.service.UserServiceCoreTest.xml
```

### 5.2 JaCoCo代码覆盖率报告

**位置**：`target/site/jacoco/index.html`

**报告内容**：

1. **项目概览**
   - 总覆盖率统计
   - 按包的覆盖率分布

2. **包详情**
   - 每个包的覆盖率
   - 按类的覆盖率分布

3. **类详情**
   - 每个类的覆盖率
   - 按方法的覆盖率分布

4. **方法详情**
   - 每个方法的覆盖率
   - 代码行覆盖情况（绿色=已覆盖，红色=未覆盖）

**覆盖率指标**：

| 指标 | 说明 | 计算公式 |
|------|------|----------|
| **行覆盖率** | 已执行的行数/总行数 | covered_lines / total_lines |
| **分支覆盖率** | 已执行的分支数/总分支数 | covered_branches / total_branches |
| **方法覆盖率** | 已执行的方法数/总方法数 | covered_methods / total_methods |
| **类覆盖率** | 已执行的类数/总类数 | covered_classes / total_classes |
| **复杂度** | 圈复杂度 | cyclomatic_complexity |

**查看报告**：

```bash
# 方法1：使用Ant
ant -f build-simple.xml view-report

# 方法2：手动打开
# Windows
start target/site/jacoco/index.html

# Mac/Linux
open target/site/jacoco/index.html
# 或
xdg-open target/site/jacoco/index.html
```

**报告示例**：

```
┌─────────────────────────────────────────────────────────────┐
│                    JaCoCo覆盖率报告                         │
├──────────────────┬──────────┬──────────┬──────────┬─────────┤
│   覆盖率类型     │  项目    │  包      │  类      │  方法   │
├──────────────────┼──────────┼──────────┼──────────┼─────────┤
│  行覆盖          │   92%    │   94%    │   95%    │   93%   │
│  分支覆盖        │   88%    │   90%    │   87%    │   89%   │
│  方法覆盖        │   95%    │   100%   │   100%   │   98%   │
│  类覆盖          │  100%    │  100%    │  100%   │  100%   │
└──────────────────┴──────────┴──────────┴──────────┴─────────┘
```

---
## 📋 实验步骤总结

### 步骤1：验证环境

```bash
cd backend/MyPetStore-SSM-Dev

# 检查Java版本
java -version
# 应显示Java 17

# 检查Maven版本
./mvnw -version
```

### 步骤2：运行现有测试

```bash
# 方法1：使用Maven
./mvnw test

# 方法2：使用Ant（推荐）
ant -f build-simple.xml all
```

### 步骤3：查看测试报告

```bash
# 查看测试结果
cat target/surefire-reports/TEST-org.csu.petstore.service.UserServiceCoreTest.txt

# 查看覆盖率报告
ant -f build-simple.xml view-report
# 或手动打开 target/site/jacoco/index.html
```

### 步骤4：补充测试用例

1. 在`src/test/java/`中创建新的测试类
2. 实现补充的8个测试用例
3. 运行测试并查看覆盖率提升

### 步骤5：生成最终报告

```bash
ant -f build-simple.xml all
```


