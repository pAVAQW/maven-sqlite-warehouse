package com.warehouse.view;

import com.warehouse.model.Order;
import com.warehouse.model.OrderStatus;
import com.warehouse.model.Part;
import com.warehouse.service.OrderService;
import com.warehouse.service.PartService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ConsoleView {
    private final PartService partService = new PartService();
    private final OrderService orderService = new OrderService();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new ConsoleView().start();
    }

    private void start() {
        while (true) {
            System.out.println("\n=== СИСТЕМА УЧЕТА СКЛАДА И ЗАКАЗОВ ===");
            System.out.println("1. Управление запчастями");
            System.out.println("2. Управление заказами");
            System.out.println("3. Выход");
            System.out.print("Выберите опцию: ");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": manageParts(); break;
                case "2": manageOrders(); break;
                case "3": System.out.println("Пока..."); return;
                default: System.out.println("Неверный выбор.");
            }
        }
    }

    private void manageParts() {
        while (true) {
            System.out.println("\n--- ЗАПЧАСТИ ---");
            System.out.println("1. Все запчасти\n2. Добавить\n3. Поиск по названию\n4. Обновить\n5. Удалить\n6. Назад");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": partService.getAllParts().forEach(System.out::println); break;
                case "2": addPart(); break;
                case "3": searchParts(); break;
                case "4": updatePart(); break;
                case "5": deletePart(); break;
                case "6": return;
                default: System.out.println("Неверный выбор.");
            }
        }
    }

    private void addPart() {
        try {
            System.out.print("Название: "); String name = scanner.nextLine();
            System.out.print("Артикул: "); String article = scanner.nextLine();
            System.out.print("Количество: "); int qty = Integer.parseInt(scanner.nextLine());
            System.out.print("Цена: "); BigDecimal price = new BigDecimal(scanner.nextLine());
            Part created = partService.addPart(new Part(name, article, qty, price));
            System.out.println("Добавлена запчасть ID: " + created.getId());
        } catch (Exception e) { System.out.println("Ошибка: " + e.getMessage()); }
    }

    private void searchParts() {
        System.out.print("Введите название: ");
        partService.searchPartsByName(scanner.nextLine()).forEach(System.out::println);
    }

    private void updatePart() {
        try {
            System.out.print("ID запчасти: "); Long id = Long.parseLong(scanner.nextLine());
            Part part = partService.getPartById(id).orElseThrow(() -> new RuntimeException("Не найдена"));
            System.out.println("Текущая: " + part);
            System.out.print("Новое название (enter - пропуск): "); String name = scanner.nextLine(); if (!name.isEmpty()) part.setName(name);
            System.out.print("Новый артикул: "); String art = scanner.nextLine(); if (!art.isEmpty()) part.setArticleNumber(art);
            System.out.print("Новое количество: "); String q = scanner.nextLine(); if (!q.isEmpty()) part.setQuantity(Integer.parseInt(q));
            System.out.print("Новая цена: "); String p = scanner.nextLine(); if (!p.isEmpty()) part.setPrice(new BigDecimal(p));
            partService.updatePart(part);
            System.out.println("Обновлено!");
        } catch (Exception e) { System.out.println("Ошибка: " + e.getMessage()); }
    }

    private void deletePart() {
        try {
            System.out.print("ID запчасти: ");
            if (partService.deletePart(Long.parseLong(scanner.nextLine()))) System.out.println("Удалено!");
            else System.out.println("Не найдено");
        } catch (Exception e) { System.out.println("Ошибка"); }
    }

    private void manageOrders() {
        while (true) {
            System.out.println("\n--- ЗАКАЗЫ ---");
            System.out.println("1. Все заказы\n2. Оформить заказ\n3. По статусу\n4. Обновить статус\n5. Удалить заказ\n6. Назад");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": orderService.getAllOrders().forEach(System.out::println); break;
                case "2": createOrder(); break;
                case "3": showOrdersByStatus(); break;
                case "4": updateOrderStatus(); break;
                case "5": deleteOrder(); break;
                case "6": return;
                default: System.out.println("Неверный выбор.");
            }
        }
    }

    private void createOrder() {
        try {
            System.out.print("ID запчасти: "); Long partId = Long.parseLong(scanner.nextLine());
            System.out.print("Клиент: "); String client = scanner.nextLine();
            System.out.print("Количество: "); int qty = Integer.parseInt(scanner.nextLine());
            Order order = orderService.createOrderWithTransaction(partId, client, qty);
            System.out.println("Заказ #" + order.getId() + " создан!");
        } catch (SQLException e) { System.out.println("Ошибка БД: " + e.getMessage());
        } catch (Exception e) { System.out.println("Ошибка: " + e.getMessage()); }
    }

    private void showOrdersByStatus() {
        System.out.println("Статусы: 1-PENDING 2-IN_PROGRESS 3-COMPLETED 4-CANCELLED");
        System.out.print("Выберите номер: ");
        String choice = scanner.nextLine();
        OrderStatus status = switch (choice) {
            case "1" -> OrderStatus.PENDING;
            case "2" -> OrderStatus.IN_PROGRESS;
            case "3" -> OrderStatus.COMPLETED;
            case "4" -> OrderStatus.CANCELLED;
            default -> null;
        };
        if (status != null) orderService.getOrdersByStatus(status).forEach(System.out::println);
        else System.out.println("Неверный выбор");
    }

    private void updateOrderStatus() {
        try {
            System.out.print("ID заказа: "); Long id = Long.parseLong(scanner.nextLine());
            System.out.println("Статусы: 1-PENDING 2-IN_PROGRESS 3-COMPLETED 4-CANCELLED");
            System.out.print("Новый статус: ");
            OrderStatus status = switch (scanner.nextLine()) {
                case "1" -> OrderStatus.PENDING;
                case "2" -> OrderStatus.IN_PROGRESS;
                case "3" -> OrderStatus.COMPLETED;
                case "4" -> OrderStatus.CANCELLED;
                default -> null;
            };
            if (status != null && orderService.updateOrderStatus(id, status)) System.out.println("Статус обновлён");
            else System.out.println("Ошибка");
        } catch (Exception e) { System.out.println("Ошибка"); }
    }

    private void deleteOrder() {
        try {
            System.out.print("ID заказа: ");
            if (orderService.deleteOrder(Long.parseLong(scanner.nextLine()))) System.out.println("Заказ удалён");
            else System.out.println("Не найден");
        } catch (Exception e) { System.out.println("Ошибка"); }
    }

}