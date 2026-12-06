/* Полная очистка таблиц (для повторного создания). После неё выполните 02_tables.sql и 03_seed.sql. */
USE SportShop;
GO
DROP TABLE IF EXISTS dbo.OrderItems;
DROP TABLE IF EXISTS dbo.Orders;
DROP TABLE IF EXISTS dbo.ProductSizes;
DROP TABLE IF EXISTS dbo.Products;
DROP TABLE IF EXISTS dbo.Categories;
DROP TABLE IF EXISTS dbo.Users;
GO
