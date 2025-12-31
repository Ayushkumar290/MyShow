package vm.Show.MyShow.DTO.RequestDTOs;


import lombok.Getter;
import lombok.Setter;
import vm.Show.MyShow.Enum.Roles;

import java.util.Set;

@Setter
@Getter
public class LoginRequestDTO {

    public String email;
    private  String password;



}
