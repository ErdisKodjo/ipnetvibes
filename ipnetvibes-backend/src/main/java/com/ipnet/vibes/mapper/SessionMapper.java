package com.ipnet.vibes.mapper;

import com.ipnet.vibes.service.impl.Session;
import com.ipnet.vibes.dto.response.SessionResponse;

public final class SessionMapper {

    private SessionMapper() {
    }

    public static SessionResponse from(Session session) {
        return new SessionResponse(session.accessToken(), session.refreshToken(), session.expiresIn(), session.role().name());
    }
}
