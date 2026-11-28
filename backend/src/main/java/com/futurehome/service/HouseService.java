package com.futurehome.service;

import com.futurehome.dto.CreateHouseRequest;
import com.futurehome.dto.UpdateHouseRequest;
import com.futurehome.entity.House;
import com.futurehome.entity.HouseImage;
import com.futurehome.entity.User;
import com.futurehome.repository.HouseRepository;
import com.futurehome.repository.HouseImageRepository;
import com.futurehome.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import com.futurehome.constant.UserRole;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class HouseService {

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private HouseImageRepository houseImageRepository;

    @Autowired
    private UserRepository userRepository;

    public House createHouse(CreateHouseRequest request, Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        House house = new House();
        house.setCreatedBy(user);
        house.setTitle(request.getTitle());
        house.setDescription(request.getDescription());
        house.setPropertyType(request.getPropertyType());
        house.setBasePrice(request.getBasePrice());
        house.setCurrency(request.getCurrency());
        house.setBedrooms(request.getBedrooms());
        house.setBathrooms(request.getBathrooms());
        house.setSquareFeet(request.getSquareFeet());
        house.setLotSizeAcres(request.getLotSizeAcres());
        house.setYearBuilt(request.getYearBuilt());
        house.setGarageSpaces(request.getGarageSpaces());
        house.setAddressLine1(request.getAddressLine1());
        house.setAddressLine2(request.getAddressLine2());
        house.setCity(request.getCity());
        house.setState(request.getState());
        house.setCountry(request.getCountry());
        house.setPostalCode(request.getPostalCode());
        house.setLatitude(request.getLatitude());
        house.setLongitude(request.getLongitude());
        house.setSlug(request.getSlug());
        house.setMetaTitle(request.getMetaTitle());
        house.setMetaDescription(request.getMetaDescription());
        house.setFeatured(request.getFeatured() != null ? request.getFeatured() : false);
        house.setHas3dModel(request.getHas3dModel() != null ? request.getHas3dModel() : false);
        house.setModelUrl(request.getModelUrl());
        house.setVirtualTourUrl(request.getVirtualTourUrl());
        house.setVideoTourUrl(request.getVideoTourUrl());
        house.setStatus(House.HouseStatus.AVAILABLE);

        House savedHouse = houseRepository.save(house);

        // Add initial images if provided
        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            for (int i = 0; i < request.getImageUrls().size(); i++) {
                String imageUrl = request.getImageUrls().get(i);
                HouseImage houseImage = new HouseImage();
                houseImage.setHouse(savedHouse);
                houseImage.setImageUrl(imageUrl);
                houseImage.setImageType(HouseImage.ImageType.GENERAL);
                houseImage.setIsPrimary(i == 0); // First image is primary
                houseImage.setSortOrder(i);
                houseImageRepository.save(houseImage);
            }
        }

        return savedHouse;
    }

    public House updateHouse(Long houseId, UpdateHouseRequest request, Long userId) {
        House house = houseRepository.findById(houseId)
            .orElseThrow(() -> new RuntimeException("House not found"));

        // Check if user owns this house or is admin
        if (!house.getCreatedBy().getId().equals(userId)) {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            if (!UserRole.ADMIN.equals(user.getRole())) {
                throw new RuntimeException("Access denied");
            }
        }

        // Update fields if provided
        if (request.getTitle() != null) house.setTitle(request.getTitle());
        if (request.getDescription() != null) house.setDescription(request.getDescription());
        if (request.getPropertyType() != null) house.setPropertyType(request.getPropertyType());
        if (request.getBasePrice() != null) house.setBasePrice(request.getBasePrice());
        if (request.getCurrency() != null) house.setCurrency(request.getCurrency());
        if (request.getBedrooms() != null) house.setBedrooms(request.getBedrooms());
        if (request.getBathrooms() != null) house.setBathrooms(request.getBathrooms());
        if (request.getSquareFeet() != null) house.setSquareFeet(request.getSquareFeet());
        if (request.getLotSizeAcres() != null) house.setLotSizeAcres(request.getLotSizeAcres());
        if (request.getYearBuilt() != null) house.setYearBuilt(request.getYearBuilt());
        if (request.getGarageSpaces() != null) house.setGarageSpaces(request.getGarageSpaces());
        if (request.getAddressLine1() != null) house.setAddressLine1(request.getAddressLine1());
        if (request.getAddressLine2() != null) house.setAddressLine2(request.getAddressLine2());
        if (request.getCity() != null) house.setCity(request.getCity());
        if (request.getState() != null) house.setState(request.getState());
        if (request.getCountry() != null) house.setCountry(request.getCountry());
        if (request.getPostalCode() != null) house.setPostalCode(request.getPostalCode());
        if (request.getLatitude() != null) house.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) house.setLongitude(request.getLongitude());
        if (request.getSlug() != null) house.setSlug(request.getSlug());
        if (request.getMetaTitle() != null) house.setMetaTitle(request.getMetaTitle());
        if (request.getMetaDescription() != null) house.setMetaDescription(request.getMetaDescription());
        if (request.getFeatured() != null) house.setFeatured(request.getFeatured());
        if (request.getHas3dModel() != null) house.setHas3dModel(request.getHas3dModel());
        if (request.getModelUrl() != null) house.setModelUrl(request.getModelUrl());
        if (request.getVirtualTourUrl() != null) house.setVirtualTourUrl(request.getVirtualTourUrl());
        if (request.getVideoTourUrl() != null) house.setVideoTourUrl(request.getVideoTourUrl());
        if (request.getStatus() != null) house.setStatus(request.getStatus());

        House savedHouse = houseRepository.save(house);

        // Add new images if provided
        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            int currentImageCount = (int) houseImageRepository.countByHouseId(houseId);
            for (int i = 0; i < request.getImageUrls().size(); i++) {
                String imageUrl = request.getImageUrls().get(i);
                HouseImage houseImage = new HouseImage();
                houseImage.setHouse(savedHouse);
                houseImage.setImageUrl(imageUrl);
                houseImage.setImageType(HouseImage.ImageType.GENERAL);
                houseImage.setIsPrimary(false);
                houseImage.setSortOrder(currentImageCount + i);
                houseImageRepository.save(houseImage);
            }
        }

        return savedHouse;
    }

    @Transactional(readOnly = true)
    public Optional<House> getHouseById(Long houseId) {
        return houseRepository.findById(houseId);
    }

    @Transactional(readOnly = true)
    public Optional<House> getHouseByUuid(String uuid) {
        try {
            java.util.UUID houseUuid = java.util.UUID.fromString(uuid);
            return houseRepository.findByUuid(houseUuid);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    @Transactional(readOnly = true)
    public Optional<House> getHouseBySlug(String slug) {
        return houseRepository.findBySlug(slug);
    }

    @Transactional(readOnly = true)
    public Page<House> getAllAvailableHouses(int page, int size, String sort, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        return houseRepository.findAvailableHouses(pageable);
    }

    @Transactional(readOnly = true)
    public Page<House> searchHousesWithFilters(House.PropertyType propertyType, BigDecimal minPrice, BigDecimal maxPrice,
                                              Integer bedrooms, BigDecimal bathrooms, String city, String state,
                                              Integer minSquareFeet, Integer maxSquareFeet,
                                              int page, int size, String sort, String direction) {
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        return houseRepository.findWithFilters(propertyType, minPrice, maxPrice, bedrooms, bathrooms, 
                                              city, state, minSquareFeet, maxSquareFeet, pageable);
    }

    @Transactional(readOnly = true)
    public Page<House> searchByText(String searchText, int page, int size, String sort, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        return houseRepository.searchByText(searchText, pageable);
    }

    @Transactional(readOnly = true)
    public Page<House> getUserHouses(Long userId, int page, int size, String sort, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        return houseRepository.findByCreatedBy(userId, pageable);
    }

    @Transactional(readOnly = true)
    public List<House> getFeaturedHouses(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return houseRepository.findFeaturedHouses(LocalDateTime.now(), pageable);
    }

    @Transactional(readOnly = true)
    public List<House> getRecentHouses(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        LocalDateTime sinceDate = LocalDateTime.now().minusDays(30);
        return houseRepository.findRecentHouses(sinceDate, pageable);
    }

    @Transactional(readOnly = true)
    public Page<House> getHousesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "basePrice"));
        return houseRepository.findByPriceRange(minPrice, maxPrice, pageable);
    }

    @Transactional(readOnly = true)
    public Page<House> getHousesByLocation(String city, String state, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return houseRepository.findByLocation(city, state, pageable);
    }

    @Transactional(readOnly = true)
    public Page<House> getHousesByPropertyType(House.PropertyType propertyType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return houseRepository.findByPropertyType(propertyType, pageable);
    }

    @Transactional(readOnly = true)
    public Page<House> getHousesWith3D(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return houseRepository.findHousesWith3D(pageable);
    }

    @Transactional(readOnly = true)
    public List<House> getSimilarHouses(Long houseId, int limit) {
        House house = houseRepository.findById(houseId)
            .orElseThrow(() -> new RuntimeException("House not found"));
        
        BigDecimal minPrice = house.getBasePrice().multiply(new BigDecimal("0.8"));
        BigDecimal maxPrice = house.getBasePrice().multiply(new BigDecimal("1.2"));
        
        Pageable pageable = PageRequest.of(0, limit);
        return houseRepository.findSimilarHouses(houseId, house.getPropertyType(), 
                                                minPrice, maxPrice, house.getCity(), house.getState(), pageable);
    }

    public void deleteHouse(Long houseId, Long userId) {
        House house = houseRepository.findById(houseId)
            .orElseThrow(() -> new RuntimeException("House not found"));

        // Check if user owns this house or is admin
        if (!house.getCreatedBy().getId().equals(userId)) {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            if (!UserRole.ADMIN.equals(user.getRole())) {
                throw new RuntimeException("Access denied");
            }
        }

        // Soft delete by setting deletedAt timestamp
        houseRepository.softDelete(houseId, LocalDateTime.now());
    }

    public House toggleFeatured(Long houseId, Long userId) {
        // Only admin can toggle featured status
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!UserRole.ADMIN.equals(user.getRole())) {
            throw new RuntimeException("Access denied - admin only");
        }

        House house = houseRepository.findById(houseId)
            .orElseThrow(() -> new RuntimeException("House not found"));

        house.setFeatured(!house.getFeatured());
        if (house.getFeatured()) {
            // Set featured until 30 days from now
            house.setFeaturedUntil(LocalDateTime.now().plusDays(30));
        } else {
            house.setFeaturedUntil(null);
        }

        return houseRepository.save(house);
    }

    public House changeStatus(Long houseId, House.HouseStatus status, Long userId) {
        House house = houseRepository.findById(houseId)
            .orElseThrow(() -> new RuntimeException("House not found"));

        // Check if user owns this house or is admin
        if (!house.getCreatedBy().getId().equals(userId)) {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            if (!UserRole.ADMIN.equals(user.getRole())) {
                throw new RuntimeException("Access denied");
            }
        }

        house.setStatus(status);
        return houseRepository.save(house);
    }

    public void incrementViewCount(Long houseId) {
        houseRepository.incrementViewCount(houseId);
    }

    // House Image Management Methods

    public HouseImage addHouseImage(Long houseId, String imageUrl, String altText, 
                                   HouseImage.ImageType imageType, String roomType, Long userId) {
        House house = houseRepository.findById(houseId)
            .orElseThrow(() -> new RuntimeException("House not found"));

        // Check if user owns this house or is admin
        if (!house.getCreatedBy().getId().equals(userId)) {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            if (!UserRole.ADMIN.equals(user.getRole())) {
                throw new RuntimeException("Access denied");
            }
        }

        HouseImage houseImage = new HouseImage();
        houseImage.setHouse(house);
        houseImage.setImageUrl(imageUrl);
        houseImage.setAltText(altText);
        houseImage.setImageType(imageType != null ? imageType : HouseImage.ImageType.GENERAL);
        houseImage.setRoomType(roomType);

        // Set as primary if it's the first image
        long existingImageCount = houseImageRepository.countByHouseId(houseId);
        houseImage.setIsPrimary(existingImageCount == 0);
        houseImage.setSortOrder((int) existingImageCount);

        return houseImageRepository.save(houseImage);
    }

    @Transactional(readOnly = true)
    public List<HouseImage> getHouseImages(Long houseId) {
        return houseImageRepository.findByHouseId(houseId);
    }

    @Transactional(readOnly = true)
    public Optional<HouseImage> getPrimaryHouseImage(Long houseId) {
        return houseImageRepository.findPrimaryByHouseId(houseId);
    }

    @Transactional(readOnly = true)
    public List<HouseImage> getHouseImagesByType(Long houseId, HouseImage.ImageType imageType) {
        return houseImageRepository.findByHouseIdAndImageType(houseId, imageType);
    }

    public void deleteHouseImage(Long imageId, Long userId) {
        HouseImage houseImage = houseImageRepository.findById(imageId)
            .orElseThrow(() -> new RuntimeException("House image not found"));

        House house = houseImage.getHouse();

        // Check if user owns this house or is admin
        if (!house.getCreatedBy().getId().equals(userId)) {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            if (!UserRole.ADMIN.equals(user.getRole())) {
                throw new RuntimeException("Access denied");
            }
        }

        boolean wasPrimary = houseImage.getIsPrimary();
        houseImageRepository.delete(houseImage);

        // If deleted image was primary, make another image primary
        if (wasPrimary) {
            List<HouseImage> remainingImages = houseImageRepository.findByHouseId(house.getId());
            if (!remainingImages.isEmpty()) {
                HouseImage newPrimary = remainingImages.get(0);
                newPrimary.setIsPrimary(true);
                houseImageRepository.save(newPrimary);
            }
        }
    }

    public HouseImage setPrimaryImage(Long imageId, Long userId) {
        HouseImage houseImage = houseImageRepository.findById(imageId)
            .orElseThrow(() -> new RuntimeException("House image not found"));

        House house = houseImage.getHouse();

        // Check if user owns this house or is admin
        if (!house.getCreatedBy().getId().equals(userId)) {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            if (!UserRole.ADMIN.equals(user.getRole())) {
                throw new RuntimeException("Access denied");
            }
        }

        // Remove primary flag from all images of this house
        List<HouseImage> allImages = houseImageRepository.findByHouseId(house.getId());
        allImages.forEach(img -> img.setIsPrimary(false));
        houseImageRepository.saveAll(allImages);

        // Set this image as primary
        houseImage.setIsPrimary(true);
        return houseImageRepository.save(houseImage);
    }

    // Statistics methods

    @Transactional(readOnly = true)
    public long countHousesByStatus(House.HouseStatus status) {
        return houseRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public long countHousesByPropertyType(House.PropertyType propertyType) {
        return houseRepository.countByPropertyType(propertyType);
    }

    @Transactional(readOnly = true)
    public BigDecimal getMinPrice() {
        return houseRepository.findMinPrice();
    }

    @Transactional(readOnly = true)
    public BigDecimal getMaxPrice() {
        return houseRepository.findMaxPrice();
    }

    @Transactional(readOnly = true)
    public BigDecimal getAveragePrice() {
        return houseRepository.findAveragePrice();
    }
}