package com.stu.edu.vn.Backend.infrastructure.integration.ghn;

import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.request.GhnCalculateFeeRequest;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnCalculateFeeResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.OptionalLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GhnShippingFeeProviderTest {

    @Mock
    private GhnClient ghnClient;

    @InjectMocks
    private GhnShippingFeeProvider shippingFeeProvider;

    @Test
    void estimateShippingFee_usesSourceBranchAsFromAndCurrentBranchAsTo() {
        Branch source = branch("source", 101, "source-ward");
        GhnCalculateFeeResponse response = response(200, 35_000L);
        when(ghnClient.calculateFee(org.mockito.ArgumentMatchers.any())).thenReturn(response);

        OptionalLong result = shippingFeeProvider.estimateShippingFee(
                source, 202, "destination-ward");

        assertTrue(result.isPresent());
        assertEquals(35_000L, result.getAsLong());
        ArgumentCaptor<GhnCalculateFeeRequest> captor =
                ArgumentCaptor.forClass(GhnCalculateFeeRequest.class);
        verify(ghnClient).calculateFee(captor.capture());
        assertEquals(101, captor.getValue().getFromDistrictId());
        assertEquals("source-ward", captor.getValue().getFromWardCode());
        assertEquals(202, captor.getValue().getToDistrictId());
        assertEquals("destination-ward", captor.getValue().getToWardCode());
    }

    @Test
    void estimateShippingFee_returnsEmptyWhenGhnFails() {
        Branch source = branch("source", 101, "source-ward");
        when(ghnClient.calculateFee(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new RuntimeException("GHN unavailable"));

        OptionalLong result = shippingFeeProvider.estimateShippingFee(
                source, 202, "destination-ward");

        assertTrue(result.isEmpty());
    }

    private Branch branch(String id, int districtId, String wardCode) {
        Branch branch = new Branch();
        branch.setId(id);
        branch.setFromDistrictId(districtId);
        branch.setFromWardCode(wardCode);
        return branch;
    }

    private GhnCalculateFeeResponse response(int code, long total) {
        GhnCalculateFeeResponse.Data data = new GhnCalculateFeeResponse.Data();
        data.setTotal(total);
        GhnCalculateFeeResponse response = new GhnCalculateFeeResponse();
        response.setCode(code);
        response.setData(data);
        return response;
    }
}
