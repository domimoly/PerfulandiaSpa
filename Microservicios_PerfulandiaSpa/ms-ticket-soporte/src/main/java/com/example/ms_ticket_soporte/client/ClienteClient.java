package com.example.ms_ticket_soporte.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import com.example.ms_ticket_soporte.dto.ApiResponse;
import com.example.ms_ticket_soporte.dto.ClienteResponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ClienteClient {

    private final WebClient webClient;

    @Value("${servicios.cliente}")
    private String url;

    public ClienteResponse obtenerCliente(Long id, String token) {
        ApiResponse<ClienteResponse> response = webClient.get()
                .uri(url + "/api/v2/clientes/" + id)
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(new org.springframework.core.ParameterizedTypeReference<ApiResponse<ClienteResponse>>() {})
                .onErrorResume(WebClientResponseException.NotFound.class, e -> Mono.empty())
                .block();

        return response != null ? response.getData() : null;
    }
}
