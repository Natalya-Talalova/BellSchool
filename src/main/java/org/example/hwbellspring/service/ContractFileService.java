package org.example.hwbellspring.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.entity.LeasingContract;
import org.example.hwbellspring.repository.LeasingContractRepository;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContractFileService {

    private final LeasingContractRepository contractRepository;
    private final ObjectMapper objectMapper; // Jackson

    private final Path contractDir = Paths.get("contracts"); // папка для файлов

    public void saveContractToFile(LeasingContract contract) {
        try {
            if (!Files.exists(contractDir)) {
                Files.createDirectories(contractDir);
            }
            File file = contractDir.resolve(contract.getContractNumber() + ".json").toFile();
            objectMapper.writeValue(file, contract);
            log.info("Договор {} сохранён в файл {}", contract.getContractNumber(), file.getAbsolutePath());
        } catch (IOException e) {
            log.error("Ошибка сохранения договора {} в файл", contract.getContractNumber(), e);
        }
    }

    public void syncContractsFromFiles() {
        if (!Files.exists(contractDir)) {
            log.info("Папка {} не существует, пропускаем синхронизацию", contractDir);
            return;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(contractDir, "*.json")) {
            for (Path path : stream) {
                try {
                    LeasingContract contract = objectMapper.readValue(path.toFile(), LeasingContract.class);
                    if (!contractRepository.existsById(contract.getContractNumber())) {
                        contractRepository.save(contract);
                        log.info("Договор {} загружен из файла и сохранён в БД", contract.getContractNumber());
                    }
                } catch (IOException e) {
                    log.error("Ошибка чтения файла {}", path, e);
                }
            }
        } catch (IOException e) {
            log.error("Ошибка доступа к папке {}", contractDir, e);
        }
    }

    public void deleteContractFile(int contractNumber) {
        Path path = contractDir.resolve(contractNumber + ".json");
        try {
            Files.deleteIfExists(path);
            log.info("Файл договора {} удалён", contractNumber);
        } catch (IOException e) {
            log.error("Ошибка удаления файла договора {}", contractNumber, e);
        }
    }
}

