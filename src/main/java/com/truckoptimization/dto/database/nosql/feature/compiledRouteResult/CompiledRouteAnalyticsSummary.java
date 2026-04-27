package com.truckoptimization.dto.database.nosql.feature.compiledRouteResult;

public record CompiledRouteAnalyticsSummary(
        long totalOptimizations,
        long totalDistanceAcrossAllRoutes,
        double averageRouteDistance,
        double averageTruckLoad) {
}
