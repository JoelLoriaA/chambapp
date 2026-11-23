package cr.ac.ucr.chambapp.handlers.queries.providers.impl;

import cr.ac.ucr.chambapp.handlers.queries.providers.GetProviderProfileQuery;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class GetProviderProfileQueryImpl implements GetProviderProfileQuery {

    private final ProviderProfileRepository profileRepository;

    public GetProviderProfileQueryImpl(ProviderProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query(UUID providerId) {
        return profileRepository.findByAccountId(providerId)
                .<Result>map(profile -> new Result.Found(profile.getStatus().name(),
                        profile.getRejectionReason(), profile.bankAccountLast4()))
                .orElseGet(Result.NotFound::new);
    }
}
