package com.truckoptimization.task.bootstrap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.truckoptimization.common.config.RoutingConfig;
import com.truckoptimization.common.security.UserAccountService;
import com.truckoptimization.dto.database.nosql.feature.compiledRouteResult.CompiledRouteResultService;
import com.truckoptimization.dto.database.sql.features.user.AppUserRepository;
import com.truckoptimization.dto.results.CompiledResults;
import com.truckoptimization.dto.waypoint.Waypoint;
import com.truckoptimization.task.optimizeRoute.RouteOptimizationService;

@Component
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(prefix = "seed", name = "enabled", havingValue = "true")
public class DatabaseSeedRunner implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseSeedRunner.class);
    private static final Pattern DATA_LINE_PATTERN = Pattern.compile("^(.+?)\\s*:\\s*(\\d+)\\s*$");
        private static final List<String> SEED_USERNAMES = List.of(
            "alex.wilson",
            "sam.lee",
            "chris.martin",
            "jamie.brown",
            "taylor.davis",
            "morgan.clark",
            "jordan.hall",
            "casey.moore",
            "riley.walker",
            "devon.king");

    private final UserAccountService userAccountService;
    private final AppUserRepository appUserRepository;
    private final RouteOptimizationService routeOptimizationService;
    private final CompiledRouteResultService compiledRouteResultService;

    @Value("${seed.data-file:src/test/java/com/truckoptimization/Testing/data.txt}")
    private String dataFilePath;

    @Value("${seed.user-count:4}")
    private int userCount;

    @Value("${seed.routes-per-user:3}")
    private int routesPerUser;

    @Value("${seed.stops-per-route:10}")
    private int stopsPerRoute;

    @Value("${seed.password:ChangeMe123!}")
    private String defaultPassword;

    public DatabaseSeedRunner(
            UserAccountService userAccountService,
            AppUserRepository appUserRepository,
            RouteOptimizationService routeOptimizationService,
            CompiledRouteResultService compiledRouteResultService) {
        this.userAccountService = userAccountService;
        this.appUserRepository = appUserRepository;
        this.routeOptimizationService = routeOptimizationService;
        this.compiledRouteResultService = compiledRouteResultService;
    }

    @Override
    public void run(String... args) {
        Path resolvedDataPath = resolveDataFilePath();
        LOG.info("Seed runner active. workingDir={}, dataFile={}, resolvedPath={}",
                System.getProperty("user.dir"), dataFilePath, resolvedDataPath);

        List<Waypoint> allWaypoints = loadWaypoints(resolvedDataPath);
        if (allWaypoints.size() < 2) {
            LOG.warn("Seeding stopped: expected at least 2 waypoints but found {}", allWaypoints.size());
            return;
        }

        Waypoint depot = allWaypoints.get(0);
        List<Waypoint> deliveries = allWaypoints.subList(1, allWaypoints.size());

        LOG.info("Starting seed run with {} users, {} routes/user, {} stops/route", userCount, routesPerUser, stopsPerRoute);

        for (int userIdx = 1; userIdx <= userCount; userIdx++) {
            String username = buildSeedUsername(userIdx);
            ensureUserExists(username, defaultPassword);
            seedRoutesForUser(username, depot, deliveries, userIdx - 1);
        }

        SecurityContextHolder.clearContext();
        LOG.info("Seed run completed.");
    }

    private Path resolveDataFilePath() {
        Path direct = Path.of(dataFilePath);
        if (Files.exists(direct)) {
            return direct;
        }

        Path prefixed = Path.of("truck-routing").resolve(dataFilePath).normalize();
        if (Files.exists(prefixed)) {
            return prefixed;
        }

        throw new IllegalStateException("Seed data file not found. Checked: " + direct + " and " + prefixed);
    }

    private void ensureUserExists(String username, String password) {
        if (appUserRepository.existsByUsername(username)) {
            LOG.info("User already exists, skipping create: {}", username);
            return;
        }

        userAccountService.registerUser(username, password);
        LOG.info("Created user: {}", username);
    }

    private String buildSeedUsername(int userIndex) {
        int zeroBasedIndex = userIndex - 1;
        if (zeroBasedIndex < SEED_USERNAMES.size()) {
            return SEED_USERNAMES.get(zeroBasedIndex);
        }

        int suffix = zeroBasedIndex - SEED_USERNAMES.size() + 1;
        return "seed.user." + suffix;
    }

    private void seedRoutesForUser(String username, Waypoint depot, List<Waypoint> deliveries, int userOffset) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        username,
                        "N/A",
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))));

        for (int routeIdx = 0; routeIdx < routesPerUser; routeIdx++) {
            List<Waypoint> routeWaypoints = buildRouteWaypoints(depot, deliveries, userOffset, routeIdx);

            try {
                CompiledResults results = routeOptimizationService.optimizeRoutesWithWaypoints(routeWaypoints, buildSeedRoutingConfig());
                if (results == null) {
                    LOG.warn("No optimization result produced for user {} route {}", username, routeIdx + 1);
                    continue;
                }
                compiledRouteResultService.saveCompiledResults(results);
                LOG.info("Saved optimization for user {} route {}", username, routeIdx + 1);
            } catch (Exception ex) {
                LOG.warn("Seed route failed for user {} route {}: {}", username, routeIdx + 1, ex.getMessage());
            }
        }
    }

    private List<Waypoint> buildRouteWaypoints(Waypoint depot, List<Waypoint> deliveries, int userOffset, int routeIdx) {
        List<Waypoint> route = new ArrayList<>();
        route.add(new Waypoint(depot.getAddress(), 0));

        int startIndex = ((userOffset * routesPerUser) + routeIdx) * stopsPerRoute;
        for (int i = 0; i < stopsPerRoute; i++) {
            int idx = (startIndex + i) % deliveries.size();
            Waypoint w = deliveries.get(idx);
            route.add(new Waypoint(w.getAddress(), w.getDemand()));
        }

        route.add(new Waypoint(depot.getAddress(), 0));
        return route;
    }

    private RoutingConfig buildSeedRoutingConfig() {
        RoutingConfig config = new RoutingConfig();
        config.setNumberOfTrucks(10);
        config.setTruckCapacity(10);
        config.setMaxDistanceMiles(1000);
        config.setCalculationTime(60);
        config.setCostOfAddingTruck(100000);
        config.setUseTimeConstraints(false);
        config.setDepotStartTimeSeconds(0);
        config.setDepotEndTimeSeconds(86400);
        config.setMaxRouteDurationSeconds(43200);
        config.setTimeWindowSlackSeconds(600);
        return config;
    }

    private List<Waypoint> loadWaypoints(Path filePath) {
        try {
            List<String> lines = Files.readAllLines(filePath);
            List<Waypoint> waypoints = new ArrayList<>();

            for (String rawLine : lines) {
                String line = rawLine == null ? "" : rawLine.trim();
                if (line.isEmpty()) {
                    continue;
                }

                Matcher matcher = DATA_LINE_PATTERN.matcher(line);
                if (!matcher.matches()) {
                    continue;
                }

                String address = matcher.group(1).trim();
                int demand = Integer.parseInt(matcher.group(2));
                waypoints.add(new Waypoint(address, demand));
            }

            LOG.info("Loaded {} waypoints from {}", waypoints.size(), filePath);
            return waypoints;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read seed data file: " + filePath, ex);
        }
    }
}
