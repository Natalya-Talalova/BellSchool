package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.dto.ClientCreateDto;
import org.example.hwbellspring.dto.ClientResponseDto;
import org.example.hwbellspring.entity.Client;
import org.example.hwbellspring.mapper.ClientMapper;
import org.example.hwbellspring.dao.ClientDao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientDao clientDao;
    private final ClientMapper clientMapper;

    public ClientResponseDto createClient(ClientCreateDto dto) {
        if (!clientDao.search(null, dto.getPassportNumber(), null).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Паспорт уже используется");
        }
        if (!clientDao.search(null, null, dto.getPhoneNumber()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Телефон уже используется");
        }
        Client client = clientMapper.toEntity(dto);
        clientDao.addClient(client);
        return clientMapper.toResponseDto(client);
    }

    public List<ClientResponseDto> searchClients(String name, String passport, String phone) {
        return clientDao.search(name, passport, phone).stream()
                .map(clientMapper::toResponseDto)
                .toList();
    }

    public List<ClientResponseDto> getAllClients() {
        return clientDao.findAll().stream()
                .map(clientMapper::toResponseDto)
                .toList();
    }
}
