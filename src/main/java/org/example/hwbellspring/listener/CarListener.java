package org.example.hwbellspring.listener;

import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.entity.Car;
import org.example.hwbellspring.repository.CarRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CarListener {

    private final CarRepository carRepository;

    @RabbitListener(queues = "${rabbitmq.queue.car}")
    public void receiveCar(Car car) {
        carRepository.save(car);
    }
}
