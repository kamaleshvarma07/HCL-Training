package com.hcltraining.api;

import com.hcltraining.api.controller.*;
import com.hcltraining.api.entity.*;
import com.hcltraining.api.exception.ApiAdvice;
import com.hcltraining.api.repository.*;
import com.hcltraining.api.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Real MVC binding, DTOs and services. Only the repository boundary is simulated.
class FinanceApiTest {
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final LedgerEntryRepository ledger = mock(LedgerEntryRepository.class);
    private final CategoryRepository categories = mock(CategoryRepository.class);
    private final HouseholdRepository households = mock(HouseholdRepository.class);
    private final BudgetRepository budgets = mock(BudgetRepository.class);
    private final MembershipRepository memberships = mock(MembershipRepository.class);
    private final Household household = mock(Household.class);
    private final Category food = new Category("food");
    private final Account bank = new Account(household, "Bank", "BANK", new BigDecimal("50.00"));
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        var access = new HouseholdAccess(memberships);
        var accountService = new AccountService(accounts, households, ledger, access);
        var categoryService = new CategoryService(categories, access);
        var transactionService = new TransactionService(ledger, accountService, categoryService, access);
        var budgetService = new BudgetService(budgets, households, categoryService, ledger, access);
        mvc = MockMvcBuilders.standaloneSetup(new AccountController(accountService),
                new TransactionController(transactionService), new CategoryController(categoryService),
                new BudgetController(budgetService)).setControllerAdvice(new ApiAdvice()).build();

        // Simulate a verified principal and the keys normally assigned by MySQL.
        var jwt = Jwt.withTokenValue("test").header("alg", "HS256").subject("7")
                .claim("householdId", 3).claim("role", "USER").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
        var membership = mock(Membership.class);
        when(membership.getRole()).thenReturn("MEMBER");
        when(memberships.findByIdAndStatus(new Membership.Key(3, 7), "ACTIVE"))
                .thenReturn(Optional.of(membership));
        when(household.getId()).thenReturn(3);
        when(households.getReferenceById(3)).thenReturn(household);
        ReflectionTestUtils.setField(bank, "id", 4);
        ReflectionTestUtils.setField(food, "id", 8);
        when(accounts.findLockedByIdAndHouseholdId(4, 3)).thenReturn(Optional.of(bank));
        when(categories.findById(8)).thenReturn(Optional.of(food));
    }

    @AfterEach
    void resetPrincipal() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createsThenReadsAccountThroughFakeRepository() throws Exception {
        when(accounts.save(any(Account.class))).thenAnswer(call -> {
            Account saved = call.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 42);
            when(accounts.findByIdAndHouseholdId(42, 3)).thenReturn(Optional.of(saved));
            return saved;
        });
        when(ledger.net(42)).thenReturn(new BigDecimal("-0.10"));
        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":" Bank ","type":"BANK","openingBalance":10.30}
                        """)).andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/accounts/42"))
                .andExpect(jsonPath("$.name").value("Bank"))
                .andExpect(jsonPath("$.household").doesNotExist());
        mvc.perform(get("/api/v1/accounts/42")).andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(10.20));
    }

    @Test
    void rejectsInvalidMoneyBeforeCallingRepository() throws Exception {
        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":" ","type":"UNSUPPORTED","openingBalance":-0.001}
                        """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors").isNotEmpty());
        verify(accounts, never()).save(any());
    }

    @Test
    void hidesOtherHouseholdsAndProtectsGlobalCategories() throws Exception {
        mvc.perform(get("/api/v1/accounts/77")).andExpect(status().isNotFound());
        verify(accounts).findByIdAndHouseholdId(77, 3);
        mvc.perform(delete("/api/v1/categories/8")).andExpect(status().isForbidden());
        when(memberships.findByIdAndStatus(any(), eq("ACTIVE"))).thenReturn(Optional.empty());
        mvc.perform(get("/api/v1/accounts")).andExpect(status().isForbidden());
    }

    @Test
    void refusesOverdraftAndDoesNotSave() throws Exception {
        when(ledger.net(4)).thenReturn(BigDecimal.ZERO);
        mvc.perform(post("/api/v1/transactions").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"accountId":4,"categoryId":8,"type":"EXPENSE","amount":50.01,"date":"2026-12-01"}
                        """)).andExpect(status().isConflict());
        verify(ledger, never()).save(any());
    }

    private LedgerEntry entry(int id, String type, String amount) {
        var row = new LedgerEntry(bank, food, type, new BigDecimal(amount), LocalDate.of(2026, 12, 1), "");
        ReflectionTestUtils.setField(row, "id", id);
        return row;
    }

    @Test
    void laterIncomeCannotHideEarlierOverdraftWhenDeleting() throws Exception {
        var first = entry(1, "INCOME", "20");
        when(ledger.findByIdAndAccountHouseholdId(1, 3)).thenReturn(Optional.of(first));
        when(ledger.findByAccountIdOrderByIdAsc(4)).thenReturn(List.of(first,
                entry(2, "EXPENSE", "60"), entry(3, "INCOME", "70")));
        mvc.perform(delete("/api/v1/transactions/1")).andExpect(status().isConflict());
        verify(ledger, never()).deleteById(any());
    }

    @Test
    void historyUsesMonthBoundariesAndStableSort() throws Exception {
        var page = PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "amount", "id"));
        when(ledger.history(3, 4, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1), page))
                .thenReturn(new PageImpl<>(List.of(entry(5, "EXPENSE", "1.20")), page, 3));
        mvc.perform(get("/api/v1/transactions?accountId=4&month=2026-12&page=1&size=2&sort=amount&direction=asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.items[0].id").value(5));
        mvc.perform(get("/api/v1/transactions?size=101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/transactions?sort=household")).andExpect(status().isBadRequest());
    }

    @Test
    void reportsExactThresholdsAndRejectsDuplicateMonth() throws Exception {
        var month = LocalDate.of(2026, 12, 1);
        var budget = new Budget(household, food, month, new BigDecimal("100"));
        when(budgets.findByIdAndHouseholdId(9, 3)).thenReturn(Optional.of(budget));
        when(ledger.spent(3, 8, month, month.plusMonths(1))).thenReturn(
                new BigDecimal("79.99"), new BigDecimal("80"), new BigDecimal("100"));
        for (int threshold : new int[]{0, 80, 100}) {
            mvc.perform(get("/api/v1/budgets/9")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.currentThreshold").value(threshold));
        }
        when(budgets.existsByHouseholdIdAndCategoryIdAndMonth(3, 8, month)).thenReturn(true);
        mvc.perform(post("/api/v1/budgets").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"categoryId":8,"month":"2026-12","limit":100}
                        """)).andExpect(status().isConflict());
    }

    @Test
    void returnsEmptyDeleteAndSanitizesUnexpectedErrors() throws Exception {
        mvc.perform(delete("/api/v1/accounts/4")).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(accounts).delete(bank);
        when(categories.findById(99)).thenThrow(new IllegalStateException("private diagnostic"));
        var response = mvc.perform(get("/api/v1/categories/99")).andExpect(status().isInternalServerError())
                .andReturn().getResponse();
        assertThat(response.getContentAsString()).doesNotContain("private diagnostic", "stackTrace");
    }
}
