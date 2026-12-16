package com.recipes.backend.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ReportEventListener {
    @EventListener
    public void handleReportCreated(ReportCreatedEvent event){
        System.out.println("Nova prijava je kreirana sa id="+ event.reportId());
    }
}
