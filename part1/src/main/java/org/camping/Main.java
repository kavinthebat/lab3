package org.camping;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.camping.billing.CampingStore;
import org.camping.exception.*;
import org.camping.model.*;
import org.camping.service.impl.EmailNotification;

public class Main {
    public static void main(String[] args) throws DuplicateSubscriptionException, PromoCodeExpiredException, InsufficientFundsException {
        CampingStore store = new CampingStore(new EmailNotification());
        BigDecimal base = new BigDecimal("1000");
        BigDecimal balance = new BigDecimal("20000");
        UserTent user = new UserTent("Анна", base, Tariff.DOUBLE, balance);
        CorporateTent club = new CorporateTent("Турклуб", base, Tariff.FAMILY, balance, 5);
        for (Tent order : new Tent[]{user, club}) {
            order.addBag(new SleepingBag("Летний", new BigDecimal("400"), false));
            order.addBag(new SleepingBag("Зимний", new BigDecimal("400"), true));
        }
        user.applyPromo(new PromoCode("CAMP10", 10, LocalDate.now().plusDays(30)));
        store.registerSubscription("anna@example.com", user);
        store.registerSubscription("club@example.com", club);
        for (String email : new String[]{"anna@example.com", "missing@example.com", "club@example.com"}) {
            try {
                store.processPaymentByEmail(email);
            } catch (SubscriptionNotFoundException error) {
                System.out.println(error.getMessage());
            }
        }
        try {
            new UserTent("Борис", base.negate(), Tariff.DOUBLE, balance);
        } catch (InvalidSubscriptionException error) {
            System.out.println(error.getMessage());
        } finally {
            System.out.println("Демонстрация завершена.");
        }
    }
}
