package org.example.adapters.out.http;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthorizerResponse(
    @JsonProperty("status") String status,
    @JsonProperty("data") Data data
) {

    public record Data(
        @JsonProperty("authorization") Boolean authorization
    ) {
    }
}
