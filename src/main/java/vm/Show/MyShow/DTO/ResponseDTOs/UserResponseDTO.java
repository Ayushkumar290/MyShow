package vm.Show.MyShow.DTO.ResponseDTOs;

import lombok.*;
import vm.Show.MyShow.Enum.Roles;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter

public class UserResponseDTO {
    private String id;
    private String name;
    private String email;

    private Set<Roles> role;
}
