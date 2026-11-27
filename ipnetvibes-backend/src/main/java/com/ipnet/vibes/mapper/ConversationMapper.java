package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Conversation;
import com.ipnet.vibes.dto.response.ConversationResponse;

public final class ConversationMapper {

    private ConversationMapper() {
    }

    public static ConversationResponse from(Conversation conversation) {
        return new ConversationResponse(conversation.getPublicId(), conversation.getType(), conversation.getTitre(), conversation.getMajLe());
    }
}
