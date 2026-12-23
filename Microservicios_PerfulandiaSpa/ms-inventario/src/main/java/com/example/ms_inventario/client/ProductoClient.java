package com.example.ms_inventario.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import com.example.ms_inventario.dto.ApiResponse;
import com.example.ms_inventario.dto.ProductoResponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductoClient {

    private final WebClient webClient;

    @Value("${servicios.producto}")
    private String url;

    public ProductoResponse obtenerProducto(Long id, String token) {
        ApiResponse<ProductoResponse> response = webClient.get()
                .uri(url + "/api/v2/productos/" + id)
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(new org.springframework.core.ParameterizedTypeReference<ApiResponse<ProductoResponse>>() {})
                .onErrorResume(WebClientResponseException.NotFound.class, e -> Mono.empty())
                .block();

        return response != null ? response.getData() : null;
    }
}
