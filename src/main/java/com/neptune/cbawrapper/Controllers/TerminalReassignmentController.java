package com.neptune.cbawrapper.Controllers;

import com.neptune.cbawrapper.Models.VirtualAccountModel;
import com.neptune.cbawrapper.Repository.VirtualAccountRepository;
import com.neptune.cbawrapper.RequestRessponseSchema.ResponseSchema;
import com.neptune.cbawrapper.Services.CustomerService;
import customers.Customer;
import io.grpc.StatusRuntimeException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.util.Optional;

/**
 * For the TMS frontend only (tms-wrapper never calls it): looks up the core banking customer that owns an account,
 * so the frontend can send its customerId and details to tms-wrapper's
 * POST /terminals/reassign/existing-cba-customer.
 */
@RestController
@RequestMapping("/api/v1/neptunepay/terminal-reassignment")
public class TerminalReassignmentController {

    private static final Logger log = LoggerFactory.getLogger(TerminalReassignmentController.class);

    private final CustomerService customerService;
    private final VirtualAccountRepository virtualAccountRepository;

    public TerminalReassignmentController(CustomerService customerService, VirtualAccountRepository virtualAccountRepository) {
        this.customerService = customerService;
        this.virtualAccountRepository = virtualAccountRepository;
    }

    public record AccountData(String accountNumber, String accountName, String productName, String productType,
            boolean active, boolean accessRevoked) {
    }

    /**
     * @param linkedTerminalId the terminal this account is already the virtual account of here, if any. Linking it to
     *                         another terminal then opens a new account under the customer instead.
     */
    public record CbaCustomer(String customerId, String companyName, String rcNumber, String rimNumber, String firstName,
            String middleName, String lastName, String phoneNumber, String emailAddress, String tin, AccountData account,
            String linkedTerminalId) {
    }

    @CrossOrigin(origins = "*")
    @GetMapping("/cba-customer")
    public ResponseEntity<ResponseSchema<CbaCustomer>> cbaCustomer(@RequestParam("accountNumber") String accountNumber) {
        String account = StringUtils.trimToEmpty(accountNumber);
        if (!account.matches("\\d{10}")) {
            return respond(HttpStatus.BAD_REQUEST, "accountNumber must be 10 digits", null);
        }

        Optional<Customer.GetCorporateByAccountResponse> found;
        try {
            found = customerService.findCorporateCustomerByAccount(account);
        } catch (StatusRuntimeException e) {
            log.error("GetCorporateCustomerByAccount failed for {}: {}", account, e.getStatus());
            return respond(HttpStatus.BAD_GATEWAY, "Could not reach core banking, kindly try again", null);
        }
        if (found.isEmpty()) {
            return respond(HttpStatus.NOT_FOUND, "No corporate customer found for account " + account, null);
        }

        Customer.GetCorporateByAccountResponse c = found.get();
        Customer.CorporateCustomerContactInfo contact = c.getContactInfo();
        AccountData accountData = c.getProductsList().stream()
                .filter(p -> account.equals(p.getAccountNumber()))
                .findFirst()
                .map(p -> new AccountData(p.getAccountNumber(), blankToNull(p.getAccountName()), blankToNull(p.getProductName()),
                        blankToNull(p.getProductType()), p.getActive(), p.getAccessRevoked()))
                .orElse(null);
        String linkedTerminalId = virtualAccountRepository.findAllByVirtualAccountNumber(account).stream()
                .map(VirtualAccountModel::getTerminalId)
                .filter(StringUtils::isNotBlank)
                .findFirst().orElse(null);

        CbaCustomer customer = new CbaCustomer(
                c.getId(),
                blankToNull(c.getCompanyName()),
                blankToNull(c.getCompanyRegistrationNo()),
                blankToNull(c.getRimNumber()),
                blankToNull(c.getFirstName()),
                blankToNull(c.getMiddleName()),
                blankToNull(c.getLastName()),
                firstNonBlank(contact.getContactPhoneNumber(), c.getOfficePhoneNumber(), contact.getOfficePhoneNumber()),
                firstNonBlank(c.getEmail(), contact.getEmailAddress()),
                blankToNull(c.getKyc().getTin()),
                accountData,
                linkedTerminalId);
        return respond(HttpStatus.OK, "Customer details retrieved successfully", customer);
    }

    private static <T> ResponseEntity<ResponseSchema<T>> respond(HttpStatus status, String message, T data) {
        return new ResponseEntity<>(new ResponseSchema<>(status.value(), message, data, "", ZonedDateTime.now(), false), status);
    }

    private static String blankToNull(String value) {
        return StringUtils.isBlank(value) ? null : value.trim();
    }

    private static String firstNonBlank(String... values) {
        return blankToNull(StringUtils.firstNonBlank(values));
    }
}
