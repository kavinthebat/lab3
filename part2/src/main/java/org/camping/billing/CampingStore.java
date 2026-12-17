package org.camping.billing;

import java.math.BigDecimal;
import java.util.*;
import org.camping.model.*;
import org.camping.exception.*;
import org.camping.service.NotificationService;

public class CampingStore {
    private final Map<String, Tent> database = new HashMap<>();
    private final NotificationService notifications;

    public CampingStore(NotificationService notifications) {
        this.notifications = Objects.requireNonNull(notifications);
    }

    private static String key(String email) {
        if (email == null || !email.matches("[^@\\s]+@[^@\\s.]+(?:\\.[^@\\s.]+)+")) {
            throw new InvalidEmailException("Некорректный email: " + email);
        }
        return email.toLowerCase(Locale.ROOT);
    }

    public void registerSubscription(String email, Tent tent) throws DuplicateSubscriptionException {
        String id = key(email);
        if (database.containsKey(id)) throw new DuplicateSubscriptionException("Email уже зарегистрирован: " + email);
        database.put(id, Objects.requireNonNull(tent));
    }

    public BigDecimal processPaymentByEmail(String email)
            throws SubscriptionNotFoundException, InsufficientFundsException, PromoCodeExpiredException {
        Tent tent = database.get(key(email));
        if (tent == null) throw new SubscriptionNotFoundException("Клиент не зарегистрирован: " + email);
        BigDecimal amount = tent.pay();
        notifications.send(email, "Оплачено " + amount + " руб.");
        return amount;
    }

    public List<Tent> findVipClients(BigDecimal minimum) {
        return database.values().stream().filter(t -> t.calculateBillingPrice().compareTo(minimum) > 0).toList();
    }

    public BigDecimal calculateTotalRevenue() {
        return database.values().stream().map(Tent::calculateBillingPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long countByTariff(Tariff tariff) {
        return database.values().stream().filter(t -> t.getTariff() == tariff).count();
    }

    public int size() { return database.size(); }
}
