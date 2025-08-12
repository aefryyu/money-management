package im.aefryyu.money_management.service;

import im.aefryyu.money_management.dto.CategoryDTO;
import im.aefryyu.money_management.entity.CategoryEntity;
import im.aefryyu.money_management.entity.ProfileEntity;
import im.aefryyu.money_management.kafka.produser.KafkaProducerService;
import im.aefryyu.money_management.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "categories")
public class CategoryService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;
    private final KafkaProducerService kafkaProducer;

    @CacheEvict(allEntries = true)
    public CategoryDTO saveCategory(CategoryDTO categoryDTO){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        if(categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profile.getId())){
            throw new RuntimeException("Category with this name already exist");
        }

        CategoryEntity newCategory = toEntity(categoryDTO, profile);
        categoryRepository.save(newCategory);
        CategoryDTO savedDto = toDTO(newCategory);
        kafkaProducer.sendCategory(savedDto);
        return savedDto;
    }

    @Cacheable(key = "'currentCategories:' + #profileId")
    public List<CategoryDTO> getCategoriesForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        List<CategoryEntity> categories = categoryRepository
                .findByProfileId(profile.getId(), Sort.by(Sort.Direction.DESC, "createdAt"));
        return categories.stream().map(this::toDTO).toList();
    }

    @Cacheable(key = "'currentTypeCategories:' + #profileId")
    public List<CategoryDTO> getCategoriesTypeForCurrentUser(String type){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        List<CategoryEntity> categories = categoryRepository.findByTypeAndProfileId(type, profile.getId());
        return categories.stream().map(this::toDTO).toList();
    }

    public CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO){
        ProfileEntity profile = profileService.getCurrentlyProfile();
        CategoryEntity existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profile.getId())
                .orElseThrow(() -> new RuntimeException("what you are looking for is not here"));
        existingCategory.setName(categoryDTO.getName());
        existingCategory.setIcon(categoryDTO.getIcon());
        existingCategory.setType(categoryDTO.getType());
        categoryRepository.save(existingCategory);
        return toDTO(existingCategory);
    }

    private CategoryEntity toEntity(CategoryDTO categoryDTO, ProfileEntity profile){
        return CategoryEntity.builder()
                .name(categoryDTO.getName())
                .icon(categoryDTO.getIcon())
                .profile(profile)
                .type(categoryDTO.getType())
                .build();
    }

    private CategoryDTO toDTO(CategoryEntity entity){
        return CategoryDTO.builder()
                .id(entity.getId())
                .profileId(entity.getProfile() != null ? entity.getProfile().getId() : null)
                .name(entity.getName())
                .icon(entity.getIcon())
                .type(entity.getType())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
