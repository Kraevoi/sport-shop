/*
  Шаг 3. Начальные данные: категории, товары, размеры. Выполняется в SSMS после шага 2.
*/
USE SportShop;
GO
SET NOCOUNT ON;

INSERT INTO dbo.Categories (Name, Description) VALUES (N'Футболки и майки', N'Тренировочные и беговые футболки, майки');
INSERT INTO dbo.Categories (Name, Description) VALUES (N'Толстовки и худи', N'Толстовки, худи и олимпийки');
INSERT INTO dbo.Categories (Name, Description) VALUES (N'Куртки и жилеты', N'Ветровки, лёгкие куртки, жилеты');
INSERT INTO dbo.Categories (Name, Description) VALUES (N'Шорты', N'Шорты для бега, зала и игровых видов спорта');
INSERT INTO dbo.Categories (Name, Description) VALUES (N'Леггинсы и брюки', N'Леггинсы, тайтсы и спортивные брюки');
INSERT INTO dbo.Categories (Name, Description) VALUES (N'Обувь', N'Беговая и тренировочная обувь');
INSERT INTO dbo.Categories (Name, Description) VALUES (N'Аксессуары', N'Кепки и другие аксессуары');

DECLARE @id INT;

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Футболка Run Dry', N'Northline', N'Беговая футболка из дышащего материала с отводом влаги. Свободный крой, плоские швы.', 1990, (SELECT Id FROM dbo.Categories WHERE Name = N'Футболки и майки'), N'Чёрный', N'/img/seed/tshirt-black.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 4), (@id, N'S', 10), (@id, N'M', 12), (@id, N'L', 9), (@id, N'XL', 6), (@id, N'XXL', 3);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Футболка Run Dry', N'Northline', N'Беговая футболка из дышащего материала с отводом влаги. Свободный крой, плоские швы.', 1990, (SELECT Id FROM dbo.Categories WHERE Name = N'Футболки и майки'), N'Белый', N'/img/seed/tshirt-white.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 3), (@id, N'S', 8), (@id, N'M', 10), (@id, N'L', 7), (@id, N'XL', 5), (@id, N'XXL', 2);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Футболка Core Training', N'Kinetic', N'Базовая тренировочная футболка из хлопка с эластаном. Не сковывает движений.', 1590, (SELECT Id FROM dbo.Categories WHERE Name = N'Футболки и майки'), N'Тёмно-синий', N'/img/seed/tshirt-navy.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 0), (@id, N'S', 7), (@id, N'M', 9), (@id, N'L', 8), (@id, N'XL', 4), (@id, N'XXL', 2);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Футболка Core Training', N'Kinetic', N'Базовая тренировочная футболка из хлопка с эластаном. Не сковывает движений.', 1590, (SELECT Id FROM dbo.Categories WHERE Name = N'Футболки и майки'), N'Красный', N'/img/seed/tshirt-red.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 2), (@id, N'S', 6), (@id, N'M', 7), (@id, N'L', 5), (@id, N'XL', 0), (@id, N'XXL', 1);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Худи Heavy Fleece', N'Northline', N'Плотное худи с начёсом, капюшоном на шнурке и карманом-кенгуру.', 4490, (SELECT Id FROM dbo.Categories WHERE Name = N'Толстовки и худи'), N'Серый', N'/img/seed/hoodie-grey.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 1), (@id, N'S', 5), (@id, N'M', 8), (@id, N'L', 8), (@id, N'XL', 6), (@id, N'XXL', 3);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Худи Heavy Fleece', N'Northline', N'Плотное худи с начёсом, капюшоном на шнурке и карманом-кенгуру.', 4490, (SELECT Id FROM dbo.Categories WHERE Name = N'Толстовки и худи'), N'Чёрный', N'/img/seed/hoodie-black.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 2), (@id, N'S', 6), (@id, N'M', 9), (@id, N'L', 9), (@id, N'XL', 7), (@id, N'XXL', 4);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Толстовка Zip Active', N'Aerofit', N'Толстовка на молнии из мягкого трикотажа. Подходит для разминки и повседневной носки.', 3790, (SELECT Id FROM dbo.Categories WHERE Name = N'Толстовки и худи'), N'Тёмно-синий', N'/img/seed/hoodie-navy.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 0), (@id, N'S', 4), (@id, N'M', 6), (@id, N'L', 6), (@id, N'XL', 3), (@id, N'XXL', 0);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Ветровка Windshell', N'Aerofit', N'Лёгкая ветровка с защитой от ветра и мороси. Компактно складывается в карман.', 5990, (SELECT Id FROM dbo.Categories WHERE Name = N'Куртки и жилеты'), N'Зелёный', N'/img/seed/jacket-green.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 0), (@id, N'S', 3), (@id, N'M', 5), (@id, N'L', 5), (@id, N'XL', 4), (@id, N'XXL', 2);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Куртка Trail Light', N'Stride', N'Куртка для трейла и прогулок: водоотталкивающая пропитка, регулируемый подол.', 6890, (SELECT Id FROM dbo.Categories WHERE Name = N'Куртки и жилеты'), N'Голубой', N'/img/seed/jacket-blue.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 1), (@id, N'S', 3), (@id, N'M', 4), (@id, N'L', 4), (@id, N'XL', 2), (@id, N'XXL', 0);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Шорты Sprint 5', N'Kinetic', N'Лёгкие беговые шорты с внутренним слипом и карманом для ключа.', 1790, (SELECT Id FROM dbo.Categories WHERE Name = N'Шорты'), N'Чёрный', N'/img/seed/shorts-black.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 3), (@id, N'S', 9), (@id, N'M', 11), (@id, N'L', 8), (@id, N'XL', 5), (@id, N'XXL', 2);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Шорты Sprint 5', N'Kinetic', N'Лёгкие беговые шорты с внутренним слипом и карманом для ключа.', 1790, (SELECT Id FROM dbo.Categories WHERE Name = N'Шорты'), N'Голубой', N'/img/seed/shorts-blue.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 2), (@id, N'S', 6), (@id, N'M', 8), (@id, N'L', 6), (@id, N'XL', 4), (@id, N'XXL', 0);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Шорты Court Pro', N'Volt', N'Игровые шорты для зала и корта, свободный крой, эластичный пояс.', 2190, (SELECT Id FROM dbo.Categories WHERE Name = N'Шорты'), N'Белый', N'/img/seed/shorts-white.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 0), (@id, N'S', 5), (@id, N'M', 7), (@id, N'L', 7), (@id, N'XL', 5), (@id, N'XXL', 3);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Леггинсы Studio Fit', N'Aerofit', N'Эластичные леггинсы с высокой посадкой и плоскими швами для зала и йоги.', 2890, (SELECT Id FROM dbo.Categories WHERE Name = N'Леггинсы и брюки'), N'Чёрный', N'/img/seed/pants-black.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 4), (@id, N'S', 10), (@id, N'M', 10), (@id, N'L', 7), (@id, N'XL', 3), (@id, N'XXL', 0);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Брюки Jogger Flex', N'Northline', N'Зауженные спортивные брюки с манжетами и карманами на молнии.', 3490, (SELECT Id FROM dbo.Categories WHERE Name = N'Леггинсы и брюки'), N'Серый', N'/img/seed/pants-grey.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 0), (@id, N'S', 6), (@id, N'M', 8), (@id, N'L', 8), (@id, N'XL', 6), (@id, N'XXL', 2);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Брюки Jogger Flex', N'Northline', N'Зауженные спортивные брюки с манжетами и карманами на молнии.', 3490, (SELECT Id FROM dbo.Categories WHERE Name = N'Леггинсы и брюки'), N'Тёмно-синий', N'/img/seed/pants-navy.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'XS', 1), (@id, N'S', 5), (@id, N'M', 7), (@id, N'L', 7), (@id, N'XL', 4), (@id, N'XXL', 2);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Кроссовки Stride Road 2', N'Stride', N'Беговые кроссовки для асфальта: амортизирующая подошва, сетчатый верх.', 7990, (SELECT Id FROM dbo.Categories WHERE Name = N'Обувь'), N'Белый', N'/img/seed/shoe-white.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'39', 3), (@id, N'40', 5), (@id, N'41', 7), (@id, N'42', 8), (@id, N'43', 6), (@id, N'44', 4), (@id, N'45', 2);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Кроссовки Stride Road 2', N'Stride', N'Беговые кроссовки для асфальта: амортизирующая подошва, сетчатый верх.', 7990, (SELECT Id FROM dbo.Categories WHERE Name = N'Обувь'), N'Чёрный', N'/img/seed/shoe-black.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'39', 2), (@id, N'40', 4), (@id, N'41', 6), (@id, N'42', 7), (@id, N'43', 5), (@id, N'44', 3), (@id, N'45', 0);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Кроссовки Volt Gym', N'Volt', N'Тренировочные кроссовки с устойчивой подошвой для зала и функционального тренинга.', 6490, (SELECT Id FROM dbo.Categories WHERE Name = N'Обувь'), N'Красный', N'/img/seed/shoe-red.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'39', 0), (@id, N'40', 3), (@id, N'41', 4), (@id, N'42', 5), (@id, N'43', 4), (@id, N'44', 2), (@id, N'45', 1);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Кепка Run Cap', N'Northline', N'Лёгкая кепка с перфорацией и регулируемым ремешком.', 990, (SELECT Id FROM dbo.Categories WHERE Name = N'Аксессуары'), N'Чёрный', N'/img/seed/cap-black.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'ONE', 25);

INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl)
VALUES (N'Кепка Run Cap', N'Northline', N'Лёгкая кепка с перфорацией и регулируемым ремешком.', 990, (SELECT Id FROM dbo.Categories WHERE Name = N'Аксессуары'), N'Белый', N'/img/seed/cap-white.svg');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (@id, N'ONE', 18);

GO
SELECT (SELECT COUNT(*) FROM dbo.Categories) AS Categories, (SELECT COUNT(*) FROM dbo.Products) AS Products;
GO
