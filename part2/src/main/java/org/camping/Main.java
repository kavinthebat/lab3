package org.camping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;
import net.datafaker.Faker;
import org.camping.billing.CampingStore;
import org.camping.exception.*;
import org.camping.model.*;
import org.camping.service.impl.EmailNotification;

public class Main {
    public static void main(String[] args) throws DuplicateSubscriptionException, PromoCodeExpiredException {
        Random random = new Random(7);
        Faker faker = new Faker(Locale.ENGLISH, random);
        CampingStore store = new CampingStore(new EmailNotification());
        Set<String> emails = new HashSet<>();
        while (store.size() < 50) {
            String email = faker.internet().emailAddress().toLowerCase(Locale.ROOT);
            if (!emails.add(email)) continue;
            String owner = faker.name().fullName();
            BigDecimal base = BigDecimal.valueOf(500 + random.nextInt(1501));
            BigDecimal balance = BigDecimal.valueOf(50000);
            Tariff tariff = Tariff.values()[random.nextInt(Tariff.values().length)];
            Tent order;
            if (random.nextBoolean()) {
                UserTent user = UserTent.builder().owner(owner).basePrice(base).balance(balance).tariff(tariff).build();
                if (random.nextBoolean()) user.applyPromo(new PromoCode("CAMP10", 10, LocalDate.now().plusMonths(1)));
                order = user;
            } else {
                order = new CorporateTent(owner, base, tariff, balance, 2 + random.nextInt(4));
            }
            int bags = random.nextInt(4);
            for (int i = 0; i < bags; i++) {
                order.addBag(new SleepingBag("Походный", BigDecimal.valueOf(200 + random.nextInt(401)), random.nextBoolean()));
            }
            store.registerSubscription(email, order);
        }
        List<Tent> vip = store.findVipClients(BigDecimal.valueOf(5000));
        System.out.println("Зарегистрировано клиентов: " + store.size());
        System.out.println("Сумма всех заказов: " + store.calculateTotalRevenue() + " руб.");
        System.out.println("Заказов по тарифу FAMILY: " + store.countByTariff(Tariff.FAMILY));
        System.out.println("Клиенты с заказом дороже 5000 руб.: " + vip.size());
        vip.forEach(t -> System.out.println(t.getOwner() + " — " + t.calculateBillingPrice()));
    }
}
