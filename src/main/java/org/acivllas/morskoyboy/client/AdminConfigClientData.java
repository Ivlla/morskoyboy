package org.acivllas.morskoyboy.client;

import java.util.ArrayList;
import java.util.List;

public final class AdminConfigClientData {
    public static final List<String> oreIds = new ArrayList<>();
    public static final List<Integer> orePrices = new ArrayList<>();
    public static final List<String> roles = new ArrayList<>();
    public static final List<String> roleTeams = new ArrayList<>();
    public static final List<String> roleArmor = new ArrayList<>();
    public static final List<String> roleItems = new ArrayList<>();
    public static String supplyLoot = "";
    public static int eruptionMinutes = 30, supplyMinutes = 15, smokeSeconds = 90, chestMinutes = 10, oilPrice = 1000;
    public static int revision;
    private AdminConfigClientData() {}
}
