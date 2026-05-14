package com.patilroadwaysbackend.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.*;

@Configuration
public class WhatsAppMessageQueue {

    @Bean(name = "whatsAppExecutor")
    public ExecutorService whatsAppExecutor() {

        return new ThreadPoolExecutor(
                1, // core pool size
                1, // max pool size (ONLY ONE USER)
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(50), // max 50 waiting tasks
                r -> {
                    Thread t = new Thread(r);
                    t.setName("whatsapp-single-worker");
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.AbortPolicy() // reject if queue full
        );
    }
}
