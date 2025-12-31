package vm.Show.MyShow.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vm.Show.MyShow.Models.RefreshToken;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
@Repository
public interface RefreshTokenRepository extends MongoRepository<RefreshToken,String> {
    Optional<RefreshToken> findByToken(String token);
    List<RefreshToken> findByUserIdAndRevokedFalse(String userId);
    void deleteByExpiryDateBeforeAndRevokedTrue(Instant now);
}
