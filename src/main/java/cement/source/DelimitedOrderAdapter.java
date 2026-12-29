package cement.source;

import cement.model.Order;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class DelimitedOrderAdapter implements OrderSource {

    private final String delimiter;

    public DelimitedOrderAdapter(String delimiter) {
        this.delimiter = delimiter;
    }

    @Override
    public List<Order> readOrders(Path file) throws IOException {
        List<Order> orders = new ArrayList<>();

        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            orders.add(parseLine(line));
        }

        return orders;
    }

    private Order parseLine(String line) {
        String[] parts = line.split(Pattern.quote(delimiter));

        if (parts.length != 3) {
            throw new IllegalArgumentException(
                    "Некорректная строка заказа: '" + line +
                            "'. Ожидается 3 поля, разделённых '" + delimiter + "'."
            );
        }

        LocalDateTime submittedAt = LocalDateTime.parse(parts[0].trim());
        String company = parts[1].trim();
        int kilograms = Integer.parseInt(parts[2].trim());

        return new Order(submittedAt, company, kilograms);
    }
}