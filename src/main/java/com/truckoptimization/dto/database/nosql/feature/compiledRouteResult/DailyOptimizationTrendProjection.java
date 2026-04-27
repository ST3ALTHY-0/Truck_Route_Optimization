package com.truckoptimization.dto.database.nosql.feature.compiledRouteResult;

public interface DailyOptimizationTrendProjection {
    String getDate();

    long getOptimizationCount();
}
