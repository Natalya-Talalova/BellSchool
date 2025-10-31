package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.dto.ClientCreateDto;
import org.example.hwbellspring.dto.ClientResponseDto;
import org.example.hwbellspring.entity.Client;
import org.example.hwbellspring.mapper.ClientMapper;
import org.example.hwbellspring.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Transactional
    public ClientResponseDto createClient(ClientCreateDto dto) {
        // Проверка уникальности
        clientRepository.findByPassportNumber(dto.getPassportNumber())
                .ifPresent(c -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Паспорт уже используется");
                });

        clientRepository.findByPhoneNumber(dto.getPhoneNumber())
                .ifPresent(c -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Телефон уже используется");
                });

        Client client = clientMapper.toEntity(dto);
        client = clientRepository.save(client);

        return clientMapper.toResponseDto(client);
    }

    @Transactional(readOnly = true)
    public List<ClientResponseDto> searchClients(String name, String passport, String phone) {
        return clientRepository.search(name, passport, phone).stream()
                .map(clientMapper::toResponseDto)
                .toList();
    }

    public List<ClientResponseDto> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(clientMapper::toResponseDto)
                .collect(Collectors.toList());
    }

}