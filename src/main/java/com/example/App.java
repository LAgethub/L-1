package com.example;

import static spark.Spark.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class App {
    private static final String DATA_FILE = "entries.json";
    private static List<Entry> entries = new ArrayList<>();
    private static Gson gson = new Gson();

    public static void main(String[] args) {
        loadEntries();
        staticFiles.location("/public");
        port(8080);

        get("/entries", (req, res) -> {
            res.type("application/json");
            return gson.toJson(entries);
        });

        post("/entries", (req, res) -> {
            res.type("application/json");
            Entry entry = gson.fromJson(req.body(), Entry.class);
            entries.add(entry);
            saveEntries();
            return gson.toJson(entry);
        });

        // Gracefully save entries on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            saveEntries();
        }));
    }

    private static void loadEntries() {
        try {
            if (Files.exists(Paths.get(DATA_FILE))) {
                String json = new String(Files.readAllBytes(Paths.get(DATA_FILE)));
                Type listType = new TypeToken<ArrayList<Entry>>() {}.getType();
                entries = gson.fromJson(json, listType);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void saveEntries() {
        try {
            String json = gson.toJson(entries);
            Files.write(Paths.get(DATA_FILE), json.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
