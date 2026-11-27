package com.ipnet.vibes.dto.request;

import com.ipnet.vibes.entity.TypeConversation;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record ConversationRequest(@NotNull TypeConversation type, String titre, @NotEmpty List<UUID> participantIds) {
}
