package test.authbetest.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import test.authbetest.model.entity.SocialAccountEntity;
import test.authbetest.model.enums.SocialProvider;

import java.util.Optional;

@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccountEntity, Long> {

    Optional<SocialAccountEntity> findByProviderAndProviderId(SocialProvider provider, String providerId);

}
