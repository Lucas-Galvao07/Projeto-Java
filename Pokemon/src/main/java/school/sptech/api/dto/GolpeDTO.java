package school.sptech.api.dto;

import com.google.gson.annotations.SerializedName;

public record GolpeDTO(
        String name,
        Integer power,
        Integer accuracy,
        int pp,
        @SerializedName("damage_class") RecursoDTO damageClass,
        RecursoDTO type,
        MetaDTO meta
) {
    public record MetaDTO(@SerializedName("min_hits") Integer minHits) {}
}