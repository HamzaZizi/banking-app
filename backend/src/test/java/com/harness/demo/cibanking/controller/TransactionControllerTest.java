package com.harness.demo.cibanking.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void search_withNoParams_returnsAllTransactions() throws Exception {
        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void search_withQuery_filtersTransactions() throws Exception {
        mockMvc.perform(get("/api/transactions").param("query", "salary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void search_withCategory_filtersTransactions() throws Exception {
        mockMvc.perform(get("/api/transactions").param("category", "Income"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].category", everyItem(is("Income"))));
    }

    @Test
    void search_withType_filtersTransactions() throws Exception {
        mockMvc.perform(get("/api/transactions").param("type", "CREDIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].type", everyItem(is("CREDIT"))));
    }

    @Test
    void search_withAccountId_filtersTransactions() throws Exception {
        mockMvc.perform(get("/api/transactions").param("accountId", "acc-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].accountId", everyItem(is("acc-001"))));
    }

    @Test
    void search_withDateRange_filtersTransactions() throws Exception {
        mockMvc.perform(get("/api/transactions")
                        .param("from", "2026-07-01")
                        .param("to", "2026-07-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void categories_returnsSortedCategories() throws Exception {
        mockMvc.perform(get("/api/transactions/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0]").isString());
    }
}
