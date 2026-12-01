package com.hostel.tracker.bootstrap;

import com.hostel.tracker.expense.ExpenseService;
import com.hostel.tracker.payment.PaymentDtos;
import com.hostel.tracker.payment.PaymentService;
import com.hostel.tracker.resident.ResidentDtos;
import com.hostel.tracker.resident.ResidentService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BootstrapService {

    private final ResidentService residents;
    private final PaymentService payments;
    private final ExpenseService expenses;

    public BootstrapService(ResidentService residents, PaymentService payments, ExpenseService expenses) {
        this.residents = residents;
        this.payments = payments;
        this.expenses = expenses;
    }

    @Transactional(readOnly = true)
    public BootstrapDtos.BootstrapResponse load() {
        BootstrapDtos.BootstrapResponse response = new BootstrapDtos.BootstrapResponse(
                residents.list(),
                payments.listMonths(),
                payments.listAllPayments(),
                expenses.list(),
                expenses.listCustomCategories()
        );
        if (isSignedIn()) {
            return response;
        }
        return new BootstrapDtos.BootstrapResponse(
                response.residents().stream().map(BootstrapService::publicResident).toList(),
                response.months(),
                response.payments().stream().map(BootstrapService::publicPayment).toList(),
                response.expenses(),
                response.customCategories()
        );
    }

    /** Signed-out readers can see the dashboard and expenses, not contact details or private notes. */
    private static boolean isSignedIn() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private static ResidentDtos.ResidentResponse publicResident(ResidentDtos.ResidentResponse resident) {
        return new ResidentDtos.ResidentResponse(
                resident.id(),
                resident.name(),
                "",
                "",
                resident.monthlyFee(),
                resident.active(),
                "",
                resident.createdAt(),
                resident.updatedAt()
        );
    }

    private static PaymentDtos.PaymentResponse publicPayment(PaymentDtos.PaymentResponse payment) {
        return new PaymentDtos.PaymentResponse(
                payment.id(),
                payment.monthId(),
                payment.residentId(),
                payment.amount(),
                payment.paid(),
                payment.paidAt(),
                "",
                payment.createdAt(),
                payment.updatedAt()
        );
    }
}
