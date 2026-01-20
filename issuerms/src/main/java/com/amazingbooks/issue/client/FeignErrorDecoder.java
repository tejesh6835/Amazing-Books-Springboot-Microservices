package com.amazingbooks.issue.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {

        HttpStatus status = HttpStatus.resolve(response.status());
        String message = "Downstream service error";

        try {
            if (response.body() != null) {
                try (InputStream is = response.body().asInputStream()) {
                    String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                    try {
                        JsonNode node = mapper.readTree(body);
                        if (node.has("message")) {
                            message = node.get("message").asText();
                        } else if (node.has("error")) {
                            message = node.get("error").asText();
                        } else {
                            message = body;
                        }
                    } catch (Exception ignore) {
                        message = body;
                    }
                }
            }
        } catch (Exception ignored) {}

        if (status != null) {
            return new ResponseStatusException(status, message);
        }

        return defaultDecoder.decode(methodKey, response);
    }
}
