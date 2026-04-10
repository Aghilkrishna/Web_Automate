package com.example.webautomate.pipeline;
import com.example.webautomate.model.AutomationContext;
public interface AutomationTask {
    String getName();
    void execute(AutomationContext context);
}
