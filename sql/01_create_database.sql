/*
  Шаг 1. Создание базы данных и пользователя приложения.
  Выполняется в SQL Server Management Studio под администратором (Windows-аутентификация или sa):
  File -> Open -> File..., выберите этот файл, нажмите Execute (F5).

  Важно: на сервере должна быть включена проверка подлинности "SQL Server и Windows"
  (Свойства сервера -> Security) и разрешён TCP/IP на порту 1433 (SQL Server Configuration Manager).
*/
USE master;
GO

IF DB_ID(N'SportShop') IS NULL
    CREATE DATABASE SportShop COLLATE Cyrillic_General_CI_AS;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'shop_app')
    CREATE LOGIN shop_app WITH PASSWORD = N'ShopApp_2026', CHECK_POLICY = OFF;
GO

USE SportShop;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'shop_app')
    CREATE USER shop_app FOR LOGIN shop_app;
GO

ALTER ROLE db_owner ADD MEMBER shop_app;
GO
