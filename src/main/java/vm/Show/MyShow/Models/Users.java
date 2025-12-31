package vm.Show.MyShow.Models;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vm.Show.MyShow.Enum.Roles;

import java.util.HashSet;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor

@Document(collection = "Users")
public class Users {

    @Id
    private String id;
    @Field("roles")
    private Set<Roles> roles = new HashSet<>() ;
    private String name;
    private String email;
    private String password;

}
