package com.signoraann.javalearning.lesson23;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Reader;
import java.lang.reflect.Type;
import java.util.List;

public class UserConverter<T> {
    private final Gson gson = new Gson();
    private final Type listType;

    public UserConverter(Class<T> clazz) {
        this.listType = TypeToken.getParameterized(List.class, clazz).getType();
    }

    public List<T> fromJson(Reader reader) {
        return gson.fromJson(reader, listType);
    }

    public String toJson(List<T> users) {
        return gson.toJson(users);
    }
}
