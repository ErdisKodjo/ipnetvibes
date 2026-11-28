package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.StockageFichiers;
import com.ipnet.vibes.utils.ChiffrementFichiers;

import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.config.IpnetProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.net.URI;
import java.time.Duration;
import java.util.UUID;

@Component
@ConditionalOnExpression("!'${ipnet.minio.endpoint:}'.isBlank()")
public class StockageMinio implements StockageFichiers {

    private final S3Client client;
    private final S3Presigner presigner;
    private final String bucket;
    private final ChiffrementFichiers chiffrement;

    public StockageMinio(IpnetProperties properties, ChiffrementFichiers chiffrement) {
        IpnetProperties.Minio minio = properties.minio();
        this.chiffrement = chiffrement;
        this.bucket = minio.bucket();
        var identifiants = StaticCredentialsProvider.create(AwsBasicCredentials.create(minio.accessKey(), minio.secretKey()));
        var style = S3Configuration.builder().pathStyleAccessEnabled(true).build();
        URI endpoint = URI.create(minio.endpoint());
        this.client = S3Client.builder()
                .endpointOverride(endpoint)
                .credentialsProvider(identifiants)
                .region(Region.US_EAST_1)
                .serviceConfiguration(style)
                .build();
        this.presigner = S3Presigner.builder()
                .endpointOverride(endpoint)
                .credentialsProvider(identifiants)
                .region(Region.US_EAST_1)
                .serviceConfiguration(style)
                .build();
        preparerBucket();
    }

    @Override
    public void supprimer(String cle) {
        try {
            client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(cle).build());
        } catch (S3Exception exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "STOCKAGE", "Le fichier n'a pas pu être supprimé");
        }
    }

    @Override
    public String deposer(String dossier, String nom, byte[] contenu) {
        String propre = nom.replaceAll("[^a-zA-Z0-9._-]", "_");
        String cle = dossier + "/" + UUID.randomUUID() + "-" + propre;
        byte[] octets = chiffrement.proteger(dossier, contenu);
        try {
            client.putObject(PutObjectRequest.builder().bucket(bucket).key(cle).build(), RequestBody.fromBytes(octets));
        } catch (S3Exception exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "STOCKAGE", "Le fichier n'a pas pu être enregistré");
        }
        return cle;
    }

    @Override
    public byte[] lire(String cle) {
        try {
            byte[] octets = client.getObjectAsBytes(GetObjectRequest.builder().bucket(bucket).key(cle).build()).asByteArray();
            return chiffrement.ouvrir(octets);
        } catch (S3Exception exception) {
            throw new ApiException(HttpStatus.NOT_FOUND, "FICHIER_INTROUVABLE", "Fichier introuvable");
        }
    }

    @Override
    public String lienSigne(String cle, Duration duree) {
        if (cle.startsWith("devoirs/")) {
            throw new ApiException(HttpStatus.FORBIDDEN, "LIEN_REFUSE", "Un devoir chiffré ne s'ouvre pas par un lien public");
        }
        GetObjectPresignRequest demande = GetObjectPresignRequest.builder()
                .signatureDuration(duree)
                .getObjectRequest(GetObjectRequest.builder().bucket(bucket).key(cle).build())
                .build();
        return presigner.presignGetObject(demande).url().toString();
    }

    private void preparerBucket() {
        for (int essai = 1; essai <= 15; essai++) {
            try {
                client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
                return;
            } catch (NoSuchBucketException absent) {
                client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
                return;
            } catch (S3Exception exception) {
                if (exception.statusCode() == 404) {
                    client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
                    return;
                }
                attendre(essai, exception);
            } catch (RuntimeException exception) {
                attendre(essai, exception);
            }
        }
    }

    private static void attendre(int essai, Exception exception) {
        if (essai == 15) {
            throw new IllegalStateException("MinIO indisponible", exception);
        }
        try {
            Thread.sleep(2_000);
        } catch (InterruptedException interrompu) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interrompu);
        }
    }
}
