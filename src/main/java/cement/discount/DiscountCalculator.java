package cement.discount;

import java.math.BigDecimal;

public interface DiscountCalculator {
    BigDecimal discountForOrder(int orderIndex);
}