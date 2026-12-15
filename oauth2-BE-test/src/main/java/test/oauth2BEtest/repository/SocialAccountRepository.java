package test.oauth2BEtest.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import test.oauth2BEtest.model.entity.SocialAccountEntity;
import test.oauth2BEtest.model.enums.SocialProvider;

import java.util.Optional;

@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccountEntity, Long> {

    Optional<SocialAccountEntity> findByProviderAndProviderId(SocialProvider provider, String providerId);

}
