package cr.ac.ucr.chambapp.handlers.queries.verification.impl;

import cr.ac.ucr.chambapp.handlers.queries.verification.GetPendingProviderProfilesQuery;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GetPendingProviderProfilesQueryImpl implements GetPendingProviderProfilesQuery {

    private final ProviderProfileRepository profileRepository;
    private final UserAccountRepository userAccountRepository;

    public GetPendingProviderProfilesQueryImpl(ProviderProfileRepository profileRepository,
                                               UserAccountRepository userAccountRepository) {
        this.profileRepository = profileRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query() {
        List<ProviderProfileEntity> profiles = profileRepository.findPendingForVerification();
        if (profiles.isEmpty()) {
            return new Result.Found(List.of());
        }
        Map<UUID, UserAccountEntity> accounts = userAccountRepository
                .findAllById(profiles.stream().map(ProviderProfileEntity::getAccountId).toList()).stream()
                .collect(Collectors.toMap(UserAccountEntity::getId, account -> account, (first, second) -> first));
        return new Result.Found(profiles.stream()
                .filter(profile -> accounts.containsKey(profile.getAccountId()))
                .map(profile -> toItem(profile, accounts.get(profile.getAccountId())))
                .toList());
    }

    private static PendingProfileItem toItem(ProviderProfileEntity profile, UserAccountEntity account) {
        return new PendingProfileItem(profile.getId(), account.getFullName(),
                profile.formattedIdentificationNumber(), account.getEmail(), account.getPhone(),
                categoryNames(profile), coverageCantons(profile), profile.getCreatedAt());
    }

    private static List<String> categoryNames(ProviderProfileEntity profile) {
        return profile.getCategories().stream().map(ServiceCategoryEntity::getName).sorted().toList();
    }

    private static List<String> coverageCantons(ProviderProfileEntity profile) {
        return profile.getCoverageCantons().stream()
                .map(GetPendingProviderProfilesQueryImpl::formatCanton)
                .sorted()
                .toList();
    }

    private static String formatCanton(CantonEntity canton) {
        return canton.getProvince().getName() + ", " + canton.getName();
    }
}
