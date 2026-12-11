package com.example.todolist;

import com.example.todolist.entity.User;
import com.example.todolist.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TodoApiTest {
    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserMapper userMapper;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    PasswordEncoder passwordEncoder;

    /** 模拟session */
    private MockHttpSession getSession(Long userId) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", userId);
        return session;
    }

    /** 创建新用户并返回自动生成的用户id */
    private Long newUser(String name){
        User user = new User();
        user.setName(name);
        user.setPassword(passwordEncoder.encode("password"));   //统一密码
        userMapper.insert(user);
        return user.getId();
    }

    /** 创建待办并得到todoId */
    private long createTodo(MockHttpSession session, String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/todos").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andReturn();

        return objectMapper.readTree(
                        result.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();
    }

    @Test
    @DisplayName("未登录访问todos一律返回401")
    void unauthorized() throws Exception {
        mockMvc.perform(get("/api/todos")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/todos/1")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/todos/1")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("创建 → 列表 → 详情 → 更新 → 改状态 → 删除 → 再查404")
    void crud() throws Exception {
        Long userId = newUser("u_" + UUID.randomUUID().toString().substring(0, 8));
        MockHttpSession session = getSession(userId);

        long id = createTodo(session, "买牛奶");

        // 列表里有新创建的待办
        mockMvc.perform(get("/api/todos").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value((int) id));

        // 单条待办详情
        mockMvc.perform(get("/api/todos/" + id).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("买牛奶"));

        // 更新
        mockMvc.perform(put("/api/todos/" + id).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"买酸奶\",\"content\":\"两盒\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("买酸奶"));

        // 改状态
        mockMvc.perform(patch("/api/todos/" + id + "/status").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value(1));

        // 删除
        mockMvc.perform(delete("/api/todos/" + id).session(session))
                .andExpect(status().isOk());

        // 删除后再查
        mockMvc.perform(get("/api/todos/" + id).session(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("非法参数返回 400")
    void invalidParams() throws Exception {
        Long userId = newUser("u_" + UUID.randomUUID().toString().substring(0, 8));
        MockHttpSession session = getSession(userId);

        // 空标题
        mockMvc.perform(post("/api/todos").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());

        // 标题过长
        String longTitle = "x".repeat(101);
        mockMvc.perform(post("/api/todos").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + longTitle + "\"}"))
                .andExpect(status().isBadRequest());

        // 请求体内容格式错误
        mockMvc.perform(post("/api/todos").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bad\":\"\"}"))
                .andExpect(status().isBadRequest());

        // 状态只能是 0/1
        long id = createTodo(session, "合法标题");
        mockMvc.perform(patch("/api/todos/" + id + "/status").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":2}"))
                .andExpect(status().isBadRequest());

        // 路径参数不是数字
        mockMvc.perform(get("/api/todos/abc").session(session))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("列表只返回自己的待办")
    void listOnlyMine() throws Exception {
        Long a = newUser("u_" + UUID.randomUUID().toString().substring(0, 8));
        Long b = newUser("u_" + UUID.randomUUID().toString().substring(0, 8));

        createTodo(getSession(a), "A 的待办");

        mockMvc.perform(get("/api/todos").session(getSession(b)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));
    }
}
