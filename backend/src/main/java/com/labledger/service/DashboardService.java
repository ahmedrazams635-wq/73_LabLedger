package com.labledger.service;

import com.labledger.entity.enums.ResultStatus;
import com.labledger.entity.enums.SampleStatus;
import com.labledger.entity.enums.TestRequestStatus;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final SampleService sampleService;
    private final TestRequestService testRequestService;
    private final TestResultService testResultService;
    private final InventoryService inventoryService;

    public DashboardService(SampleService sampleService, TestRequestService testRequestService,
                             TestResultService testResultService, InventoryService inventoryService) {
        this.sampleService = sampleService;
        this.testRequestService = testRequestService;
        this.testResultService = testResultService;
        this.inventoryService = inventoryService;
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        Map<String, Long> samplesByStatus = new LinkedHashMap<>();
        for (SampleStatus s : SampleStatus.values()) {
            samplesByStatus.put(s.name(), sampleService.countByStatus(s));
        }
        stats.put("samplesByStatus", samplesByStatus);

        Map<String, Long> testsByStatus = new LinkedHashMap<>();
        for (TestRequestStatus s : TestRequestStatus.values()) {
            testsByStatus.put(s.name(), testRequestService.countByStatus(s));
        }
        stats.put("testRequestsByStatus", testsByStatus);

        stats.put("pendingResultReviews", testResultService.countByStatus(ResultStatus.PENDING_REVIEW));
        stats.put("approvedResults", testResultService.countByStatus(ResultStatus.APPROVED));

        List<?> lowStockItems = inventoryService.lowStock();
        stats.put("lowStockItemCount", lowStockItems.size());
        stats.put("lowStockItems", lowStockItems);

        return stats;
    }
}
