package io.northjosh.gateway;

import io.northjosh.gateway.config.ConfigLoader;
import io.northjosh.gateway.config.RouteConfig;
import io.northjosh.gateway.router.GatewayRouter;
import  io.vertx.core.Vertx;
import  io.vertx.core.http.HttpServer;
import  io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GatewayApplication
{
    public static void main( String[] args )
    {
        final Logger logger = LoggerFactory.getLogger(GatewayApplication.class);


        RouteConfig config = ConfigLoader.loadConfig("routes.yaml");
        logger.info("Loaded {} routes", config.getRoutes().size());


        Vertx vertx = Vertx.vertx();

        Router router = GatewayRouter.create(vertx, config);

        int port = 8080;
        vertx.createHttpServer().requestHandler(router).listen(port, result -> {
            if (result.succeeded()) {
                logger.info("HTTP server started on port🚀 {}", port);
                config.getRoutes().forEach(route -> {
                     logger.info("{} -> {}", route.getPath(), route.getTarget());
                });
            }else {
                logger.error("HTTP server started failed: {}", result.cause().getMessage());
                System.exit(1);
            }
        });
    }



}
