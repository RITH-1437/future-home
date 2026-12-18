package com.futurehome.config;

import com.futurehome.constant.UserRole;
import com.futurehome.entity.House;
import com.futurehome.entity.HouseImage;
import com.futurehome.entity.User;
import com.futurehome.repository.HouseRepository;
import com.futurehome.repository.HouseImageRepository;
import com.futurehome.repository.UserRepository;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Data Initializer
 * Populates the database with sample data for testing
 */
@Component
@Profile({"development", "test"})
@EnableTransactionManagement
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private HouseImageRepository houseImageRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize if database is empty
        if (userRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        System.out.println("Initializing sample data...");

        // Create sample users (admin@demo.com is added here)
        User adminUser = createAdminUser();
        createDemoAdminUser();
        User agentUser = createAgentUser();

        // Create sample houses
        createSampleHouses(adminUser, agentUser);
    }

    private User createAdminUser() {
        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setEmail("admin@futurehome.com");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setRole(UserRole.ADMIN);
        admin.setEmailVerified(true);
        return userRepository.save(admin);
    }

    private User createDemoAdminUser() {
        User admin = new User();
        admin.setFirstName("Demo");
        admin.setLastName("Admin");
        admin.setEmail("admin@demo.com");
        // Hash for "admin@123" with cost 12
        admin.setPasswordHash("$2a$12$LjTuQbzmL.XYyV9mhFfS5OG9gM4L4cNVVJqXAJ9HWXpwKjKQEbD2K"); 
        admin.setRole(UserRole.ADMIN);
        admin.setEmailVerified(true);
        return userRepository.save(admin);
    }

    private User createAgentUser() {
        User agent = new User();
        agent.setFirstName("Real Estate");
        agent.setLastName("Agent");
        agent.setEmail("agent@futurehome.com");
        agent.setPasswordHash(passwordEncoder.encode("agent123"));
        agent.setRole(UserRole.CUSTOMER);
        agent.setEmailVerified(true);
        return userRepository.save(agent);
    }

    private void createSampleHouses(User adminUser, User agentUser) {
        // Modern Villa in Beverly Hills
        House villa1 = new House();
        villa1.setCreatedBy(adminUser);
        villa1.setTitle("Luxury Modern Villa with Smart Home Technology");
        villa1.setDescription("Stunning contemporary villa featuring state-of-the-art smart home automation, floor-to-ceiling windows, and breathtaking city views. This architectural masterpiece combines luxury living with cutting-edge technology, perfect for the discerning buyer who appreciates innovation and style.");
        villa1.setPropertyType(House.PropertyType.VILLA);
        villa1.setStatus(House.HouseStatus.AVAILABLE);
        villa1.setBasePrice(new BigDecimal("2850000"));
        villa1.setBedrooms(5);
        villa1.setBathrooms(new BigDecimal("4.5"));
        villa1.setSquareFeet(4200);
        villa1.setLotSizeAcres(new BigDecimal("0.75"));
        villa1.setYearBuilt(2023);
        villa1.setGarageSpaces(3);
        villa1.setAddressLine1("1247 Sunset Boulevard");
        villa1.setCity("Beverly Hills");
        villa1.setState("California");
        villa1.setCountry("United States");
        villa1.setPostalCode("90210");
        villa1.setLatitude(new BigDecimal("34.0901"));
        villa1.setLongitude(new BigDecimal("-118.4065"));
        villa1.setSlug("luxury-modern-villa-beverly-hills");
        villa1.setMetaTitle("Luxury Modern Villa - Beverly Hills | Future Home");
        villa1.setMetaDescription("Discover this stunning contemporary villa with smart home technology in prestigious Beverly Hills. 5 bedrooms, 4.5 baths, city views.");
        villa1.setFeatured(true);
        villa1.setFeaturedUntil(LocalDateTime.now().plusDays(30));
        villa1.setHas3dModel(true);
        villa1.setModelUrl("https://example.com/3d-models/villa1.glb");
        villa1.setVirtualTourUrl("https://example.com/virtual-tours/villa1");
        villa1 = houseRepository.save(villa1);

        // Add images for villa1
        createHouseImages(villa1, Arrays.asList(
            "https://images.unsplash.com/photo-1613977257363-707ba9348227?w=800",
            "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?w=800",
            "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=800",
            "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?w=800"
        ));

        // Cozy Family Home in Suburban Area
        House singleFamily1 = new House();
        singleFamily1.setCreatedBy(agentUser);
        singleFamily1.setTitle("Charming Single Family Home in Quiet Neighborhood");
        singleFamily1.setDescription("Beautiful single-family home located in a peaceful residential neighborhood. Features a spacious backyard, updated kitchen with granite countertops, and a cozy fireplace in the living room. Perfect for families looking for comfort and tranquility.");
        singleFamily1.setPropertyType(House.PropertyType.SINGLE_FAMILY);
        singleFamily1.setStatus(House.HouseStatus.AVAILABLE);
        singleFamily1.setBasePrice(new BigDecimal("675000"));
        singleFamily1.setBedrooms(4);
        singleFamily1.setBathrooms(new BigDecimal("2.5"));
        singleFamily1.setSquareFeet(2400);
        singleFamily1.setLotSizeAcres(new BigDecimal("0.25"));
        singleFamily1.setYearBuilt(2018);
        singleFamily1.setGarageSpaces(2);
        singleFamily1.setAddressLine1("456 Oak Street");
        singleFamily1.setCity("Austin");
        singleFamily1.setState("Texas");
        singleFamily1.setCountry("United States");
        singleFamily1.setPostalCode("78701");
        singleFamily1.setLatitude(new BigDecimal("30.2672"));
        singleFamily1.setLongitude(new BigDecimal("-97.7431"));
        singleFamily1.setSlug("charming-family-home-austin");
        singleFamily1.setMetaTitle("Charming Family Home - Austin | Future Home");
        singleFamily1.setMetaDescription("Discover this beautiful 4-bedroom family home in a quiet Austin neighborhood. Updated kitchen, spacious backyard, perfect for families.");
        singleFamily1.setFeatured(false);
        singleFamily1.setHas3dModel(false);
        singleFamily1.setVirtualTourUrl("https://example.com/virtual-tours/family1");
        singleFamily1 = houseRepository.save(singleFamily1);

        // Add images for singleFamily1
        createHouseImages(singleFamily1, Arrays.asList(
            "https://images.unsplash.com/photo-1568605114967-8130f3a36994?w=800",
            "https://images.unsplash.com/photo-1570129477492-45c003edd2be?w=800",
            "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"
        ));

        // Downtown Luxury Condo
        House condo1 = new House();
        condo1.setCreatedBy(adminUser);
        condo1.setTitle("Luxury High-Rise Condo with City Views");
        condo1.setDescription("Sophisticated luxury condominium on the 35th floor of a prestigious downtown tower. Floor-to-ceiling windows offer panoramic city and ocean views. Premium finishes throughout, including marble bathrooms and hardwood floors. Building amenities include rooftop pool, fitness center, and 24/7 concierge.");
        condo1.setPropertyType(House.PropertyType.CONDO);
        condo1.setStatus(House.HouseStatus.AVAILABLE);
        condo1.setBasePrice(new BigDecimal("1450000"));
        condo1.setBedrooms(3);
        condo1.setBathrooms(new BigDecimal("2.0"));
        condo1.setSquareFeet(1850);
        condo1.setYearBuilt(2021);
        condo1.setGarageSpaces(2);
        condo1.setAddressLine1("789 Metropolitan Avenue");
        condo1.setAddressLine2("Unit 3502");
        condo1.setCity("Miami");
        condo1.setState("Florida");
        condo1.setCountry("United States");
        condo1.setPostalCode("33131");
        condo1.setLatitude(new BigDecimal("25.7617"));
        condo1.setLongitude(new BigDecimal("-80.1918"));
        condo1.setSlug("luxury-downtown-condo-miami");
        condo1.setMetaTitle("Luxury Downtown Condo - Miami | Future Home");
        condo1.setMetaDescription("Premium high-rise condo with stunning city views in downtown Miami. 3 bedrooms, luxury finishes, building amenities.");
        condo1.setFeatured(true);
        condo1.setFeaturedUntil(LocalDateTime.now().plusDays(45));
        condo1.setHas3dModel(true);
        condo1.setModelUrl("https://example.com/3d-models/condo1.glb");
        condo1.setVirtualTourUrl("https://example.com/virtual-tours/condo1");
        condo1 = houseRepository.save(condo1);

        // Add images for condo1
        createHouseImages(condo1, Arrays.asList(
            "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=800",
            "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800",
            "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=800",
            "https://images.unsplash.com/photo-1554995207-c18c203602cb?w=800"
        ));

        // Historic Townhouse
        House townhouse1 = new House();
        townhouse1.setCreatedBy(agentUser);
        townhouse1.setTitle("Historic Brownstone Townhouse in Georgetown");
        townhouse1.setDescription("Beautifully restored Victorian-era townhouse in the heart of historic Georgetown. Original architectural details preserved including hardwood floors, crown molding, and decorative fireplaces. Modern updates include a gourmet kitchen and spa-like bathrooms. Private garden and rooftop terrace.");
        townhouse1.setPropertyType(House.PropertyType.TOWNHOUSE);
        townhouse1.setStatus(House.HouseStatus.AVAILABLE);
        townhouse1.setBasePrice(new BigDecimal("1850000"));
        townhouse1.setBedrooms(4);
        townhouse1.setBathrooms(new BigDecimal("3.5"));
        townhouse1.setSquareFeet(3200);
        townhouse1.setLotSizeAcres(new BigDecimal("0.05"));
        townhouse1.setYearBuilt(1885);
        townhouse1.setGarageSpaces(1);
        townhouse1.setAddressLine1("123 Historic Lane");
        townhouse1.setCity("Washington");
        townhouse1.setState("District of Columbia");
        townhouse1.setCountry("United States");
        townhouse1.setPostalCode("20007");
        townhouse1.setLatitude(new BigDecimal("38.9072"));
        townhouse1.setLongitude(new BigDecimal("-77.0369"));
        townhouse1.setSlug("historic-townhouse-georgetown");
        townhouse1.setMetaTitle("Historic Townhouse - Georgetown | Future Home");
        townhouse1.setMetaDescription("Restored Victorian townhouse in historic Georgetown. Original details, modern updates, private garden and rooftop terrace.");
        townhouse1.setFeatured(false);
        townhouse1.setHas3dModel(false);
        townhouse1 = houseRepository.save(townhouse1);

        // Add images for townhouse1
        createHouseImages(townhouse1, Arrays.asList(
            "https://images.unsplash.com/photo-1449824913935-59a10b8d2000?w=800",
            "https://images.unsplash.com/photo-1564013799919-ab600027ffc6?w=800",
            "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800"
        ));

        // Modern Studio Apartment
        House studio1 = new House();
        studio1.setCreatedBy(agentUser);
        studio1.setTitle("Modern Studio Loft in Arts District");
        studio1.setDescription("Stylish open-plan studio loft in the vibrant Arts District. High ceilings, exposed brick walls, and large windows create a bright, airy atmosphere. Perfect for creative professionals or as an investment property. Walking distance to galleries, restaurants, and public transportation.");
        studio1.setPropertyType(House.PropertyType.STUDIO);
        studio1.setStatus(House.HouseStatus.AVAILABLE);
        studio1.setBasePrice(new BigDecimal("485000"));
        studio1.setBedrooms(0);
        studio1.setBathrooms(new BigDecimal("1.0"));
        studio1.setSquareFeet(650);
        studio1.setYearBuilt(2020);
        studio1.setGarageSpaces(0);
        studio1.setAddressLine1("321 Arts Boulevard");
        studio1.setAddressLine2("Loft 8B");
        studio1.setCity("Los Angeles");
        studio1.setState("California");
        studio1.setCountry("United States");
        studio1.setPostalCode("90013");
        studio1.setLatitude(new BigDecimal("34.0522"));
        studio1.setLongitude(new BigDecimal("-118.2437"));
        studio1.setSlug("modern-studio-arts-district");
        studio1.setMetaTitle("Modern Studio Loft - Arts District LA | Future Home");
        studio1.setMetaDescription("Stylish studio loft in LA's Arts District. High ceilings, exposed brick, perfect for creative professionals.");
        studio1.setFeatured(false);
        studio1.setHas3dModel(true);
        studio1.setModelUrl("https://example.com/3d-models/studio1.glb");
        studio1 = houseRepository.save(studio1);

        // Add images for studio1
        createHouseImages(studio1, Arrays.asList(
            "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=800",
            "https://images.unsplash.com/photo-1515263487990-61b07816b043?w=800"
        ));

        // Spacious Duplex
        House duplex1 = new House();
        duplex1.setCreatedBy(adminUser);
        duplex1.setTitle("Investment Opportunity - Income-Generating Duplex");
        duplex1.setDescription("Excellent investment property featuring two separate living units. Each unit has 2 bedrooms, 1 bathroom, and its own private entrance. Currently generating strong rental income. Located in a desirable neighborhood with good schools and convenient access to shopping and transportation.");
        duplex1.setPropertyType(House.PropertyType.DUPLEX);
        duplex1.setStatus(House.HouseStatus.AVAILABLE);
        duplex1.setBasePrice(new BigDecimal("525000"));
        duplex1.setBedrooms(4); // Total for both units
        duplex1.setBathrooms(new BigDecimal("2.0"));
        duplex1.setSquareFeet(1800);
        duplex1.setLotSizeAcres(new BigDecimal("0.15"));
        duplex1.setYearBuilt(1995);
        duplex1.setGarageSpaces(2);
        duplex1.setAddressLine1("987 Investment Street");
        duplex1.setCity("Denver");
        duplex1.setState("Colorado");
        duplex1.setCountry("United States");
        duplex1.setPostalCode("80202");
        duplex1.setLatitude(new BigDecimal("39.7392"));
        duplex1.setLongitude(new BigDecimal("-104.9903"));
        duplex1.setSlug("investment-duplex-denver");
        duplex1.setMetaTitle("Investment Duplex - Denver | Future Home");
        duplex1.setMetaDescription("Income-generating duplex in Denver. Two 2-bedroom units, strong rental income, great investment opportunity.");
        duplex1.setFeatured(false);
        duplex1.setHas3dModel(false);
        duplex1 = houseRepository.save(duplex1);

        // Add images for duplex1
        createHouseImages(duplex1, Arrays.asList(
            "https://images.unsplash.com/photo-1572120360610-d971b9d7767c?w=800",
            "https://images.unsplash.com/photo-1582407947304-fd86f028f716?w=800"
        ));

        System.out.println("Created " + houseRepository.count() + " sample houses");
    }

    private void createHouseImages(House house, List<String> imageUrls) {
        for (int i = 0; i < imageUrls.size(); i++) {
            HouseImage houseImage = new HouseImage();
            houseImage.setHouse(house);
            houseImage.setImageUrl(imageUrls.get(i));
            houseImage.setAltText(house.getTitle() + " - Image " + (i + 1));
            houseImage.setImageType(i == 0 ? HouseImage.ImageType.EXTERIOR : HouseImage.ImageType.INTERIOR);
            houseImage.setIsPrimary(i == 0);
            houseImage.setSortOrder(i);
            houseImageRepository.save(houseImage);
        }
    }
}