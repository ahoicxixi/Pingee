package com.example.backend.controller;

import com.example.backend.dto.MemoDTO;
import com.example.backend.entity.AppMemo;
import com.example.backend.service.MemoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 单元测试：MemoController
 * 使用 @WebMvcTest 加载仅控制层，Mock Service 层行为。
 */
@WebMvcTest(MemoController.class)
public class MemoControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private MemoService memoService;

        private ObjectMapper objectMapper = new ObjectMapper();

        private MemoDTO sampleDto;

        @BeforeEach
        public void setUp() {
                sampleDto = new MemoDTO();
                sampleDto.setContent("测试内容");
                sampleDto.setType(0);
                sampleDto.setUnlockTime(null);
        }

        @Test
        public void testCreateMemo() throws Exception {
                // Mock service 返回新建的 ID
                Mockito.when(memoService.create(any(MemoDTO.class), anyLong()))
                                .thenReturn(100L);

                MvcResult result = mockMvc.perform(post("/api/memo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(sampleDto))
                                .requestAttr("CURRENT_USER_ID", 1L)) // 模拟拦截器注入的属性
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.code", is(200)))
                                .andExpect(jsonPath("$.data", is(100)))
                                .andReturn();
        }

        @Test
        public void testGetMemoList() throws Exception {
                // 构造分页返回对象
                com.baomidou.mybatisplus.extension.plugins.pagination.Page<AppMemo> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                                1, 10);
                page.setTotal(1);
                page.setRecords(java.util.Collections.singletonList(new AppMemo()));
                Mockito.when(memoService.listByUser(eq(1), eq(10), any(), anyLong()))
                                .thenReturn(page);

                mockMvc.perform(get("/api/memo/list")
                                .param("page", "1")
                                .param("size", "10")
                                .requestAttr("CURRENT_USER_ID", 1L))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.code", is(0)))
                                .andExpect(jsonPath("$.data.total", is(1)))
                                .andExpect(jsonPath("$.data.records", hasSize(1)));
        }
}
