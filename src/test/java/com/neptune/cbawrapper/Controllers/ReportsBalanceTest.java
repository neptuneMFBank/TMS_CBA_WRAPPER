package com.neptune.cbawrapper.Controllers;

import com.neptune.cba.transaction.report.PosTransactionSummary;
import com.neptune.cba.transaction.report.PosTransactionSummaryResponse;
import com.neptune.cbawrapper.Exception.ErrorLoggingException;
import com.neptune.cbawrapper.Models.VirtualAccountModel;
import com.neptune.cbawrapper.Repository.*;
import com.neptune.cbawrapper.RequestRessponseSchema.Reports.ReportResponse;
import com.neptune.cbawrapper.RequestRessponseSchema.Reports.RsmSummaryReportRow;
import com.neptune.cbawrapper.RequestRessponseSchema.ResponseSchema;
import com.neptune.cbawrapper.Services.Reports;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportsBalanceTest {

    private final Reports reports = mock(Reports.class);
    private final VirtualAccountRepository virtualAccounts = mock(VirtualAccountRepository.class);
    private final ReportsController controller = new ReportsController(reports, mock(PosTransactionRepository.class), virtualAccounts,
            mock(ErrorLoggingException.class), mock(CustomersRepository.class), mock(MerchantRepository.class),
            mock(EasypayTransactionsRepository.class), mock(CbaTransactionRequestsRepository.class));

    private static VirtualAccountModel terminal(String terminalId, String account) {
        VirtualAccountModel va = new VirtualAccountModel();
        va.setTerminalId(terminalId);
        va.setVirtual_account_number(account);
        va.setAccount_name("Shop " + terminalId);
        return va;
    }

    @SuppressWarnings("unchecked")
    private ReportResponse<?> rsmSummary() {
        ResponseSchema<?> body = controller.rsmSummaryReport("custom", "2026-11-01", "2026-11-30", null).getBody();
        assertNotNull(body);
        return (ReportResponse<?>) body.getData();
    }

    @Test
    void rsmSummaryCarriesBalanceAndLastActivityDatesFromCoreBanking() {
        when(virtualAccounts.findByTerminalIdNotNullOrEmptyOrderByAccountNameAsc())
                .thenReturn(List.of(terminal("2NEP0001", "6000000001"), terminal("2NEP0002", "6000000002"), terminal("2NEP0003", "6000000002")));
        when(reports.getTransactionReports(any())).thenReturn(PosTransactionSummaryResponse.newBuilder()
                .addSummaries(PosTransactionSummary.newBuilder().setAccountNumber("6000000001").setBalanceAsAt(1500.50)
                        .setLastDepositDate("2026-11-29").setLastWithdrawalDate("2026-11-20"))
                .addSummaries(PosTransactionSummary.newBuilder().setAccountNumber("6000000002").setBalanceAsAt(200)
                        .setLastDepositDate("2026-11-02").setLastWithdrawalDate(""))
                .build());

        ReportResponse<?> report = rsmSummary();
        List<RsmSummaryReportRow> rows = (List<RsmSummaryReportRow>) report.getRows();

        assertEquals(1500.50, rows.get(0).getBalanceAsAt());
        assertEquals("2026-11-29", rows.get(0).getLastDepositDate());
        assertEquals("2026-11-20", rows.get(0).getLastWithdrawalDate());
        assertEquals(200, rows.get(1).getBalanceAsAt());
        assertNull(rows.get(1).getLastWithdrawalDate(), "an empty date from core banking is reported as null");
        // Two terminals share account 6000000002, whose balance is counted once in the total.
        assertEquals(1700.50, (double) report.getTotals().get("balanceAsAt"), 0.001);
    }

    @Test
    void anAccountCoreBankingDidNotReturnHasZeroBalanceAndNoDates() {
        when(virtualAccounts.findByTerminalIdNotNullOrEmptyOrderByAccountNameAsc()).thenReturn(List.of(terminal("2NEP0001", "6000000001")));
        when(reports.getTransactionReports(any())).thenReturn(PosTransactionSummaryResponse.getDefaultInstance());

        RsmSummaryReportRow row = (RsmSummaryReportRow) rsmSummary().getRows().get(0);

        assertEquals(0, row.getBalanceAsAt());
        assertNull(row.getLastDepositDate());
        assertNull(row.getLastWithdrawalDate());
    }

    @Test
    void detailedReportTotalsCarryTheLatestDatesAcrossAccounts() {
        when(virtualAccounts.findByTerminalIdNotNullOrEmptyOrderByAccountNameAsc())
                .thenReturn(List.of(terminal("2NEP0001", "6000000001"), terminal("2NEP0002", "6000000002")));
        when(reports.getTransactionReports(any())).thenReturn(PosTransactionSummaryResponse.newBuilder()
                .addSummaries(PosTransactionSummary.newBuilder().setAccountNumber("6000000001").setBalanceAsAt(100)
                        .setLastDepositDate("2026-11-29").setLastWithdrawalDate(""))
                .addSummaries(PosTransactionSummary.newBuilder().setAccountNumber("6000000002").setBalanceAsAt(50)
                        .setLastDepositDate("2026-11-02").setLastWithdrawalDate("2026-11-15"))
                .build());

        ResponseSchema<?> body = controller.detailedReport("custom", "2026-11-01", "2026-11-30", null, null, null).getBody();
        Map<String, Object> totals = ((ReportResponse<?>) body.getData()).getTotals();

        assertEquals(150.0, (double) totals.get("coreBalanceAsAt"), 0.001);
        assertEquals("2026-11-29", totals.get("coreLastDepositDate"));
        assertEquals("2026-11-15", totals.get("coreLastWithdrawalDate"));
    }
}
