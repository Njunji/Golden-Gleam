package com.zingo.integrations.sasapayintegration.controller;

import com.zingo.integrations.sasapayintegration.model.QueryBillRequest;
import com.zingo.integrations.sasapayintegration.model.QueryBillResponse;
import com.zingo.integrations.sasapayintegration.service.QueryBillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payutilities")
@RequiredArgsConstructor
public class QueryBillController {

    private final QueryBillService queryBillService;

    @PostMapping("/querybill")
    public ResponseEntity<QueryBillResponse> queryForBill(@RequestBody QueryBillRequest request) {
        return queryBillService.queryBill(request);
    }
}
