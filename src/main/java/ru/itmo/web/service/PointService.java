package ru.itmo.web.service;

import org.springframework.stereotype.Service;
import ru.itmo.web.model.PointResult;

import javax.servlet.ServletContext;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class PointService {

    private static final String RESULTS_ATTR = "results";
    private static final String LAST_CLEARED_ATTR = "lastClearedAt";
    private static final double[] ALLOWED_R = {1.0, 1.5, 2.0, 2.5, 3.0};

    private final ServletContext servletContext;

    public PointService(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    @SuppressWarnings("unchecked")
    private List<PointResult> getOrCreateList() {
        List<PointResult> list = (List<PointResult>) servletContext.getAttribute(RESULTS_ATTR);
        if (list == null) {
            list = new ArrayList<>();
            servletContext.setAttribute(RESULTS_ATTR, list);
        }
        return list;
    }

    public List<PointResult> getResults() {
        synchronized (servletContext) {
            return new ArrayList<>(getOrCreateList());
        }
    }

    public int getTotalCount() {
        synchronized (servletContext) {
            return getOrCreateList().size();
        }
    }

    public long getHitCount() {
        synchronized (servletContext) {
            return getOrCreateList().stream().filter(PointResult::isHit).count();
        }
    }

    public long getMissCount() {
        synchronized (servletContext) {
            List<PointResult> list = getOrCreateList();
            long hits = list.stream().filter(PointResult::isHit).count();
            return list.size() - hits;
        }
    }

    public String getLastClearedAt() {
        synchronized (servletContext) {
            Object value = servletContext.getAttribute(LAST_CLEARED_ATTR);
            return value != null ? value.toString() : null;
        }
    }

    public void clear() {
        synchronized (servletContext) {
            getOrCreateList().clear();
            String nowStr = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT);
            servletContext.setAttribute(LAST_CLEARED_ATTR, nowStr);
        }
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
        synchronized (servletContext) {
            getOrCreateList().add(0, result);
        }
    }

    private double parseDouble(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Пустой параметр");
        }
        double value = Double.parseDouble(raw.trim().replace(',', '.'));
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Некорректное число");
        }
        return value;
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
