package com.lumo.delumo.service;

import com.lumo.delumo.entity.AppSetting;
import com.lumo.delumo.repository.AppSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private static final String DEFAULT_TRIAL_DAYS_KEY = "default_trial_days";

    private final AppSettingRepository settingRepository;

    public int getDefaultTrialDays() {
        return settingRepository.findById(DEFAULT_TRIAL_DAYS_KEY)
                .map(s -> Integer.parseInt(s.getValue()))
                .orElse(7);
    }

    public void setDefaultTrialDays(int days) {
        AppSetting setting = settingRepository.findById(DEFAULT_TRIAL_DAYS_KEY)
                .orElse(AppSetting.builder().key(DEFAULT_TRIAL_DAYS_KEY).build());
        setting.setValue(String.valueOf(days));
        settingRepository.save(setting);
    }
}