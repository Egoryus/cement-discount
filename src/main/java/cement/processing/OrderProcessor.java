package cement.processing;

import cement.discount.DiscountCalculator;
import cement.model.Order;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderProcessor {

    private final DiscountCalculator discountCalculator;
    private final BigDecimal pricePerKg;

    public OrderProcessor(DiscountCalculator discountCalculator, BigDecimal pricePerKg) {
        this.discountCalculator = discountCalculator;
        this.pricePerKg = pricePerKg;
    }

    public Map<String, BigDecimal> process(List<Order> orders) {
        List<Order> sorted = orders.stream()
                .sorted(Comparator.comparing(Order::orderedAt))
                .toList();

        Map<String, BigDecimal> totals = new LinkedHashMap<>();

        for (int i = 0; i < sorted.size(); i++) {
            Order order = sorted.get(i);
            BigDecimal discount = discountCalculator.discountForOrder(i);
            BigDecimal cost = calculateCost(order, discount);

            totals.merge(order.company(), cost, BigDecimal::add);
        }

        return totals;
    }

    private BigDecimal calculateCost(Order order, BigDecimal discount) {
        BigDecimal kilograms = BigDecimal.valueOf(order.kilograms());
        return kilograms
                .multiply(pricePerKg)
                .multiply(BigDecimal.ONE.subtract(discount));
    }
}