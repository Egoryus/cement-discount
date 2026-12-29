package cement.model;

import java.time.LocalDateTime;

public record Order(LocalDateTime orderedAt, String company, int kilograms) {
}
