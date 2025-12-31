package vm.Show.MyShow.DTO.ResponseDTOs;


import lombok.Getter;
import vm.Show.MyShow.Enum.Roles;

import java.util.Set;

@Getter
public class LoginResponseDTO {
    private String accessToken;
    private String refreshToken;
    private String message;

    public LoginResponseDTO(String accessToken, String refreshToken, String message) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.message = message;

    }
}
