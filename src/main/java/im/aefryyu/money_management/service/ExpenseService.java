package im.aefryyu.money_management.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import im.aefryyu.money_management.dto.ExpenseDTO;

import im.aefryyu.money_management.entity.CategoryEntity;
import im.aefryyu.money_management.entity.ExpenseEntity;
import im.aefryyu.money_management.entity.ProfileEntity;
import im.aefryyu.money_management.kafka.produser.KafkaProducerService;
import im.aefryyu.money_management.repository.CategoryRepository;
import im.aefryyu.money_management.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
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
@CacheConfig(cacheNames = "expenses")
@Slf4j
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final ProfileService profileService;
    private final KafkaProducerService kafkaProducer;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @CacheEvict(allEntries = true)
    public ExpenseDTO addExpense(ExpenseDTO expenseDTO) {
        ProfileEntity profile = profileService.getCurrentlyProfile();
        CategoryEntity category = categoryRepository.findById(expenseDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        ExpenseEntity newExpense = toEntity(expenseDTO, profile,category);
        expenseRepository.save(newExpense);

        ExpenseDTO savedDto = toDTO(newExpense);
        kafkaProducer.sendExpense(savedDto);
        return savedDto;
    }

    public List<ExpenseDTO> getCurrentMonthExpenseForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentlyProfile();
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
        String redisKey = "currentMonthExpense:" + profile.getId();

        Object cached = redisTemplate.opsForValue().get(redisKey);
        if (cached != null) {
            // Convert ke List<ExpenseDTO> via ObjectMapper
            return objectMapper.convertValue(
                    cached,
                    new TypeReference<List<ExpenseDTO>>() {}
            );
        }

        List<ExpenseEntity> listExpense = expenseRepository.findByProfileIdAndDateBetween(profile.getId(), startDate, endDate);
        List<ExpenseDTO> dtoList = listExpense.stream().map(this::toDTO).toList();

        // save to redis,10  TTL
        redisTemplate.opsForValue().set(redisKey, dtoList, 10, TimeUnit.MINUTES);

        return dtoList;
    }

    public List<ExpenseDTO> getAllExpensesForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        List<ExpenseEntity> listExpense = expenseRepository.findByProfileId(profile.getId());
        return listExpense.stream().map(this::toDTO).toList();
    }

    @CacheEvict(allEntries = true)
    public void deleteExpense(Long expenseId){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        ExpenseEntity expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        if(!expense.getProfile().getId().equals(profile.getId())){
            throw new RuntimeException("Unauthorized");
        }
        expenseRepository.delete(expense);
    }

    public List<ExpenseDTO> getLatest5ExpenseForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentlyProfile();

        List<ExpenseEntity> listExpense = expenseRepository.findByProfileIdOrderByDateDesc(profile.getId());

        return listExpense.stream().map(this::toDTO).toList();
    }

    public BigDecimal getTotalExpenseForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        String redisKey = "total_expense:" + profile.getId();

        Object cachedValue = redisTemplate.opsForValue().get(redisKey);
        if (cachedValue != null) {
            BigDecimal cacheTotal = new BigDecimal(cachedValue.toString());
            log.info("cache total: {}", cacheTotal);
            return cacheTotal;
        }

        Number totalIncomeNumber = expenseRepository.findTotalExpenseByProfileId(profile.getId());
        BigDecimal totalIncome = (totalIncomeNumber != null)
                ? new BigDecimal(totalIncomeNumber.toString())
                : BigDecimal.ZERO;

        redisTemplate.opsForValue().set(redisKey, totalIncome, 10, TimeUnit.MINUTES);
        log.info("save to redis: {}", totalIncome);

        return totalIncome;
    }

    public List<ExpenseDTO> filterExpenses(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
        ProfileEntity profile = profileService.getCurrentlyProfile();
        List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                profile.getId(), startDate, endDate, keyword, sort
        );
        return list.stream()
                .map(entity -> {
                    ExpenseDTO dto = toDTO(entity);
                    dto.setType("expense");
                    return dto;
                })
                .toList();
    }

    @Cacheable(key = "'all:' + #profileId")
    public List<ExpenseDTO> getExpensesForUserAndDate(Long profileId, LocalDate date){
        List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDate(profileId, date);
        return list.stream().map(this::toDTO).toList();
    }

    private ExpenseEntity toEntity(ExpenseDTO expenseDTO, ProfileEntity profileEntity, CategoryEntity categoryEntity) {
        return ExpenseEntity.builder()
                .name(expenseDTO.getName())
                .icon(expenseDTO.getIcon())
                .amount(expenseDTO.getAmount())
                .date(expenseDTO.getDate())
                .profile(profileEntity)
                .category(categoryEntity)
                .build();
    }

    private ExpenseDTO toDTO(ExpenseEntity expenseEntity) {
        return ExpenseDTO.builder()
                .id(expenseEntity.getId())
                .name(expenseEntity.getName())
                .icon(expenseEntity.getIcon())
                .amount(expenseEntity.getAmount())
                .date(expenseEntity.getDate())
                .categoryId(expenseEntity.getCategory() != null ? expenseEntity.getCategory().getId() : null)
                .categoryName(expenseEntity.getCategory() != null ? expenseEntity.getCategory().getName() : "N/A")
                .createdAt(expenseEntity.getCreatedAt())
                .updatedAt(expenseEntity.getUpdatedAt())
                .build();
    }

    private ExpenseDTO mapToExpenseDTO(LinkedHashMap<String, Object> map) {
        ExpenseDTO dto = new ExpenseDTO();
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
