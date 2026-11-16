package com.cse5234.batch;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

/**
 * Entry point of the scheduled batch job, invoked by EventBridge Scheduler every 15 minutes.
 * Processes {@code New} orders; see {@link OrderBatchProcessor}.
 *
 * <p>Environment: {@code DB_URL}, {@code DB_USERNAME}, {@code DB_PASSWORD}, optional
 * {@code BATCH_SIZE} (default 100 orders per run).
 */
public class BatchProcessorHandler implements RequestHandler<Map<String, Object>, Map<String, Object>> {

    @Override
    public Map<String, Object> handleRequest(Map<String, Object> event, Context context) {
        LambdaLogger logger = context.getLogger();
        logger.log("Batch processor started (request " + context.getAwsRequestId() + ")");

        try (Connection connection = DriverManager.getConnection(
                requiredEnv("DB_URL"), requiredEnv("DB_USERNAME"), requiredEnv("DB_PASSWORD"))) {
            OrderBatchProcessor.Summary summary =
                    new OrderBatchProcessor(connection, logger::log, batchSize()).run();
            logger.log("Batch processor finished: " + summary);
            return summary.toMap();
        } catch (SQLException e) {
            // Fail the invocation so the error shows in Lambda metrics and the scheduler.
            throw new IllegalStateException("Batch processor failed: " + e.getMessage(), e);
        }
    }

    private static int batchSize() {
        String value = System.getenv("BATCH_SIZE");
        return value == null || value.isBlank() ? 100 : Integer.parseInt(value.trim());
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment variable " + name);
        }
        return value;
    }
}
