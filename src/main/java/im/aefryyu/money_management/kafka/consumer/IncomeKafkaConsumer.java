package im.aefryyu.money_management.kafka.consumer;

import im.aefryyu.money_management.dto.IncomesDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@KafkaListener(topics = "income-topic", groupId = "${spring.kafka.consumer.group-id.income}")
public class IncomeKafkaConsumer {

    @KafkaHandler
    public void consume(IncomesDTO incomes) {
        log.info("Received income: {}", incomes);
    }
}
