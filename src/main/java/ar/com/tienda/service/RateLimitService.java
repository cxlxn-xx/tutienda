package ar.com.tienda.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private static final int LOGIN_MAX = 10;
    private static final int LOGIN_BLOCK_MIN = 15;
    private static final int REG_MAX = 20;
    private static final int REG_BLOCK_MIN = 60;

    private static class Entry {
        int attempts;
        LocalDateTime blockedUntil;
    }

    private final ConcurrentHashMap<String, Entry> attempts = new ConcurrentHashMap<>();

    // ---- API pública ----

    public boolean isLoginBlocked(String email) {
        return isBlocked("login:" + normalize(email));
    }

    public void recordLoginFailure(String email) {
        record("login:" + normalize(email), LOGIN_MAX, LOGIN_BLOCK_MIN);
    }

    public void clearLogin(String email) {
        attempts.remove("login:" + normalize(email));
    }

    public boolean isRegistrationBlocked(String ip) {
        return isBlocked("reg:" + normalize(ip));
    }

    public void recordRegistration(String ip) {
        record("reg:" + normalize(ip), REG_MAX, REG_BLOCK_MIN);
    }

    public long minutesLeftForLogin(String email) {
        return minutesLeft("login:" + normalize(email));
    }

    public long minutesLeftForRegistration(String ip) {
        return minutesLeft("reg:" + normalize(ip));
    }

    // ---- Implementación ----

    private String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    private boolean isBlocked(String key) {
        Entry e = attempts.get(key);
        if (e == null) return false;
        if (e.blockedUntil != null) {
            if (LocalDateTime.now().isBefore(e.blockedUntil)) return true;
            attempts.remove(key);
            return false;
        }
        return false;
    }

    private void record(String key, int max, int blockMinutes) {
        attempts.compute(key, (k, e) -> {
            if (e == null) e = new Entry();
            if (e.blockedUntil != null && LocalDateTime.now().isAfter(e.blockedUntil)) {
                e = new Entry(); // expiró el bloqueo, reinicia
            }
            e.attempts++;
            if (e.attempts >= max) {
                e.blockedUntil = LocalDateTime.now().plusMinutes(blockMinutes);
            }
            return e;
        });
    }

    private long minutesLeft(String key) {
        Entry e = attempts.get(key);
        if (e == null || e.blockedUntil == null) return 0;
        long min = Duration.between(LocalDateTime.now(), e.blockedUntil).toMinutes();
        return Math.max(0, min);
    }
}