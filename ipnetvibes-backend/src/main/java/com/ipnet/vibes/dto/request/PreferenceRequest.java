package com.ipnet.vibes.dto.request;

public record PreferenceRequest(boolean email, boolean push, boolean digest) {
}
