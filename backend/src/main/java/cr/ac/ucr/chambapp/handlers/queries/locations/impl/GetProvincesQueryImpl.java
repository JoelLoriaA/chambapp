package cr.ac.ucr.chambapp.handlers.queries.locations.impl;

import cr.ac.ucr.chambapp.handlers.queries.locations.GetProvincesQuery;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CantonRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ProvinceRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GetProvincesQueryImpl implements GetProvincesQuery {

    private final ProvinceRepository provinceRepository;
    private final CantonRepository cantonRepository;

    public GetProvincesQueryImpl(ProvinceRepository provinceRepository, CantonRepository cantonRepository) {
        this.provinceRepository = provinceRepository;
        this.cantonRepository = cantonRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query() {
        Map<UUID, List<CantonEntity>> cantonsByProvince = cantonRepository.findAllByOrderByNameAsc().stream()
                .collect(Collectors.groupingBy(canton -> canton.getProvince().getId()));
        return new Result.Found(provinceRepository.findAllByOrderByNameAsc().stream()
                .map(province -> new Province(province.getId(), province.getName(),
                        cantonsByProvince.getOrDefault(province.getId(), List.of()).stream()
                                .map(canton -> new Canton(canton.getId(), canton.getName()))
                                .toList()))
                .toList());
    }
}
