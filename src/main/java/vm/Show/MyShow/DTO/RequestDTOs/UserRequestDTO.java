package vm.Show.MyShow.DTO.RequestDTOs;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vm.Show.MyShow.Enum.Roles;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class UserRequestDTO {



    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid email")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
    @NotBlank(message = "Role is required")
    public Set<Roles> Roles;
}
