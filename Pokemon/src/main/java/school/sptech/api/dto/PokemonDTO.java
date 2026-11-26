package school.sptech.api.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public record PokemonDTO(
        int id,
        String name,
        List<StatSlot> stats,
        List<TypeSlot> types,
        Sprites sprites,
        List<MoveSlot> moves
) {
    public record StatSlot(@SerializedName("base_stat") int baseStat, RecursoDTO stat) {
    }
    
    public record TypeSlot(int slot, RecursoDTO type) {
    }
    
    public record Sprites(
            @SerializedName("front_default") String frontDefault,
            @SerializedName("back_default") String backDefault
    ) {
    }
    
    public record MoveSlot(
            RecursoDTO move,
            @SerializedName("version_group_details") List<VersionGroupDetail> versionGroupDetails
    ) {
    }
    
    public record VersionGroupDetail(@SerializedName("move_learn_method") RecursoDTO learnMethod) {
    }
}