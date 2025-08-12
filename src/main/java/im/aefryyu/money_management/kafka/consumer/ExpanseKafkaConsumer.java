package im.aefryyu.money_management.kafka.consumer;

import im.aefryyu.money_management.dto.ExpenseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@KafkaListener(topics = "expanse-topic", groupId = "${spring.kafka.consumer.group-id.expense}")
public class ExpanseKafkaConsumer {

    @KafkaHandler
    public void consume(ExpenseDTO expanses){
        log.info("Received message: {}", expanses);
    }
}
