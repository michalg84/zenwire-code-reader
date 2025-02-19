package com.galka;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class GsonProvider {
    private static final Gson GSON = new GsonBuilder().create();

    public static Gson getInstance() {
        return GSON;
    }
}
