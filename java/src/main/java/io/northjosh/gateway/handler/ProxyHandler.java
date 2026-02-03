package io.northjosh.gateway.handler;

import io.vertx.core.AsyncResult;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpMethod;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.client.HttpRequest;
import io.vertx.ext.web.client.HttpResponse;
import io.vertx.ext.web.client.WebClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;


public class ProxyHandler {
    public static final Logger logger = LoggerFactory.getLogger(ProxyHandler.class);

    private final WebClient webClient;
    private final String targetHost;
    private final int targetPort;
    private final String targetBase;

    public ProxyHandler(Vertx vertx, String target) {
        this.webClient = WebClient.create(vertx);

        URI uri = URI.create(target);
        this.targetHost = uri.getHost();
        this.targetPort = uri.getPort();
        this.targetBase = target;

        logger.info("Proxy Handler initialized for target: {}: {} ", target, uri.getPort());
    }

    public void handle(RoutingContext ctx) {

        HttpMethod method = ctx.request().method();
        String path = ctx.request().uri();

        logger.info("Proxying: {} {} -> {} {} ", method, path, targetBase, path);

        // Create Request with Vert.x Webclient
        HttpRequest<Buffer> request = webClient.request(method, targetPort, targetHost, path);

        ctx.request().headers().forEach(header -> {
            String name = header.getKey().toLowerCase();

            // Don't forward host and connections headers
            if (!name.equals("host") && !name.equals("connection")) {
                request.putHeader(header.getKey(), header.getValue());
            }
        });

        // Forward Client IP with X-Forwarded-For
        String clientIP = ctx.request().remoteAddress().host();
        request.putHeader("X-Forwarded-For", clientIP);
        request.putHeader("X-Forwarded-Host", ctx.request().host());
        request.putHeader("X-Forwarded-Proto", "http");

        if (hasBody(method)) {
            ctx.request().bodyHandler(body -> {
                request.sendBuffer(body, ar -> handleResponse(ctx, ar));
            });
        } else {
            request.send(ar -> {
                handleResponse(ctx, ar);
            });
        }

    }

    private void handleResponse(RoutingContext ctx, AsyncResult<HttpResponse<Buffer>> ar) {
        if (ar.succeeded()) {
            var response = ar.result();

            ctx.response().setStatusCode(response.statusCode());
            response.headers().forEach(header -> {
                ctx.response().putHeader(header.getKey(), header.getValue());
            });

            Buffer body = response.body();

            if (body != null) {
                ctx.response().end(body);
            } else {
                ctx.response().end();
            }
            logger.info("Proxy response: {} bytes, status {}", body != null ? body.length() : 0, response.statusCode());

        } else {
            logger.info("Proxy response: {} bytes failed", ar.cause().getMessage());
            ctx.response().setStatusCode(502)
                    .putHeader("Content-Type", "application/json")
                    .end("{\"error\": \"Bad Gateway\", \"message\": \"" +
                            ar.cause().getMessage() + "\"}");
        }

    }

    private boolean hasBody(HttpMethod method) {
        return method == HttpMethod.POST ||
                method == HttpMethod.PUT ||
                method == HttpMethod.PATCH;
    }


}
