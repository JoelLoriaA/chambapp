package cr.ac.ucr.chambapp.tests.handlers.queries.locations;

import cr.ac.ucr.chambapp.handlers.queries.locations.GetProvincesQuery;
import cr.ac.ucr.chambapp.handlers.queries.locations.impl.GetProvincesQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CantonRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ProvinceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetProvincesQueryTests {

    @Mock
    private ProvinceRepository provinceRepository;
    @Mock
    private CantonRepository cantonRepository;
    @InjectMocks
    private GetProvincesQueryImpl query;

    private ProvinceEntity province(String name) {
        var province = new ProvinceEntity(name);
        ReflectionTestUtils.setField(province, "id", UUID.randomUUID());
        return province;
    }

    private CantonEntity canton(ProvinceEntity province, String name) {
        var canton = new CantonEntity(province, name);
        ReflectionTestUtils.setField(canton, "id", UUID.randomUUID());
        return canton;
    }

    @Test
    public void groupsCantonsUnderTheirProvince() {
        // Given
        var cartago = province("Cartago");
        var heredia = province("Heredia");
        when(provinceRepository.findAllByOrderByNameAsc()).thenReturn(List.of(cartago, heredia));
        when(cantonRepository.findAllByOrderByNameAsc()).thenReturn(List.of(
                canton(heredia, "Barva"), canton(cartago, "Paraíso"), canton(cartago, "Turrialba")));

        // When
        var result = query.query();

        // Then
        var found = (GetProvincesQuery.Result.Found) result;
        assertEquals(List.of("Cartago", "Heredia"), found.provinces().stream()
                .map(GetProvincesQuery.Province::name).toList());
        assertEquals(List.of("Paraíso", "Turrialba"), found.provinces().get(0).cantons().stream()
                .map(GetProvincesQuery.Canton::name).toList());
        assertEquals(List.of("Barva"), found.provinces().get(1).cantons().stream()
                .map(GetProvincesQuery.Canton::name).toList());
    }

    @Test
    public void returnsEmptyListWhenThereAreNoProvinces() {
        // Given
        when(provinceRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(cantonRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        // When
        var result = query.query();

        // Then
        assertEquals(new GetProvincesQuery.Result.Found(List.of()), result);
    }
}
