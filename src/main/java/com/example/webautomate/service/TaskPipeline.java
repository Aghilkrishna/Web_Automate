package com.example.webautomate.service;
import com.example.webautomate.pipeline.AutomationTask;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
@Component
public class TaskPipeline {
    private final List<AutomationTask> orderedTasks;
    public TaskPipeline(List<AutomationTask> automationTasks) {
        this.orderedTasks = new ArrayList<>(automationTasks);
        AnnotationAwareOrderComparator.sort(this.orderedTasks);
    }
    public List<AutomationTask> getOrderedTasks() {
        return List.copyOf(orderedTasks);
    }
}
