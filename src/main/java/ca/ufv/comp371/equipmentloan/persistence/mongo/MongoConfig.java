package ca.ufv.comp371.equipmentloan.persistence.mongo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

/*
Reads the MongoDB URI and database name from an external properties file,
so credentials never appear in Java code or in Git.
*/
public final class MongoConfig {
    private final ConnectionString connectionString;
    private final String databaseName;

    private MongoConfig(ConnectionString connectionString, String databaseName) {
        this.connectionString = connectionString;
        this.databaseName = databaseName;
    }

    public static MongoConfig load(Path configFile) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(configFile)) {
            properties.load(input);
        }
        String uri = required(properties, "mongodb.uri");
        String database = required(properties, "mongodb.database");
        try {
            return new MongoConfig(new ConnectionString(uri), database);
        } catch (IllegalArgumentException ex) {
            // Do not print the URI: it contains the password.
            throw new IllegalStateException("mongodb.uri in config/mongodb.properties is not valid.");
        }
    }

    public MongoClient connect() {
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .applyToClusterSettings(b -> b.serverSelectionTimeout(10, TimeUnit.SECONDS))
                .build();
        return MongoClients.create(settings);
    }

    public String databaseName() { return databaseName; }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration: " + key);
        }
        return value.trim();
    }
}