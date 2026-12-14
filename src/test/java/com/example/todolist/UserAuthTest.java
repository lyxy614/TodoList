package com.example.todolist;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.todolist.entity.User;
import com.example.todolist.mapper.UserMapper;
import com.example.todolist.support.TestSupport;
import com.example.todolist.support.TestSupportConfig;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(TestSupportConfig.class)
class UserAuthTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserMapper userMapper;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    TestSupport testSupport;

    @Test
    @DisplayName("注册成功返回201，data里没有password")
    void register_success() throws Exception {
        String name = testSupport.uniqueName();
        String body = "{\"username\":\"" + name + "\",\"password\":\"123456\"}";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.name").value(name))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    @DisplayName("同一用户名重复注册返回409，提示用户名已被占用，data为空")
    void register_duplicate() throws Exception {
        String name = testSupport.uniqueName();
        String body = "{\"username\":\"" + name + "\",\"password\":\"123456\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value("用户名已被占用"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("注册请求体内容校验")
    void register_requestBody() throws Exception {
        String body1 = "{\"username\":\"\",\"password\":\"123456\"}";

        //用户名为空
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.data").isEmpty());

        //密码长度超出6~20个字符的范围
        String name = testSupport.uniqueName();
        String password = "12345";
        String body2 = "{\"username\":\"" + name + "\",\"password\":\"" + password + "\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body2))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.data").isEmpty());

        //邮箱格式错误
        String email = "123456";
        String body3 = "{\"username\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"123456\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body3))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("登录成功返回200，且session里有userId")
    void login_success() throws Exception {
        String name = testSupport.uniqueName();
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + name + "\",\"password\":\"123456\"}"))
                .andExpect(status().isCreated());

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + name + "\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value(name))
                .andReturn();

        HttpSession session = result.getRequest().getSession(false);
        assertNotNull(session);
        assertNotNull(session.getAttribute("userId"));

        //检查是否是这个用户的id
        User saved = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getName, name));
        assertEquals(saved.getId(), session.getAttribute("userId"));

        //测试是否能通过该session访问受保护的接口
        mockMvc.perform(get("/api/user/me").session((MockHttpSession) session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value(name));
    }

    @Test
    @DisplayName("密码错误返回401")
    void login_wrongPassword() throws Exception {
        String name = testSupport.uniqueName();
        User user = new User();
        user.setName(name);
        user.setPassword(passwordEncoder.encode("123456"));
        assertEquals(1, userMapper.insert(user), "记录创建失败");

        //正确密码可以正常登录
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"" + name + "\",\"password\": \"123456\"}"))
                .andExpect(status().isOk());

        //错误密码不能登录，返回401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"" + name + "\",\"password\": \"1234567\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("未登录访问/user/me返回401")
    void me_unauthorized() throws Exception {
        mockMvc.perform(get("/api/user/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("退出登录后session被销毁，不能访问/user/me")
    void logout() throws Exception {
        //没登录时访问logout返回401
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized());

        Long id = testSupport.newUser(testSupport.uniqueName());
        MockHttpSession session = testSupport.createSession(id);
        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());

        //检查session是否合法
        assertTrue(session.isInvalid());

        //带着原session继续访问，返回401
        mockMvc.perform(get("/api/user/me").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("查看并更新邮箱")
    void me_updateEmail() throws Exception {
        Long id = testSupport.newUser(testSupport.uniqueName());
        MockHttpSession session = testSupport.createSession(id);

        mockMvc.perform(get("/api/user/me").session(session))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.data.name").isNotEmpty());

        mockMvc.perform(put("/api/user/me").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"email\": \"new@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.email").value("new@example.com"));

        mockMvc.perform(get("/api/user/me").session(session))
                .andExpect(jsonPath("$.data.email").value("new@example.com"));
    }

    @Test
    @DisplayName("邮箱格式错误返回400")
    void me_invalidEmail() throws Exception {
        Long id = testSupport.newUser(testSupport.uniqueName());
        MockHttpSession session = testSupport.createSession(id);

        mockMvc.perform(put("/api/user/me").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("改密码：旧密码输错返回400；成功之后使用旧密码登录返回401，新密码登录返回200")
    void changePassword() throws Exception {
        String name = testSupport.uniqueName();
        Long id =  testSupport.newUser(name);   //旧密码123456
        MockHttpSession session = testSupport.createSession(id);

        //旧密码输入错误
        mockMvc.perform(put("/api/user/me/password").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"oldPassword\": \"wrong_password\",\"newPassword\": \"654321\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.data").isEmpty());

        //旧密码输对，新密码格式不符合要求
        mockMvc.perform(put("/api/user/me/password").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"oldPassword\": \"123456\",\"newPassword\": \"54321\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.data").isEmpty());

        //成功修改密码
        mockMvc.perform(put("/api/user/me/password").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"oldPassword\": \"123456\",\"newPassword\": \"654321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        //原session已经不合法
        assertTrue(session.isInvalid());

        //使用旧密码登录返回401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"username\": \"" + name + "\",\"password\": \"123456\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.data").isEmpty());

        //使用新密码可以正常登录
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"username\": \"" + name + "\",\"password\": \"654321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value(name));
    }
}
