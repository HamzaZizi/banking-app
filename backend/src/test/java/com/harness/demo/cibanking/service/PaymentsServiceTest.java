package com.harness.demo.cibanking.service;

import com.harness.demo.cibanking.model.Payee;
import com.harness.demo.cibanking.model.ScheduledPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentsServiceTest {

    private PaymentsService service;
    private BankingService bankingService;

    @BeforeEach
    void setUp() {
        bankingService = new BankingService();
        service = new PaymentsService(bankingService);
    }

    @Test
    void getPayees_returnsAllSeededPayees() {
        List<Payee> payees = service.getPayees();
        assertThat(payees).hasSize(5);
        assertThat(payees).extracting(Payee::getId)
                .containsExactly("payee-001", "payee-002", "payee-003", "payee-004", "payee-005");
    }

    @Test
    void getScheduledPayments_returnsAllScheduledPayments() {
        List<ScheduledPayment> scheduled = service.getScheduledPayments();
        assertThat(scheduled).hasSize(7);
    }

    @Test
    void getDirectDebits_returnsOnlyDirectDebits() {
        List<ScheduledPayment> debits = service.getDirectDebits();
        assertThat(debits).isNotEmpty();
        assertThat(debits).allSatisfy(d ->
                assertThat(d.getKind()).isEqualToIgnoringCase("DIRECT_DEBIT"));
    }

    @Test
    void getStandingOrders_returnsOnlyStandingOrders() {
        List<ScheduledPayment> orders = service.getStandingOrders();
        assertThat(orders).isNotEmpty();
        assertThat(orders).allSatisfy(o ->
                assertThat(o.getKind()).isEqualToIgnoringCase("STANDING_ORDER"));
    }

    @Test
    void getDirectDebits_andStandingOrders_coverAllScheduledPayments() {
        int directDebits = service.getDirectDebits().size();
        int standingOrders = service.getStandingOrders().size();
        int total = service.getScheduledPayments().size();
        assertThat(directDebits + standingOrders).isEqualTo(total);
    }

    @Test
    void transfer_delegatesToBankingService() {
        BigDecimal amount = new BigDecimal("50.00");
        Map<String, Object> result = service.transfer("acc-001", "acc-002", amount, "Test transfer");
        assertThat(result.get("status")).isEqualTo("COMPLETED");
    }

    @Test
    void transfer_rejectsSameAccountTransfer() {
        assertThatThrownBy(() ->
                service.transfer("acc-001", "acc-001", new BigDecimal("10.00"), "Invalid"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void transfer_rejectsNegativeAmount() {
        assertThatThrownBy(() ->
                service.transfer("acc-001", "acc-002", new BigDecimal("-10.00"), "Invalid"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getPayees_containsExpectedPayeeDetails() {
        List<Payee> payees = service.getPayees();
        Payee oakwood = payees.stream()
                .filter(p -> p.getId().equals("payee-001"))
                .findFirst()
                .orElse(null);

        assertThat(oakwood).isNotNull();
        assertThat(oakwood.getName()).isEqualTo("Oakwood Lettings");
        assertThat(oakwood.getSortCode()).isEqualTo("20-45-11");
    }

    @Test
    void getScheduledPayments_containsActiveAndPausedStatuses() {
        List<ScheduledPayment> scheduled = service.getScheduledPayments();
        assertThat(scheduled).extracting(ScheduledPayment::getStatus)
                .contains("ACTIVE", "PAUSED");
    }
}
