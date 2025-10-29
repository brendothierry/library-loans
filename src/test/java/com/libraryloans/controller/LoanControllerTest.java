package com.libraryloans.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraryloans.dto.LoanRequestItem;
import com.libraryloans.dto.LoanRequest;
import com.libraryloans.messaging.LoanProducer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LoanProducer loanProducer;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void deveEnviarLoteDeEmprestimosParaKafka() throws Exception {
        LoanRequest request = new LoanRequest("req-test",
                List.of(new LoanRequestItem(1L, LocalDate.now(), LocalDate.now().plusDays(2))));

        doNothing().when(loanProducer).sendLoanRequest(request);

        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Lote req-test enviado para processamento assíncrono."));
    }
}
