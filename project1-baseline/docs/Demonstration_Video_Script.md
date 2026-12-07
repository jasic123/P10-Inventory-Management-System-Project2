# Demonstration Video Script - Inventory Management System

Target length: 5 minutes maximum.

## 0:00-0:30 Introduction

Good morning. This is the Inventory Management System, a Java CUI application developed for Project 1. The system helps an inventory manager maintain products, record stock movements, identify low-stock items, and preserve data using File I/O.

## 0:30-1:20 How GenAI was used

During development, GenAI was used for requirement brainstorming, class diagram critique, Java implementation support, and debugging suggestions. The key human decisions were to reject a central InventoryManager design, separate business logic from persistence, introduce repository interfaces, and keep the Project 1 scope focused on a single warehouse and File I/O.

## 1:20-3:40 System demonstration

1. Open the application with `mvn exec:java`.
2. Add a product with name, category, unit price, initial quantity, and safety stock.
3. Show the generated product ID and the product list.
4. Record a stock-in operation and show the updated quantity.
5. Record a stock-out operation and show the updated quantity.
6. Try an invalid stock-out quantity and show the error message.
7. Open the low-stock view.
8. Open the stock movement history.
9. Exit and restart the application to demonstrate that data persists.

## 3:40-4:40 Code structure

The source code is divided into four main layers. The model package contains Product and StockMovement. The storage package contains repository interfaces and text-file repositories. The service package contains the inventory business rules. The ui package contains the CUI menu and input validation. Main creates the repositories, the service, and the menu.

## 4:40-5:00 Conclusion

The final system demonstrates requirement analysis, two design iterations, OOP, abstraction, SOLID-oriented separation of responsibilities, robust CUI interaction, Java Collections, and File I/O persistence. Thank you.
