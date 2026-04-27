package com.truckoptimization.dto.database.nosql.feature.compiledRouteResult;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompiledRouteResultRepository extends MongoRepository<CompiledRouteResultDocument, String> {

	List<CompiledRouteResultDocument> findAllByOrderByCreatedAtDesc();

	List<CompiledRouteResultDocument> findAllByUserIdOrderByCreatedAtDesc(Long userId);

	Optional<CompiledRouteResultDocument> findTopByOrderByCreatedAtDesc();

	Optional<CompiledRouteResultDocument> findTopByUserIdOrderByCreatedAtDesc(Long userId);

	@Aggregation(pipeline = {
			"{ '$match': { 'userId': ?0 } }",
			"{ '$count': 'totalOptimizations' }"
	})
	Optional<OptimizationCountProjection> aggregateOptimizationCountByUserId(Long userId);

	@Aggregation(pipeline = {
			"{ '$match': { 'userId': ?0 } }",
			"{ '$unwind': '$results' }",
			"{ '$group': { '_id': null, 'totalDistanceAcrossAllRoutes': { '$sum': '$results.totalDistance' }, 'averageRouteDistance': { '$avg': '$results.totalDistance' }, 'averageTruckLoad': { '$avg': '$results.totalLoad' } } }",
			"{ '$project': { '_id': 0, 'totalDistanceAcrossAllRoutes': 1, 'averageRouteDistance': 1, 'averageTruckLoad': 1 } }"
	})
	Optional<RouteMetricsProjection> aggregateRouteMetricsByUserId(Long userId);

	@Aggregation(pipeline = {
			"{ '$match': { 'userId': ?0, 'createdAt': { '$ne': null } } }",
			"{ '$group': { '_id': { '$dateToString': { 'format': '%Y-%m-%d', 'date': '$createdAt' } }, 'optimizationCount': { '$sum': 1 } } }",
			"{ '$project': { '_id': 0, 'date': '$_id', 'optimizationCount': 1 } }",
			"{ '$sort': { 'date': 1 } }"
	})
	List<DailyOptimizationTrendProjection> aggregateDailyOptimizationTrendByUserId(Long userId);
}