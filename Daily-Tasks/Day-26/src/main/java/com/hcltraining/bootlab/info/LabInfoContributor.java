package com.hcltraining.bootlab.info;

import com.hcltraining.bootlab.config.LabSettings;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class LabInfoContributor implements InfoContributor {
    private final LabSettings settings;

    public LabInfoContributor(LabSettings settings) {
        this.settings = settings;
    }

    @Override
    public void contribute(Info.Builder builder) {
        // Publish only these display preferences, even if more settings are added later.
        builder.withDetail("lab", Map.of(
                "banner", settings.banner(),
                "pageSize", settings.pageSize(),
                "showTips", settings.showTips()));
    }
}
