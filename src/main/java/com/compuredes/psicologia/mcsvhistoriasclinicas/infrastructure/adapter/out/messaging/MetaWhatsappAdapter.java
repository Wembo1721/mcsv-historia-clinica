package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.messaging;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.WhatsappPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "app.whatsapp.provider", havingValue = "meta")
public class MetaWhatsappAdapter implements WhatsappPort {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String accessToken;
    private final String phoneNumberId;
    private final String apiVersion;
    private final String templateNameCita;
    private final String templateNameHistoria;
    private final String languageCode;

    public MetaWhatsappAdapter(
            ObjectMapper objectMapper,
            @Value("${app.meta.access-token}") String accessToken,
            @Value("${app.meta.phone-number-id}") String phoneNumberId,
            @Value("${app.meta.api-version:v21.0}") String apiVersion,
            @Value("${app.meta.template-name-cita}") String templateNameCita,
            @Value("${app.meta.template-name-historia}") String templateNameHistoria,
            @Value("${app.meta.language-code:es}") String languageCode
    ) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = objectMapper;
        this.accessToken = accessToken;
        this.phoneNumberId = phoneNumberId;
        this.apiVersion = apiVersion;
        this.templateNameCita = templateNameCita;
        this.templateNameHistoria = templateNameHistoria;
        this.languageCode = languageCode;
    }

    @Override
    public void enviarNotificacionCita(String to, List<String> parametros) {
        enviarPlantilla(to, templateNameCita, parametros);
    }

    @Override
    public void enviarNotificacionHistoria(String to, List<String> parametros) {
        enviarPlantilla(to, templateNameHistoria, parametros);
    }

    private void enviarPlantilla(String to, String templateName, List<String> parametros) {
        if (parametros == null || parametros.size() < 4) {
            throw new IllegalArgumentException(
                    "Se esperaban al menos 4 parámetros para la plantilla '" + templateName + "', recibidos: " +
                            (parametros == null ? 0 : parametros.size())
            );
        }

        String normalizedTo = normalizeToMeta(to);
        String url = "https://graph.facebook.com/" + apiVersion + "/" + phoneNumberId + "/messages";

        // Transforma dinámicamente la lista de strings al formato exigido por Meta
        List<Map<String, Object>> metaParameters = parametros.stream()
                .map(valor -> Map.<String, Object>of(
                        "type", "text",
                        "text", valor != null ? valor.trim() : ""
                ))
                .toList();

        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "to", normalizedTo,
                "type", "template",
                "template", Map.of(
                        "name", templateName,
                        "language", Map.of("code", languageCode),
                        "components", List.of(
                                Map.of(
                                        "type", "body",
                                        "parameters", metaParameters
                                )
                        )
                )
        );

        try {
            String json = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Meta WhatsApp API error. status=" + response.statusCode() + ", body=" + response.body()
                );
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error de red/IO enviando mensaje por Meta WhatsApp hacia " + url, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Hilo interrumpido enviando mensaje por Meta WhatsApp", e);
        }
    }

    private String normalizeToMeta(String number) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("El número de teléfono destino no puede estar vacío");
        }
        String n = number.trim()
                .replace("whatsapp:", "")
                .replaceAll("[\\s\\-()]", "");

        if (n.startsWith("+")) {
            n = n.substring(1);
        }
        if (n.startsWith("0") && n.length() == 10) {
            n = "593" + n.substring(1);
        }
        return n;
    }
}
