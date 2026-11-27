package com.ipnet.vibes.controller;

import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.utils.SignatureFichier;
import com.ipnet.vibes.service.interfaces.StockageFichiers;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/fichiers")
public class FichierController {

    private final StockageFichiers stockage;
    private final SignatureFichier signature;

    public FichierController(StockageFichiers stockage, SignatureFichier signature) {
        this.stockage = stockage;
        this.signature = signature;
    }

    @GetMapping("/lien")
    public Map<String, String> lien(@RequestParam String cle) {
        return Map.of("url", stockage.lienSigne(cle, Duration.ofMinutes(10)));
    }

    @GetMapping("/signe")
    public ResponseEntity<byte[]> signe(@RequestParam String cle, @RequestParam long exp, @RequestParam String sig) {
        if (cle.startsWith("devoirs/")) {
            throw new ApiException(HttpStatus.FORBIDDEN, "LIEN_REFUSE", "Un devoir chiffré ne s'ouvre pas par un lien public");
        }
        if (!signature.valide(cle, exp, sig)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "LIEN_INVALIDE", "Lien expiré ou signature incorrecte");
        }
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(stockage.lire(cle));
    }
}
