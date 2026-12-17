package com.neptune.cbawrapper.Models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@Document(collection = "virtual_accounts")
public class VirtualAccountModel {

    @Id
    private String id;
    private String phone_number;
    private String account_name;
    private String email;
    private String bvn;
    private Boolean payBills = true;
    private Boolean initiateTrans = true;
    private String nin;
    private String tin;
    private Boolean is_updated;
    private Boolean isSyncToBiz = false;
    private Boolean accountAdded = false;
    private Boolean customerUpdateRequired = false;
    private Integer bizUpdateCount = 0;
    private String parent_id;
    private String parent_account;
    private Boolean isMessageSent = false;
    private String otp;
    private Boolean isOtpUsed;
    private String pin;
    private String business_id;
    private String business_wallet;
    private String savingsId;
    private String customer_product_id;
    private String virtual_account_number;
    @Field("terminalId")
    private String terminalId;
    private String businessName;
    private Integer businessSavingsId;
    private String businessWalletId;
    private String fcmToken;
    private String genericCode;
    private boolean codeExpired;
    private String token_expiry;
    @Field("created_at")
    private String createdAt;
    private String updatedAt;
    private String adminPin;
    private String adminSupportPin;
    private boolean adminSupportUsed;
    private String adminSupportExpiry;
    private String unHashedPin;
    private String adminPinResetOtp;
    private String adminPinResetOtpExpiry;
    private Boolean bypassActive = false;
    private String bypassExpiry;
    private String bypassAgentId;
    private String status;
    private String rsm;
    // The owner's savings account ID in the TMS, used to spot a terminal reassigned to another merchant/agent.
    private Integer parentSavingsId;
    // Set when the terminal was reassigned: this account stays with the previous owner and terminalId is cleared.
    private String reassignedFromTerminalId;
    private String reassignedAt;

    public String getAdminSupportPin() {
        return adminSupportPin;
    }

    public void setAdminSupportPin(String adminSupportPin) {
        this.adminSupportPin = adminSupportPin;
    }

    public String getAdminSupportExpiry() {
        return adminSupportExpiry;
    }

    public void setAdminSupportExpiry(String adminSupportExpiry) {
        this.adminSupportExpiry = adminSupportExpiry;
    }

    public boolean isAdminSupportUsed() {
        return adminSupportUsed;
    }

    public void setAdminSupportUsed(boolean adminSupportUsed) {
        this.adminSupportUsed = adminSupportUsed;
    }

    public String getToken_expiry() {
        return token_expiry;
    }

    public void setToken_expiry(String token_expiry) {
        this.token_expiry = token_expiry;
    }

    public String getCreated_at() {
        return createdAt;
    }

    public void setCreated_at(String created_at) {
        this.createdAt = created_at;
    }

    public String getUpdated_at() {
        return updatedAt;
    }

    public Integer getBizUpdateCount() {
        return bizUpdateCount;
    }

    public void setBizUpdateCount(Integer bizUpdateCount) {
        this.bizUpdateCount = bizUpdateCount;
    }

    public Boolean getCustomerUpdateRequired() {
        return customerUpdateRequired;
    }

    public void setCustomerUpdateRequired(Boolean customerUpdateRequired) {
        this.customerUpdateRequired = customerUpdateRequired;
    }

