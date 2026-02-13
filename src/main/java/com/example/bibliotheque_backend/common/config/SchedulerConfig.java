package com.example.bibliotheque_backend.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class SchedulerConfig {
    // La configuration est activée, les tâches @Scheduled dans les services s'exécuteront
}