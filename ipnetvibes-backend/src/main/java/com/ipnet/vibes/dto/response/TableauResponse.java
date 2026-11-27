package com.ipnet.vibes.dto.response;

public record TableauResponse(
        long comptes,
        long comptesActifs,
        long comptesSuspendus,
        long filieres,
        long cours,
        long publications,
        long signalementsOuverts,
        long evenementsPublies,
        long conversations,
        long annonces
) {
}
