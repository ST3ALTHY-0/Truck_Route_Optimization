package com.truckoptimization.task.controller;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.truckoptimization.common.security.UserAccountService;
import com.truckoptimization.dto.database.nosql.feature.compiledRouteResult.CompiledRouteAnalyticsSummary;
import com.truckoptimization.dto.database.nosql.feature.compiledRouteResult.CompiledRouteResultDocument;
import com.truckoptimization.dto.database.nosql.feature.compiledRouteResult.CompiledRouteResultService;
import com.truckoptimization.dto.database.nosql.feature.compiledRouteResult.DailyOptimizationTrendProjection;
import com.truckoptimization.dto.database.nosql.feature.routeResult.RouteResultDocument;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/")
public class HomeController {
    private static final DateTimeFormatter HISTORY_DATE_FORMAT = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.systemDefault());
    private static final String UNKNOWN_CREATED_AT = "Unknown";

    private final UserAccountService userAccountService;
    private final CompiledRouteResultService compiledRouteResultService;

    public HomeController(UserAccountService userAccountService,
            CompiledRouteResultService compiledRouteResultService) {
        this.userAccountService = userAccountService;
        this.compiledRouteResultService = compiledRouteResultService;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/error")
    public String error() {
        return "error";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signup() {
        return "signup";
    }

    @GetMapping("/history")
    public String history(Model model) {
        List<HistoryItem> historyItems = compiledRouteResultService.findAllDocuments().stream()
                .map(this::toHistoryItem)
                .toList();

        CompiledRouteAnalyticsSummary analyticsSummary = compiledRouteResultService.getCurrentUserAnalyticsSummary();
        List<DailyOptimizationTrendProjection> dailyTrend = compiledRouteResultService
            .getCurrentUserDailyOptimizationTrend();

        model.addAttribute("historyItems", historyItems);
        model.addAttribute("analyticsSummary", analyticsSummary);
        model.addAttribute("dailyTrend", dailyTrend);
        return "history";
    }

    @PostMapping("/signup")
    public String register(@RequestParam("username") String username,
            @RequestParam("password") String password,
            RedirectAttributes redirectAttributes) {
        try {
            userAccountService.registerUser(username, password);
            redirectAttributes.addFlashAttribute("signupSuccess", "Account created. Please log in.");
            return "redirect:/login";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("signupError", exception.getMessage());
            return "redirect:/signup";
        }
    }

    private HistoryItem toHistoryItem(CompiledRouteResultDocument document) {
        List<RouteResultDocument> routeResults = safeRouteResults(document);
        int routeCount = routeResults.size();
        long totalDistance = routeResults.stream().mapToLong(RouteResultDocument::getTotalDistance).sum();
        int totalStops = calculateTotalStops(routeResults);
        String createdAt = formatCreatedAt(document);

        return new HistoryItem(document.getId(), createdAt, routeCount, totalStops, totalDistance);
    }

    private List<RouteResultDocument> safeRouteResults(CompiledRouteResultDocument document) {
        return document.getResults() == null ? List.of() : document.getResults();
    }

    private int calculateTotalStops(List<RouteResultDocument> routeResults) {
        return routeResults.stream()
                .map(RouteResultDocument::getRoute)
                .filter(route -> route != null)
                .mapToInt(List::size)
                .sum();
    }

    private String formatCreatedAt(CompiledRouteResultDocument document) {
        return document.getCreatedAt() == null
                ? UNKNOWN_CREATED_AT
                : HISTORY_DATE_FORMAT.format(document.getCreatedAt());
    }

    public record HistoryItem(String id, String createdAt, int routeCount, int totalStops, long totalDistance) {
    }
}
