package com.tomato.live.scheduler;

import com.tomato.live.service.DispatchService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DispatchScheduler {

    private final DispatchService dispatchService;

    public DispatchScheduler(
            DispatchService dispatchService) {

        this.dispatchService = dispatchService;
    }

    @Scheduled(fixedDelay = 5000)
    public void runDispatch() {

        dispatchService.expirePendingOffers();

        dispatchService.processPendingJobs();
    }
}