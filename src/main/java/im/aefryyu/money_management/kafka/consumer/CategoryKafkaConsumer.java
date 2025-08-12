package im.aefryyu.money_management.kafka.consumer;

import im.aefryyu.money_management.dto.CategoryDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@KafkaListener(topics = "category-topic", groupId = "${spring.kafka.consumer.group-id.category}")
public class CategoryKafkaConsumer {

    @KafkaHandler
    public void consume(CategoryDTO categories){
        log.info("Received message: {}", categories);
    }
}
