package ua.edu.chdtu.oop.restaurant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantSystemTest {

    private Order order;
    private Pizza pizza;
    private DrinkItem drink;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer("Діана", "+380956876358");
        order = new Order(customer);

        pizza = new Pizza("Маргарита", 100.0, true, 30);
        drink = new DrinkItem("Лате", 50.0, false);
    }

    // 1. Основний сценарій обробки замовлення (Happy Path)
    @Test
    void processOrder_shouldGenerateReceiptAndChangeItemStatuses_whenOrderIsValid() {
        order.addItem(pizza);
        order.addItem(drink);

        assertEquals(MenuItem.STATUS_PENDING, pizza.getStatus());
        assertEquals(MenuItem.STATUS_PENDING, drink.getStatus());
        assertFalse(pizza.isReady());

        order.processOrder();

        assertEquals("COOKING_IN_KITCHEN", pizza.getStatus());
        assertEquals("PREPARING_AT_BAR", drink.getStatus());

        Receipt receipt = order.getReceipt();
        assertNotNull(receipt, "Чек має бути згенерований");
        assertNotNull(receipt.getGeneratedAt());

        String receiptContent = receipt.print();
        assertAll(
                () -> assertTrue(receiptContent.contains("Діана")),
                () -> assertTrue(receiptContent.contains("Маргарита")),
                () -> assertTrue(receiptContent.contains("Лате"))
        );
    }

    // 2. Розрахунок податків та формування описів (Поліморфізм)
    @Test
    void calculatePriceWithTax_shouldApplyDifferentRatesForFoodAndDrinks() {
        FoodItem salad = new FoodItem("Грецький", 80.0, true);
        DrinkItem freeWater = new DrinkItem("Вода", 0.0, true);

        assertAll(
                () -> assertEquals(110.0, pizza.calculatePriceWithTax(), 0.001),      // +10%
                () -> assertEquals(88.0, salad.calculatePriceWithTax(), 0.001),       // +10%
                () -> assertEquals(52.5, drink.calculatePriceWithTax(), 0.001),       // +5%
                () -> assertEquals(0.0, freeWater.calculatePriceWithTax(), 0.001)     // граничний випадок 0 грн
        );
    }

    @Test
    void getDetails_shouldFormatCorrectlyForEachMenuItemType() {
        FoodItem steak = new FoodItem("Стейк", 250.0, false);
        FoodItem salad = new FoodItem("Цезар", 120.0, true);
        Pizza meatPizza = new Pizza("Пепероні", 180.0, false, 35);
        DrinkItem lemonade = new DrinkItem("Лимонад", 60.0, true);

        assertAll(
                () -> assertEquals("Страва: Стейк", steak.getDetails()),
                () -> assertEquals("Страва: Цезар (Вег)", salad.getDetails()),
                () -> assertEquals("Піца: Маргарита (30 см) [Вег]", pizza.getDetails()),
                () -> assertEquals("Піца: Пепероні (35 см) [М'ясна]", meatPizza.getDetails()),
                () -> assertEquals("Напій: Лате (Гарячий)", drink.getDetails()),
                () -> assertEquals("Напій: Лимонад (Холодний)", lemonade.getDetails())
        );
    }

    @Test
    void setReady_shouldChangeStatusToReadyAndUpdateIsReadyFlag() {
        assertFalse(pizza.isReady());

        pizza.setReady();

        assertTrue(pizza.isReady());
        assertEquals(MenuItem.STATUS_READY, pizza.getStatus());
    }

    // 3. Незмінність списку позицій в Order (Інкапсуляція)
    @Test
    void getItems_shouldReturnUnmodifiableList() {
        order.addItem(pizza);
        List<MenuItem> items = order.getItems();

        assertEquals(1, items.size());
        assertAll(
                () -> assertThrows(UnsupportedOperationException.class, () -> items.add(drink)),
                () -> assertThrows(UnsupportedOperationException.class, () -> items.remove(0)),
                () -> assertThrows(UnsupportedOperationException.class, items::clear)
        );
    }

    // 4. Контроль стану та захист у класі Order
    @Test
    void constructor_shouldThrowException_whenCustomerIsNull() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new Order(null));
        assertEquals("Клієнт не може бути null", exception.getMessage());
    }

    @Test
    void getReceipt_shouldThrowException_whenOrderIsNotProcessed() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> order.getReceipt());
        assertEquals("Замовлення ще не оброблено, чек відсутній!", exception.getMessage());
    }

    @Test
    void processOrder_shouldThrowException_whenOrderIsEmpty() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> order.processOrder());
        assertEquals("Неможливо обробити порожнє замовлення", exception.getMessage());
    }

    @Test
    void processOrder_shouldThrowException_whenProcessedTwice() {
        order.addItem(pizza);
        order.processOrder();

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> order.processOrder());
        assertEquals("Замовлення вже оброблено", exception.getMessage());
    }

    @Test
    void addItem_shouldThrowException_whenItemIsNull() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> order.addItem(null));
        assertEquals("Неможливо додати порожню страву (null)", exception.getMessage());
    }

    // 5. Валідація моделей (Customer, MenuItem, Pizza, Receipt)
    @Test
    void customer_shouldTrimFieldsAndValidateEmptyInputs() {
        Customer trimmed = new Customer("  Олена  ", "  +380991112233  ");
        Customer same = new Customer("Олена", "+380991112233");

        assertAll(
                () -> assertEquals("Олена", trimmed.getName()),
                () -> assertEquals("+380991112233", trimmed.getPhone()),
                () -> assertEquals(trimmed, same),
                () -> assertEquals(trimmed.hashCode(), same.hashCode()),
                () -> assertThrows(IllegalArgumentException.class, () -> new Customer(null, "+380991112233")),
                () -> assertThrows(IllegalArgumentException.class, () -> new Customer("   ", "+380991112233")),
                () -> assertThrows(IllegalArgumentException.class, () -> new Customer("Олена", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Customer("Олена", ""))
        );
    }

    @Test
    void menuItem_shouldValidateTitleAndBasePrice() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new FoodItem(null, 50.0, false)),
                () -> assertThrows(IllegalArgumentException.class, () -> new FoodItem("   ", 50.0, false)),
                () -> assertThrows(IllegalArgumentException.class, () -> new DrinkItem("Сік", -10.0, true))
        );
    }

    @Test
    void pizza_shouldThrowException_whenSizeIsZeroOrNegative() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Pizza("Маргарита", 100.0, true, 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pizza("Маргарита", 100.0, true, -25))
        );
    }

    @Test
    void receipt_shouldValidateIdAndDetails() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Receipt(0, "Деталі")),
                () -> assertThrows(IllegalArgumentException.class, () -> new Receipt(-1, "Деталі")),
                () -> assertThrows(NullPointerException.class, () -> new Receipt(1, null))
        );
    }
}
