package cr.ac.ucr.chambapp.handlers.commands.providers.impl;

import cr.ac.ucr.chambapp.handlers.commands.providers.RegisterServiceProviderHandler;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.model.UserRole;
import cr.ac.ucr.chambapp.persistence.repositories.CantonRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class RegisterServiceProviderHandlerImpl implements RegisterServiceProviderHandler {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_EMAIL_LENGTH = 254;

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{8}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");
    private static final Pattern PASSWORD_LETTER_PATTERN = Pattern.compile(".*[a-zA-Z].*", Pattern.DOTALL);
    private static final Pattern PASSWORD_DIGIT_PATTERN = Pattern.compile(".*[0-9].*", Pattern.DOTALL);
    private static final Pattern IDENTIFICATION_PATTERN = Pattern.compile("^[0-9]{9}$");
    private static final Pattern IBAN_PATTERN = Pattern.compile("^CR[0-9]{20}$");

    private final UserAccountRepository userAccountRepository;
    private final ProviderProfileRepository profileRepository;
    private final ServiceCategoryRepository categoryRepository;
    private final CantonRepository cantonRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterServiceProviderHandlerImpl(UserAccountRepository userAccountRepository,
                                              ProviderProfileRepository profileRepository,
                                              ServiceCategoryRepository categoryRepository,
                                              CantonRepository cantonRepository,
                                              PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.profileRepository = profileRepository;
        this.categoryRepository = categoryRepository;
        this.cantonRepository = cantonRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        String fullName = trim(command.fullName());
        String identification = trim(command.identificationNumber());
        String phone = trim(command.phone());
        String email = trim(command.email());
        String password = command.password();
        String iban = trim(command.bankAccountIban());

        String missing = firstMissingField(command);
        if (missing != null) {
            return new Result.MissingField(missing);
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
        String normalizedIdentification = identification.replace("-", "");
        if (!IDENTIFICATION_PATTERN.matcher(normalizedIdentification).matches()) {
            return new Result.InvalidIdentificationFormat();
        }
        String normalizedIban = iban.replace(" ", "").toUpperCase(Locale.ROOT);
        if (!IBAN_PATTERN.matcher(normalizedIban).matches()) {
            return new Result.InvalidIbanFormat();
        }

        Set<UUID> categoryIds = new HashSet<>(command.categoryIds());
        List<ServiceCategoryEntity> categories = categoryRepository.findAllById(categoryIds);
        if (categories.size() != categoryIds.size()
                || !categories.stream().allMatch(ServiceCategoryEntity::isActive)) {
            return new Result.CategoryNotAvailable();
        }
        Set<UUID> cantonIds = new HashSet<>(command.cantonIds());
        List<CantonEntity> cantons = cantonRepository.findAllById(cantonIds);
        if (cantons.size() != cantonIds.size()) {
            return new Result.InvalidLocation();
        }

        if (userAccountRepository.existsByEmail(normalizedEmail)) {
            return new Result.EmailAlreadyInUse();
        }
        if (userAccountRepository.existsByPhone(normalizedPhone)) {
            return new Result.PhoneAlreadyInUse();
        }
        if (profileRepository.existsByIdentificationNumber(normalizedIdentification)) {
            return new Result.IdentificationAlreadyInUse();
        }

        UserAccountEntity account = userAccountRepository.save(new UserAccountEntity(
                fullName, normalizedPhone, normalizedEmail, passwordEncoder.encode(password),
                UserRole.SERVICE_PROVIDER));
        ProviderProfileEntity profile = profileRepository.save(new ProviderProfileEntity(
                account.getId(), normalizedIdentification, normalizedIban,
                new HashSet<>(categories), new HashSet<>(cantons)));

        return new Result.Registered(account.getId(), profile.getId(), fullName, normalizedPhone,
                normalizedEmail, profile.bankAccountLast4(), profile.getStatus().name());
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isEmpty();
    }

    /** Order of the use case (CU-02 FA-01). The password is never trimmed. */
    private static String firstMissingField(Command command) {
        if (isBlank(trim(command.fullName()))) {
            return "fullName";
        }
        if (isBlank(trim(command.identificationNumber()))) {
            return "identificationNumber";
        }
        if (isBlank(trim(command.phone()))) {
            return "phone";
        }
        if (isBlank(trim(command.email()))) {
            return "email";
        }
        if (isBlank(command.password())) {
            return "password";
        }
        if (isBlank(trim(command.bankAccountIban()))) {
            return "bankAccountIban";
        }
        if (command.categoryIds() == null || command.categoryIds().isEmpty()) {
            return "categoryIds";
        }
        if (command.cantonIds() == null || command.cantonIds().isEmpty()) {
            return "cantonIds";
        }
        return null;
    }
}
