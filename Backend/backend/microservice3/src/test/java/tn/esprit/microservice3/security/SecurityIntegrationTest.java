package tn.esprit.microservice3.security;

import tn.esprit.microservice3.clients.HousingClient;
import tn.esprit.microservice3.clients.ProfileClient;
import tn.esprit.microservice3.dto.AnnonceDto;
import tn.esprit.microservice3.dto.ProfileDto;
import tn.esprit.microservice3.entities.OutboxEvent;
import tn.esprit.microservice3.entities.RentalApplication;
import tn.esprit.microservice3.enums.ApplicationStatus;
import tn.esprit.microservice3.messaging.OutboxRelay;
import tn.esprit.microservice3.repositories.OutboxEventRepository;
import tn.esprit.microservice3.repositories.RentalApplicationRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:securitydb"
})
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired RentalApplicationRepository applications;
    @Autowired OutboxEventRepository outbox;
    @MockitoBean ProfileClient profileClient;
    @MockitoBean HousingClient housingClient;
    @MockitoBean OutboxRelay relay;
    @MockitoBean JwtDecoder jwtDecoder;

    private Long id;

    @BeforeEach
    void setUp() {
        outbox.deleteAll();
        applications.deleteAll();
        id = applications.save(RentalApplication.builder()
                .studentId(1L).housingId(10L).status(ApplicationStatus.PENDING).build()).getId();

        ProfileDto profile = new ProfileDto();
        profile.setEmail("alice@test.tn");
        when(profileClient.getProfile(1L)).thenReturn(profile);

        AnnonceDto annonce = new AnnonceDto();
        annonce.setStatut("PUBLIEE");
        annonce.setProprietaireId("owner-1");
        when(housingClient.getAnnoncesByLogement(10L)).thenReturn(List.of(annonce));
    }

    private RequestPostProcessor user(String role, String sub, String email) {
        return SecurityMockMvcRequestPostProcessors.jwt()
                .jwt(j -> j.subject(sub).claim("email", email).claim("email_verified", true))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void noToken_401() throws Exception {
        mockMvc.perform(get("/api/applications/{id}", id)).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidToken_401() throws Exception {
        when(jwtDecoder.decode("bad")).thenThrow(new BadJwtException("invalide"));
        mockMvc.perform(get("/api/applications/{id}", id).header("Authorization", "Bearer bad"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void student_readsOwn_butNotAnothers() throws Exception {
        mockMvc.perform(get("/api/applications/student/1").with(user("STUDENT", "a", "alice@test.tn")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/applications/student/1").with(user("STUDENT", "b", "bob@test.tn")))
                .andExpect(status().isForbidden());
    }

    @Test
    void otherOwner_cannotAccept_403() throws Exception {
        mockMvc.perform(patch("/api/applications/{id}/status", id)
                        .with(user("OWNER", "owner-2", "x@test.tn"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isForbidden());
        assertEquals(0, outbox.count());
    }

    @Test
    void owner_accepts_oneOutboxEvent() throws Exception {
        for (int expected : new int[] {200, 409}) {
            mockMvc.perform(patch("/api/applications/{id}/status", id)
                            .with(user("OWNER", "owner-1", "o@test.tn"))
                            .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACCEPTED\"}"))
                    .andExpect(status().is(expected));
        }
        assertEquals(1, outbox.count());
        OutboxEvent event = outbox.findAll().get(0);
        org.junit.jupiter.api.Assertions.assertTrue(event.getPayload().contains("\"eventDate\""));
    }

    @Test
    void admin_listsAll_studentCannot() throws Exception {
        mockMvc.perform(get("/api/applications").with(user("ADMIN", "z", "z@test.tn")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/applications").with(user("STUDENT", "a", "alice@test.tn")))
                .andExpect(status().isForbidden());
    }
}
