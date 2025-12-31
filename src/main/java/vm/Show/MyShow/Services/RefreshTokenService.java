package vm.Show.MyShow.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vm.Show.MyShow.Models.RefreshToken;
import vm.Show.MyShow.Repositories.RefreshTokenRepository;

import javax.swing.text.html.Option;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {
    @Autowired
    private  RefreshTokenRepository refreshTokenRepository;
    private  final long refreshTokenDurationMs = 7 * 24 * 60 * 60 * 1000L;



    public  RefreshToken createRefreshToken(String userId){
        RefreshToken token  = new RefreshToken();
        token.setToken(UUID.randomUUID().toString());
        token.setUserId(userId);
        token.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        token.setRevoked(false);

        return refreshTokenRepository.save(token);
    }

    public Optional<RefreshToken> findByToken(String token){
        return refreshTokenRepository.findByToken(token);
    }
    public boolean isRefreshTokenValid(RefreshToken token){
        return !token.isRevoked()
                && token.getExpiryDate().isAfter(Instant.now());
    }
    @Transactional
    public void revokeRefreshToken(RefreshToken token) {
        token.setRevoked(true);
        refreshTokenRepository.save(token);
    }
    @Transactional
    public void revokeAllUserTokens(String userId){
        List<RefreshToken> tokens = refreshTokenRepository.findByUserIdAndRevokedFalse(userId);
        for(RefreshToken token : tokens){
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        }
    }
    @Transactional
    public void clearExpiredTokens() {
        refreshTokenRepository.deleteByExpiryDateBeforeAndRevokedTrue(Instant.now());
    }

}
