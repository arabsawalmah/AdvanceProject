# HotelHub

Booking system for Nablus Grand Hotel, rebuilt with SOLID principles and design patterns
(Advanced Software Engineering final project, An-Najah National University).

Requires **Java 17+**. Run every command from this folder (it contains `rooms.txt` and `hotelhub.properties`).

## Build and run with Maven

```bash
mvn package
java -jar target/hotelhub.jar               # console menu
java -jar target/hotelhub.jar --scenarios   # run all Appendix A scenarios and exit
```

## Build and run without Maven

```bash
# Linux / macOS
javac --release 17 -d out $(find src/main/java -name "*.java")
java -cp out hotelhub.ui.Main
java -cp out hotelhub.ui.Main --scenarios
```

```powershell
# Windows (PowerShell)
javac --release 17 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java).FullName
java -cp out hotelhub.ui.Main
```

## Console menu

| Role | Features |
|---|---|
| Receptionist | register/list guests, list rooms and bookings, create booking (with extras), pay, check in, check out, cancel (with refund), mark no-show, **Undo / Redo** |
| Housekeeping | list cleaning tasks, mark a room as cleaned |
| Manager | switch pricing policy (Standard / Ramadan Offer), switch payment provider, monthly report (printed + exported to `report-YYYY-MM.txt`), audit log, **set today's date** (demo clock) |
| Run acceptance scenarios | runs P1–P5, Y1–Y3, R1–R5, L1–L8, U1–U3 and prints expected vs. actual |

Tip for the demo: use *Manager → Set today's date* to show date rules (check-in day, refunds, no-show).

## Configuration (`hotelhub.properties`)

```
payment.provider=PayFast     # or GlobalPay
rooms.file=rooms.txt
```

## Packages

| Package | Contents | Pattern |
|---|---|---|
| `hotelhub.model` | Booking, Room (+ Single/Double/Suite), Guest, value objects (Money, DateRange, Email, …) | State context |
| `hotelhub.model` (nested in `Booking`) | Booking.BookingBuilder (static nested; `Booking` constructor is private) | Builder |
| `hotelhub.state` | BookingState and the six states | State |
| `hotelhub.factory` | RoomFactory, room factories, RoomFactoryRegistry, RoomLoader | Factory Method |
| `hotelhub.pricing` | pricing policies, adjustments, price decorators, refund policies | Strategy, Decorator |
| `hotelhub.payment` | PaymentGateway, PayFastAdapter, GlobalPayAdapter, PaymentGatewayRegistry | Adapter |
| `hotelhub.event` | BookingEvent, BookingEventPublisher, BookingEventListener | Observer |
| `hotelhub.notification` | e-mail, SMS, housekeeping and audit-log listeners, AuditLog | Observer |
| `hotelhub.command` | Command, the four receptionist commands, CommandHistory | Command |
| `hotelhub.service` | BookingService, PricingService, PaymentService, RefundService, HousekeepingService, GuestService, ReportService | |
| `hotelhub.repository` | repository interfaces + in-memory implementations | Repository |
| `hotelhub.exception` | HotelException and its subclasses | |
| `hotelhub.ui` | Main (composition root), ConsoleApp, menus, acceptance scenarios | |
| `com.thirdparty` | payment SDK from the starter ZIP, **unmodified** | Adaptee |
