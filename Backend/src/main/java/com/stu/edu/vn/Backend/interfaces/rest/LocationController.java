package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.infrastructure.integration.ghn.GhnClient;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnDistrictResponse;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnProvinceResponse;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnWardResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/locations")
public class LocationController {

    private final GhnClient ghnClient;

    @Autowired
    public LocationController(GhnClient ghnClient) {
        this.ghnClient = ghnClient;
    }

    @GetMapping("/provinces")
    public ResponseEntity<GhnProvinceResponse> getProvinces() {
        GhnProvinceResponse response = ghnClient.getProvinces();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/districts")
    public ResponseEntity<GhnDistrictResponse> getDistricts(@RequestParam("provinceId") Integer provinceId) {
        GhnDistrictResponse response = ghnClient.getDistricts(provinceId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/wards")
    public ResponseEntity<GhnWardResponse> getWards(@RequestParam("districtId") Integer districtId) {
        GhnWardResponse response = ghnClient.getWards(districtId);
        return ResponseEntity.ok(response);
    }
}
