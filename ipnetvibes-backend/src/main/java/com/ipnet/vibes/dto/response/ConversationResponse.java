package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.TypeConversation;
import java.time.Instant;
import java.util.UUID;

public record ConversationResponse(UUID publicId, TypeConversation type, String titre, Instant majLe) {

}
