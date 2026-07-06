package com.xyf.common.error.spring.boot;

import com.xyf.common.error.impl.ErrorService;
import com.xyf.common.error.impl.source.InMemoryConfigSource;
import com.xyf.common.error.spi.ConfigSource;
import com.xyf.common.error.spi.RequestContextProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
@EnableConfigurationProperties(ErrorSdkProperties.class)
@ConditionalOnProperty(prefix = "error-sdk", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ErrorSdkAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(ConfigSource.class)
    public ConfigSource configSource(ErrorSdkProperties properties) {
        InMemoryConfigSource source = new InMemoryConfigSource();
        if (properties.getExtractConfigs() != null) {
            source.setExtractConfigs(properties.getExtractConfigs());
        }
        if (properties.getConvertConfigs() != null) {
            source.setConvertConfigs(properties.getConvertConfigs());
        }
        return source;
    }

    @Bean
    @ConditionalOnMissingBean(RequestContextProvider.class)
    public RequestContextProvider requestContextProvider() {
        return () -> {
            try {
                ServletRequestAttributes attributes =
                        (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null && attributes.getRequest() != null) {
                    return attributes.getRequest().getRequestURI();
                }
            } catch (Exception e) {
                // non-web environment
            }
            return null;
        };
    }

    @Bean
    @ConditionalOnMissingBean(ErrorService.class)
    public ErrorService errorService(ConfigSource configSource, RequestContextProvider requestContextProvider) {
        return ErrorService.builder()
                .configSource(configSource)
                .requestContextProvider(requestContextProvider)
                .build();
    }
}
