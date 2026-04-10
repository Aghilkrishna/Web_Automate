package com.example.webautomate.service;
import com.example.webautomate.model.AutomationRunReport;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
@Service
public class RunHistoryService {
    private final List<AutomationRunReport> reports = new ArrayList<>();
    public synchronized void save(AutomationRunReport report) {
        reports.add(report);
    }
    public synchronized Optional<AutomationRunReport> latest() {
        if (reports.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(reports.get(reports.size() - 1));
    }
    public synchronized List<AutomationRunReport> all() {
        return Collections.unmodifiableList(new ArrayList<>(reports));
    }
}
