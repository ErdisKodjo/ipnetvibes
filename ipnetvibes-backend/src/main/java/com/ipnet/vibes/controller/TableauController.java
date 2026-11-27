package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.response.TableauResponse;
import com.ipnet.vibes.service.interfaces.TableauService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tableau")
public class TableauController {

    private final TableauService tableau;

    public TableauController(TableauService tableau) {
        this.tableau = tableau;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public TableauResponse lire() {
        return tableau.lire();
    }
}
