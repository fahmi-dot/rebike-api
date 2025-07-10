package com.doaibu.rebikeapi.config;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.entity.*;
import com.doaibu.rebikeapi.repository.*;
import com.doaibu.rebikeapi.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

//@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final BikeRepository bikeRepository;
    private final UsagePolicyRepository usagePolicyRepository;
    private final PickupPointRepository pickupPointRepository;
    private final TransactionRepository transactionRepository;
    private final String defaultPhotoUrl = "https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png";

    private final Random random = new Random();
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    private static final double MALANG_CENTER_LAT = -7.982960;
    private static final double MALANG_CENTER_LON = 112.630875;
    private static final double LOCATION_RADIUS_DEGREES = 0.1;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        ensureInitialRolesAndPoliciesExist();
        createInitialCoreUsers();

        if (userRepository.count() < 100 || bikeRepository.count() < 100 || transactionRepository.count() < 50) {
            log.info("[Rebike DataInitializer] Starting generation of additional dummy data in Malang area.");
            Set<Role> customerRole = Collections.singleton(roleService.getOrCreate(UserRole.CUSTOMER));
            Set<Role> partnerRole = Collections.singleton(roleService.getOrCreate(UserRole.PARTNER));

            createAdditionalDummyUsers(customerRole, partnerRole);
            createAdditionalDummyBikes();
            createAdditionalDummyTransactions();

            log.info("[Rebike DataInitializer] Additional dummy data generation finished.");
        } else {
            log.info("[Rebike DataInitializer] Sufficient dummy data already exists. Skipping generation.");
        }
    }

    private Point createPoint(double lat, double lon) {
        return geometryFactory.createPoint(new Coordinate(lon, lat));
    }

    private Point createRandomMalangLocation() {
        double latOffset = (random.nextDouble() - 0.5) * LOCATION_RADIUS_DEGREES * 2;
        double lonOffset = (random.nextDouble() - 0.5) * LOCATION_RADIUS_DEGREES * 2;
        double lat = MALANG_CENTER_LAT + latOffset;
        double lon = MALANG_CENTER_LON + lonOffset;
        return createPoint(lat, lon);
    }

    private void createInitialCoreUsers() {
        log.info("[Rebike Initializer] Ensuring core users (admin, partner, customer) exist...");
        Role adminRole = roleService.getOrCreate(UserRole.ADMIN);
        Role partnerRole = roleService.getOrCreate(UserRole.PARTNER);
        Role customerRole = roleService.getOrCreate(UserRole.CUSTOMER);
        if (!userRepository.existsByEmail("admin@rebike.com")) {
            User admin = User.builder()
                    .firstName("Admin")
                    .lastName("Rebike")
                    .username("admin")
                    .email("admin@rebike.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("081234567890")
                    .roles(Collections.singleton(adminRole))
                    .photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .isEmailVerified(true)
                    .build();
            userRepository.save(admin);
            log.info("[Rebike Initializer] Created ADMIN user: admin@rebike.com");
        }

        if (!userRepository.existsByEmail("partner@rebike.com")) {
            User partnerUser = User.builder()
                    .firstName("Mitra")
                    .lastName("Utama")
                    .username("partner")
                    .email("partner@rebike.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("089876543210")
                    .roles(Collections.singleton(partnerRole))
                    .photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .isEmailVerified(true)
                    .build();
            Partner partnerDetails = Partner.builder()
                    .user(partnerUser)
                    .locationName("Rental Mitra Utama Stasiun")
                    .bankAccountName("Mitra Utama")
                    .bankAccountNumber("1234567890")
                    .bankName("BCA")
                    .isVerified(true)
                    .location(createPoint(-7.9772, 112.6332))
                    .build();
            partnerUser.setPartnerDetail(partnerDetails);
            userRepository.save(partnerUser);
            log.info("[Rebike Initializer] Created PARTNER user: partner@rebike.com with a location.");
        }

        if (!userRepository.existsByEmail("customer@rebike.com")) {
            User customer = User.builder()
                    .firstName("Pelanggan")
                    .lastName("Setia")
                    .username("customer")
                    .email("customer@rebike.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("081122334455")
                    .roles(Collections.singleton(customerRole))
                    .photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .isEmailVerified(true)
                    .build();
            userRepository.save(customer);
            log.info("[Rebike Initializer] Created CUSTOMER user: customer@rebike.com");
        }
        log.info("[Rebike Initializer] Core user check finished.");
    }


    private void ensureInitialRolesAndPoliciesExist() {
        roleService.getOrCreate(UserRole.ADMIN);
        roleService.getOrCreate(UserRole.PARTNER);
        roleService.getOrCreate(UserRole.CUSTOMER);
        if (usagePolicyRepository.count() == 0) {
            usagePolicyRepository.saveAll(Arrays.asList(
                    UsagePolicy.builder().policyName("No Smoking").description("No smoking on the bike").isPermitted(false).build(),
                    UsagePolicy.builder().policyName("Helmet Required").description("Helmet must be worn at all times").isPermitted(true).build(),
                    UsagePolicy.builder().policyName("Fuel Full Tank").description("Return with full tank").isPermitted(true).build()
            ));
        }

        if (pickupPointRepository.count() == 0) {
            pickupPointRepository.saveAll(Arrays.asList(
                    PickupPoint.builder().locationName("Kantor Pusat Rebike").address("Jl. Raya Contoh No. 123, Kota Malang").location(createPoint(-7.9666, 112.6326)).build(),
                    PickupPoint.builder().locationName("Bandara Abdul Rachman Saleh").address("Jl. Raya Bandara, Pakis, Malang").location(createPoint(-7.9262, 112.7145)).build(),
                    PickupPoint.builder().locationName("Stasiun Malang Kota Baru").address("Jl. Trunojoyo No.10, Klojen, Malang").location(createPoint(-7.9772, 112.6332)).build()
            ));
        }
    }


    private void createAdditionalDummyUsers(Set<Role> customerRole, Set<Role> partnerRole) {
        long existingUsersCount = userRepository.count();
        int targetUsers = 100;
        int usersToGenerate = (int) (targetUsers - existingUsersCount);
        if (usersToGenerate <= 0) {
            log.info("[Rebike Initializer] Target user count already met or exceeded.");
            return;
        }

        List<User> usersToSave = new ArrayList<>();
        for (int i = 0; i < usersToGenerate; i++) {
            UserRole roleType = random.nextBoolean() ?
                    UserRole.CUSTOMER : UserRole.PARTNER;
            Set<Role> roles = (roleType == UserRole.CUSTOMER) ? customerRole : partnerRole;
            String firstName = "GenUser" + (i + 1);
            String lastName = (roleType == UserRole.CUSTOMER ? "Customer" : "Partner") + random.nextInt(100);
            String baseUsername = (roleType.name().toLowerCase() + "gen" + (i + 1)).replaceAll("[^a-zA-Z0-9]", "");
            String username = baseUsername;
            String email = username + "@rebike.com";

            int attempt = 0;
            while (userRepository.existsByEmail(email) || userRepository.existsByUsername(username)) {
                attempt++;
                username = baseUsername + attempt;
                email = username + "@rebike.com";
                if (attempt > 100) {
                    log.error("Failed to generate unique username/email after many attempts.");
                    continue;
                }
            }


            String password = passwordEncoder.encode("password" + (i + 1));
            String phoneNumber = "08" + String.format("%09d", random.nextInt(1000000000));

            User user = User.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .username(username)
                    .email(email)
                    .password(password)
                    .phoneNumber(phoneNumber)
                    .roles(roles)
                    .photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .isEmailVerified(true)
                    .build();
            if (roleType.equals(UserRole.PARTNER)) {
                Partner partner = Partner.builder()
                        .user(user)
                        .locationName("Rental " + firstName + " " + lastName)
                        .bankAccountName(firstName + " " + lastName)
                        .bankAccountNumber(String.format("%010d", random.nextInt(1000000000)))
                        .bankName(random.nextBoolean() ? "BCA" : "Mandiri")
                        .isVerified(true)
                        .location(createRandomMalangLocation())
                        .build();
                user.setPartnerDetail(partner);
            }
            usersToSave.add(user);
        }
        userRepository.saveAll(usersToSave);
        log.info("[Rebike Initializer] Created {} additional dummy users.", usersToSave.size());
    }

    private void createAdditionalDummyBikes() {
        long existingBikesCount = bikeRepository.count();
        int targetBikes = 100;
        int bikesToGenerate = (int) (targetBikes - existingBikesCount);
        if (bikesToGenerate <= 0) {
            log.info("[Rebike Initializer] Target bike count already met or exceeded.");
            return;
        }

        List<User> partners = userRepository.findAllByRoles_Name(UserRole.PARTNER);
        if (partners.isEmpty()) {
            log.warn("[Rebike Initializer] No partners found to create dummy bikes. Ensure users (partners) are created first.");
            return;
        }

        Set<UsagePolicy> allPolicies = new HashSet<>(usagePolicyRepository.findAll());
        if (allPolicies.isEmpty()) {
            log.warn("[Rebike Initializer] No usage policies found. Please ensure policies are migrated via Flyway.");
            return;
        }

        List<String> brands = Arrays.asList("Honda", "Yamaha", "Suzuki", "Kawasaki", "Vespa", "BMW", "Ducati");
        List<String> models = Arrays.asList("Vario", "Scoopy", "Beat", "NMAX", "Aerox", "PCX", "CBR", "Ninja", "GS", "Monster", "Sprint");
        String[] transmissionTypes = {"AUTOMATIC", "MANUAL"};
        BikeStatus[] statuses = {BikeStatus.AVAILABLE, BikeStatus.PENDING, BikeStatus.RENTED, BikeStatus.INACTIVE};

        List<Bike> bikesToCreate = new ArrayList<>();
        for (int i = 0; i < bikesToGenerate; i++) {
            User randomPartner = partners.get(random.nextInt(partners.size()));
            String brand = brands.get(random.nextInt(brands.size()));
            String model = models.get(random.nextInt(models.size()));
            String name = brand + " " + model + " " + (100 + random.nextInt(100));
            String plateNumber = generateRandomPlateNumber();

            int attempt = 0;
            while (bikeRepository.findByPlateNumber(plateNumber).isPresent()) {
                attempt++;
                plateNumber = generateRandomPlateNumber();
                if (attempt > 100) {
                    log.error("Failed to generate unique plate number after many attempts. Skipping some bikes.");
                    break;
                }
            }
            if (attempt > 100) continue;
            int year = 2018 + random.nextInt(7);
            String machineCapacity = (100 + random.nextInt(150)) + "cc";
            String transmissionType = transmissionTypes[random.nextInt(transmissionTypes.length)];
            BigDecimal weekdayPrice = new BigDecimal(50000 + random.nextInt(150000));
            BigDecimal weekendPrice = weekdayPrice.add(new BigDecimal(10000 + random.nextInt(30000)));
            BikeStatus status = statuses[random.nextInt(statuses.length)];
            String photoURL = "https://picsum.photos/id/" + (100 + random.nextInt(100)) + "/200/300";
            Bike bike = Bike.builder()
                    .partner(randomPartner)
                    .name(name)
                    .brand(brand)
                    .plateNumber(plateNumber)
                    .year(year)
                    .machineCapacity(machineCapacity)
                    .transmissionType(transmissionType)
                    .weekdayPricePerDay(weekdayPrice)
                    .weekendPricePerDay(weekendPrice)
                    .status(status)
                    .photoURL(photoURL)
                    .usagePolicies(allPolicies)
                    .build();
            bikesToCreate.add(bike);
        }
        bikeRepository.saveAll(bikesToCreate);
        log.info("[Rebike Initializer] Created " + bikesToCreate.size() + " additional dummy bikes.");
    }

    private String generateRandomPlateNumber() {
        String[] prefixes = {"N", "L", "W", "P", "DK", "B", "F", "D", "AG"};
        String prefix = prefixes[random.nextInt(prefixes.length)];
        int number = 1 + random.nextInt(9999);
        char suffix1 = (char) ('A' + random.nextInt(26));
        char suffix2 = (char) ('A' + random.nextInt(26));
        char suffix3 = (char) ('A' + random.nextInt(26));
        return String.format("%s %d %c%c%c", prefix, number, suffix1, suffix2, suffix3);
    }

    @Transactional
    protected void createAdditionalDummyTransactions() {
        long existingTransactionsCount = transactionRepository.count();
        int targetTransactions = 50;
        int transactionsToGenerate = (int) (targetTransactions - existingTransactionsCount);
        if (transactionsToGenerate <= 0) {
            log.info("[Rebike Initializer] Target transaction count already met or exceeded.");
            return;
        }

        List<User> customers = userRepository.findAllByRoles_Name(UserRole.CUSTOMER);
        List<Bike> allBikes = bikeRepository.findAll();
        List<PickupPoint> pickupPoints = pickupPointRepository.findAll();

        if (customers.isEmpty()) {
            log.warn("[Rebike Initializer] Skipping transaction creation: No customers found. Ensure users are created first.");
            return;
        }
        if (allBikes.isEmpty()) {
            log.warn("[Rebike Initializer] Skipping transaction creation: No bikes found. Ensure bikes are created first.");
            return;
        }
        if (pickupPoints.isEmpty()) {
            log.warn("[Rebike Initializer] Skipping transaction creation: No pickup points found. Ensure pickup points are migrated via Flyway.");
            return;
        }

        List<Transaction> transactionsToCreate = new ArrayList<>();
        Map<String, Bike> bikesToUpdate = new HashMap<>();
        for (int i = 0; i < transactionsToGenerate; i++) {
            User randomCustomer = customers.get(random.nextInt(customers.size()));
            Bike randomBike = allBikes.get(random.nextInt(allBikes.size()));

            Bike currentBike = bikesToUpdate.getOrDefault(randomBike.getId(), randomBike);

            PickupPoint randomPickupPoint = pickupPoints.get(random.nextInt(pickupPoints.size()));

            LocalDateTime startDate = LocalDateTime.now().plusDays(random.nextInt(61) - 30);
            LocalDateTime endDate = startDate.plusDays(1 + random.nextInt(7));
            if (endDate.isBefore(startDate)) {
                LocalDateTime temp = startDate;
                startDate = endDate;
                endDate = temp;
            }

            BigDecimal baseCost = currentBike.getWeekdayPricePerDay().multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(startDate, endDate) + 1));
            BigDecimal additionalCost = new BigDecimal(random.nextInt(50001));
            BigDecimal totalCost = baseCost.add(additionalCost);

            BookingStatus bookingStatus;
            PaymentStatus paymentStatus;

            int statusChoice = random.nextInt(4);
            if (statusChoice == 0) {
                bookingStatus = BookingStatus.CONFIRMED;
                paymentStatus = PaymentStatus.PAID;
                currentBike.setStatus(BikeStatus.RENTED);
            } else if (statusChoice == 1) {
                bookingStatus = BookingStatus.COMPLETED;
                paymentStatus = PaymentStatus.PAID;
                currentBike.setStatus(BikeStatus.AVAILABLE);
            } else if (statusChoice == 2) {
                bookingStatus = BookingStatus.PENDING;
                paymentStatus = PaymentStatus.PENDING;
                currentBike.setStatus(BikeStatus.PENDING);
            } else {
                bookingStatus = BookingStatus.CANCELLED;
                paymentStatus = random.nextBoolean() ? PaymentStatus.CANCELLED : PaymentStatus.EXPIRED;
                currentBike.setStatus(BikeStatus.AVAILABLE);
            }

            Transaction transaction = Transaction.builder()
                    .bike(currentBike)
                    .customer(randomCustomer)
                    .startDate(startDate)
                    .endDate(endDate)
                    .baseCost(baseCost)
                    .additionalCosts(additionalCost)
                    .totalCost(totalCost)
                    .bookingStatus(bookingStatus)
                    .paymentStatus(paymentStatus)
                    .bookingDate(LocalDateTime.now().minusDays(random.nextInt(31)))
                    .isFlaggedAsPotentialFraud(random.nextBoolean())
                    .fraudFlagReason(random.nextBoolean() ? "Frequent rentals by user." : null)
                    .pickupLocationPoint(randomPickupPoint.getLocation())
                    .pickupLocationAddress(randomPickupPoint.getAddress())
                    .build();
            transactionsToCreate.add(transaction);

            bikesToUpdate.put(currentBike.getId(), currentBike);
        }

        transactionRepository.saveAll(transactionsToCreate);
        bikeRepository.saveAll(bikesToUpdate.values());
        log.info("[Rebike Initializer] Created {} dummy transactions and updated {} unique bikes.", transactionsToCreate.size(), bikesToUpdate.size());
    }
}