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
}
