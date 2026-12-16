package com.example.apisessoes.services;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class WhatsAppWebhookService {
      private static final Logger logger =
            LoggerFactory.getLogger(WhatsAppWebhookService.class);

    private final ObjectMapper objectMapper;

    public WhatsAppWebhookService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void processarWebhook(byte[] payload) {

        try {

            JsonNode root = objectMapper.readTree(payload);

            JsonNode entries = root.path("entry");

            if (!entries.isArray()) {
                logger.warn("Webhook recebido sem o campo entry.");
                return;
            }

            for (JsonNode entry : entries) {

                JsonNode changes = entry.path("changes");

                if (!changes.isArray()) {
                    continue;
                }

                for (JsonNode change : changes) {

                    JsonNode value = change.path("value");

                    JsonNode messages = value.path("messages");

                    JsonNode statuses = value.path("statuses");

                    // Mensagens recebidas
                    if (messages.isArray()) {

                        for (JsonNode message : messages) {

                            String messageId =
                                    message.path("id").asText("");

                            String messageType =
                                    message.path("type").asText("");

                            logger.info(
                                    "Mensagem recebida pelo WhatsApp. ID: {}, Tipo: {}",
                                    messageId,
                                    messageType
                            );
                        }
                    }

                    // Atualizações de status
                    if (statuses.isArray()) {

                        for (JsonNode status : statuses) {

                            String messageId =
                                    status.path("id").asText("");

                            String statusName =
                                    status.path("status").asText("");

                            logger.info(
                                    "Status de mensagem WhatsApp. ID: {}, Status: {}",
                                    messageId,
                                    statusName
                            );
                        }
                    }
                }
            }

        } catch (Exception exception) {

            logger.error(
                    "Erro ao processar notificação recebida do WhatsApp.",
                    exception
            );

            throw new IllegalArgumentException(
                    "Não foi possível processar o webhook do WhatsApp.",
                    exception
            );
        }
    }
}
