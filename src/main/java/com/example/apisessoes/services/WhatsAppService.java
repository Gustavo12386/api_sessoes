package com.example.apisessoes.services;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.example.apisessoes.config.WhatsAppProperties;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class WhatsAppService {
    private final RestClient whatsappRestClient;
    private final WhatsAppProperties properties;

    public WhatsAppService(
            @Qualifier("whatsappRestClient")
            RestClient whatsappRestClient,
            WhatsAppProperties properties) {

        this.whatsappRestClient = whatsappRestClient;
        this.properties = properties;
    }

    public void enviarTemplate( String telefone, String nome, String data, String horario, String meetLink ) {

        validarConfiguracao();

        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException(
                    "Telefone do paciente não informado."
            );
        }

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome do paciente não informado."
            );
        }

        if (meetLink == null || meetLink.isBlank()) {
            throw new IllegalArgumentException(
                    "Link do Google Meet não informado."
            );
        }

        String numero = normalizarTelefoneBrasileiro(telefone);

        Map<String, Object> body = Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", numero,
                "type", "template",
                "template", Map.of(
                        "name", properties.getTemplateName(),
                        "language", Map.of(
                                "code", properties.getTemplateLanguage()
                        ),
                        "components", List.of(
                                Map.of(
                                        "type", "body",
                                        "parameters", List.of(
                                                parametroTexto(nome),
                                                parametroTexto(data),
                                                parametroTexto(horario),
                                                parametroTexto(meetLink)
                                        )
                                )
                        )
                )
        );

        String endpoint = "/" +
                properties.getApiVersion() +
                "/" +
                properties.getPhoneNumberId() +
                "/messages";

        try {

            Map<?, ?> response = whatsappRestClient
                    .post()
                    .uri(endpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            log.info(
                    "Solicitação de envio WhatsApp aceita pela Meta para o paciente."
            );

            if (response != null && response.containsKey("messages")) {
                log.info("Resposta da API WhatsApp recebida com sucesso.");
            }

        } catch (RestClientResponseException exception) {

            log.error(
                    "Erro da WhatsApp Cloud API. HTTP Status: {}. Resposta: {}",
                    exception.getStatusCode(),
                    exception.getResponseBodyAsString()
            );

            throw new IllegalStateException(
                    "Falha ao enviar mensagem pela WhatsApp Cloud API.",
                    exception
            );
        }
    }

    private Map<String, String> parametroTexto(String valor) {

        return Map.of(
                "type", "text",
                "text", valor
        );
    }

    private String normalizarTelefoneBrasileiro(String telefone) {

        String numero = telefone.replaceAll("[^0-9]", "");

        // Número brasileiro com código do país.
        if (numero.startsWith("55")
                && (numero.length() == 12 || numero.length() == 13)) {
            return numero;
        }

        // Número brasileiro sem código do país.
        if (numero.length() == 10 || numero.length() == 11) {
            return "55" + numero;
        }

        throw new IllegalArgumentException(
                "Telefone inválido. Informe um número brasileiro com DDD."
        );
    }

    private void validarConfiguracao() {

        if (properties.getBaseUrl() == null
                || properties.getApiVersion() == null
                || properties.getPhoneNumberId() == null
                || properties.getAccessToken() == null
                || properties.getTemplateName() == null
                || properties.getTemplateLanguage() == null) {

            throw new IllegalStateException(
                    "Configuração incompleta da WhatsApp Cloud API."
            );
        }
    }
}
