package vm.Show.MyShow.DTO.RequestDTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class RefreshTokenRequestDTO {
    private String refreshToken;

    public RefreshTokenRequestDTO(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
