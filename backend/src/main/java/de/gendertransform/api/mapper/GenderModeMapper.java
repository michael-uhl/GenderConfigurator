package de.gendertransform.api.mapper;

import de.gendertransform.api.dto.GenderModeInfo;
import de.gendertransform.domain.model.GenderMode;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting between GenderMode enum and GenderModeInfo DTO.
 * <p>
 * Provides bidirectional mapping capabilities with automatic field mapping and
 * custom transformations for derived fields like 'recommended'.
 * <p>
 * This mapper is registered as a Spring component and can be injected into services.
 */
@Mapper(componentModel = "spring")
public interface GenderModeMapper {

    /**
     * Maps a single GenderMode enum to GenderModeInfo DTO.
     * <p>
     * Automatically maps:
     * <ul>
     * <li>name - from mode.name()</li>
     * <li>displayName - from mode.getDisplayName()</li>
     * <li>description - from mode.getDescription()</li>
     * <li>example - from mode.getExample()</li>
     * <li>recommended - from mode.isRecommended()</li>
     * </ul>
     *
     * @param mode the GenderMode enum value to map
     * @return GenderModeInfo DTO with mapped values
     */
    @Mapping(target = "name", expression = "java(mode.name())")
    GenderModeInfo toInfo(GenderMode mode);

    /**
     * Maps a list of GenderMode enums to a list of GenderModeInfo DTOs.
     * <p>
     * Each enum value is mapped using {@link #toInfo(GenderMode)}.
     *
     * @param modes list of GenderMode enum values
     * @return list of GenderModeInfo DTOs, or null if input is null
     */
    default List<GenderModeInfo> toInfoList(List<GenderMode> modes) {
        if (modes == null) {
            return null;
        }
        return modes.stream()
            .map(this::toInfo)
            .toList();
    }

    /**
     * Convenience method to get all active gender modes as GenderModeInfo DTOs.
     * <p>
     * Returns all modes except NULLMODUS, as active modes are those that perform
     * actual text transformations.
     *
     * @return list of GenderModeInfo DTOs for all active modes (7 items)
     */
    default List<GenderModeInfo> getAllActiveAsInfo() {
        return GenderMode.getAllActive().stream()
            .map(this::toInfo)
            .toList();
    }
}
