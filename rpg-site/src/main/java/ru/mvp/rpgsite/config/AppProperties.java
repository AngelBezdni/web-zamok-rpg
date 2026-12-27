package ru.mvp.rpgsite.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String publicUrl = "";
    private String mailFrom = "";
    private final Payments payments = new Payments();
    private final Telegram telegram = new Telegram();
    private final Tokens tokens = new Tokens();
    private final Admin admin = new Admin();
    private final Company company = new Company();

    public String getPublicUrl() {
        return publicUrl;
    }

    public void setPublicUrl(String publicUrl) {
        this.publicUrl = publicUrl;
    }

    public String getMailFrom() {
        return mailFrom;
    }

    public void setMailFrom(String mailFrom) {
        this.mailFrom = mailFrom;
    }

    public Payments getPayments() {
        return payments;
    }

    public Telegram getTelegram() {
        return telegram;
    }

    public Tokens getTokens() {
        return tokens;
    }

    public Admin getAdmin() {
        return admin;
    }

    public Company getCompany() {
        return company;
    }

    public static class Payments {
        private boolean sandbox = true;
        private final Alfa alfa = new Alfa();

        public boolean isSandbox() {
            return sandbox;
        }

        public void setSandbox(boolean sandbox) {
            this.sandbox = sandbox;
        }

        public Alfa getAlfa() {
            return alfa;
        }
    }

    public static class Alfa {
        private String apiUrl = "";
        private String username = "";
        private String password = "";
        private String token = "";
        private String callbackSecret = "";

        public String getApiUrl() {
            return apiUrl;
        }

        public void setApiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getCallbackSecret() {
            return callbackSecret;
        }

        public void setCallbackSecret(String callbackSecret) {
            this.callbackSecret = callbackSecret;
        }
    }

    public static class Telegram {
        private String botUsername = "";
        private String botBaseUrl = "";
        private String bindSecret = "";
        private int codeTtlMinutes = 15;

        public String getBotUsername() {
            return botUsername;
        }

        public void setBotUsername(String botUsername) {
            this.botUsername = botUsername;
        }

        public String getBotBaseUrl() {
            return botBaseUrl;
        }

        public void setBotBaseUrl(String botBaseUrl) {
            this.botBaseUrl = botBaseUrl;
        }

        public String botUrl() {
            String base = botBaseUrl == null ? "" : botBaseUrl.replaceAll("/+$", "");
            String name = botUsername == null ? "" : botUsername;
            if (base.isBlank() || name.isBlank()) {
                return "";
            }
            return base + "/" + name;
        }

        public String getBindSecret() {
            return bindSecret;
        }

        public void setBindSecret(String bindSecret) {
            this.bindSecret = bindSecret;
        }

        public int getCodeTtlMinutes() {
            return codeTtlMinutes;
        }

        public void setCodeTtlMinutes(int codeTtlMinutes) {
            this.codeTtlMinutes = codeTtlMinutes;
        }
    }

    public static class Admin {
        private String username = "";
        private String password = "";

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class Company {
        private String name = "";
        private String legalName = "";
        private String inn = "";
        private String ogrn = "";
        private String kpp = "";
        private String address = "";
        private String bankName = "";
        private String bankBik = "";
        private String bankAccount = "";
        private String bankCorrAccount = "";
        private String phone = "";
        private String email = "";
        private String supportHours = "";
        private String complaintsEmail = "";

        public String display(String value) {
            return value == null || value.isBlank() ? "не указано" : value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLegalName() {
            return legalName;
        }

        public void setLegalName(String legalName) {
            this.legalName = legalName;
        }

        public String getInn() {
            return inn;
        }

        public void setInn(String inn) {
            this.inn = inn;
        }

        public String getOgrn() {
            return ogrn;
        }

        public void setOgrn(String ogrn) {
            this.ogrn = ogrn;
        }

        public String getKpp() {
            return kpp;
        }

        public void setKpp(String kpp) {
            this.kpp = kpp;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getBankName() {
            return bankName;
        }

        public void setBankName(String bankName) {
            this.bankName = bankName;
        }

        public String getBankBik() {
            return bankBik;
        }

        public void setBankBik(String bankBik) {
            this.bankBik = bankBik;
        }

        public String getBankAccount() {
            return bankAccount;
        }

        public void setBankAccount(String bankAccount) {
            this.bankAccount = bankAccount;
        }

        public String getBankCorrAccount() {
            return bankCorrAccount;
        }

        public void setBankCorrAccount(String bankCorrAccount) {
            this.bankCorrAccount = bankCorrAccount;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getSupportHours() {
            return supportHours;
        }

        public void setSupportHours(String supportHours) {
            this.supportHours = supportHours;
        }

        public String getComplaintsEmail() {
            return complaintsEmail;
        }

        public void setComplaintsEmail(String complaintsEmail) {
            this.complaintsEmail = complaintsEmail;
        }
    }

    public static class Tokens {
        private int emailTtlHours = 24;
        private int resetTtlMinutes = 60;
        private int emailCodeTtlMinutes = 15;

        public int getEmailTtlHours() {
            return emailTtlHours;
        }

        public void setEmailTtlHours(int emailTtlHours) {
            this.emailTtlHours = emailTtlHours;
        }

        public int getEmailCodeTtlMinutes() {
            return emailCodeTtlMinutes;
        }

        public void setEmailCodeTtlMinutes(int emailCodeTtlMinutes) {
            this.emailCodeTtlMinutes = emailCodeTtlMinutes;
        }

        public int getResetTtlMinutes() {
            return resetTtlMinutes;
        }

        public void setResetTtlMinutes(int resetTtlMinutes) {
            this.resetTtlMinutes = resetTtlMinutes;
        }
    }
}
