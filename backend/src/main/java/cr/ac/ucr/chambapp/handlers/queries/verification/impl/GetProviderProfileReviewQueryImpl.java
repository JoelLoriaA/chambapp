package cr.ac.ucr.chambapp.handlers.queries.verification.impl;

import cr.ac.ucr.chambapp.handlers.queries.verification.GetProviderProfileReviewQuery;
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
import java.util.UUID;

@Component
public class GetProviderProfileReviewQueryImpl implements GetProviderProfileReviewQuery {

    private final ProviderProfileRepository profileRepository;
    private final UserAccountRepository userAccountRepository;

    public GetProviderProfileReviewQueryImpl(ProviderProfileRepository profileRepository,
                                       UserAccountRepository userAccountRepository) {
        this.profileRepository = profileRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query(UUID profileId) {
        Optional<ProviderProfileEntity> found = profileRepository.findById(profileId);
        if (found.isEmpty()) {
            return new Result.ProfileNotFound();
        }
        ProviderProfileEntity profile = found.get();
        // The foreign key makes a profile without its account impossible; it is reported as not found.
        Optional<UserAccountEntity> account = userAccountRepository.findById(profile.getAccountId());
        if (account.isEmpty()) {
            return new Result.ProfileNotFound();
        }
        return new Result.Found(toDetail(profile, account.get()));
    }

    private static ProviderProfileDetail toDetail(ProviderProfileEntity profile, UserAccountEntity account) {
        return new ProviderProfileDetail(profile.getId(), account.getFullName(),
                profile.formattedIdentificationNumber(), account.getEmail(), account.getPhone(),
                categoryNames(profile), coverageCantons(profile), profile.getStatus().name(),
                profile.getRejectionReason(), profile.getCreatedAt(), profile.getDecidedAt());
    }

    private static List<String> categoryNames(ProviderProfileEntity profile) {
        return profile.getCategories().stream().map(ServiceCategoryEntity::getName).sorted().toList();
    }

    private static List<String> coverageCantons(ProviderProfileEntity profile) {
        return profile.getCoverageCantons().stream()
                .map(GetProviderProfileReviewQueryImpl::formatCanton)
                .sorted()
                .toList();
    }

    private static String formatCanton(CantonEntity canton) {
        return canton.getProvince().getName() + ", " + canton.getName();
    }
}
