package com.truckoptimization.dto.database.nosql.feature.compiledRouteResult;

public interface RouteMetricsProjection {
    long getTotalDistanceAcrossAllRoutes();

    double getAverageRouteDistance();

    double getAverageTruckLoad();
}
