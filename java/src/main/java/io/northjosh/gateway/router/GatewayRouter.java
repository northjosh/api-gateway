package io.northjosh.gateway.router;

import io.northjosh.gateway.config.RouteConfig;
import io.northjosh.gateway.handler.ProxyHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GatewayRouter {
    private static final Logger logger = LoggerFactory.getLogger(GatewayRouter.class);

    public static Router create(Vertx vertx, RouteConfig config) {
        Router router = Router.router(vertx);

        router.get("/health").handler(ctx -> {
            ctx.response()
                    .putHeader("Content-Type", "application/json")
                    .end("{\"status\": \"up\", \"routes\": " + config.getRoutes().size() + "}");
        });

        for (RouteConfig.Route route: config.getRoutes() ) {
            String path = route.getPath();
            String target = route.getTarget();

            String vertxPath = path.replace("**", "*");

            ProxyHandler handler = new ProxyHandler(vertx, target);

            router.route(vertxPath).handler(handler::handle);

            logger.info("Registered route: {} {} ", path, target);

        }

        router.route().handler(ctx -> {
            ctx.response()
                    .setStatusCode(404)
                    .putHeader("Content-Type", "application/json")
                    .end("{\"error\": \"Not Found\", \"path\":\"" +ctx.request() + "\"}");
        });

        return router;
    }
}
