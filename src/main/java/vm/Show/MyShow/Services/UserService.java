package vm.Show.MyShow.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vm.Show.MyShow.Models.Users;
import vm.Show.MyShow.Repositories.UserRepository;
import vm.Show.MyShow.Security.jwtUtil;



@Service
public class UserService {
    @Autowired
    private UserRepository userRepo;

    public Users getUserByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    public Users findById(String id){
        return userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
