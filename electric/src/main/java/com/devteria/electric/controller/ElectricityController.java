package com.devteria.electric.controller;

import com.devteria.electric.dto.request.ElectricityRequest;
import com.devteria.electric.dto.request.TechnicianElectricityRequest;
import com.devteria.electric.entity.ElectricityHistory;
import com.devteria.electric.entity.User;
import com.devteria.electric.service.ElectricityService;
import com.devteria.electric.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class ElectricityController {

    private final ElectricityService electricityService;
    private final UserService userService;


    // Người dùng nhập số điện của chính mình
    @PostMapping("/record")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> recordOwnElectricity(@Valid @RequestBody ElectricityRequest request) {
        ElectricityHistory result = electricityService.recordElectricity(request);
        return ResponseEntity.ok(result);
    }

    // Thợ điện nhập số điện cho người dùng khác

    @PostMapping("/record/worker")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<?> recordWorker(@Valid @RequestBody TechnicianElectricityRequest request) {
        try {
            electricityService.record(request);
            return ResponseEntity.ok("Ghi số điện thành công");
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Người dùng không tồn tại");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi server");
        }
    }



    // Người dùng xem lịch sử sử dụng điện của chính mình

    @GetMapping("/history")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getOwnHistory(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        User currentUser = userService.getByUsername(principal.getUsername());
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User không tồn tại");
        }
        List<ElectricityHistory> histories = electricityService.getUserHistory(currentUser.getId());
        return ResponseEntity.ok(histories);
    }

    // Thợ điện xem lịch sử điện của người khác

    @GetMapping("/history/{userId}")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<?> getUserHistory(@PathVariable Long userId) {
        try {
            List<ElectricityHistory> histories = electricityService.getUserHistory(userId);
            return ResponseEntity.ok(histories);
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Người dùng không tồn tại");
        } catch (Exception e) {
            return     ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi server");
        }
    }
}
