package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.JourSemaine;
import com.ipnet.vibes.entity.Seance;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface EmploiDuTempsService {

    Seance planifier(UUID filiereId, UUID coursId, String salle, JourSemaine jour, LocalTime debut, LocalTime fin);
    List<Seance> deLaFiliere(UUID filiereId);
    String ical(UUID filiereId);
}
