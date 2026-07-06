package com.xyf.common.error.dongboot;

import com.xyf.common.error.impl.source.InMemoryConfigSource;
import com.xyf.common.error.spi.ConfigSource;
import com.xyf.common.error.spring.boot.ErrorSdkAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@AutoConfigureBefore(ErrorSdkAutoConfiguration.class)
public class ErrorSdkDongBootAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(ConfigSource.class)
    public InMemoryConfigSource configSource() {
        return new InMemoryConfigSource();
    }

    @Bean
    public DuccErrorConfigBridge duccErrorConfigBridge(InMemoryConfigSource configSource) {
        return new DuccErrorConfigBridge(configSource);
    }
}
