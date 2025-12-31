package vm.Show.MyShow.Enum;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import lombok.Getter;

@Getter
public enum Roles {
    ADMIN,
    USER,
    MODERATOR;
}

