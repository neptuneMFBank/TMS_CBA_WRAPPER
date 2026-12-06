package com.neptune.cbawrapper.RequestRessponseSchema.Reports;

import lombok.Data;

@Data
public class RsmSummaryReportRow {
    private String dateTime;
    private String customerName;
    private String terminalId;
    private String accountNumber;
    private String location;
    private String terminalStatus;
    private long cardTransactionCount;
    private double totalCardTransaction;
    private double cardCharges;
    private long transferCount;
    private double totalTransfer;
    private double transferCharges;
    private String rsm;
<<<<<<< HEAD
    // From core banking's pos_transaction_summary for the terminal's account, as at the report's end date.
    private double balanceAsAt;          // book balance at the close of the end date
    private String lastDepositDate;      // yyyy-MM-dd of the latest credit on or before the end date; null if none
    private String lastWithdrawalDate;   // yyyy-MM-dd of the latest debit on or before the end date; null if none
=======
>>>>>>> a808fda (reports)
}
