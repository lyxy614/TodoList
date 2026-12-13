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
class AccessControlTest {
    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestSupport testSupport;
    @Autowired
    ObjectMapper objectMapper;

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
    @DisplayName("跨用户操作：B用户不能获取、修改、删除A用户的待办")
    void CrossUser() throws Exception {
        Long a = testSupport.newUser(testSupport.uniqueName());
        Long b = testSupport.newUser(testSupport.uniqueName());
        long todoId = createTodo(testSupport.createSession(a), "A的待办");

        mockMvc.perform(get("/api/todos/" + todoId).session(testSupport.createSession(b)))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/todos/" + todoId).session(testSupport.createSession(b))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"B的待办\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/todos/" + todoId).session(testSupport.createSession(b)))
                .andExpect(status().isNotFound());

        //A的数据没变
        mockMvc.perform(get("/api/todos/" + todoId).session(testSupport.createSession(a)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("A的待办"));
    }
}
