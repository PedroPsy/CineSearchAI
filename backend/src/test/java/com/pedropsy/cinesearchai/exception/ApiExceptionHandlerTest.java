package com.pedropsy.cinesearchai.exception;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.Method;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();
    private final HttpServletRequest request = mock(HttpServletRequest.class);

    @Test
    void handleExternalServiceExceptionReturnsBadGatewayPayload() {
        ResponseEntity<Map<String, Object>> response = handler.handleExternalServiceException(
                new ExternalServiceException("TMDb unavailable"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).containsEntry("status", 502)
                .containsEntry("error", "Bad Gateway")
                .containsEntry("message", "TMDb unavailable");
        assertThat(response.getBody()).containsKey("timestamp");
    }

    @Test
    void handleValidationReturnsBadRequestPayload() throws Exception {
        Method method = SampleController.class.getDeclaredMethod("handle", String.class);
        MethodParameter parameter = new MethodParameter(method, 0);
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(
                parameter,
                new BeanPropertyBindingResult(new SampleController(), "sampleController")
        );

        ResponseEntity<Map<String, Object>> response = handler.handleValidation(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("status", 400)
                .containsEntry("error", "Bad Request")
                .containsEntry("message", "Request validation failed");
        assertThat(response.getBody()).containsKey("timestamp");
    }

    @Test
    void handleGenericReturnsInternalServerErrorPayload() {
        ResponseEntity<Map<String, Object>> response = handler.handleGeneric(new RuntimeException("boom"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).containsEntry("status", 500)
                .containsEntry("error", "Internal Server Error")
                .containsEntry("message", "Unexpected server error");
        assertThat(response.getBody()).containsKey("timestamp");
    }

    private static final class SampleController {
        @SuppressWarnings("unused")
        void handle(String value) {
        }
    }
}
