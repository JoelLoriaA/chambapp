package cr.ac.ucr.chambapp.handlers.commands.accounts.impl;

import cr.ac.ucr.chambapp.handlers.commands.accounts.RegisterClientAccountHandler;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class RegisterClientAccountHandlerImpl implements RegisterClientAccountHandler {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_EMAIL_LENGTH = 254;

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{8}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");
    private static final Pattern PASSWORD_LETTER_PATTERN = Pattern.compile(".*[a-zA-Z].*", Pattern.DOTALL);
    private static final Pattern PASSWORD_DIGIT_PATTERN = Pattern.compile(".*[0-9].*", Pattern.DOTALL);

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterClientAccountHandlerImpl(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        String fullName = command.fullName() == null ? null : command.fullName().trim();
        String phone = command.phone() == null ? null : command.phone().trim();
        String email = command.email() == null ? null : command.email().trim();
        String password = command.password();

        if (fullName == null || fullName.isEmpty()) {
            return new Result.MissingField("fullName");
        }
        if (phone == null || phone.isEmpty()) {
            return new Result.MissingField("phone");
        }
        if (email == null || email.isEmpty()) {
            return new Result.MissingField("email");
        }
        if (password == null || password.isEmpty()) {
            return new Result.MissingField("password");
        }
        if (password.length() < MIN_PASSWORD_LENGTH
                || !PASSWORD_LETTER_PATTERN.matcher(password).matches()
                || !PASSWORD_DIGIT_PATTERN.matcher(password).matches()) {
            return new Result.InvalidPasswordFormat();
        }

        String normalizedPhone = phone.replace("-", "");
        if (!PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            return new Result.InvalidPhoneFormat();
        }

        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        if (normalizedEmail.length() > MAX_EMAIL_LENGTH
                || !EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            return new Result.InvalidEmailFormat();
        }

        if (userAccountRepository.existsByEmail(normalizedEmail)) {
            return new Result.EmailAlreadyInUse();
        }
        if (userAccountRepository.existsByPhone(normalizedPhone)) {
            return new Result.PhoneAlreadyInUse();
        }

        String passwordHash = passwordEncoder.encode(password);
        UserAccountEntity account = new UserAccountEntity(
                fullName,
                normalizedPhone,
                normalizedEmail,
                passwordHash);
        account = userAccountRepository.save(account);

        return new Result.Registered(
                account.getId(),
                fullName,
                normalizedPhone,
                normalizedEmail);
    }
}
