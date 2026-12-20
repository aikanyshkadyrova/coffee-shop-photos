# ☕ Coffee Shop — Spring Boot Web Application
**GitHub:** https://github.com/aikanyshkadyrova/coffee-shop
**Author:** Kadyrova Aikanysh · Group COMCEH 25
**Course:** Object-Oriented Programming — Final Project

## Domain description

A web system for a small coffee shop.

The system has three kinds of users:

| User | Login | What they can do |
|---|---|---|
| **Customer** | no login | see the menu, place an order, track or cancel it (order number + phone) |
| **Staff** (Barista, Cashier) | username + password | staff panel: see active orders and move them to the next status |
| **Manager** (admin) | username + password | admin panel: dashboard, all orders, menu items, categories, employees + staff panel |

### Demo accounts

| Username | Password | Role | Opens |
|---|---|---|---|
| `bob` | `admin123` | Manager | `/admin` |
| `alice` | `staff123` | Barista | `/staff` |
| `aigerim` | `staff123` | Cashier | `/staff` |

Passwords are stored as **SHA-256 hashes** (column `password_hash`), never as plain text.
`/admin/**` is open only for Managers and `/staff/**` for any logged-in employee (`AuthInterceptor`).

### Entities and relationships

| Entity | Table | Relationship |
|---|---|---|
| `Category` | `category` | 1 : N with `MenuItem` |
| `MenuItem` | `menu_item` | N : 1 with `Category`; N : M with `Order` |
| `Order` | `orders` | N : M with `MenuItem` through `order_item` |
| `OrderItem` | `order_item` | link table: order + menu item + quantity + price at order time |
| `Employee` | `employee` | managed in the admin panel |
| `OrderStatus` | enum | order life cycle with allowed transitions |

### Business rules (in `@Service` classes)

- An order needs a name, a valid phone (9–15 digits) and at least one item; quantity is 1–20.
- Unavailable items cannot be ordered; the item price is saved in the order.
- Order status can change only by the allowed path (see `OrderStatus.nextStatuses()`).
- A customer can cancel only a `NEW` order and only with the correct phone.
- A category with menu items cannot be deleted; a menu item used in orders cannot be deleted (mark it unavailable instead).
- Category names are unique; prices are 0 < price ≤ 1000; salary > 0; role is Barista, Cashier or Manager.
- Login: one message for a wrong username or password; a manager cannot delete his own account; username is unique; password is at least 6 characters.
- Menu items have photos. The admin uploads a photo in the item form; only image files up to 5 MB are accepted. Photos are saved in the `uploads/` folder and shown at `/uploads/<file>`. The demo items use pictures from `static/images/`.
- Errors are custom exceptions (`ValidationException`, `NotFoundException`) handled by `GlobalExceptionHandler`.

## Technologies

Java 21 · Spring Boot 4.1.2 · Spring JDBC (`JdbcTemplate`) · H2 (in-memory) · Thymeleaf · Maven

## Project structure

```
src/main/java/com/example/demo
├── DemoApplication.java          entry point
├── model/                        Category, MenuItem, Order, OrderItem, OrderStatus, Employee, PopularItem
├── repository/                   interfaces + JdbcTemplate implementations (Jdbc*Repository)
├── service/                      business logic and validation (@Service)
├── controller/                   CustomerController, LoginController, StaffController, Admin*Controller
├── config/                       AuthInterceptor (access check), WebConfig, CurrentUserAdvice
└── exception/                    NotFoundException, ValidationException, GlobalExceptionHandler
src/main/resources
├── application.properties
├── schema.sql                    tables
├── data.sql                      seed data
├── templates/                    customer pages, login.html, staff/ (staff panel), admin/ (admin panel)
└── static/css/style.css
```

Layers: **Controller → Service → Repository (interface) → JdbcTemplate → H2**.
All dependencies are passed by **constructor injection** (Spring IoC).

## How to build and run

Requirements: JDK 21+, Maven.

```bash
mvn spring-boot:run
```

Or in IntelliJ IDEA: open the project, reload Maven, run `DemoApplication`.

Then open **http://localhost:8080**

The database is in memory: it is created again from `schema.sql` and `data.sql` at every start.

**H2 console:** http://localhost:8080/h2-console — JDBC URL `jdbc:h2:mem:coffeedb`, user `test`, password `1234`.

## Endpoints

### Customer UI

| Method | URL | Description |
|---|---|---|
| GET | `/` | Menu by categories + order form |
| POST | `/order` | Place an order (`customerName`, `phone`, `qty_<itemId>`) |
| GET | `/order/{id}?phone=...` | Order details and status |
| POST | `/order/{id}/cancel` | Cancel a NEW order (`phone`) |
| GET | `/track` | Form to find an order |
| GET | `/track/find?orderId=...&phone=...` | Find an order |

### Login

| Method | URL | Description |
|---|---|---|
| GET | `/login` | Login form for employees |
| POST | `/login` | Check username and password, open the right panel |
| GET | `/logout` | Log out |

### Staff panel (any employee)

| Method | URL | Description |
|---|---|---|
| GET | `/staff` | Active orders (NEW, PREPARING, READY) |
| POST | `/staff/orders/{id}/status` | Move an order to the next status (`status`) |

### Admin panel (Manager only)

| Method | URL | Description |
|---|---|---|
| GET | `/admin` | Dashboard: order counts, revenue, top 3 items |
| GET | `/admin/orders` | All orders |
| GET | `/admin/orders/{id}` | Order details |
| POST | `/admin/orders/{id}/status` | Change status (`status`) |
| GET | `/admin/orders/delete/{id}` | Delete order |
| GET | `/admin/menu-items` | All menu items |
| GET | `/admin/menu-items/new` | Add item form |
| GET | `/admin/menu-items/edit/{id}` | Edit item form |
| POST | `/admin/menu-items/save` | Save item (add or edit) |
| GET | `/admin/menu-items/delete/{id}` | Delete item |
| GET | `/admin/categories` | All categories |
| GET | `/admin/categories/new` | Add category form |
| GET | `/admin/categories/edit/{id}` | Edit category form |
| POST | `/admin/categories/save` | Save category |
| GET | `/admin/categories/delete/{id}` | Delete category |
| GET | `/admin/employees` | All employees |
| GET | `/admin/employees/new` | Add employee form |
| GET | `/admin/employees/edit/{id}` | Edit employee form |
| POST | `/admin/employees/save` | Save employee |
| GET | `/admin/employees/delete/{id}` | Delete employee |

## Security notes

This is a study project, so login is made with a simple `HandlerInterceptor` and the HTTP session (session id is changed after login).
A real system would use Spring Security, BCrypt with salt, HTTPS and CSRF protection.

## Test data

Order #3 is `NEW` with phone `+996777555666` — use it to try tracking and cancelling on `/track`.
