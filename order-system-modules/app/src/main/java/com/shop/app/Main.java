package com.shop.app;

import com.github.javafaker.Faker;
import com.shop.processing.OrderProcessor;
import com.shop.products.Clothing;
import com.shop.products.Electronics;
import com.shop.products.Product;
import com.shop.storage.OrderRepository;
import com.shop.threads.ThreadManager;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class Main {
    public static void main(String[] args) {
        Faker faker = new Faker(new Locale.Builder().setLanguage("uk").build());
        Scanner scanner = new Scanner(System.in);
        ThreadManager threadManager = null;

        try {
            // 1. Користувач налаштовує кількість потоків
            int threads = readInt(scanner, "Введіть кількість потоків: ");
            threadManager = new ThreadManager(threads);

            OrderRepository<Product> repo = new OrderRepository<>();

            // 2. Товари, згенеровані через JavaFaker (патерн Builder від Lombok)
            repo.add(Clothing.builder()
                    .name("Футболка")
                    .size(faker.superhero().prefix() + " L")
                    .price(faker.number().randomDouble(2, 20, 100))
                    .build());
            repo.add(Electronics.builder()
                    .name("Смартфон")
                    .model(faker.app().name())
                    .price(faker.number().randomDouble(2, 500, 2000))
                    .build());

            // 3. Користувач створює власні замовлення
            int count = readInt(scanner, "Скільки товарів додати вручну? ");
            for (int i = 1; i <= count; i++) {
                System.out.print("Назва товару " + i + ": ");
                String name = scanner.nextLine().trim();
                double price = readDouble(scanner, "Ціна товару " + i + ": ");
                // Від'ємна або нульова ціна НЕ відкидається тут — її перевірить OrderProcessor
                repo.add(Electronics.builder().name(name).model("Custom").price(price).build());
            }

            // 4. Багатопотокова обробка: фільтр (лямбда) + знижка (method reference)
            OrderProcessor<Product> processor = new OrderProcessor<>(threadManager);
            List<? extends Future<?>> futures = processor.processAll(
                    repo.getAll(),
                    p -> p.getName() != null && !p.getName().isBlank(), // відкидаємо товари без назви
                    OrderProcessor::applyDiscount
            );

            for (Future<?> future : futures) {
                future.get(); // чекаємо завершення кожної задачі
            }
            System.out.println("Done.");

        } catch (IllegalArgumentException e) {
            System.out.println("Помилка налаштування: " + e.getMessage());
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Помилка під час виконання потоку: " + e.getMessage());
        } finally {
            // Виконується завжди: закриваємо пул потоків і сканер
            if (threadManager != null) {
                threadManager.shutdown();
            }
            scanner.close();
            System.out.println("Роботу програми завершено.");
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Введіть ціле число!");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Введіть число!");
            }
        }
    }
}
