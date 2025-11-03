package org.example.hwbellspring.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.entity.Client;
import org.example.hwbellspring.repository.ClientRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientListener {

    private final ClientRepository clientRepository;

    @RabbitListener(queues = "${rabbitmq.queue.client}")
    @Transactional
    public void receiveClient(Client client) {
        log.info("Received client from queue: passport={}", client.getPassportNumber());
        if (clientRepository.findByPassportNumber(client.getPassportNumber()).isPresent()) {
            log.warn("Client with passport {} already exists, skipping", client.getPassportNumber());
            return;
        }
        clientRepository.save(client);
        log.info("Client saved to DB: passport={}, id={}", client.getPassportNumber(), client.getId());
    }
}
