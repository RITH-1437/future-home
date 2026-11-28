package com.futurehome.repository;

import com.futurehome.entity.HouseImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * House Image Repository
 * Data access layer for HouseImage entity
 */
@Repository
public interface HouseImageRepository extends JpaRepository<HouseImage, Long> {

    // Find images by house ID
    @Query("SELECT hi FROM HouseImage hi WHERE hi.house.id = :houseId ORDER BY hi.sortOrder ASC, hi.createdAt ASC")
    List<HouseImage> findByHouseId(@Param("houseId") Long houseId);

    // Find primary image for a house
    @Query("SELECT hi FROM HouseImage hi WHERE hi.house.id = :houseId AND hi.isPrimary = true")
    Optional<HouseImage> findPrimaryByHouseId(@Param("houseId") Long houseId);

    // Find images by type
    @Query("SELECT hi FROM HouseImage hi WHERE hi.house.id = :houseId AND hi.imageType = :imageType ORDER BY hi.sortOrder ASC")
    List<HouseImage> findByHouseIdAndImageType(@Param("houseId") Long houseId, @Param("imageType") HouseImage.ImageType imageType);

    // Find images by room type
    @Query("SELECT hi FROM HouseImage hi WHERE hi.house.id = :houseId AND hi.roomType = :roomType ORDER BY hi.sortOrder ASC")
    List<HouseImage> findByHouseIdAndRoomType(@Param("houseId") Long houseId, @Param("roomType") String roomType);

    // Count images for a house
    @Query("SELECT COUNT(hi) FROM HouseImage hi WHERE hi.house.id = :houseId")
    long countByHouseId(@Param("houseId") Long houseId);

    // Delete all images for a house
    void deleteByHouseId(Long houseId);
}