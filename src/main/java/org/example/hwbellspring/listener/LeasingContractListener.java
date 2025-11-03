package org.example.hwbellspring.listener;

import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.entity.LeasingContract;
import org.example.hwbellspring.entity.Payment;
import org.example.hwbellspring.repository.LeasingContractRepository;
import org.example.hwbellspring.repository.PaymentRepository;
import org.example.hwbellspring.repository.CarRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeasingContractListener {

    private final LeasingContractRepository contractRepository;
    private final PaymentRepository paymentRepository;
    private final CarRepository carRepository;

    @RabbitListener(queues = "${rabbitmq.queue.contract}")
    @Transactional
    public void receiveContract(LeasingContract contract) {
        contractRepository.save(contract);

        if (contract.getPayments() != null) {
            for (Payment p : contract.getPayments()) {
                paymentRepository.save(p);
            }
        }

        var carOpt = carRepository.findById(contract.getCar().getVin());
        carOpt.ifPresent(car -> {
            car.setStatus(false);
            carRepository.save(car);
        });
    }
}
