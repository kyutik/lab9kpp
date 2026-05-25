package lab9;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

interface Sensor {
    double getTemperature();
}

final class RealSensor implements Sensor {
    private final String name;
    private double currentTemperature;

    public RealSensor(String name, double initialTemperature) {
        this.name = name;
        this.currentTemperature = initialTemperature;
    }

    @Override
    public double getTemperature() {
        currentTemperature += 0.6;
        System.out.println("RealSensor [" + name + "]: зчитування з реального сенсора");
        return currentTemperature;
    }
}

final class SensorProxy implements Sensor {
    private final Sensor realSensor;
    private final Duration minRequestInterval;

    private Double cachedTemperature;
    private Instant lastRealRequestTime;

    public SensorProxy(Sensor realSensor, Duration minRequestInterval) {
        this.realSensor = Objects.requireNonNull(realSensor);
        this.minRequestInterval = Objects.requireNonNull(minRequestInterval);

        if (minRequestInterval.isNegative()) {
            throw new IllegalArgumentException("Інтервал не може бути від’ємним");
        }
    }

    @Override
    public double getTemperature() {
        Instant now = Instant.now();

        if (shouldUseCache(now)) {
            System.out.println("SensorProxy: запит занадто частий, повертається кеш");
            return cachedTemperature;
        }

        cachedTemperature = realSensor.getTemperature();
        lastRealRequestTime = now;

        System.out.println("SensorProxy: кеш оновлено");
        return cachedTemperature;
    }

    private boolean shouldUseCache(Instant now) {
        return cachedTemperature != null
                && Duration.between(lastRealRequestTime, now).compareTo(minRequestInterval) < 0;
    }
}

final class TemperatureMonitor {
    private final Sensor sensor;

    public TemperatureMonitor(Sensor sensor) {
        this.sensor = Objects.requireNonNull(sensor);
    }

    public void showTemperature() {
        System.out.printf("Температура: %.1f °C%n%n", sensor.getTemperature());
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Sensor realSensor = new RealSensor("T-20", 24.0);
        Sensor sensor = new SensorProxy(realSensor, Duration.ofSeconds(2));

        TemperatureMonitor monitor = new TemperatureMonitor(sensor);

        monitor.showTemperature();
        monitor.showTemperature();
        monitor.showTemperature();

        Thread.sleep(2500);

        monitor.showTemperature();
    }
}