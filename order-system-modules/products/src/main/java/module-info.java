module com.shop.products {
    requires static lombok;      // потрібен лише під час компіляції
    exports com.shop.products;   // пакет, відкритий для інших модулів
}
