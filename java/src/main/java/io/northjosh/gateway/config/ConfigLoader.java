package io.northjosh.gateway.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.InputStream;


public class ConfigLoader {

    public static RouteConfig loadConfig(String fileName) {
        try{
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());

            InputStream stream = ConfigLoader.class.getClassLoader().getResourceAsStream(fileName);

            if (stream == null) {
                throw new RuntimeException("Unable to load config file: " + fileName);
            }

            return mapper.readValue(stream, RouteConfig.class);

        } catch(Exception e){
            throw new RuntimeException("Unable to load config file: " + e.getMessage(), e);
        }

    }

}
