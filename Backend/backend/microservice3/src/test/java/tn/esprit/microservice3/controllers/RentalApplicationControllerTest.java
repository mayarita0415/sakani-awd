package tn.esprit.microservice3.controllers;

import tn.esprit.microservice3.security.ApplicationAccessGuard;
import tn.esprit.microservice3.security.SecurityConfig;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import feign.FeignException;
import feign.Request;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.microservice3.entities.RentalApplication;
import tn.esprit.microservice3.enums.ApplicationStatus;
import tn.esprit.microservice3.services.RentalApplicationService;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RentalApplicationController.class)
@Import(SecurityConfig.class)
class RentalApplicationControllerTest {

    private static final String BODY = "{\"studentId\":1,\"housingId\":10,\"message\":\"Bonjour\"}";

    @Autowired MockMvc mockMvc;
    @MockitoBean RentalApplicationService applicationService;
    @MockitoBean ApplicationAccessGuard access;
    @MockitoBean JwtDecoder jwtDecoder;

    @Test
    void post_success_returns201() throws Exception {
        when(applicationService.submitApplication(any())).thenReturn(
                RentalApplication.builder().id(5L).studentId(1L).housingId(10L)
                        .status(ApplicationStatus.PENDING).build());

        mockMvc.perform(studentPost().contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void post_serviceRaises404_returns404() throws Exception {
        when(applicationService.submitApplication(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil etudiant introuvable"));
        mockMvc.perform(studentPost().contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void post_serviceRaises503_returns503() throws Exception {
        when(applicationService.submitApplication(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service profil indisponible"));
        mockMvc.perform(studentPost().contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void post_invalidBody_returns400() throws Exception {
        mockMvc.perform(studentPost().contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":null,\"housingId\":10}"))
                .andExpect(status().isBadRequest());
    }

    // ---- traduction des erreurs Feign par les @ExceptionHandler du controleur ----

    private Request feignRequest() {
        return Request.create(Request.HttpMethod.GET, "http://service/x", Map.of(), null,
                StandardCharsets.UTF_8, null);
    }

    @Test
    void post_remoteNotFound_returns404() throws Exception {
        when(applicationService.submitApplication(any())).thenThrow(
                FeignException.errorStatus("test", feign.Response.builder().status(404)
                        .reason("Not Found").request(feignRequest()).headers(Map.of()).build()));
        mockMvc.perform(studentPost().contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void post_remoteUnreadable_returns502() throws Exception {
        when(applicationService.submitApplication(any()))
                .thenThrow(new DecodeException(200, "JSON illisible", feignRequest()));
        mockMvc.perform(studentPost().contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadGateway());
    }

    @Test
    void post_remoteDown_returns503() throws Exception {
        when(applicationService.submitApplication(any())).thenThrow(
                new RetryableException(-1, "Connection refused", Request.HttpMethod.GET,
                        (Long) null, feignRequest()));
        mockMvc.perform(studentPost().contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isServiceUnavailable());
    }

    private MockHttpServletRequestBuilder studentPost() {
        return post("/api/applications").with(jwt().jwt(j -> j.subject("s1"))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT")));
    }
}
