package com.example.ms_resena.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import com.example.ms_resena.dto.UsuarioResponse;
import com.example.ms_resena.dto.ApiResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UsuarioClient {

    private final WebClient webClient;

    @Value("${servicios.usuario}")
    private String url;

    public UsuarioResponse obtenerUsuario(Long id, String token) {
        ApiResponse<UsuarioResponse> response = webClient.get()
                .uri(url + "/api/v2/usuarios/" + id)
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(new org.springframework.core.ParameterizedTypeReference<ApiResponse<UsuarioResponse>>() {})
                .onErrorResume(WebClientResponseException.NotFound.class, e -> Mono.empty())
                .block();

        return response != null ? response.getData() : null;
    }
}
