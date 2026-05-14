package com.patilroadwaysbackend.services.impl;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;

@Service
public class WhatsAppService {

    private final ExecutorService executor;

    public WhatsAppService(@Qualifier("whatsAppExecutor") ExecutorService executor) {
        this.executor = executor;
    }

    public void sendAsync(Runnable task) {
        executor.submit(task);
    }
}
