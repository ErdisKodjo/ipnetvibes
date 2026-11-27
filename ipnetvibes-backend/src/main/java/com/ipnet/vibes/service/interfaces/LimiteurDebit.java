package com.ipnet.vibes.service.interfaces;

import java.time.Duration;

public interface LimiteurDebit {

    boolean autoriser(String cle, int maximum, Duration fenetre);
}
