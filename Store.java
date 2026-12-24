package pl.donutpay;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Store {
    public record Payment(String time, String player, double amount) {}

    public static final List<Payment> history = new ArrayList<>();
    public static double session = 0;
    public static int sessionCount = 0;
    public static boolean sounds = true, toasts = true;
    public static double bigFrom = 1e6;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("donutpay.csv");

    public static void add(String player, double amount) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM HH:mm"));
        history.add(0, new Payment(time, player, amount));
        session += amount;
        sessionCount++;
        try {
            Files.writeString(FILE, time + ";" + player + ";" + amount + "\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("DonutPay: nie zapisano wpłaty: " + e);
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE)) {
                String[] p = line.split(";");
                if (p.length == 3) history.add(0, new Payment(p[0], p[1], Double.parseDouble(p[2])));
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("DonutPay: błąd odczytu: " + e);
        }
    }

    public static Map<String, Double> top() {
        Map<String, Double> sums = new HashMap<>();
        for (Payment p : history) sums.merge(p.player(), p.amount(), Double::sum);
        Map<String, Double> sorted = new LinkedHashMap<>();
        sums.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    public static String format(double v) {
        String[] units = {"", "K", "M", "B", "T"};
        int i = 0;
        while (v >= 1000 && i < 4) { v /= 1000; i++; }
        return new java.math.BigDecimal(String.format(Locale.US, "%.2f", v))
                .stripTrailingZeros().toPlainString() + units[i];
    }
}
