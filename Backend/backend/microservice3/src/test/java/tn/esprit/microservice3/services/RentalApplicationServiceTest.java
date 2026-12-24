package tn.esprit.microservice3.services;

import feign.FeignException;
import feign.Request;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.microservice3.clients.HousingClient;
import tn.esprit.microservice3.clients.ProfileClient;
import tn.esprit.microservice3.dto.AnnonceDto;
import tn.esprit.microservice3.dto.ApplicationRequest;
import tn.esprit.microservice3.entities.ApplicationStatusHistory;
import tn.esprit.microservice3.entities.RentalApplication;
import tn.esprit.microservice3.enums.ApplicationStatus;
import tn.esprit.microservice3.events.ApplicationAcceptedEvent;
import tn.esprit.microservice3.events.ApplicationEventPublisher;
import tn.esprit.microservice3.repositories.ApplicationStatusHistoryRepository;
import tn.esprit.microservice3.repositories.RentalApplicationRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalApplicationServiceTest {

    @Mock RentalApplicationRepository applicationRepository;
    @Mock ApplicationStatusHistoryRepository historyRepository;
    @Mock HousingClient housingClient;
    @Mock ProfileClient profileClient;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks RentalApplicationService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "housingCheckEnabled", true);
        ReflectionTestUtils.setField(service, "profileCheckEnabled", true);
    }

    private ApplicationRequest request() {
        ApplicationRequest r = new ApplicationRequest();
        r.setStudentId(1L);
        r.setHousingId(10L);
        r.setMessage("Bonjour");
        return r;
    }

    private AnnonceDto annonce(String statut) {
        AnnonceDto a = new AnnonceDto();
        a.setStatut(statut);
        return a;
    }

    private RentalApplication app(ApplicationStatus status) {
        return RentalApplication.builder().id(5L).studentId(1L).housingId(10L).status(status).build();
    }


    private Request feignRequest() {
        return Request.create(Request.HttpMethod.GET, "http://service/x", Map.of(), null,
                StandardCharsets.UTF_8, null);
    }

    private FeignException feignStatus(int status) {
        return FeignException.errorStatus("test", feign.Response.builder()
                .status(status).reason("test").request(feignRequest())
                .headers(Map.of()).build());
    }

    private RetryableException connectionRefused() {
        return new RetryableException(-1, "Connection refused", Request.HttpMethod.GET,
                (Long) null, feignRequest());
    }

    /** L'erreur distante remonte (le controleur la traduit) et rien n'est enregistre. */
    private void assertRemoteFailure(Class<? extends FeignException> expected) {
        assertThrows(expected, () -> service.submitApplication(request()));
        verify(applicationRepository, never()).save(any());
        verifyNoInteractions(historyRepository);
    }

    private void assertSubmitFails(int expectedStatus) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.submitApplication(request()));
        assertEquals(expectedStatus, e.getStatusCode().value());
        verify(applicationRepository, never()).save(any());
        verifyNoInteractions(historyRepository);
    }

    @Test
    void submit_createsPendingApplicationAndHistory() {
        when(housingClient.getAnnoncesByLogement(10L)).thenReturn(List.of(annonce("PUBLIEE")));
        when(applicationRepository.save(any())).thenAnswer(i -> {
            RentalApplication a = i.getArgument(0);
            a.setId(5L);
            return a;
        });

        RentalApplication result = service.submitApplication(request());

        assertEquals(ApplicationStatus.PENDING, result.getStatus());
        ArgumentCaptor<ApplicationStatusHistory> h = ArgumentCaptor.forClass(ApplicationStatusHistory.class);
        verify(historyRepository).save(h.capture());
        assertNull(h.getValue().getOldStatus());
        assertEquals(ApplicationStatus.PENDING, h.getValue().getNewStatus());
    }

    @Test
    void submit_housingNotFound_404() {
        when(housingClient.getAnnoncesByLogement(10L)).thenReturn(List.of());
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.submitApplication(request()));
        assertEquals(404, e.getStatusCode().value());
    }

    @Test
    void submit_housingNotPublished_409() {
        when(housingClient.getAnnoncesByLogement(10L)).thenReturn(List.of(annonce("BROUILLON")));
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.submitApplication(request()));
        assertEquals(409, e.getStatusCode().value());
    }

    @Test
    void submit_duplicate_409() {
        when(housingClient.getAnnoncesByLogement(10L)).thenReturn(List.of(annonce("PUBLIEE")));
        when(applicationRepository.existsByStudentIdAndHousingIdAndStatusIn(eq(1L), eq(10L), any()))
                .thenReturn(true);
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.submitApplication(request()));
        assertEquals(409, e.getStatusCode().value());
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void submit_profileExists_callsMs1ThenMs2() {
        when(housingClient.getAnnoncesByLogement(10L)).thenReturn(List.of(annonce("PUBLIEE")));
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.submitApplication(request());

        verify(profileClient).getProfile(1L);
        verify(housingClient).getAnnoncesByLogement(10L);
    }

    @Test
    void submit_profileNotFound_propagatesNotFound_andMs2NotCalled() {
        doThrow(feignStatus(404)).when(profileClient).getProfile(1L);
        assertRemoteFailure(FeignException.NotFound.class);
        verifyNoInteractions(housingClient);
    }

    @Test
    void submit_ms1Down_propagatesFeignException_andMs2NotCalled() {
        doThrow(connectionRefused()).when(profileClient).getProfile(1L);
        assertRemoteFailure(RetryableException.class);
        verifyNoInteractions(housingClient);
    }

    @Test
    void submit_ms1ServerError_propagatesFeignException() {
        doThrow(feignStatus(500)).when(profileClient).getProfile(1L);
        assertRemoteFailure(FeignException.InternalServerError.class);
    }

    @Test
    void submit_ms2Down_propagatesFeignException() {
        when(housingClient.getAnnoncesByLogement(10L)).thenThrow(connectionRefused());
        assertRemoteFailure(RetryableException.class);
    }

    @Test
    void submit_ms2Returns404_propagatesNotFound() {
        when(housingClient.getAnnoncesByLogement(10L)).thenThrow(feignStatus(404));
        assertRemoteFailure(FeignException.NotFound.class);
    }

    @Test
    void submit_ms2UnreadableResponse_propagatesDecodeException() {
        when(housingClient.getAnnoncesByLogement(10L))
                .thenThrow(new DecodeException(200, "JSON illisible", feignRequest()));
        assertRemoteFailure(DecodeException.class);
    }

    @Test
    void submit_housingNotFound_doesNotSave() {
        when(housingClient.getAnnoncesByLogement(10L)).thenReturn(List.of());
        assertSubmitFails(404);
    }

    @Test
    void submit_housingNotPublished_doesNotSave() {
        when(housingClient.getAnnoncesByLogement(10L)).thenReturn(List.of(annonce("ARCHIVEE")));
        assertSubmitFails(409);
    }

    @Test
    void accept_recordsHistoryAndPublishesEvent() {
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app(ApplicationStatus.PENDING)));
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        RentalApplication result = service.updateStatus(5L, ApplicationStatus.ACCEPTED);

        assertEquals(ApplicationStatus.ACCEPTED, result.getStatus());
        verify(historyRepository).save(any());
        ArgumentCaptor<ApplicationAcceptedEvent> ev = ArgumentCaptor.forClass(ApplicationAcceptedEvent.class);
        verify(eventPublisher).publishApplicationAccepted(ev.capture());
        assertEquals(10L, ev.getValue().housingId());
    }

    @Test
    void reject_doesNotPublishEvent() {
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app(ApplicationStatus.PENDING)));
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.updateStatus(5L, ApplicationStatus.REJECTED);

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void updateStatus_onProcessedApplication_409() {
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app(ApplicationStatus.ACCEPTED)));
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.updateStatus(5L, ApplicationStatus.REJECTED));
        assertEquals(409, e.getStatusCode().value());
    }

    @Test
    void cancel_pending_setsCancelled() {
        RentalApplication a = app(ApplicationStatus.PENDING);
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(a));

        service.cancelApplication(5L);

        assertEquals(ApplicationStatus.CANCELLED, a.getStatus());
        verify(historyRepository).save(any());
    }

    @Test
    void cancel_processed_409() {
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app(ApplicationStatus.REJECTED)));
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.cancelApplication(5L));
        assertEquals(409, e.getStatusCode().value());
    }
}