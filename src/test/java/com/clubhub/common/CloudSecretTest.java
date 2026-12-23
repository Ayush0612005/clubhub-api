package com.clubhub.common;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySourcesPropertyResolver;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The dev JWT secret is in this public repo: a cloud deployment that forgot JWT_SECRET must not fall back to it. */
class CloudSecretTest {

    @Test
    void cloudProfileHasNoDefaultJwtSecret() throws Exception {
        MutablePropertySources sources = new MutablePropertySources();
        for (String file : new String[] {"application-cloud.yaml", "application.yaml"}) { // the profile wins
            new YamlPropertySourceLoader().load(file, new ClassPathResource(file)).forEach(sources::addLast);
        }
        assertThatThrownBy(() -> new PropertySourcesPropertyResolver(sources).getRequiredProperty("clubhub.jwt.secret"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JWT_SECRET");
    }
}
