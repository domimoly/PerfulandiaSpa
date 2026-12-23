package com.example.ms_inventario.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import com.example.ms_inventario.dto.ApiResponse;
import com.example.ms_inventario.dto.ProveedorResponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProveedorClient {

    private final WebClient webClient;

    @Value("${servicios.proveedor}")
    private String url;

    public ProveedorResponse obtenerProveedor(Long id, String token) {
        ApiResponse<ProveedorResponse> response = webClient.get()
                .uri(url + "/api/v2/proveedores/" + id)
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(new org.springframework.core.ParameterizedTypeReference<ApiResponse<ProveedorResponse>>() {})
                .onErrorResume(WebClientResponseException.NotFound.class, e -> Mono.empty())
                .block();

        return response != null ? response.getData() : null;
    }
}