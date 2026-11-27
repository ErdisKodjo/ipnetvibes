package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Notification;
import com.ipnet.vibes.dto.response.NotificationResponse;

public final class NotificationMapper {

    private NotificationMapper() {
    }

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(notification.getPublicId(), notification.getType(), notification.getTitre(),
                notification.getCorps(), notification.isLue(), notification.getCreeLe());
    }
}
