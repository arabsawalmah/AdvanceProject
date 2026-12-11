package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import hotelhub.pricing.RefundContext;
import hotelhub.pricing.RefundPolicy;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;

/** Chooses the refund Strategy by membership level (GOLD → full refund, others → time-based). */
public class RefundService {

    private final Map<MembershipLevel, RefundPolicy> policies;
    private final RefundPolicy defaultPolicy;
    private final Clock clock;

    public RefundService(Map<MembershipLevel, RefundPolicy> policies, RefundPolicy defaultPolicy, Clock clock) {
        this.policies = Map.copyOf(policies);
        this.defaultPolicy = defaultPolicy;
        this.clock = clock;
    }

    /** Unpaid bookings get nothing back; paid ones follow the guest's refund policy. */
    public Money calculateRefund(Booking b) {
        return b.getPayment()
                .map(payment -> {
                    RefundPolicy policy = policies.getOrDefault(b.getGuest().getMembership(), defaultPolicy);
                    RefundContext ctx = new RefundContext(LocalDate.now(clock), b.getPeriod().getCheckIn());
                    return policy.refund(payment.getAmount(), ctx).rounded();
                })
                .orElse(Money.zero());
    }
}
