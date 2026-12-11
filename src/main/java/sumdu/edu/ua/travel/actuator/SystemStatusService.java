package sumdu.edu.ua.travel.actuator;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.metrics.MetricsEndpoint;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Збирає основні показники стану застосунку з ендпоінтів Spring Boot Actuator
 * для сторінки адміністратора «Стан системи».
 */
@Service
public class SystemStatusService {

    private final ObjectProvider<HealthEndpoint> healthEndpoint;
    private final ObjectProvider<MetricsEndpoint> metricsEndpoint;

    public SystemStatusService(ObjectProvider<HealthEndpoint> healthEndpoint,
                               ObjectProvider<MetricsEndpoint> metricsEndpoint) {
        this.healthEndpoint = healthEndpoint;
        this.metricsEndpoint = metricsEndpoint;
    }

    public SystemSnapshot snapshot() {
        HealthEndpoint health = healthEndpoint.getIfAvailable();
        String status = "UNKNOWN";
        if (health != null) {
            HealthComponent component = health.health();
            status = component.getStatus().getCode();
        }

        List<MetricRow> rows = new ArrayList<>();
        MetricsEndpoint metrics = metricsEndpoint.getIfAvailable();
        if (metrics != null) {
            rows.add(row(metrics, "process.uptime", "Час роботи застосунку", Unit.DURATION));
            rows.add(row(metrics, "jvm.memory.used", "Використана пам'ять JVM", Unit.BYTES));
            rows.add(row(metrics, "jvm.memory.max", "Максимум пам'яті JVM", Unit.BYTES));
            rows.add(row(metrics, "jvm.threads.live", "Активні потоки JVM", Unit.COUNT));
            rows.add(row(metrics, "system.cpu.usage", "Завантаження CPU системою", Unit.PERCENT));
            rows.add(row(metrics, "hikaricp.connections", "З'єднання в пулі БД", Unit.COUNT));
            rows.add(row(metrics, "hikaricp.connections.active", "Активні з'єднання з БД", Unit.COUNT));
            rows.add(row(metrics, "http.server.requests", "Оброблено HTTP-запитів", Unit.COUNT));
            rows.add(row(metrics, "travel.plans.created", "Створено планів (з моменту запуску)", Unit.COUNT));
            rows.add(row(metrics, "travel.plans.copied", "Скопійовано планів (з моменту запуску)", Unit.COUNT));
            rows.add(row(metrics, "travel.locations.added", "Додано локацій (з моменту запуску)", Unit.COUNT));
        }
        return new SystemSnapshot(status, rows);
    }

    private enum Unit { COUNT, BYTES, DURATION, PERCENT }

    private static MetricRow row(MetricsEndpoint metrics, String name, String title, Unit unit) {
        MetricsEndpoint.MetricDescriptor descriptor = metrics.metric(name, null);
        if (descriptor == null || descriptor.getMeasurements().isEmpty()) {
            return new MetricRow(name, title, "немає даних");
        }
        double value = descriptor.getMeasurements().get(0).getValue();   // VALUE або COUNT
        return new MetricRow(name, title, format(value, unit));
    }

    private static String format(double value, Unit unit) {
        return switch (unit) {
            case BYTES -> String.format(Locale.ROOT, "%.1f МБ", value / (1024 * 1024));
            case DURATION -> {
                long seconds = (long) value;
                yield String.format(Locale.ROOT, "%d год %d хв %d с", seconds / 3600, (seconds % 3600) / 60, seconds % 60);
            }
            case PERCENT -> String.format(Locale.ROOT, "%.1f %%", value * 100);
            case COUNT -> String.format(Locale.ROOT, "%.0f", value);
        };
    }

    /** Рядок таблиці метрик. */
    public static class MetricRow {
        private final String name;
        private final String title;
        private final String value;

        public MetricRow(String name, String title, String value) {
            this.name = name;
            this.title = title;
            this.value = value;
        }

        public String getName() { return name; }
        public String getTitle() { return title; }
        public String getValue() { return value; }
    }

    /** Знімок стану: статус health і набір метрик. */
    public static class SystemSnapshot {
        private final String status;
        private final List<MetricRow> metrics;

        public SystemSnapshot(String status, List<MetricRow> metrics) {
            this.status = status;
            this.metrics = metrics;
        }

        public String getStatus() { return status; }
        public List<MetricRow> getMetrics() { return metrics; }
    }
}
