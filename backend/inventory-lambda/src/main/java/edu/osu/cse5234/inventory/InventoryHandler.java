package edu.osu.cse5234.inventory;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.google.gson.Gson;

import java.util.List;
import java.util.Map;

/**
 * Inventory-management microservice behind API Gateway (Lambda proxy integration).
 *
 * GET /inventory-management/inventory                  -> all items
 * GET /inventory-management/inventory/items/{id}       -> one item by id
 * GET /inventory-management/inventory/items?name=xxx   -> items whose name matches
 * GET /inventory-management/inventory/items?id=xxx     -> one item by id (query form)
 *
 * Handler string: edu.osu.cse5234.inventory.InventoryHandler::handleRequest
 */
public class InventoryHandler
        implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Gson GSON = new Gson();

    private static final Map<String, String> HEADERS = Map.of(
            "Content-Type", "application/json",
            "Access-Control-Allow-Origin", "*",
            "Access-Control-Allow-Headers", "Content-Type",
            "Access-Control-Allow-Methods", "GET,OPTIONS");

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        if ("OPTIONS".equalsIgnoreCase(event.getHttpMethod())) {
            return respond(200, Map.of());
        }

        Map<String, String> path = event.getPathParameters();
        Map<String, String> query = event.getQueryStringParameters();
        String id = firstNonBlank(path == null ? null : path.get("id"), query == null ? null : query.get("id"));
        String name = query == null ? null : query.get("name");

        if (id != null) {
            return InventoryRepository.findById(id)
                    .map(item -> respond(200, item))
                    .orElseGet(() -> respond(404, Map.of("error", "Item not found: " + id)));
        }
        if (name != null && !name.isBlank()) {
            List<Item> matches = InventoryRepository.findByName(name);
            return matches.isEmpty()
                    ? respond(404, Map.of("error", "No items match name: " + name))
                    : respond(200, matches);
        }
        return respond(200, InventoryRepository.findAll());
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) return a;
        if (b != null && !b.isBlank()) return b;
        return null;
    }

    private static APIGatewayProxyResponseEvent respond(int status, Object body) {
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(status)
                .withHeaders(HEADERS)
                .withBody(GSON.toJson(body));
    }
}
