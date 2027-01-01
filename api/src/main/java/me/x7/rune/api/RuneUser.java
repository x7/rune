package me.x7.rune.api;

import java.util.UUID;

public interface RuneUser {

    UUID getId();

    String getName();

    String getVersion();

    int getProtocol();

    String getBrand();

    int getPing();

    boolean isBedrock();

    boolean isExempt();

    double getLevel(String check);
}
