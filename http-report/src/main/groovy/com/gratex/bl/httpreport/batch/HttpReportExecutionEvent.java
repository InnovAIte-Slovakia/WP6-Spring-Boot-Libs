package com.gratex.bl.httpreport.batch;

import com.gratex.bl.interfaces.events.EvalEventSource;
import com.gratex.bl.interfaces.events.EventRef;
import com.gratex.bl.interfaces.events.EventService;
import com.gratex.bl.interfaces.service.UpdateOptions;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.service.JsonEntityService;
import com.gratex.bl.util.HostInfoProvider;
import com.gratex.bl.util.MapPathResolver;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import org.bson.conversions.Bson;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class HttpReportExecutionEvent implements EvalEventSource, InitializingBean, ReportNotify, ApplicationContextAware {

    @Value("${application.report.engine.parallel:4}")
    int parallel;

    @Value("${application.report.engine:event}")
    String engine;

    boolean enabled;

    @Override
    public void afterPropertiesSet() throws Exception {
        enabled = "event".equals(engine);
    }

    @Override
    public String componentId() {
        return "httpReportExecutionEvent";
    }

    @Value("${application.debug.events.local:false}")
    boolean localServerEvents;

    @Autowired
    HostInfoProvider hostInfoProvider;

    volatile EventService eventService;
    ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    final AtomicInteger running = new AtomicInteger(0);

    @Override
    public void notify(String code) {
        if (!enabled) return;

        EventService eventService = this.eventService;
        if (eventService == null) {
            eventService = applicationContext.getBean(EventService.class);
            this.eventService = eventService;
        }

        int r = running.get();
        if (r < parallel) {
            eventService.submit(this, new EventRef(false, code, null));
        }
    }

    volatile JsonEntityService httpReportRequestService;

    JsonEntityService httpReportRequestService() {
        JsonEntityService httpReportRequestService = this.httpReportRequestService;
        if (httpReportRequestService == null) {
            httpReportRequestService = applicationContext.getBean("httpReportRequestService", JsonEntityService.class);
            this.httpReportRequestService = httpReportRequestService;
        }
        return httpReportRequestService;
    }

    @Override
    public List<EventRef> pull(LocalDateTime threshold, int n, List<EventRef> running) {
        if (!enabled) return null;

        Bson filter = Filters.in("workflow.state", "queued", "inProgress");

        if (localServerEvents) {
            filter = Filters.and(filter, Filters.eq("server", hostInfoProvider.getHostname()));
        } else {
            filter = Filters.and(filter, Filters.exists("server", false));
        }

        int toPull = parallel;

        if (running != null) {
            toPull -= running.size();
            if (toPull <= 0) {
                return new ArrayList<EventRef>(0);
            }

            List<String> codes = new ArrayList<>();
            for (EventRef e : running) {
                codes.add(e.getBeanName());
            }
            if (!codes.isEmpty()) {
                filter = Filters.and(filter, Filters.nin("code", codes));
            }
        }

        final Bson finalFilter = filter;
        final int finalToPull = toPull;

        List<EventRef> res = new ArrayList<>(n);

        httpReportRequestService().getRepository().find(finalFilter).projection(Projections.include("code")).limit(finalToPull)
                .forEach(mapExt -> res.add(new EventRef(false, mapExt.getAt("code"), null)));

        return res.isEmpty() ? null : res;
    }

    @Override
    public void eval(EventRef event, LocalDateTime created, boolean realTime) {
        if (!enabled) return;

        try {
            running.incrementAndGet();
            handle(new HashMap() {{
                put("code", event.getBeanName());
            }});
        } finally {
            running.decrementAndGet();
        }
    }

    void handle(Map ctx) {
        MapExt reportRequest = httpReportRequestService().getRepository().getByEntityId(ctx.get("code"));

        persistProcessingStart(ctx, reportRequest);
        processReport(ctx);
    }

    void processReport(Map ctx) {
        httpReportRequestService().updatePrimary(ctx.get("code"), null,
                (UpdateOptions) new UpdateOptions().set("applyAction", "process"));
    }

    void persistProcessingStart(Map ctx, MapExt reportRequest) {

        String state = MapPathResolver.path(reportRequest, "workflow.state");
        if ("queued".equals(state)) {
            LocalDateTime processingStart = httpReportRequestService().tctx().getTransactionTime();
            httpReportRequestService().updatePrimary(ctx.get("code"), new HashMap() {{
                put("dates", new HashMap() {{
                    put("processingStart", processingStart);
                }});
            }}, (UpdateOptions) new UpdateOptions().set("applyAction", "toInProgress"));
        }

    }

}
