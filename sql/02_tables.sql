/*
  Шаг 2. Таблицы. Выполняется в SSMS после шага 1 (база SportShop).
*/
USE SportShop;
GO

-- Пользователи (покупатели и администраторы)
CREATE TABLE dbo.Users (
    Id           INT IDENTITY(1,1) CONSTRAINT PK_Users PRIMARY KEY,
    FullName     NVARCHAR(150) NOT NULL,
    City         NVARCHAR(100) NOT NULL,
    Country      NVARCHAR(100) NOT NULL,
    Phone        NVARCHAR(30)  NOT NULL,
    Email        NVARCHAR(150) NOT NULL,
    PasswordHash NVARCHAR(200) NOT NULL,
    Role         NVARCHAR(10)  NOT NULL CONSTRAINT DF_Users_Role DEFAULT N'USER',
    IsBlocked    BIT           NOT NULL CONSTRAINT DF_Users_Blocked DEFAULT 0,
    CreatedAt    DATETIME2(0)  NOT NULL CONSTRAINT DF_Users_Created DEFAULT SYSDATETIME(),
    CONSTRAINT UQ_Users_Email UNIQUE (Email),
    CONSTRAINT CK_Users_Role  CHECK (Role IN (N'USER', N'ADMIN'))
);
GO

-- Категории товаров
CREATE TABLE dbo.Categories (
    Id          INT IDENTITY(1,1) CONSTRAINT PK_Categories PRIMARY KEY,
    Name        NVARCHAR(100) NOT NULL,
    Description NVARCHAR(300) NULL,
    CONSTRAINT UQ_Categories_Name UNIQUE (Name)
);
GO

-- Товары. Цвет и бренд хранятся в карточке; каждый цвет модели - отдельная карточка.
CREATE TABLE dbo.Products (
    Id          INT IDENTITY(1,1) CONSTRAINT PK_Products PRIMARY KEY,
    Name        NVARCHAR(150)  NOT NULL,
    Brand       NVARCHAR(80)   NOT NULL,
    Description NVARCHAR(2000) NULL,
    Price       DECIMAL(10,2)  NOT NULL,
    CategoryId  INT            NOT NULL,
    Color       NVARCHAR(40)   NOT NULL,
    ImageUrl    NVARCHAR(300)  NULL,
    IsActive    BIT            NOT NULL CONSTRAINT DF_Products_Active DEFAULT 1,
    CreatedAt   DATETIME2(0)   NOT NULL CONSTRAINT DF_Products_Created DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Products_Category FOREIGN KEY (CategoryId) REFERENCES dbo.Categories (Id),
    CONSTRAINT CK_Products_Price CHECK (Price > 0)
);
CREATE INDEX IX_Products_Category ON dbo.Products (CategoryId);
CREATE INDEX IX_Products_Brand ON dbo.Products (Brand);
GO

-- Размеры товара и остатки на складе
CREATE TABLE dbo.ProductSizes (
    ProductId INT          NOT NULL,
    Size      NVARCHAR(10) NOT NULL,
    Stock     INT          NOT NULL,
    CONSTRAINT PK_ProductSizes PRIMARY KEY (ProductId, Size),
    CONSTRAINT FK_ProductSizes_Product FOREIGN KEY (ProductId) REFERENCES dbo.Products (Id) ON DELETE CASCADE,
    CONSTRAINT CK_ProductSizes_Stock CHECK (Stock >= 0)
);
GO

-- Заказы. UserId пустой, если заказ оформил гость (регистрация для покупки не обязательна).
CREATE TABLE dbo.Orders (
    Id           INT IDENTITY(1,1) CONSTRAINT PK_Orders PRIMARY KEY,
    UserId       INT           NULL,
    CustomerName NVARCHAR(150) NOT NULL,
    Phone        NVARCHAR(30)  NOT NULL,
    Email        NVARCHAR(150) NOT NULL,
    Country      NVARCHAR(100) NOT NULL,
    City         NVARCHAR(100) NOT NULL,
    Address      NVARCHAR(250) NOT NULL,
    Status       NVARCHAR(20)  NOT NULL CONSTRAINT DF_Orders_Status DEFAULT N'NEW',
    Total        DECIMAL(12,2) NOT NULL,
    CreatedAt    DATETIME2(0)  NOT NULL CONSTRAINT DF_Orders_Created DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Orders_User FOREIGN KEY (UserId) REFERENCES dbo.Users (Id) ON DELETE SET NULL
);
CREATE INDEX IX_Orders_User ON dbo.Orders (UserId);
GO

-- Позиции заказа. Название, бренд и цена копируются в заказ, чтобы история не менялась
-- при изменении или удалении товара.
CREATE TABLE dbo.OrderItems (
    Id          INT IDENTITY(1,1) CONSTRAINT PK_OrderItems PRIMARY KEY,
    OrderId     INT           NOT NULL,
    ProductId   INT           NULL,
    ProductName NVARCHAR(150) NOT NULL,
    Brand       NVARCHAR(80)  NOT NULL,
    Size        NVARCHAR(10)  NOT NULL,
    Price       DECIMAL(10,2) NOT NULL,
    Quantity    INT           NOT NULL,
    CONSTRAINT FK_OrderItems_Order   FOREIGN KEY (OrderId)   REFERENCES dbo.Orders (Id) ON DELETE CASCADE,
    CONSTRAINT FK_OrderItems_Product FOREIGN KEY (ProductId) REFERENCES dbo.Products (Id) ON DELETE SET NULL,
    CONSTRAINT CK_OrderItems_Qty CHECK (Quantity > 0)
);
CREATE INDEX IX_OrderItems_Order ON dbo.OrderItems (OrderId);
GO
