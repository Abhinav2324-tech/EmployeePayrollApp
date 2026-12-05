/*
 * Checks the response envelope and the JSON shape sent to payroll clients.
 */
package com.bridgelabz.employeepayrollapp.dto;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.json.JsonMapper;

class ResponseDTOTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void retainsTheMessage() {
        // Check that the message returned by the getter matches the supplied text.
        assertEquals("Created", new ResponseDTO("Created", 12).getMessage());
    }

    @Test
    void retainsTheOriginalPayload() {
        // Verify the envelope keeps the payload object supplied by the service.
        var payload = List.of(12, 14);
        assertSame(payload, new ResponseDTO("Listed", payload).getData());
    }

    @Test
    void acceptsAnAbsentPayload() {
        // Check how the envelope represents an operation with no data.
        assertNull(new ResponseDTO("Empty", null).getData());
    }

    @Test
    void serializesMessageAndNumericData() {
        // Verify the status text and numeric result remain separate JSON fields.
        var json = mapper.readTree(mapper.writeValueAsString(new ResponseDTO("Deleted", 12)));
        assertEquals("Deleted", json.get("message").asText());
        assertEquals(12, json.get("data").asInt());
    }

    @Test
    void keepsStructuredPayloadInsideData() {
        // Serialize a structured result and verify that its fields stay nested.
        var envelope = new ResponseDTO("Listed", Map.of("employeeId", 12));
        var json = mapper.readTree(mapper.writeValueAsString(envelope));
        assertEquals(12, json.get("data").get("employeeId").asInt());
    }
}
