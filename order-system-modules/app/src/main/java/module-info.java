module com.shop.app {
    requires com.shop.products;
    requires com.shop.storage;
    requires com.shop.threads;
    requires com.shop.processing;
    requires javafaker;          // зовнішня бібліотека
    requires java.sql;           // потрібен для роботи JavaFaker
}
