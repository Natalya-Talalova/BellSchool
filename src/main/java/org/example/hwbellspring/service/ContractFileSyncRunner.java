package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ContractFileSyncRunner implements CommandLineRunner {

    private final ContractFileService contractFileService;

    @Override
    public void run(String... args) {
        log.info("Синхронизация договоров из файлов при старте приложения");
        contractFileService.syncContractsFromFiles();
    }
}

