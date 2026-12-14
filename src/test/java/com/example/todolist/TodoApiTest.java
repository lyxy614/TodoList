package com.example.todolist;

import com.example.todolist.support.TestSupport;
import com.example.todolist.support.TestSupportConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(TestSupportConfig.class)
class TodoApiTest {
    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    TestSupport testSupport;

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
        mockMvc.perform(put("/api/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/todos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":1}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("创建 → 列表 → 详情 → 更新 → 改状态 → 删除 → 再查404")
    void crud() throws Exception {
        Long userId = testSupport.newUser(testSupport.uniqueName());
        MockHttpSession session = testSupport.createSession(userId);

        long id = createTodo(session, "买牛奶");

        //列表里有新创建的待办
        mockMvc.perform(get("/api/todos").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value((int) id));

        //单条待办详情
        mockMvc.perform(get("/api/todos/" + id).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("买牛奶"));

        //更新
        mockMvc.perform(put("/api/todos/" + id).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"买酸奶\",\"content\":\"两盒\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("买酸奶"));

        //改状态
        mockMvc.perform(patch("/api/todos/" + id + "/status").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value(1));

        //删除
        mockMvc.perform(delete("/api/todos/" + id).session(session))
                .andExpect(status().isOk());

        //删除后再查、改、删
        mockMvc.perform(get("/api/todos/" + id).session(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));

        mockMvc.perform(put("/api/todos/" + id).session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"买酸奶\",\"content\":\"两盒\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));

        mockMvc.perform(patch("/api/todos/" + id + "/status").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":0}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));

        mockMvc.perform(delete("/api/todos/" + id).session(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("非法参数返回400")
    void invalidParams() throws Exception {
        Long userId = testSupport.newUser(testSupport.uniqueName());
        MockHttpSession session = testSupport.createSession(userId);

        //空标题
        mockMvc.perform(post("/api/todos").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());

        //标题过长
        String longTitle = "x".repeat(101);
        mockMvc.perform(post("/api/todos").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + longTitle + "\"}"))
                .andExpect(status().isBadRequest());

        //请求体内容格式错误
        mockMvc.perform(post("/api/todos").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bad\":\"\"}"))
                .andExpect(status().isBadRequest());

        //状态只能是 0/1
        long id = createTodo(session, "合法标题");
        mockMvc.perform(patch("/api/todos/" + id + "/status").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":2}"))
                .andExpect(status().isBadRequest());

        //路径参数不是数字
        mockMvc.perform(get("/api/todos/abc").session(session))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("列表只返回自己的待办")
    void listOnlyMine() throws Exception {
        Long a = testSupport.newUser(testSupport.uniqueName());
        Long b = testSupport.newUser(testSupport.uniqueName());

        createTodo(testSupport.createSession(a), "A的待办");

        mockMvc.perform(get("/api/todos").session(testSupport.createSession(b)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));
    }
}
