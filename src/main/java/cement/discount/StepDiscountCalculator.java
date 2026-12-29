package cement.discount;

import java.math.BigDecimal;

public class StepDiscountCalculator implements DiscountCalculator {

    private final BigDecimal startDiscount;
    private final BigDecimal step;

    public StepDiscountCalculator(BigDecimal startDiscount, BigDecimal step) {
        this.startDiscount = startDiscount;
        this.step = step;
    }

    @Override
    public BigDecimal discountForOrder(int orderIndex) {
        BigDecimal discount = startDiscount.subtract(step.multiply(BigDecimal.valueOf(orderIndex)));
        return discount.max(BigDecimal.ZERO);
    }
}