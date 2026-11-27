package com.ipnet.vibes.config;

import com.ipnet.vibes.service.interfaces.CacheLectures;
import com.ipnet.vibes.service.interfaces.JetonsRevoques;
import com.ipnet.vibes.service.interfaces.LimiteurDebit;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Configuration
@ConditionalOnExpression("!'${ipnet.redis.hote:}'.isBlank()")
public class AdaptateursRedis {

    @Bean(destroyMethod = "destroy")
    LettuceConnectionFactory lettuce(IpnetProperties properties) {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(properties.redis().hote(), properties.redis().port());
        factory.afterPropertiesSet();
        return factory;
    }

    @Bean
    StringRedisTemplate redis(LettuceConnectionFactory factory) {
        StringRedisTemplate template = new StringRedisTemplate(factory);
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    CacheLectures cacheLectures(StringRedisTemplate redis) {
        return new CacheRedis(redis);
    }

    @Bean
    JetonsRevoques jetonsRevoques(StringRedisTemplate redis) {
        return new JetonsRedis(redis);
    }

    @Bean
    LimiteurDebit limiteurDebit(StringRedisTemplate redis, Clock clock) {
        return new LimiteurRedis(redis, clock);
    }

    static final class CacheRedis implements CacheLectures {
        private final StringRedisTemplate redis;

        CacheRedis(StringRedisTemplate redis) {
            this.redis = redis;
        }

        @Override
        public void memoriser(String cle, String valeur, Duration duree) {
            redis.opsForValue().set("cache:" + cle, valeur, duree);
        }

        @Override
        public Optional<String> lire(String cle) {
            return Optional.ofNullable(redis.opsForValue().get("cache:" + cle));
        }

        @Override
        public long version(String espace) {
            String valeur = redis.opsForValue().get("version:" + espace);
            return valeur == null ? 0 : Long.parseLong(valeur);
        }

        @Override
        public void invalider(String espace) {
            redis.opsForValue().increment("version:" + espace);
        }
    }

    static final class JetonsRedis implements JetonsRevoques {
        private final StringRedisTemplate redis;

        JetonsRedis(StringRedisTemplate redis) {
            this.redis = redis;
        }

        @Override
        public void revoquerJeton(String jti, Duration duree) {
            if (jti != null && !jti.isBlank() && !duree.isNegative() && !duree.isZero()) {
                redis.opsForValue().set("revoke:jti:" + jti, "1", duree);
            }
        }

        @Override
        public void revoquerCompte(UUID utilisateurId, Instant depuis) {
            redis.opsForValue().set("revoke:compte:" + utilisateurId, Long.toString(depuis.toEpochMilli()));
        }

        @Override
        public boolean refuse(String jti, UUID utilisateurId, Instant emisLe) {
            if (jti != null && Boolean.TRUE.equals(redis.hasKey("revoke:jti:" + jti))) {
                return true;
            }
            String depuis = redis.opsForValue().get("revoke:compte:" + utilisateurId);
            return depuis != null && emisLe.toEpochMilli() <= Long.parseLong(depuis);
        }
    }

    static final class LimiteurRedis implements LimiteurDebit {
        private final StringRedisTemplate redis;
        private final Clock clock;

        LimiteurRedis(StringRedisTemplate redis, Clock clock) {
            this.redis = redis;
            this.clock = clock;
        }

        @Override
        public boolean autoriser(String cle, int maximum, Duration fenetre) {
            String bucket = "rl:" + cle + ":" + (clock.millis() / fenetre.toMillis());
            Long nombre = redis.opsForValue().increment(bucket);
            if (nombre != null && nombre == 1) {
                redis.expire(bucket, fenetre.plusSeconds(1));
            }
            return nombre != null && nombre <= maximum;
        }
    }
}
