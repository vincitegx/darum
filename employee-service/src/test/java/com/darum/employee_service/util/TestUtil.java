package com.darum.employee_service.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TestUtil {

    public static <T> Page<T> parsePage(String json, Class<T> contentClass, ObjectMapper objectMapper) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode content = root.get("content");
            JsonNode pageable = root.get("pageable");

            List<T> elements = objectMapper.readValue(
                    content.toString(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, contentClass)
            );

            int pageNumber = root.get("number").asInt();
            int pageSize = root.get("size").asInt();
            long totalElements = root.get("totalElements").asLong();

            PageRequest pageRequest = PageRequest.of(pageNumber, pageSize);
            return new PageImpl<>(elements, pageRequest, totalElements);

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse page", e);
        }
    }
}
