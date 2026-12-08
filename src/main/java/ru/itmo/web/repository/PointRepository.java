package ru.itmo.web.repository;

import org.springframework.stereotype.Repository;
import ru.itmo.web.model.PointResult;

import javax.servlet.ServletContext;
import java.util.ArrayList;
import java.util.List;


@Repository
public class PointRepository {

    private static final String RESULTS_ATTR = "results";
    private static final String LAST_CLEARED_ATTR = "lastClearedAt";

    private final ServletContext servletContext;

    public PointRepository(ServletContext servletContext) {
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

    private long countHitsInternal(List<PointResult> list) {
        return list.stream().filter(PointResult::isHit).count();
    }

    public void save(PointResult result) {
        synchronized (servletContext) {
            getOrCreateList().add(0, result);
        }
    }

    public List<PointResult> findAll() {
        synchronized (servletContext) {
            return new ArrayList<>(getOrCreateList());
        }
    }

    public int countAll() {
        synchronized (servletContext) {
            return getOrCreateList().size();
        }
    }

    public long countHits() {
        synchronized (servletContext) {
            return countHitsInternal(getOrCreateList());
        }
    }

    public long countMisses() {
        synchronized (servletContext) {
            List<PointResult> list = getOrCreateList();
            return list.size() - countHitsInternal(list);
        }
    }

    public String getLastClearedAt() {
        synchronized (servletContext) {
            Object value = servletContext.getAttribute(LAST_CLEARED_ATTR);
            return value != null ? value.toString() : null;
        }
    }

    public void clear(String clearedAtIso) {
        synchronized (servletContext) {
            getOrCreateList().clear();
            servletContext.setAttribute(LAST_CLEARED_ATTR, clearedAtIso);
        }
    }
}
