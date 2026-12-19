package com.enterprisebanking.security;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class HttpSecurityInterceptorFilterTest {

    @Test
    void addsCorrelationAndSecurityHeadersAndAcceptsSafeCorrelationId() throws Exception {
        MockMvc mvc = standaloneSetup(new TestController())
                .addFilters(new CorrelationIdFilter())
                .addInterceptors(new SecurityHeadersInterceptor())
                .build();

        mvc.perform(get("/test")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "bank-123:test"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        CorrelationIdFilter.CORRELATION_ID_HEADER,
                        "bank-123:test"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(header().string("Content-Security-Policy",
                        "default-src 'none'; frame-ancestors 'none'"));
    }

    @Test
    void replacesUnsafeCorrelationIdWithUuid() throws Exception {
        MockMvc mvc = standaloneSetup(new TestController())
                .addFilters(new CorrelationIdFilter())
                .build();

        mvc.perform(get("/test")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "bad value"))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER));
    }

    @org.springframework.web.bind.annotation.RestController
    static class TestController {
        @org.springframework.web.bind.annotation.GetMapping("/test")
        String test() {
            return "ok";
        }
    }
}
