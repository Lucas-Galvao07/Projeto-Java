package school.sptech.api.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public record TipoDTO(
        String name,
        @SerializedName("damage_relations") DamageRelations damageRelations
) {
    public record DamageRelations(
            @SerializedName("double_damage_to") List<RecursoDTO> doubleDamageTo,
            @SerializedName("half_damage_to") List<RecursoDTO> halfDamageTo,
            @SerializedName("no_damage_to") List<RecursoDTO> noDamageTo
    ) {
    }
}