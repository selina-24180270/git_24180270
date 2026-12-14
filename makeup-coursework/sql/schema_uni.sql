-- За университетската зала: таблицата се създава в готовата база ebookshop
USE ebookshop;
GO

IF OBJECT_ID('dbo.makeup', 'U') IS NULL
CREATE TABLE dbo.makeup
(
    id          INT IDENTITY(1,1) PRIMARY KEY,
    brand       NVARCHAR(50)   NOT NULL,
    productname NVARCHAR(80)   NOT NULL,
    category    NVARCHAR(30)   NOT NULL,
    shade       NVARCHAR(40)   NULL,
    price       DECIMAL(10,2)  NOT NULL,
    rating      INT            NOT NULL CHECK (rating BETWEEN 1 AND 5),
    expirydate  DATE           NOT NULL
);
GO

INSERT INTO dbo.makeup (brand, productname, category, shade, price, rating, expirydate)
VALUES (N'Maybelline', N'Lash Sensational', N'Спирала',     N'Черно',       18.90, 5, '2027-06-01'),
       (N'MAC',        N'Matte Lipstick',   N'Червило',     N'Ruby Woo',    42.00, 5, '2028-01-15'),
       (N'L''Oréal',   N'True Match',       N'Фон дьо тен', N'2.N Vanilla', 29.50, 4, '2027-03-20'),
       (N'Essence',    N'Eyeshadow Palette',N'Сенки',       N'Nude',        12.00, 3, '2027-09-10');
GO
