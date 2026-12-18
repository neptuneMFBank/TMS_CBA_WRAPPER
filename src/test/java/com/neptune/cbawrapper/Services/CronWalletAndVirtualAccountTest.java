package com.neptune.cbawrapper.Services;

import com.neptune.cbawrapper.Configuration.Helpers;
import com.neptune.cbawrapper.Models.CustomersModel;
import com.neptune.cbawrapper.Models.MerchantData;
import com.neptune.cbawrapper.Models.PendingTerminalData;
import com.neptune.cbawrapper.Models.VirtualAccountModel;
import com.neptune.cbawrapper.Repository.*;
import com.neptune.cbawrapper.RequestRessponseSchema.CustomerData;
import com.neptune.cbawrapper.RequestRessponseSchema.Data;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CronWalletAndVirtualAccountTest {

    private final CustomersRepository customersRepository = mock(CustomersRepository.class);
    private final MerchantRepository merchantRepository = mock(MerchantRepository.class);
    private final VirtualAccountRepository virtualAccountRepository = mock(VirtualAccountRepository.class);
    private final Helpers helpers = mock(Helpers.class);
    private final CorePayRestController corePay = mock(CorePayRestController.class);
    private final TmsCoreWalletAccount tms = mock(TmsCoreWalletAccount.class);
    private final Cron cron = new Cron(customersRepository, null, null, merchantRepository, null, null, null, null,
            mock(ErrorLogsRepository.class), helpers, mock(AuthCredentialsRepository.class), null, virtualAccountRepository,
            null, null, null, null, null, null, null);

    {
        ReflectionTestUtils.setField(cron, "corePayRestController", corePay);
        ReflectionTestUtils.setField(cron, "tmsCoreWalletAccount", tms);
        ReflectionTestUtils.setField(cron, "passwordEncoder", mock(PasswordEncoder.class));
    }

    private static CustomersModel customer(int savingsId, String tin, String accountNum) {
        CustomersModel c = new CustomersModel();
        c.setSavingsId(savingsId);
        c.setTin(tin);
        c.setAccount_num(accountNum);
        c.setCba_customer_id("CBA-" + savingsId);
        return c;
    }

    // Customers with a POS request used to be left out of bulk-wallet-sync while still being marked updated, so
    // their wallet never reached the TMS and their terminals never came up for a virtual account.
    @Test
    @SuppressWarnings("unchecked")
    void walletSyncSendsCustomersWithAndWithoutAPosRequest() {
        CustomersModel noPos = customer(11, "TIN-A", "6014152353");
        CustomersModel posOwnAcct = customer(3, "TIN-B", "6011111111");
        CustomersModel posBusinessAcct = customer(10, "TIN-C", "6012222222");
        when(customersRepository.getCustomersWithAccountId()).thenReturn(List.of(noPos, posOwnAcct, posBusinessAcct));
        when(merchantRepository.findByTinIn(any())).thenReturn(List.of(
                MerchantData.builder().tin("TIN-B").useAcct(false).businessAcct("9999999999").build(),
                MerchantData.builder().tin("TIN-C").useAcct(true).businessAcct("1234567890").build()));
        when(corePay.postCustomers(any())).thenReturn(Map.of("requestResponse", "Accounts Sync Successful"));

        cron.updateCustomersToCorePay();

        ArgumentCaptor<CustomerData> sent = ArgumentCaptor.forClass(CustomerData.class);
        verify(corePay).postCustomers(sent.capture());
        Map<Integer, String> wallets = ((List<Data>) sent.getValue().getData()).stream()
                .collect(java.util.stream.Collectors.toMap(Data::getSavingsId, Data::getWalletId));
        assertEquals(Map.of(11, "6014152353", 3, "6011111111", 10, "1234567890"), wallets);
        assertTrue(noPos.getIs_updated() && posOwnAcct.getIs_updated() && posBusinessAcct.getIs_updated());
    }

    // A business created and given its terminal in the TMS has no POS request: it still gets a virtual account,
    // which updateVirtualAccount then opens under the customer.
    @Test
    void terminalWithoutAPosRequestGetsAVirtualAccount() {
        PendingTerminalData terminal = new PendingTerminalData();
        terminal.setTerminalId("2NEPT025");
        terminal.setParentSavingsId(11);
        when(tms.getPending()).thenReturn(List.of(terminal));
        CustomersModel owner = customer(11, "8978-TEST", "6014152353");
        when(helpers.getCustomersBySavingsId(any())).thenReturn(List.of(owner));
        when(virtualAccountRepository.findByVirtualAccountsByTerminalId(any())).thenReturn(List.of());
        when(merchantRepository.findByTerminalId("2NEPT025")).thenReturn(Optional.empty());
        when(helpers.getMerchant("8978-TEST")).thenReturn(Optional.empty());
        when(merchantRepository.findByTin("8978-TEST")).thenReturn(List.of());
        when(helpers.generateRandom8DigitNumber()).thenReturn("12345678");

        cron.getVirtualTerminalRecords();

        ArgumentCaptor<VirtualAccountModel> saved = ArgumentCaptor.forClass(VirtualAccountModel.class);
        verify(virtualAccountRepository).save(saved.capture());
        assertEquals("2NEPT025", saved.getValue().getTerminalId());
        assertEquals("CBA-11", saved.getValue().getParent_id());
        assertEquals("6014152353", saved.getValue().getParent_account());
        assertNull(saved.getValue().getVirtual_account_number());
        assertNotEquals(Boolean.TRUE, saved.getValue().getCustomerUpdateRequired());
        verify(merchantRepository, never()).save(any());
    }
}
