package im.aefryyu.money_management.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import im.aefryyu.money_management.dto.IncomesDTO;
import im.aefryyu.money_management.entity.CategoryEntity;
import im.aefryyu.money_management.entity.IncomeEntity;
import im.aefryyu.money_management.entity.ProfileEntity;
import im.aefryyu.money_management.kafka.produser.KafkaProducerService;
import im.aefryyu.money_management.repository.CategoryRepository;
import im.aefryyu.money_management.repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "incomes")
@Slf4j
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final CategoryRepository categoryRepository;
    private final ProfileService profileService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final KafkaProducerService kafkaProducer;
    private final ObjectMapper objectMapper;

    public IncomesDTO addIncome(IncomesDTO incomesDTO){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        CategoryEntity category = categoryRepository.findById(incomesDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        IncomeEntity newIncome = toEntity(incomesDTO, profile, category);
        incomeRepository.save(newIncome);

        // delete cache for this profile
        redisTemplate.delete("total_income:" + profile.getId());
        redisTemplate.delete("monthly_income:" + profile.getId() + ":" + LocalDate.now().getMonthValue() + "-" + LocalDate.now().getYear());
        IncomesDTO savedDto = toDTO(newIncome);
        kafkaProducer.sendIncome(savedDto);

        return savedDto;
    }

    public List<IncomesDTO> getCurrentMonthIncomeForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        LocalDate _now = LocalDate.now();
        LocalDate _startDate = _now.withDayOfMonth(1);
        LocalDate _endDate = _now.withDayOfMonth(_now.lengthOfMonth());

        String redisKey = "monthly_income" + profile.getId() + " : " + _now.getMonthValue() + " - " + _now.getYear();

        Object cached = redisTemplate.opsForValue().get(redisKey);
        if (cached != null) {
            // Convert ke List<IncomesDTO> via ObjectMapper
            return objectMapper.convertValue(
                    cached,
                    new TypeReference<List<IncomesDTO>>() {}
            );
        }

        List<IncomeEntity> listExpense = incomeRepository.findByProfileIdAndDateBetween(profile.getId(), _startDate, _endDate);
        List<IncomesDTO> dtoList = listExpense.stream().map(this::toDTO).toList();

        //save to redis with 10 time minute
        redisTemplate.opsForValue().set(redisKey, dtoList, 10, TimeUnit.MINUTES);
        return dtoList;
    }

    public List<IncomesDTO> getAllIncomesForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        List<IncomeEntity> listIncome = incomeRepository.findByProfileId(profile.getId());
        return listIncome.stream().map(this::toDTO).toList();
    }


    public void deleteIncome(Long incomeId){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        IncomeEntity income = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        if(!income.getProfile().getId().equals(profile.getId())){
            throw new RuntimeException("Unauthorized");
        }
        incomeRepository.delete(income);

        // delete cache for this profile
        redisTemplate.delete("total_income:" + profile.getId());
        redisTemplate.delete("monthly_income:" + profile.getId() + ":" + LocalDate.now().getMonthValue() + "-" + LocalDate.now().getYear());

    }

    public List<IncomesDTO> getLatest5IncomeForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentlyProfile();

        List<IncomeEntity> listIncome = incomeRepository.findByProfileIdOrderByDateDesc(profile.getId());

        return listIncome.stream().map(this::toDTO).toList();
    }

    public BigDecimal getTotalIncomeForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentlyProfile();
        String redisKey = "total_income:" + profile.getId();

        Object cachedValue = redisTemplate.opsForValue().get(redisKey);
        if (cachedValue != null) {
            BigDecimal cacheTotal = new BigDecimal(cachedValue.toString());
            log.info("cache total: {}", cacheTotal);
            return cacheTotal;
        }

        Number totalIncomeNumber = incomeRepository.findTotalIncomeByProfileId(profile.getId());
        BigDecimal totalIncome = (totalIncomeNumber != null)
                ? new BigDecimal(totalIncomeNumber.toString())
                : BigDecimal.ZERO;

        redisTemplate.opsForValue().set(redisKey, totalIncome, 10, TimeUnit.MINUTES);
        log.info("save to redis: {}", totalIncome);

        return totalIncome;
    }

    public List<IncomesDTO> filterIncomes(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
        ProfileEntity profile = profileService.getCurrentlyProfile();
        List<IncomeEntity> list = incomeRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                profile.getId(), startDate, endDate, keyword, sort
        );
        return list.stream()
                .map(entity -> {
                    IncomesDTO dto = toDTO(entity);
                    dto.setType("income");
                    return dto;
                })
                .toList();
    }


    private IncomeEntity toEntity(IncomesDTO incomesDTO, ProfileEntity profileEntity, CategoryEntity categoryEntity) {
        return IncomeEntity.builder()
                .name(incomesDTO.getName())
                .icon(incomesDTO.getIcon())
                .amount(incomesDTO.getAmount())
                .date(incomesDTO.getDate())
                .profile(profileEntity)
                .category(categoryEntity)
                .build();
    }

    private IncomesDTO toDTO(IncomeEntity incomeEntity) {
        return IncomesDTO.builder()
                .id(incomeEntity.getId())
                .name(incomeEntity.getName())
                .icon(incomeEntity.getIcon())
                .amount(incomeEntity.getAmount())
                .date(incomeEntity.getDate())
                .categoryId(incomeEntity.getCategory() != null ? incomeEntity.getCategory().getId() : null)
                .categoryName(incomeEntity.getCategory() != null ? incomeEntity.getCategory().getName() : "N/A")
                .createdAt(incomeEntity.getCreatedAt())
                .updatedAt(incomeEntity.getUpdatedAt())
                .build();
    }

    private IncomesDTO mapToIncomesDTO(LinkedHashMap<String, Object> map) {
        IncomesDTO dto = new IncomesDTO();
        dto.setId(map.get("id") != null ? Long.valueOf(map.get("id").toString()) : null);
        dto.setName((String) map.get("name"));
        dto.setIcon((String) map.get("icon"));
        dto.setDate(map.get("date") != null ? LocalDate.parse(map.get("date").toString()) : null);
        dto.setAmount(map.get("amount") != null ? new BigDecimal(map.get("amount").toString()) : null);
        dto.setCategoryId(map.get("categoryId") != null ? Long.valueOf(map.get("categoryId").toString()) : null);
        dto.setCategoryName((String) map.get("categoryName"));
        dto.setProfileId(map.get("profileId") != null ? Long.valueOf(map.get("profileId").toString()) : null);
        dto.setType((String) map.get("type"));
        dto.setCreatedAt(map.get("createdAt") != null ? LocalDateTime.parse(map.get("createdAt").toString()) : null);
        dto.setUpdatedAt(map.get("updatedAt") != null ? LocalDateTime.parse(map.get("updatedAt").toString()) : null);
        return dto;
    }
}
