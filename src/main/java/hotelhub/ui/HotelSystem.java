package hotelhub.ui;

import hotelhub.command.CommandHistory;
import hotelhub.notification.AuditLog;
import hotelhub.notification.ConsoleEmailSender;
import hotelhub.notification.ConsoleSmsSender;
import hotelhub.payment.PaymentGatewayRegistry;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingPolicyHolder;
import hotelhub.service.BookingService;
import hotelhub.service.GuestService;
import hotelhub.service.HousekeepingService;
import hotelhub.service.ReportService;

/**
 * Everything Main wired together for one running hotel. The console menus and each
 * acceptance scenario get their own instance, so scenarios never affect each other.
 */
public record HotelSystem(
        AdjustableClock clock,
        BookingService bookings,
        GuestService guests,
        HousekeepingService housekeeping,
        ReportService reports,
        PricingPolicyHolder pricingPolicies,
        PricingPolicy standardPolicy,
        PricingPolicy ramadanPolicy,
        PaymentGatewayRegistry gateways,
        CommandHistory history,
        AuditLog audit,
        ConsoleEmailSender emails,
        ConsoleSmsSender sms) {
}
