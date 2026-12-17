package org.camping.model;

import java.math.BigDecimal;
import org.camping.exception.PromoCodeExpiredException;

public class UserTent extends Tent {
    private PromoCode promo;

    @lombok.Builder
    public UserTent(String owner, BigDecimal basePrice, Tariff tariff, BigDecimal balance) {
        super(owner, basePrice, tariff, balance);
    }

    public void applyPromo(PromoCode promo) throws PromoCodeExpiredException {
        if (promo == null) throw new IllegalArgumentException("Введите промокод");
        promo.validateDate();
        this.promo = promo;
    }

    @Override
    public void validatePayment() throws PromoCodeExpiredException {
        if (promo != null) promo.validateDate();
    }

    @Override
    public BigDecimal calculateBillingPrice() {
        BigDecimal price = equipmentPrice(1);
        return promo == null ? price : money(price.multiply(BigDecimal.valueOf(100 - promo.percent(), 2)));
    }
}
