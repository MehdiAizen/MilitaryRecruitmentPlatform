
package com.example.militaryrecruitmentplatform.integration.application;

import com.example.militaryrecruitmentplatform.MilitaryRecruitmentPlatformApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = MilitaryRecruitmentPlatformApplication.class)
@ActiveProfiles("test")
class ApplicationContextIntegrationTest {

    @Test
    void contextLoads() {
    }
}
