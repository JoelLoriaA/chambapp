package cr.ac.ucr.chambapp.handlers.commands.verification.impl;

import cr.ac.ucr.chambapp.handlers.commands.verification.ApproveProviderProfileHandler;
import cr.ac.ucr.chambapp.handlers.commands.verification.RejectProviderProfileHandler;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class RejectProviderProfileHandlerImpl implements RejectProviderProfileHandler {

    private static final int MAX_REASON_LENGTH = 500;
    private static final String REASON_FIELD = "reason";

    private final ProviderProfileRepository profileRepository;
    private final UserAccountRepository userAccountRepository;

    public RejectProviderProfileHandlerImpl(ProviderProfileRepository profileRepository,
                                            UserAccountRepository userAccountRepository) {
        this.profileRepository = profileRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        // FA-02 is checked before any repository call, so it cannot leak whether the profile exists.
        String reason = command.reason() == null ? null : command.reason().strip();
        if (reason == null || reason.isEmpty()) {
            return new Result.MissingField(REASON_FIELD);
        }
        if (reason.length() > MAX_REASON_LENGTH) {
            return new Result.ReasonTooLong(MAX_REASON_LENGTH);
        }
        Optional<ProviderProfileEntity> found = profileRepository.findWithLockById(command.profileId());
        if (found.isEmpty()) {
            return new Result.ProfileNotFound();
        }
        ProviderProfileEntity profile = found.get();
        if (!profile.isPendingVerification()) {
            return new Result.ProfileNotPending(profile.getStatus().name());
        }
        profile.reject(reason, command.administratorId());
        profileRepository.save(profile);
        return toRejected(profile);
    }

    // The account feeds the summary; the foreign key makes it impossible for a profile to lack one.
    private Result toRejected(ProviderProfileEntity profile) {
        Optional<UserAccountEntity> account = userAccountRepository.findById(profile.getAccountId());
        if (account.isEmpty()) {
            return new Result.ProfileNotFound();
        }
        UserAccountEntity owner = account.get();
        return new Result.Rejected(new ApproveProviderProfileHandler.ProviderProfileSummary(profile.getId(),
                owner.getFullName(), profile.formattedIdentificationNumber(), owner.getEmail(), owner.getPhone(),
                categoryNames(profile), coverageCantons(profile), profile.getStatus().name(),
                profile.getRejectionReason(), profile.getCreatedAt(), profile.getDecidedAt()));
    }

    private static List<String> categoryNames(ProviderProfileEntity profile) {
        return profile.getCategories().stream().map(ServiceCategoryEntity::getName).sorted().toList();
    }

    private static List<String> coverageCantons(ProviderProfileEntity profile) {
        return profile.getCoverageCantons().stream()
                .map(RejectProviderProfileHandlerImpl::formatCanton)
                .sorted()
                .toList();
    }

    private static String formatCanton(CantonEntity canton) {
        return canton.getProvince().getName() + ", " + canton.getName();
    }
}
