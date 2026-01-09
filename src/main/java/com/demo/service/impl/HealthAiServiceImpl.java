package com.demo.service.impl;

import com.demo.pojo.BloodPressure;
import com.demo.pojo.BloodSugar;
import com.demo.pojo.HeartRate;
import com.demo.service.BloodPressureService;
import com.demo.service.BloodSugarService;
import com.demo.service.HeartRateService;
import com.demo.service.HealthAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HealthAiServiceImpl implements HealthAiService {

    @Autowired
    private BloodPressureService bloodPressureService;

    @Autowired
    private BloodSugarService bloodSugarService;

    @Autowired
    private HeartRateService heartRateService;

    @Override
    public Map<String, Object> getLatestHealth(Integer residentId) {

        Map<String, Object> result = new HashMap<>();

        // 1️⃣ 血压
        List<BloodPressure> bpList =
                bloodPressureService.getBloodPressureRecordsByResidentId(residentId);

        BloodPressure bp = getLatest(bpList, BloodPressure::getMeasureTime);
        result.put("bloodPressure",
                bp == null
                        ? "暂无血压数据"
                        : bp.getSystolic() + "/" + bp.getDiastolic() + " mmHg"
        );

        // 2️⃣ 血糖
        List<BloodSugar> bsList =
                bloodSugarService.getBloodSugarRecordsByResidentId(residentId);

        BloodSugar bs = getLatest(bsList, BloodSugar::getMeasureTime);
        result.put("bloodSugar",
                bs == null
                        ? "暂无血糖数据"
                        : bs.getLevel() + " mmol/L（" + bs.getStatus() + "）"
        );

        // 3️⃣ 心率
        List<HeartRate> hrList =
                heartRateService.getHeartRateRecordsByResidentId(residentId);

        HeartRate hr = getLatest(hrList, HeartRate::getMeasureTime);
        result.put("heartRate",
                hr == null
                        ? "暂无心率数据"
                        : hr.getRate() + " 次/分"
        );

        return result;
    }

    /**
     * 从列表中取 measureTime 最新的一条
     */
    private <T> T getLatest(List<T> list, java.util.function.Function<T, java.util.Date> timeGetter) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.stream()
                .max(Comparator.comparing(timeGetter))
                .orElse(null);
    }
}
