package com.careflow;

import com.careflow.model.Invoice;
import com.careflow.model.InvoiceItem;
import com.careflow.model.InvoiceSnapshot;
import com.careflow.model.InvoiceStatus;
import com.careflow.model.Payment;
import com.careflow.model.PaymentMethod;
import com.careflow.pattern.decorator.BaseConsultationCharge;
import com.careflow.pattern.decorator.BillableCharge;
import com.careflow.pattern.decorator.DiscountChargeDecorator;
import java.time.LocalDateTime;
import java.util.List;

public class BillingDecoratorAndPaymentTest {

    public static void main(String[] args) {
        BillingDecoratorAndPaymentTest test = new BillingDecoratorAndPaymentTest();
        test.testDecoratorChainCalculation();
        test.testPartialAndFullPayments();
        test.testInvalidPaymentValidation();
        test.testSnapshotRollbackRecovery();
        System.out.println("All BillingDecoratorAndPaymentTest cases passed!");
    }

    public void testDecoratorChainCalculation() {
        BillableCharge base = new BaseConsultationCharge("D-101", 400.0);
        assertAlmostEquals(400.0, base.calculateCost(), "Base consultation cost");
        assertTrue(!base.getLineItems().isEmpty(), "Base charge should produce at least one line item");

        BillableCharge discounted = new DiscountChargeDecorator(base, 50.0, "Insurance Discount");
        assertAlmostEquals(350.0, discounted.calculateCost(), "Discounted total cost");
        assertTrue(discounted.getLineItems().size() >= base.getLineItems().size(),
                "Discounted chain should preserve line items");
    }

    public void testPartialAndFullPayments() {
        BillableCharge charge = new DiscountChargeDecorator(
                new BaseConsultationCharge("D-101", 500.0), 100.0, "Staff Discount");
        List<InvoiceItem> items = charge.getLineItems();
        double total = charge.calculateCost();

        Invoice invoice = new Invoice("INV-1001", "P-1001", "CON-1001", items, 500.0, 100.0, total);
        assertEquals(InvoiceStatus.UNPAID, invoice.getStatus(), "Initial invoice status");
        assertAlmostEquals(400.0, invoice.getRemainingBalance(), "Initial remaining balance");

        PaymentMethod method = PaymentMethod.values()[0];

        Payment partial = new Payment("PAY-001", invoice.getInvoiceId(), 150.0, method, LocalDateTime.now(), "U-001");
        partial.validateAgainst(invoice.getRemainingBalance());
        invoice.addPayment(partial);

        assertAlmostEquals(150.0, invoice.getPaidAmount(), "Paid amount after partial payment");
        assertAlmostEquals(250.0, invoice.getRemainingBalance(), "Remaining balance after partial payment");
        assertTrue(invoice.getStatus() != InvoiceStatus.PAID && invoice.getStatus() != InvoiceStatus.UNPAID,
                "Status should be partially paid");

        Payment finalPayment = new Payment("PAY-002", invoice.getInvoiceId(), 250.0, method, LocalDateTime.now(), "U-001");
        finalPayment.validateAgainst(invoice.getRemainingBalance());
        invoice.addPayment(finalPayment);

        assertAlmostEquals(400.0, invoice.getPaidAmount(), "Paid amount after full payment");
        assertAlmostEquals(0.0, invoice.getRemainingBalance(), "Remaining balance after full payment");
        assertEquals(InvoiceStatus.PAID, invoice.getStatus(), "Final invoice status");
    }

    public void testInvalidPaymentValidation() {
        BillableCharge base = new BaseConsultationCharge("D-102", 300.0);
        Invoice invoice = new Invoice("INV-1002", "P-1002", "CON-1002", base.getLineItems(), 300.0, 0.0, 300.0);
        PaymentMethod method = PaymentMethod.values()[0];

        assertThrows(RuntimeException.class, () -> {
            Payment overpay = new Payment("PAY-003", invoice.getInvoiceId(), 350.0, method, LocalDateTime.now(), "U-001");
            overpay.validateAgainst(invoice.getRemainingBalance());
        }, "Overpayment should be rejected");

        assertThrows(RuntimeException.class, () -> {
            Payment zeroPay = new Payment("PAY-004", invoice.getInvoiceId(), 0.0, method, LocalDateTime.now(), "U-001");
            zeroPay.validateAgainst(invoice.getRemainingBalance());
        }, "Zero payment should be rejected");
    }

    public void testSnapshotRollbackRecovery() {
        BillableCharge base = new BaseConsultationCharge("D-103", 400.0);
        Invoice invoice = new Invoice("INV-1003", "P-1003", "CON-1003", base.getLineItems(), 400.0, 0.0, 400.0);
        PaymentMethod method = PaymentMethod.values()[0];

        InvoiceSnapshot snapshot = invoice.captureSnapshot();

        Payment payment = new Payment("PAY-005", invoice.getInvoiceId(), 400.0, method, LocalDateTime.now(), "U-001");
        payment.validateAgainst(invoice.getRemainingBalance());
        invoice.addPayment(payment);
        assertEquals(InvoiceStatus.PAID, invoice.getStatus(), "Status before rollback");

        invoice.restoreFromSnapshot(snapshot);
        assertEquals(InvoiceStatus.UNPAID, invoice.getStatus(), "Status after rollback");
        assertAlmostEquals(0.0, invoice.getPaidAmount(), "Paid amount after rollback");
        assertAlmostEquals(400.0, invoice.getRemainingBalance(), "Remaining balance after rollback");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " -> expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertAlmostEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError(message + " -> expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(message + " -> expected " + expectedType.getSimpleName() + " but got " + t);
        }
        throw new AssertionError(message + " -> expected " + expectedType.getSimpleName() + " to be thrown");
    }
}