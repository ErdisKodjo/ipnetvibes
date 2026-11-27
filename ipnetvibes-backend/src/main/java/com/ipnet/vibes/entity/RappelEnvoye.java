package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "rappel_envoye")
public class RappelEnvoye extends BaseEntity {

    @Column(nullable = false, unique = true, length = 120)
    private String cle;

    protected RappelEnvoye() {
    }

    public RappelEnvoye(String cle) {
        this.cle = cle;
    }
}
