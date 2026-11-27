package com.ipnet.vibes.service.interfaces;

import java.util.UUID;

public interface PisteAudit {

    void noter(UUID acteurId, String action, String entite, String reference);
}
