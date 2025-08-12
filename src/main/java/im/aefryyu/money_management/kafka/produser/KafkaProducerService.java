package im.aefryyu.money_management.kafka.produser;

import im.aefryyu.money_management.dto.CategoryDTO;
import im.aefryyu.money_management.dto.ExpenseDTO;
import im.aefryyu.money_management.dto.IncomesDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${topic.income}")
    private String incomeTopic;
    @Value("${topic.expense}")
    private String expenseTopic;
    @Value("${topic.category}")
    private String categoryTopic;

    private void send(String topic, Object payload) {
        log.info("Sending message to topic {}: {}", topic, payload);
        kafkaTemplate.send(topic, payload);
    }

    public void sendIncome(Object data) {
        send(incomeTopic, data);
    }

    public void sendExpense(Object data) {
        send(expenseTopic, data);
    }

    public void sendCategory(Object data) {
        send(categoryTopic, data);
    }
}
