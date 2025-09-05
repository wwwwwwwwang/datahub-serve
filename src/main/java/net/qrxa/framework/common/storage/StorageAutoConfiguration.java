package net.qrxa.framework.common.storage;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import net.qrxa.framework.common.storage.service.FileStorage;
import net.qrxa.framework.common.storage.service.impl.LocalFileStorage;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *
 */
@Configuration
@EnableConfigurationProperties({StorageProperties.class})
@RequiredArgsConstructor
public class StorageAutoConfiguration {
    private final StorageProperties storageProperties;

    @Bean
    public FileStorage fileStorage(){
        return new LocalFileStorage(storageProperties);
    }
}
