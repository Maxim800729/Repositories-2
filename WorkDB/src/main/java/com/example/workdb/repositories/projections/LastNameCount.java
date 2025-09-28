package com.example.workdb.repositories.projections;

public interface LastNameCount {
    String getLastName(); // алиас lastName в SELECT
    long getCnt();        // алиас cnt в SELECT
}
