package com.example.data.repository;

public interface Callback<T> {
    void onResult(T result);
    default void onError(Throwable t) {}
}