    public void setUpdated_at(String updated_at) {
        this.updatedAt = updated_at;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getAccount_name() {
        return account_name;
    }

    public void setAccount_name(String account_name) {
        this.account_name = account_name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBvn() {
        return bvn;
    }

    public void setBvn(String bvn) {
        this.bvn = bvn;
    }

    public String getNin() {
        return nin;
    }

    public void setNin(String nin) {
        this.nin = nin;
    }

    public Boolean getIs_updated() {
        return is_updated;
    }

    public void setIs_updated(Boolean is_updated) {
        this.is_updated = is_updated;
    }

    public String getParent_id() {
        return parent_id;
    }

    public void setParent_id(String parent_id) {
        this.parent_id = parent_id;
    }

    public String getParent_account() {
        return parent_account;
    }

    public void setParent_account(String parent_account) {
        this.parent_account = parent_account;
    }

    public String getVirtual_account_number() {
        return virtual_account_number;
    }

    public String getSavingsId() {
        return savingsId;
    }

    public void setSavingsId(String savingsId) {
        this.savingsId = savingsId;
    }

    public void setVirtual_account_number(String virtual_account_number) {
        this.virtual_account_number = virtual_account_number;
    }

    public String getTerminalId() {
        return terminalId;
    }

    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }

    public String getBusiness_id() {
        return business_id;
    }

    public void setBusiness_id(String business_id) {
        this.business_id = business_id;
    }

    public String getBusiness_wallet() {
        return business_wallet;
    }

    public void setBusiness_wallet(String business_wallet) {
        this.business_wallet = business_wallet;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public Integer getBusinessSavingsId() {
        return businessSavingsId;
    }

    public void setBusinessSavingsId(Integer businessSavingsId) {
        this.businessSavingsId = businessSavingsId;
    }

    public String getBusinessWalletId() {
        return businessWalletId;
    }

    public void setBusinessWalletId(String businessWalletId) {
        this.businessWalletId = businessWalletId;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public String getTin() {
        return tin;
    }

    public void setTin(String tin) {
        this.tin = tin;
    }

    public String getPin() {
        return pin;
    }

    public String getGenericCode() {
        return genericCode;
    }

    public void setGenericCode(String genericCode) {
        this.genericCode = genericCode;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public boolean isCodeExpired() {
        return codeExpired;
    }

    public void setCodeExpired(boolean codeExpired) {
        this.codeExpired = codeExpired;
    }

    public String getAdminPin() {
        return adminPin;
    }

    public void setAdminPin(String adminPin) {
        this.adminPin = adminPin;
    }

    public String getAdminPinResetOtp() {
        return adminPinResetOtp;
    }

    public void setAdminPinResetOtp(String adminPinResetOtp) {
        this.adminPinResetOtp = adminPinResetOtp;
    }

    public String getAdminPinResetOtpExpiry() {
        return adminPinResetOtpExpiry;
    }

    public void setAdminPinResetOtpExpiry(String adminPinResetOtpExpiry) {
        this.adminPinResetOtpExpiry = adminPinResetOtpExpiry;
    }

    public Boolean getBypassActive() {
        return bypassActive;
    }

    public void setBypassActive(Boolean bypassActive) {
        this.bypassActive = bypassActive;
    }

    public String getBypassExpiry() {
        return bypassExpiry;
    }

    public void setBypassExpiry(String bypassExpiry) {
        this.bypassExpiry = bypassExpiry;
    }

    public String getBypassAgentId() {
        return bypassAgentId;
    }

    public void setBypassAgentId(String bypassAgentId) {
        this.bypassAgentId = bypassAgentId;
    }

    public VirtualAccountModel() {
    }

    public VirtualAccountModel(String phone_number, String account_name, String email, String bvn, String nin) {
        this.phone_number = phone_number;
        this.account_name = account_name;
        this.email = email;
        this.bvn = bvn;
        this.nin = nin;
    }

    public VirtualAccountModel(String phone_number, String account_name, String email, String bvn, String nin, String parent_id, String parent_account) {
        this.phone_number = phone_number;
        this.account_name = account_name;
        this.email = email;
        this.bvn = bvn;
        this.nin = nin;
        this.parent_id = parent_id;
        this.parent_account = parent_account;
    }

    public String getCustomer_product_id() {
        return customer_product_id;
    }

    public void setCustomer_product_id(String customer_product_id) {
        this.customer_product_id = customer_product_id;
    }

    public Boolean getPayBills() {
        return payBills;
    }

    public void setPayBills(Boolean payBills) {
        this.payBills = payBills;
    }

    public Boolean getInitiateTrans() {
        return initiateTrans;
    }

    public void setInitiateTrans(Boolean initiateTrans) {
        this.initiateTrans = initiateTrans;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getSyncToBiz() {
        return isSyncToBiz;
    }

    public void setSyncToBiz(Boolean syncToBiz) {
        isSyncToBiz = syncToBiz;
    }

    public Boolean getAccountAdded() {
        return accountAdded;
    }

    public void setAccountAdded(Boolean accountAdded) {
        this.accountAdded = accountAdded;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public Boolean getOtpUsed() {
        return isOtpUsed;
    }

    public void setOtpUsed(Boolean otpUsed) {
        isOtpUsed = otpUsed;
    }

    public Boolean getMessageSent() {
        return isMessageSent;
    }

    public void setMessageSent(Boolean messageSent) {
        isMessageSent = messageSent;
    }

    public String getUnHashedPin() {
        return unHashedPin;
    }

    public void setUnHashedPin(String unHashedPin) {
        this.unHashedPin = unHashedPin;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRsm() {
        return rsm;
    }

    public void setRsm(String rsm) {
        this.rsm = rsm;
    }

    @Override
    public String toString() {
        return "VirtualAccountModel{" +
                "id='" + id + '\'' +
                ", phone_number='" + phone_number + '\'' +
                ", account_name='" + account_name + '\'' +
                ", email='" + email + '\'' +
                ", bvn='" + bvn + '\'' +
                ", nin='" + nin + '\'' +
                ", tin='" + tin + '\'' +
                ", is_updated=" + is_updated +
                ", parent_id='" + parent_id + '\'' +
                ", parent_account='" + parent_account + '\'' +
                ", pin='" + pin + '\'' +
                ", business_id='" + business_id + '\'' +
                ", business_wallet='" + business_wallet + '\'' +
                ", savingsId='" + savingsId + '\'' +
                ", virtual_account_number='" + virtual_account_number + '\'' +
                ", terminalId='" + terminalId + '\'' +
                ", businessName='" + businessName + '\'' +
                ", businessSavingsId=" + businessSavingsId +
                ", businessWalletId='" + businessWalletId + '\'' +
                ", fcmToken='" + fcmToken + '\'' +
                ", genericCode='" + genericCode + '\'' +
                ", codeExpired=" + codeExpired +
                ", token_expiry='" + token_expiry + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }
}