package com.gratex.bl.controller

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Unified API error response format")
class RestErrorPayload {

    @Schema(description = "Internal error code for the client application")
    String code

    @Schema(description = "Human-readable error explanation")
    String message

    @Schema(description = "Additional technical error information")
    Map<String,Object> hints

    @Schema(description = "All nested user messages")
    List<String> allMessages = []

    @Schema(description = "All message parameters")
    Object[] params

}
