package cement;

import cement.discount.DiscountCalculator;
import cement.discount.StepDiscountCalculator;
import cement.model.Order;
import cement.output.ResultWriter;
import cement.processing.OrderProcessor;
import cement.source.HashOrderAdapter;
import cement.source.OrderSource;
import cement.source.TxtOrderAdapter;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {

    private static final BigDecimal PRICE_PER_KG = new BigDecimal("10");
    private static final BigDecimal START_DISCOUNT = new BigDecimal("0.50");
    private static final BigDecimal DISCOUNT_STEP = new BigDecimal("0.05");

    public static void main(String[] args) {
        Path pipeFile = Path.of("discount_day.txt");
        Path hashFile = Path.of("discount_day_without_ext");
        Path outputFile = Path.of("result.txt");

        try {
            OrderSource pipeSource = new TxtOrderAdapter();
            OrderSource hashSource = new HashOrderAdapter();

            Set<Order> uniqueOrders = new LinkedHashSet<>();
            uniqueOrders.addAll(pipeSource.readOrders(pipeFile));
            uniqueOrders.addAll(hashSource.readOrders(hashFile));

            List<Order> orders = new ArrayList<>(uniqueOrders);

            DiscountCalculator calculator = new StepDiscountCalculator(START_DISCOUNT, DISCOUNT_STEP);

            OrderProcessor processor = new OrderProcessor(calculator, PRICE_PER_KG);
            Map<String, BigDecimal> totals = processor.process(orders);

            ResultWriter writer = new ResultWriter();
            writer.write(totals, outputFile);

            System.out.println("Обработаны уникальные заказы: " + orders.size());
            System.out.println("Результат записан в " + outputFile.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка в данных: " + e.getMessage());
            e.printStackTrace();
        }
    }
}