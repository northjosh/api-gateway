package io.northjosh.gateway.config;

import java.util.ArrayList;
import java.util.List;

public class RouteConfig {
    List<Route> routes;

    public List<Route> getRoutes() {
        return routes;
    }

    public void setRoutes(List<Route> routes) {
        this.routes = routes;
    }

    public static class Route {
        private String path;
        private String target;

        public void setPath(String path) {
            this.path = path;
        }
        public String getPath() {
            return path;
        }
        public void setTarget(String target) {
            this.target = target;
        }
        public String getTarget() {
            return target;
        }

        @Override
        public String toString() {
            return  path + " ->  " + target;
        }


    }

}
