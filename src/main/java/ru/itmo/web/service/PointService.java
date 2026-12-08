package ru.itmo.web.service;

import org.springframework.stereotype.Service;
import ru.itmo.web.model.PointResult;
import ru.itmo.web.repository.PointRepository;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class PointService {

    private static final double[] ALLOWED_R = {1.0, 1.5, 2.0, 2.5, 3.0};

    private final PointRepository pointRepository;

    public PointService(PointRepository pointRepository) {
        this.pointRepository = pointRepository;
    }

    public List<PointResult> getResults() {
        return pointRepository.findAll();
    }

    public int getTotalCount() {
        return pointRepository.countAll();
    }

    public long getHitCount() {
        return pointRepository.countHits();
    }

    public long getMissCount() {
        return pointRepository.countMisses();
    }

    public String getLastClearedAt() {
        return pointRepository.getLastClearedAt();
    }

    public void clear() {
        String nowStr = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT);
        pointRepository.clear(nowStr);
    }

    public void checkAndSave(String xRaw, String yRaw, String rRaw) {
        long startTime = System.nanoTime();

        double x = parseDouble(xRaw);
        double y = parseDouble(yRaw);
        double r = parseDouble(rRaw);

        if (x < -5.0 || x > 5.0 || y <= -5.0 || y >= 5.0 || !isValidR(r)) {
            throw new IllegalArgumentException("Некорректные значения координат или радиуса");
        }

        boolean hit = checkHit(x, y, r);
        double execTimeMs = (System.nanoTime() - startTime) / 1_000_000.0;
        String execTimeStr = String.format(Locale.US, "%.4f мс", execTimeMs);
        String nowStr = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT);

        PointResult result = new PointResult(x, y, r, hit, nowStr, execTimeStr);
        pointRepository.save(result);
    }

    private double parseDouble(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Пустой параметр");
        }
        try {
            double value = Double.parseDouble(raw.trim().replace(',', '.'));
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Некорректное число");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр должен быть числом");
        }
    }

    private boolean isValidR(double r) {
        for (double allowed : ALLOWED_R) {
            if (Math.abs(r - allowed) < 1e-6) {
                return true;
            }
        }
        return false;
    }

    private boolean checkHit(double x, double y, double r) {
        if (x >= 0 && y >= 0) {
            return x <= r / 2.0 && y <= r;
        }
        if (x <= 0 && y <= 0) {
            return x * x + y * y <= r * r;
        }
        if (x >= 0 && y <= 0) {
            return y >= x - r;
        }
        return false;
    }
}
